package com.ia.core.flyway.service;

import com.ia.core.flyway.service.configuracao.FlywayConfigurationProvider;
import com.ia.core.flyway.service.configuracao.FlywayProperties;
import com.ia.core.flyway.service.configuracao.ModuleFlywayProperties;
import com.ia.core.flyway.service.configuracao.PrefixedMigrationResolver;
import lombok.RequiredArgsConstructor;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.Location;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.flywaydb.core.api.MigrationVersion;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.flywaydb.core.api.output.InfoResult;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;

import javax.sql.DataSource;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Estratégia de migração Flyway multi-módulo.
 *
 * <p>Quando múltiplos módulos estão configurados em {@link FlywayProperties#getModules()},
 * esta estratégia cria uma instância Flyway independente para cada módulo,
 * permitindo prefixos diferentes por módulo (ex: VBBL, VSEC, VQTZ).</p>
 *
 * <p>Se nenhum módulo estiver configurado, delega para a estratégia legada
 * de migração única, preservando backward compatibility.</p>
 *
 * <p>Ordem padrão de execução dos módulos:</p>
 * <ol>
 *   <li>biblia</li>
 *   <li>security</li>
 *   <li>quartz</li>
 *   <li>communication</li>
 *   <li>llm</li>
 *   <li>core</li>
 * </ol>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class MultiFlywayMigrationStrategy implements FlywayMigrationStrategy {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MultiFlywayMigrationStrategy.class);



    private final FlywayConfigurationProvider flywayConfigurationProvider;
    private final DataSource dataSource;

    private Map<String, ModuleFlywayProperties> modules;
    private final Set<String> repairedModules = ConcurrentHashMap.newKeySet();

    @Override
    public void migrate(Flyway flyway) {
        FlywayProperties flywayProperties = flywayConfigurationProvider.getFlywayProperties();

        if (!flywayProperties.isEnabled()) {
            log.info("Flyway desabilitado via configuração; pulando migração.");
            return;
        }

        this.modules = flywayProperties.getModules();
        this.repairedModules.clear();

        if (modules == null || modules.isEmpty()) {
            log.info("Nenhum módulo configurado; usando estratégia legada de migração única.");
            executeLegacyMigration(flywayProperties);
            return;
        }

        log.info("Iniciando migração multi-módulo com {} módulos", modules.size());

        List<ModuleFlywayProperties> orderedModules = orderModules(modules);
        Map<String, Boolean> results = new LinkedHashMap<>();

        for (ModuleFlywayProperties module : orderedModules) {
            results.put(module.getModuleName(), executeModuleMigration(module, flywayProperties, modules));
        }

        logExecutionSummary(results);
    }

    /**
     * Executa a estratégia legada de migração única.
     *
     * @param flywayProperties propriedades globais do Flyway
     */
    private void executeLegacyMigration(FlywayProperties flywayProperties) {
        log.info("Realizando migração com flyway (estratégia legada)");

        try {
            if (flywayProperties.isValidateOnMigrate()) {
                var validateWithResult = Flyway.configure()
                        .dataSource(dataSource)
                        .load()
                        .validateWithResult();

                if (!validateWithResult.validationSuccessful) {
                    if (flywayProperties.isRepairOnFailure()) {
                        log.info("Realizando reparo de migração");
                        Flyway.configure()
                                .dataSource(dataSource)
                                .load()
                                .repair();
                        log.info("Reparo de migração finalizado");
                    } else {
                        log.warn("Validação do Flyway falhou e repair-on-failure está desativado.");
                    }
                }
            }

            var flywayInstance = Flyway.configure()
                    .dataSource(dataSource)
                    .load();

            var info = flywayInstance.info();
            var infoResult = info.getInfoResult();

            if (infoResult != null && infoResult.allSchemasEmpty && flywayProperties.isBaselineOnEmpty()) {
                log.info("Inicializando flyway pela primeira vez");
                flywayInstance.baseline();
                log.info("Flyway inicializado");
            }

            flywayInstance.migrate();
            log.info("Migração com flyway executada com sucesso (estratégia legada)");

        } catch (Exception e) {
            log.error("Falha na migração legada do Flyway", e);
            throw e;
        }
    }

    /**
     * Ordena módulos conforme ordem de dependência.
     *
     * @param modules mapa de módulos
     * @return lista ordenada de módulos
     */
    private List<ModuleFlywayProperties> orderModules(Map<String, ModuleFlywayProperties> modules) {
        // Use the map's iteration order directly (preserves YAML declaration order in Spring Boot)
        return new ArrayList<>(modules.values());
    }

    /**
     * Executa migração para um módulo específico.
     *
     * @param module propriedades do módulo
     * @param globalProperties propriedades globais do Flyway
     * @param modules mapa de todos os módulos configurados
     * @return true se sucesso, false se falha
     */
    private boolean executeModuleMigration(ModuleFlywayProperties module, FlywayProperties globalProperties, Map<String, ModuleFlywayProperties> modules) {
        String moduleName = module.getModuleName();
        String prefix = module.getPrefix();

        log.info("[MultiFlyway] Executando módulo: {} (prefix={})", moduleName, prefix);

        try {
            FluentConfiguration configuration = createModuleConfiguration(module, globalProperties, modules);
            Flyway moduleFlyway = configuration.load();

            // Disable validateOnMigrate for multi-module with shared locations
            // because Flyway validates ALL files in location against the module's prefix
            boolean validateOnMigrate = globalProperties.isValidateOnMigrate() && (modules == null || modules.isEmpty());
            if (validateOnMigrate) {
                log.info("[MultiFlyway] Validando migrações para módulo {}", moduleName);
                var validateResult = moduleFlyway.validateWithResult();
                log.info("[MultiFlyway] Resultado validação módulo {}: success={}", moduleName, validateResult.validationSuccessful);
                if (!validateResult.validationSuccessful) {
                    log.warn("[MultiFlyway] Validação falhou para módulo {}", moduleName);
                    if (globalProperties.isRepairOnFailure()) {
                        log.info("[MultiFlyway] Realizando reparo para módulo {}", moduleName);
                        moduleFlyway.repair();
                        log.info("[MultiFlyway] Reparo concluído, revalidando módulo {}", moduleName);
                        // Re-validate after repair
                        validateResult = moduleFlyway.validateWithResult();
                        if (!validateResult.validationSuccessful) {
                            log.error("[MultiFlyway] Validação ainda falha após reparo para módulo {}", moduleName);
                            return false;
                        }
                        log.info("[MultiFlyway] Validação passou após reparo para módulo {}", moduleName);
                    } else {
                        log.warn("[MultiFlyway] Validação falhou e repair-on-failure está desativado para módulo {}", moduleName);
                        return false;
                    }
                }
            }

            // Log how many migrations were identified for this module
            MigrationInfoService infoService = moduleFlyway.info();
            InfoResult infoResult = infoService.getInfoResult();

            int allMigrations = infoService.all().length;
            int appliedCount = infoService.applied().length;
            int pendingCount = infoService.pending().length;

            log.info("[MultiFlyway] Module={}, all migrations={}, already applied={}, pending={}, allSchemasEmpty={}",
                    moduleName, allMigrations, appliedCount, pendingCount, infoResult.allSchemasEmpty);

            for (MigrationInfo pending : infoService.pending()) {
                log.info("[MultiFlyway]   pending: {} version={} description={}",
                        pending.getScript(), pending.getVersion(), pending.getDescription());
            }

            if (infoResult != null && infoResult.allSchemasEmpty && globalProperties.isBaselineOnEmpty()) {
                log.info("[MultiFlyway] Inicializando baseline para módulo {}", moduleName);
                moduleFlyway.baseline();
            }

            int beforeApplied = infoService.applied().length;
            var result = moduleFlyway.migrate();
            int afterApplied = moduleFlyway.info().applied().length;
            int executedCount = result.migrationsExecuted;

            log.info("[MultiFlyway] Module={}, migrations executed successfully={}, total applied now={}",
                    moduleName, executedCount, afterApplied);

            if (executedCount == 0) {
                log.warn("[MultiFlyway] Module={}, NO migrations were executed! Pending count={}, Schema may already be up to date.",
                        moduleName, pendingCount);
            }

            log.info("[MultiFlyway] Módulo {} migrado com sucesso", moduleName);
            return true;

 } catch (Exception e) {
            log.error("[MultiFlyway] Falha na migração do módulo " + moduleName, e);
            // Try repair on exception if enabled AND not already attempted
            if (globalProperties.isRepairOnFailure() && repairedModules.add(moduleName)) {
                try {
                    log.info("[MultiFlyway] Tentando reparo após exceção para módulo {}", moduleName);
                    Flyway repairFlyway = createRepairFlyway(module, globalProperties, modules);
                    repairFlyway.repair();
                    log.info("[MultiFlyway] Reparo após exceção concluído para módulo {}", moduleName);
                    // Retry migration after repair (ONCE)
                    return executeModuleMigration(module, globalProperties, modules);
                } catch (Exception repairException) {
                    log.error("[MultiFlyway] Falha no reparo para módulo " + moduleName, repairException);
                }
            } else if (!repairedModules.add(moduleName)) {
                log.warn("[MultiFlyway] Reparo já tentado para módulo {}, não tentando novamente", moduleName);
            }
            return false;
        }
    }

    /**
     * Cria um Flyway para reparo de um módulo específico.
     * Utiliza a mesma configuração do createModuleConfiguration,
     * com o resolver customizado para versões prefixadas.
     *
     * @param module             propriedades do módulo
     * @param globalProperties   propriedades globais
     * @param modules            mapa de todos os módulos configurados
     * @return instância Flyway configurada para reparo
     */
    private Flyway createRepairFlyway(ModuleFlywayProperties module, FlywayProperties globalProperties, Map<String, ModuleFlywayProperties> modules) {
        FluentConfiguration configuration = createModuleConfiguration(module, globalProperties, modules);
        return configuration.load();
    }

    /**
     * Cria configuração Flyway para um módulo específico usando FluentConfiguration (Flyway 11+).
     *
     * @param module propriedades do módulo
     * @param globalProperties propriedades globais
     * @param modules mapa de todos os módulos configurados
     * @return configuração FluentConfiguration
     */
    private FluentConfiguration createModuleConfiguration(ModuleFlywayProperties module, FlywayProperties globalProperties, Map<String, ModuleFlywayProperties> modules) {
        FluentConfiguration configuration = Flyway.configure();

        configuration.dataSource(dataSource);

        // Resolve {vendor} placeholder in locations
        String vendor = resolveDatabaseVendor();
        List<String> resolvedLocations = new ArrayList<>();
        List<String> moduleLocations = module.getLocations();
        if (!moduleLocations.isEmpty()) {
            for (String loc : moduleLocations) {
                resolvedLocations.add(loc.replace("{vendor}", vendor));
            }
        } else {
            for (String loc : globalProperties.getLocations()) {
                resolvedLocations.add(loc.replace("{vendor}", vendor));
            }
        }

        if (!resolvedLocations.isEmpty()) {
            Location[] locations = resolvedLocations.stream()
                    .map(Location::new)
                    .toArray(Location[]::new);
            configuration.locations(locations);
        }

        // Module-specific properties
        configuration.sqlMigrationPrefix(module.getPrefix());

        // Use custom PrefixedMigrationResolver to encode module prefix as ASCII in version numbers.
        // This prevents conflicts when multiple modules use the same date-based version numbers
        // (e.g., VBBL20250112040000 and VSEC20250112040000 both have version 20250112040000)
        // while keeping all migrations in a single shared history table.
        // The resolver creates versions like: "8666767620250112000000" (ASCII of prefix + original version)
        configuration.resolvers(new PrefixedMigrationResolver(null, module.getPrefix()));
        configuration.skipDefaultResolvers(true);

        // Set installedBy to include module prefix for better tracking
        configuration.installedBy(globalProperties.getInstalledBy() + "_" + module.getPrefix());

        // Global properties
        configuration.baselineVersion(globalProperties.getBaselineVersion());
        configuration.baselineDescription(globalProperties.getBaselineDescription());
        configuration.baselineOnMigrate(globalProperties.isBaselineOnMigrate());
        // Disable validateOnMigrate for multi-module with shared table
        // because each module's resolver only resolves its own prefix migrations,
        // but the shared history table contains entries from all previously applied modules.
        // Flyway.migrate() internally calls validate() when this is true, which would fail
        // on entries from other modules that aren't locally resolved by this module's resolver.
        boolean validateOnMigrate = globalProperties.isValidateOnMigrate() && (modules == null || modules.isEmpty());
        configuration.validateOnMigrate(validateOnMigrate);

        // Disable validateMigrationNaming for multi-module with shared locations
        // because Flyway validates ALL files in locations before applying ignore patterns
        boolean validateMigrationNaming = globalProperties.isValidateMigrationNaming() && (modules == null || modules.isEmpty());
        configuration.validateMigrationNaming(validateMigrationNaming);
        configuration.outOfOrder(globalProperties.isOutOfOrder());
        configuration.encoding(Charset.forName(globalProperties.getEncoding()));
        configuration.placeholderReplacement(globalProperties.isPlaceholderReplacement());
        configuration.placeholderPrefix(globalProperties.getPlaceholderPrefix());
        configuration.placeholderSuffix(globalProperties.getPlaceholderSuffix());
        configuration.placeholderSeparator(globalProperties.getPlaceholderSeparator());
        configuration.batch(globalProperties.isBatch());
        configuration.group(globalProperties.isGroup());
        configuration.mixed(globalProperties.isMixed());
        configuration.executeInTransaction(globalProperties.isExecuteInTransaction());
        configuration.target(MigrationVersion.fromVersion(globalProperties.getTarget()));
        configuration.lockRetryCount(globalProperties.getLockRetryCount());
        configuration.connectRetries(globalProperties.getConnectRetries());
        configuration.cleanDisabled(globalProperties.isCleanDisabled());

        // Set the shared history table for all modules (global across all schemas)
        configuration.table(globalProperties.getTable());

        // Set schemas for the module
        if (!module.getSchemas().isEmpty()) {
            configuration.schemas(module.getSchemas().toArray(new String[0]));
        } else {
            configuration.schemas(globalProperties.getSchemas().toArray(new String[0]));
        }

        // Set default schema
        configuration.defaultSchema(globalProperties.getDefaultSchema());

        // Placeholders
        if (!globalProperties.getPlaceholders().isEmpty()) {
            configuration.placeholders(globalProperties.getPlaceholders());
        }

        return configuration;
    }

    /**
     * Loga resumo da execução de todos os módulos.
     *
     * @param results mapa de nome de módulo -> sucesso
     */
    private void logExecutionSummary(Map<String, Boolean> results) {
        long success = results.values().stream().filter(b -> b).count();
        long failures = results.size() - success;

        log.info("[MultiFlyway] Execução concluída: {} módulos, {} sucessos, {} falhas",
                results.size(), success, failures);

        results.forEach((module, successStatus) -> {
            if (successStatus) {
                log.info("[MultiFlyway] Module={}, status=SUCCESS", module);
            } else {
                log.error("[MultiFlyway] Module={}, status=FAILED", module);
            }
        });

        if (failures > 0) {
            throw new FlywayMigrationException(
                    "Falha na migração de " + failures + " módulo(s). Verifique logs para detalhes.");
        }
    }

    /**
     * Resolve o vendor do banco de dados a partir do DataSource.
     *
     * <p>Normaliza o nome do produto para corresponder às pastas de migração
     * (ex: {@code hsqldb}, {@code postgresql}, {@code mysql}).
     * O {@code getDatabaseProductName()} retorna "HSQL Database Engine" para HSQLDB,
     * que precisa ser normalizado para {@code hsqldb}.</p>
     *
     * @return nome normalizado do vendor (ex: hsqldb, postgresql, mysql)
     */
    private String resolveDatabaseVendor() {
        try (var connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName().toLowerCase();
            return normalizeVendor(productName);
        } catch (Exception e) {
            log.warn("Não foi possível resolver vendor do banco, usando 'hsqldb' como fallback", e);
             return "hsqldb";
         }
     }

     /**
      * Normaliza o nome do vendor do banco de dados para corresponder
      * às pastas de migração usadas no projeto.
      *
      * @param productName nome do produto retornado pelo JDBC metadata
      * @return nome normalizado (ex: hsqldb, postgresql, mysql)
      */
     private String normalizeVendor(String productName) {
         if (productName != null && productName.startsWith("hsql")) {
             return "hsqldb";
         }
         return productName;
     }

     /**
      * Exceção lançada quando falha na migração de um ou mais módulos.
     */
    public static class FlywayMigrationException extends RuntimeException {
        public FlywayMigrationException(String message) {
            super(message);
        }
    }
}
