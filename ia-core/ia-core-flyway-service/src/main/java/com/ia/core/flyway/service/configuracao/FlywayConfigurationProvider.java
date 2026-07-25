package com.ia.core.flyway.service.configuracao;

import com.ia.core.flyway.model.FlywayModel;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.ConfigurationProvider;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Provider de configuração para o módulo Flyway.
 * <p>
 * Fornece configurações específicas para o gerenciamento de migrações
 * do Flyway, incluindo validação de schemas e reparos automáticos.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Slf4j
@Component
@EnableConfigurationProperties(FlywayProperties.class)
public class FlywayConfigurationProvider implements ConfigurationProvider {

    private static final Set<String> ALLOWED_CHAVES = Set.of(
        FlywayPropertiesConstants.ENABLED,
        FlywayPropertiesConstants.QUOTE_IDENTIFIERS,
        FlywayPropertiesConstants.URL,
        FlywayPropertiesConstants.USER,
        FlywayPropertiesConstants.PASSWORD,
        FlywayPropertiesConstants.DRIVER,
        FlywayPropertiesConstants.LOCATIONS,
        FlywayPropertiesConstants.FAIL_ON_MISSING_LOCATIONS,
        FlywayPropertiesConstants.JAR_DIRS,
        FlywayPropertiesConstants.CONFIG_FILE_ENCODING,
        FlywayPropertiesConstants.TABLE,
        FlywayPropertiesConstants.SCHEMAS,
        FlywayPropertiesConstants.DEFAULT_SCHEMA,
        FlywayPropertiesConstants.CREATE_SCHEMAS,
        FlywayPropertiesConstants.TABLESPACE,
        FlywayPropertiesConstants.SQL_MIGRATION_PREFIX,
        FlywayPropertiesConstants.REPEATABLE_SQL_MIGRATION_PREFIX,
        FlywayPropertiesConstants.SQL_MIGRATION_SEPARATOR,
        FlywayPropertiesConstants.SQL_MIGRATION_SUFFIX,
        FlywayPropertiesConstants.BASELINE_VERSION,
        FlywayPropertiesConstants.BASELINE_DESCRIPTION,
        FlywayPropertiesConstants.BASELINE_ON_MIGRATE,
        FlywayPropertiesConstants.BASELINE_ON_EMPTY,
        FlywayPropertiesConstants.ENCODING,
        FlywayPropertiesConstants.PLACEHOLDER_REPLACEMENT,
        FlywayPropertiesConstants.PLACEHOLDER_PREFIX,
        FlywayPropertiesConstants.PLACEHOLDER_SUFFIX,
        FlywayPropertiesConstants.PLACEHOLDER_SEPARATOR,
        FlywayPropertiesConstants.VALIDATE_ON_MIGRATE,
        FlywayPropertiesConstants.VALIDATE_MIGRATION_NAMING,
        FlywayPropertiesConstants.CLEAN_DISABLED,
        FlywayPropertiesConstants.CLEAN_ON_VALIDATION_ERROR,
        FlywayPropertiesConstants.BATCH,
        FlywayPropertiesConstants.GROUP,
        FlywayPropertiesConstants.MIXED,
        FlywayPropertiesConstants.OUT_OF_ORDER,
        FlywayPropertiesConstants.EXECUTE_IN_TRANSACTION,
        FlywayPropertiesConstants.TARGET,
        FlywayPropertiesConstants.INSTALLED_BY,
        FlywayPropertiesConstants.CHERRY_PICK,
        FlywayPropertiesConstants.CALLBACKS,
        FlywayPropertiesConstants.SKIP_DEFAULT_CALLBACKS,
        FlywayPropertiesConstants.RESOLVERS,
        FlywayPropertiesConstants.SKIP_DEFAULT_RESOLVERS,
        FlywayPropertiesConstants.LOCK_RETRY_COUNT,
        FlywayPropertiesConstants.CONNECT_RETRIES,
        FlywayPropertiesConstants.IGNORE_MISSING_MIGRATIONS,
        FlywayPropertiesConstants.IGNORE_FUTURE_MIGRATIONS,
        FlywayPropertiesConstants.INIT_SQLS,
        FlywayPropertiesConstants.ORACLE_SQLPLUS,
        FlywayPropertiesConstants.ORACLE_SQLPLUS_WARN,
        FlywayPropertiesConstants.REPAIR_ON_FAILURE
    );

    @Getter
    private final FlywayProperties flywayProperties;

    @Getter
    private final Properties properties;

    @Getter
    private List<ConfiguracaoSistemaDTO<?>> configurations;

    public FlywayConfigurationProvider(FlywayProperties flywayProperties) {
        this.flywayProperties = flywayProperties;
        this.properties = createProperties();
        this.configurations = buildConfigurations();
    }

    @Override
    public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
        return configurations;
    }

    @Override
    public String getModulo() {
        return FlywayModel.NAME;
    }

    @Override
    public void validar(ConfiguracaoSistemaDTO<?> config) {
        if (!ALLOWED_CHAVES.contains(config.getChave()) && !config.getChave().startsWith(FlywayPropertiesConstants.PLACEHOLDERS_PREFIX)) {
            log.debug("Chave de configuração ignorada: {}", config.getChave());
            return;
        }

        switch (config.getChave()) {
            case FlywayPropertiesConstants.ENABLED,
                 FlywayPropertiesConstants.QUOTE_IDENTIFIERS,
                 FlywayPropertiesConstants.FAIL_ON_MISSING_LOCATIONS,
                 FlywayPropertiesConstants.CREATE_SCHEMAS,
                 FlywayPropertiesConstants.VALIDATE_ON_MIGRATE,
                 FlywayPropertiesConstants.VALIDATE_MIGRATION_NAMING,
                 FlywayPropertiesConstants.CLEAN_DISABLED,
                 FlywayPropertiesConstants.CLEAN_ON_VALIDATION_ERROR,
                 FlywayPropertiesConstants.BATCH,
                 FlywayPropertiesConstants.GROUP,
                 FlywayPropertiesConstants.MIXED,
                 FlywayPropertiesConstants.OUT_OF_ORDER,
                 FlywayPropertiesConstants.EXECUTE_IN_TRANSACTION,
                 FlywayPropertiesConstants.SKIP_DEFAULT_CALLBACKS,
                 FlywayPropertiesConstants.SKIP_DEFAULT_RESOLVERS,
                 FlywayPropertiesConstants.IGNORE_MISSING_MIGRATIONS,
                 FlywayPropertiesConstants.IGNORE_FUTURE_MIGRATIONS,
                 FlywayPropertiesConstants.ORACLE_SQLPLUS,
                 FlywayPropertiesConstants.ORACLE_SQLPLUS_WARN,
                 FlywayPropertiesConstants.REPAIR_ON_FAILURE,
                 FlywayPropertiesConstants.BASELINE_ON_MIGRATE,
                 FlywayPropertiesConstants.BASELINE_ON_EMPTY,
                 FlywayPropertiesConstants.PLACEHOLDER_REPLACEMENT -> {
                if (config.getValor() != null) {
                    Boolean.parseBoolean(config.getValor());
                }
            }
            default -> {
                // String or int properties - no type validation needed
            }
        }
        log.debug("Validação concluída para configuração Flyway: {}", config.getChave());
    }

    @Override
    public void aplicar(ConfiguracaoSistemaDTO<?> config) {
        validar(config);

        String chave = config.getChave();
        String valor = config.getValor();

        int index = configurations.indexOf(config);
        if (index != -1) {
            configurations.set(index, config);
        } else {
            configurations.add(config);
        }

        switch (chave) {
            case FlywayPropertiesConstants.ENABLED -> flywayProperties.setEnabled(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.QUOTE_IDENTIFIERS ->
                flywayProperties.setQuoteIdentifiers(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.URL -> flywayProperties.setUrl(valor);
            case FlywayPropertiesConstants.USER -> flywayProperties.setUser(valor);
            case FlywayPropertiesConstants.PASSWORD -> flywayProperties.setPassword(valor);
            case FlywayPropertiesConstants.DRIVER -> flywayProperties.setDriver(valor);
            case FlywayPropertiesConstants.LOCATIONS -> flywayProperties.setLocations(valor);
            case FlywayPropertiesConstants.FAIL_ON_MISSING_LOCATIONS ->
                flywayProperties.setFailOnMissingLocations(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.JAR_DIRS ->
                flywayProperties.setJarDirs(new ArrayList<>(Arrays.asList(valor.split(","))));
            case FlywayPropertiesConstants.CONFIG_FILE_ENCODING -> flywayProperties.setConfigFileEncoding(valor);
            case FlywayPropertiesConstants.TABLE -> flywayProperties.setTable(valor);
            case FlywayPropertiesConstants.CREATE_SCHEMAS ->
                flywayProperties.setCreateSchemas(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.TABLESPACE -> flywayProperties.setTablespace(valor);
            case FlywayPropertiesConstants.SQL_MIGRATION_PREFIX -> flywayProperties.setSqlMigrationPrefix(valor);
            case FlywayPropertiesConstants.REPEATABLE_SQL_MIGRATION_PREFIX ->
                flywayProperties.setRepeatableSqlMigrationPrefix(valor);
            case FlywayPropertiesConstants.SQL_MIGRATION_SEPARATOR -> flywayProperties.setSqlMigrationSeparator(valor);
            case FlywayPropertiesConstants.SQL_MIGRATION_SUFFIX -> flywayProperties.setSqlMigrationSuffix(valor);
            case FlywayPropertiesConstants.BASELINE_VERSION -> flywayProperties.setBaselineVersion(valor);
            case FlywayPropertiesConstants.BASELINE_DESCRIPTION -> flywayProperties.setBaselineDescription(valor);
            case FlywayPropertiesConstants.BASELINE_ON_MIGRATE ->
                flywayProperties.setBaselineOnMigrate(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.BASELINE_ON_EMPTY ->
                flywayProperties.setBaselineOnEmpty(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.ENCODING -> flywayProperties.setEncoding(valor);
            case FlywayPropertiesConstants.VALIDATE_ON_MIGRATE ->
                flywayProperties.setValidateOnMigrate(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.VALIDATE_MIGRATION_NAMING ->
                flywayProperties.setValidateMigrationNaming(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.CLEAN_DISABLED ->
                flywayProperties.setCleanDisabled(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.CLEAN_ON_VALIDATION_ERROR ->
                flywayProperties.setCleanOnValidationError(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.BATCH -> flywayProperties.setBatch(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.GROUP -> flywayProperties.setGroup(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.MIXED -> flywayProperties.setMixed(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.OUT_OF_ORDER -> flywayProperties.setOutOfOrder(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.EXECUTE_IN_TRANSACTION ->
                flywayProperties.setExecuteInTransaction(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.TARGET -> flywayProperties.setTarget(valor);
            case FlywayPropertiesConstants.INSTALLED_BY -> flywayProperties.setInstalledBy(valor);
            case FlywayPropertiesConstants.CHERRY_PICK -> flywayProperties.setCherryPick(valor);
            case FlywayPropertiesConstants.CALLBACKS ->
                flywayProperties.setCallbacks(new ArrayList<>(Arrays.asList(valor.split(","))));
            case FlywayPropertiesConstants.SKIP_DEFAULT_CALLBACKS ->
                flywayProperties.setSkipDefaultCallbacks(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.RESOLVERS ->
                flywayProperties.setResolvers(new ArrayList<>(Arrays.asList(valor.split(","))));
            case FlywayPropertiesConstants.SKIP_DEFAULT_RESOLVERS ->
                flywayProperties.setSkipDefaultResolvers(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.LOCK_RETRY_COUNT ->
                flywayProperties.setLockRetryCount(Integer.parseInt(valor));
            case FlywayPropertiesConstants.CONNECT_RETRIES ->
                flywayProperties.setConnectRetries(Integer.parseInt(valor));
            case FlywayPropertiesConstants.IGNORE_MISSING_MIGRATIONS ->
                flywayProperties.setIgnoreMissingMigrations(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.IGNORE_FUTURE_MIGRATIONS ->
                flywayProperties.setIgnoreFutureMigrations(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.INIT_SQLS ->
                flywayProperties.setInitSqls(new ArrayList<>(Arrays.asList(valor.split(","))));
            case FlywayPropertiesConstants.ORACLE_SQLPLUS ->
                flywayProperties.setOracleSqlplus(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.ORACLE_SQLPLUS_WARN ->
                flywayProperties.setOracleSqlplusWarn(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.PLACEHOLDER_REPLACEMENT ->
                flywayProperties.setPlaceholderReplacement(Boolean.parseBoolean(valor));
            case FlywayPropertiesConstants.PLACEHOLDER_PREFIX -> flywayProperties.setPlaceholderPrefix(valor);
            case FlywayPropertiesConstants.PLACEHOLDER_SUFFIX -> flywayProperties.setPlaceholderSuffix(valor);
            case FlywayPropertiesConstants.PLACEHOLDER_SEPARATOR -> flywayProperties.setPlaceholderSeparator(valor);
            case FlywayPropertiesConstants.REPAIR_ON_FAILURE ->
                flywayProperties.setRepairOnFailure(Boolean.parseBoolean(valor));
            default -> {
                if (chave.startsWith(FlywayPropertiesConstants.PLACEHOLDERS_PREFIX)) {
                    String placeholderKey = chave.substring(FlywayPropertiesConstants.PLACEHOLDERS_PREFIX.length());
                    flywayProperties.getPlaceholders().put(placeholderKey, valor);
                } else {
                    log.debug("Chave de configuração Flyway não mapeada para aplicação: {}", chave);
                    return;
                }
            }
        }

        this.properties.clear();
        this.properties.putAll(createProperties());

        log.info("Configuração Flyway aplicada: chave={}, valor={}", chave, valor);
    }

    private List<ConfiguracaoSistemaDTO<?>> buildConfigurations() {
        List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();

        // Connection
        add(configs, FlywayPropertiesConstants.URL, flywayProperties.getUrl(), TipoConfiguracao.STRING, "Connection", "URL de conexão", true);
        add(configs, FlywayPropertiesConstants.USER, flywayProperties.getUser(), TipoConfiguracao.STRING, "Connection", "Usuário", true);
        add(configs, FlywayPropertiesConstants.PASSWORD, flywayProperties.getPassword(), TipoConfiguracao.ENCRYPTED_STRING, "Connection", "Senha", false);
        add(configs, FlywayPropertiesConstants.DRIVER, flywayProperties.getDriver(), TipoConfiguracao.STRING, "Connection", "Driver JDBC", true);

        // Core
        add(configs, FlywayPropertiesConstants.ENABLED, flywayProperties.isEnabled(), TipoConfiguracao.BOOLEAN, "Flyway", "Habilitar Flyway", false);
        add(configs, FlywayPropertiesConstants.VALIDATE_ON_MIGRATE, flywayProperties.isValidateOnMigrate(), TipoConfiguracao.BOOLEAN, "Validation", "Validar em migração", false);
        add(configs, FlywayPropertiesConstants.REPAIR_ON_FAILURE, flywayProperties.isRepairOnFailure(), TipoConfiguracao.BOOLEAN, "Flyway", "Reparar em falha", false);
        add(configs, FlywayPropertiesConstants.BASELINE_ON_MIGRATE, flywayProperties.isBaselineOnMigrate(), TipoConfiguracao.BOOLEAN, "Baseline", "Baseline ao executar migrações", false);
        add(configs, FlywayPropertiesConstants.BASELINE_ON_EMPTY, flywayProperties.isBaselineOnEmpty(), TipoConfiguracao.BOOLEAN, "Baseline", "Baseline se vazio", false);
        add(configs, FlywayPropertiesConstants.QUOTE_IDENTIFIERS, flywayProperties.isQuoteIdentifiers(), TipoConfiguracao.BOOLEAN, "Flyway", "Quote identifiers", false);

        // Schema
        add(configs, FlywayPropertiesConstants.SCHEMAS, String.join(",", flywayProperties.getSchemas()), TipoConfiguracao.STRING, "Schema", "Schemas gerenciados", true);
        add(configs, FlywayPropertiesConstants.DEFAULT_SCHEMA, flywayProperties.getDefaultSchema(), TipoConfiguracao.STRING, "Schema", "Schema padrão", true);
        add(configs, FlywayPropertiesConstants.TABLE, flywayProperties.getTable(), TipoConfiguracao.STRING, "Schema", "Tabela de histórico", true);
        add(configs, FlywayPropertiesConstants.CREATE_SCHEMAS, flywayProperties.isCreateSchemas(), TipoConfiguracao.BOOLEAN, "Schema", "Criar schemas", false);
        add(configs, FlywayPropertiesConstants.TABLESPACE, flywayProperties.getTablespace(), TipoConfiguracao.STRING, "Schema", "Tablespace", true);

        // Migration
        add(configs, FlywayPropertiesConstants.LOCATIONS, flywayProperties.getLocations(), TipoConfiguracao.STRING, "Migration", "Locais de scripts de migração", true);
        add(configs, FlywayPropertiesConstants.FAIL_ON_MISSING_LOCATIONS, flywayProperties.isFailOnMissingLocations(), TipoConfiguracao.BOOLEAN, "Migration", "Falhar se locais não encontrados", false);
        add(configs, FlywayPropertiesConstants.JAR_DIRS, String.join(",", flywayProperties.getJarDirs()), TipoConfiguracao.STRING, "Migration", "Diretórios de JARs", true);
        add(configs, FlywayPropertiesConstants.CONFIG_FILE_ENCODING, flywayProperties.getConfigFileEncoding(), TipoConfiguracao.STRING, "Migration", "Codificação dos arquivos", true);
        add(configs, FlywayPropertiesConstants.SQL_MIGRATION_PREFIX, flywayProperties.getSqlMigrationPrefix(), TipoConfiguracao.STRING, "Migration", "Prefixo de migrações", true);
        add(configs, FlywayPropertiesConstants.REPEATABLE_SQL_MIGRATION_PREFIX, flywayProperties.getRepeatableSqlMigrationPrefix(), TipoConfiguracao.STRING, "Migration", "Prefixo de migrações repetíveis", true);
        add(configs, FlywayPropertiesConstants.SQL_MIGRATION_SEPARATOR, flywayProperties.getSqlMigrationSeparator(), TipoConfiguracao.STRING, "Migration", "Separador de migrações", true);
        add(configs, FlywayPropertiesConstants.SQL_MIGRATION_SUFFIX, flywayProperties.getSqlMigrationSuffix(), TipoConfiguracao.STRING, "Migration", "Sufixo de migrações", true);
        add(configs, FlywayPropertiesConstants.ENCODING, flywayProperties.getEncoding(), TipoConfiguracao.STRING, "Migration", "Codificação SQL", true);

        // Baseline
        add(configs, FlywayPropertiesConstants.BASELINE_VERSION, flywayProperties.getBaselineVersion(), TipoConfiguracao.STRING, "Baseline", "Versão do baseline", true);
        add(configs, FlywayPropertiesConstants.BASELINE_DESCRIPTION, flywayProperties.getBaselineDescription(), TipoConfiguracao.STRING, "Baseline", "Descrição do baseline", true);

        // Cleanup
        add(configs, FlywayPropertiesConstants.CLEAN_DISABLED, flywayProperties.isCleanDisabled(), TipoConfiguracao.BOOLEAN, "Cleanup", "Desabilitar comando clean", false);
        add(configs, FlywayPropertiesConstants.CLEAN_ON_VALIDATION_ERROR, flywayProperties.isCleanOnValidationError(), TipoConfiguracao.BOOLEAN, "Cleanup", "Limpar em erro de validação", false);
        add(configs, FlywayPropertiesConstants.OUT_OF_ORDER, flywayProperties.isOutOfOrder(), TipoConfiguracao.BOOLEAN, "Migration", "Permitir migrações out-of-order", false);
        add(configs, FlywayPropertiesConstants.VALIDATE_MIGRATION_NAMING, flywayProperties.isValidateMigrationNaming(), TipoConfiguracao.BOOLEAN, "Validation", "Validar nomenclatura", false);

        // Placeholder
        add(configs, FlywayPropertiesConstants.PLACEHOLDER_REPLACEMENT, flywayProperties.isPlaceholderReplacement(), TipoConfiguracao.BOOLEAN, "Placeholder", "Habilitar substituição", false);
        add(configs, FlywayPropertiesConstants.PLACEHOLDER_PREFIX, flywayProperties.getPlaceholderPrefix(), TipoConfiguracao.STRING, "Placeholder", "Prefixo", true);
        add(configs, FlywayPropertiesConstants.PLACEHOLDER_SUFFIX, flywayProperties.getPlaceholderSuffix(), TipoConfiguracao.STRING, "Placeholder", "Sufixo", true);
        add(configs, FlywayPropertiesConstants.PLACEHOLDER_SEPARATOR, flywayProperties.getPlaceholderSeparator(), TipoConfiguracao.STRING, "Placeholder", "Separador", true);

        // Execution
        add(configs, FlywayPropertiesConstants.BATCH, flywayProperties.isBatch(), TipoConfiguracao.BOOLEAN, "Execution", "Execução em lote", false);
        add(configs, FlywayPropertiesConstants.GROUP, flywayProperties.isGroup(), TipoConfiguracao.BOOLEAN, "Execution", "Agrupar em transação", false);
        add(configs, FlywayPropertiesConstants.MIXED, flywayProperties.isMixed(), TipoConfiguracao.BOOLEAN, "Execution", "Misturar migrações", false);
        add(configs, FlywayPropertiesConstants.EXECUTE_IN_TRANSACTION, flywayProperties.isExecuteInTransaction(), TipoConfiguracao.BOOLEAN, "Execution", "Executar em transação", false);

        // Target
        add(configs, FlywayPropertiesConstants.TARGET, flywayProperties.getTarget(), TipoConfiguracao.STRING, "Target", "Versão alvo", true);
        add(configs, FlywayPropertiesConstants.INSTALLED_BY, flywayProperties.getInstalledBy(), TipoConfiguracao.STRING, "Target", "Instalado por", true);
        add(configs, FlywayPropertiesConstants.CHERRY_PICK, flywayProperties.getCherryPick(), TipoConfiguracao.STRING, "Target", "Cherry-pick", true);

        // Callbacks
        add(configs, FlywayPropertiesConstants.CALLBACKS, String.join(",", flywayProperties.getCallbacks()), TipoConfiguracao.STRING, "Callback", "Callbacks personalizadas", true);
        add(configs, FlywayPropertiesConstants.SKIP_DEFAULT_CALLBACKS, flywayProperties.isSkipDefaultCallbacks(), TipoConfiguracao.BOOLEAN, "Callback", "Ignorar callbacks padrão", false);

        // Resolvers
        add(configs, FlywayPropertiesConstants.RESOLVERS, String.join(",", flywayProperties.getResolvers()), TipoConfiguracao.STRING, "Resolver", "Resolvers personalizadas", true);
        add(configs, FlywayPropertiesConstants.SKIP_DEFAULT_RESOLVERS, flywayProperties.isSkipDefaultResolvers(), TipoConfiguracao.BOOLEAN, "Resolver", "Ignorar resolvers padrão", false);

        // Retry
        add(configs, FlywayPropertiesConstants.LOCK_RETRY_COUNT, String.valueOf(flywayProperties.getLockRetryCount()), TipoConfiguracao.INTEGER, "Retry", "Tentativas de lock", false);
        add(configs, FlywayPropertiesConstants.CONNECT_RETRIES, String.valueOf(flywayProperties.getConnectRetries()), TipoConfiguracao.INTEGER, "Retry", "Tentativas de conexão", false);

        // Migration Ignore
        add(configs, FlywayPropertiesConstants.IGNORE_MISSING_MIGRATIONS, flywayProperties.isIgnoreMissingMigrations(), TipoConfiguracao.BOOLEAN, "Migration", "Ignorar migrações ausentes", false);
        add(configs, FlywayPropertiesConstants.IGNORE_FUTURE_MIGRATIONS, flywayProperties.isIgnoreFutureMigrations(), TipoConfiguracao.BOOLEAN, "Migration", "Ignorar migrações futuras", false);
        add(configs, FlywayPropertiesConstants.INIT_SQLS, String.join(",", flywayProperties.getInitSqls()), TipoConfiguracao.STRING, "Migration", "SQLs iniciais", true);

        // Oracle
        add(configs, FlywayPropertiesConstants.ORACLE_SQLPLUS, flywayProperties.isOracleSqlplus(), TipoConfiguracao.BOOLEAN, "Oracle", "SQL*Plus", false);
        add(configs, FlywayPropertiesConstants.ORACLE_SQLPLUS_WARN, flywayProperties.isOracleSqlplusWarn(), TipoConfiguracao.BOOLEAN, "Oracle", "Aviso SQL*Plus", false);

        return configs;
    }

    private void add(List<ConfiguracaoSistemaDTO<?>> configs, String chave, Object valor, TipoConfiguracao tipo, String categoria, String descricao, boolean somenteLeitura) {
        configs.add(ConfiguracaoSistemaDTO.builder()
            .modulo(getModulo())
            .chave(chave)
            .valor(convertValue(valor))
            .tipo(tipo)
            .categoria(categoria)
            .descricao(descricao)
            .somenteLeitura(somenteLeitura)
            .build());
    }

    private String convertValue(Object valor) {
        if (valor == null) {
            return "";
        }
        return String.valueOf(valor);
    }

    private Properties createProperties() {
        Properties properties = new Properties();

        if (flywayProperties.getUrl() != null) {
            properties.setProperty(FlywayPropertiesConstants.URL, flywayProperties.getUrl());
        }
        if (flywayProperties.getUser() != null) {
            properties.setProperty(FlywayPropertiesConstants.USER, flywayProperties.getUser());
        }
        if (flywayProperties.getPassword() != null) {
            properties.setProperty(FlywayPropertiesConstants.PASSWORD, flywayProperties.getPassword());
        }
        if (flywayProperties.getDriver() != null) {
            properties.setProperty(FlywayPropertiesConstants.DRIVER, flywayProperties.getDriver());
        }
        properties.setProperty(FlywayPropertiesConstants.LOCATIONS, flywayProperties.getLocations());
        properties.setProperty(FlywayPropertiesConstants.FAIL_ON_MISSING_LOCATIONS, String.valueOf(flywayProperties.isFailOnMissingLocations()));
        if (!flywayProperties.getJarDirs().isEmpty()) {
            properties.setProperty(FlywayPropertiesConstants.JAR_DIRS, String.join(",", flywayProperties.getJarDirs()));
        }

        properties.setProperty(FlywayPropertiesConstants.TABLE, flywayProperties.getTable());
        properties.setProperty(FlywayPropertiesConstants.SCHEMAS, String.join(",", flywayProperties.getSchemas()));
        if (flywayProperties.getDefaultSchema() != null) {
            properties.setProperty(FlywayPropertiesConstants.DEFAULT_SCHEMA, flywayProperties.getDefaultSchema());
        }
        properties.setProperty(FlywayPropertiesConstants.CREATE_SCHEMAS, String.valueOf(flywayProperties.isCreateSchemas()));
        if (flywayProperties.getTablespace() != null) {
            properties.setProperty(FlywayPropertiesConstants.TABLESPACE, flywayProperties.getTablespace());
        }
        properties.setProperty(FlywayPropertiesConstants.SQL_MIGRATION_PREFIX, flywayProperties.getSqlMigrationPrefix());
        properties.setProperty(FlywayPropertiesConstants.REPEATABLE_SQL_MIGRATION_PREFIX, flywayProperties.getRepeatableSqlMigrationPrefix());
        properties.setProperty(FlywayPropertiesConstants.SQL_MIGRATION_SEPARATOR, flywayProperties.getSqlMigrationSeparator());
        properties.setProperty(FlywayPropertiesConstants.SQL_MIGRATION_SUFFIXES, flywayProperties.getSqlMigrationSuffix());
        properties.setProperty(FlywayPropertiesConstants.BASELINE_VERSION, flywayProperties.getBaselineVersion());
        properties.setProperty(FlywayPropertiesConstants.BASELINE_DESCRIPTION, flywayProperties.getBaselineDescription());
        properties.setProperty(FlywayPropertiesConstants.BASELINE_ON_MIGRATE, String.valueOf(flywayProperties.isBaselineOnMigrate()));
        if (flywayProperties.getEncoding() != null) {
            properties.setProperty(FlywayPropertiesConstants.ENCODING, flywayProperties.getEncoding());
        }
        properties.setProperty(FlywayPropertiesConstants.PLACEHOLDER_REPLACEMENT, String.valueOf(flywayProperties.isPlaceholderReplacement()));
        properties.setProperty(FlywayPropertiesConstants.PLACEHOLDER_PREFIX, flywayProperties.getPlaceholderPrefix());
        properties.setProperty(FlywayPropertiesConstants.PLACEHOLDER_SUFFIX, flywayProperties.getPlaceholderSuffix());
        properties.setProperty(FlywayPropertiesConstants.PLACEHOLDER_SEPARATOR, flywayProperties.getPlaceholderSeparator());
        for (Map.Entry<String, String> entry : flywayProperties.getPlaceholders().entrySet()) {
            properties.setProperty(FlywayPropertiesConstants.PLACEHOLDERS_PREFIX + entry.getKey(), entry.getValue());
        }
        properties.setProperty(FlywayPropertiesConstants.VALIDATE_ON_MIGRATE, String.valueOf(flywayProperties.isValidateOnMigrate()));
        properties.setProperty(FlywayPropertiesConstants.VALIDATE_MIGRATION_NAMING, String.valueOf(flywayProperties.isValidateMigrationNaming()));
        properties.setProperty(FlywayPropertiesConstants.CLEAN_DISABLED, String.valueOf(flywayProperties.isCleanDisabled()));
        properties.setProperty(FlywayPropertiesConstants.CLEAN_ON_VALIDATION_ERROR, String.valueOf(flywayProperties.isCleanOnValidationError()));
        properties.setProperty(FlywayPropertiesConstants.BATCH, String.valueOf(flywayProperties.isBatch()));
        properties.setProperty(FlywayPropertiesConstants.GROUP, String.valueOf(flywayProperties.isGroup()));
        properties.setProperty(FlywayPropertiesConstants.MIXED, String.valueOf(flywayProperties.isMixed()));
        properties.setProperty(FlywayPropertiesConstants.OUT_OF_ORDER, String.valueOf(flywayProperties.isOutOfOrder()));
        properties.setProperty(FlywayPropertiesConstants.EXECUTE_IN_TRANSACTION, String.valueOf(flywayProperties.isExecuteInTransaction()));
        if (flywayProperties.getTarget() != null) {
            properties.setProperty(FlywayPropertiesConstants.TARGET, flywayProperties.getTarget());
        }
        if (flywayProperties.getInstalledBy() != null) {
            properties.setProperty(FlywayPropertiesConstants.INSTALLED_BY, flywayProperties.getInstalledBy());
        }
        if (!flywayProperties.getCallbacks().isEmpty()) {
            properties.setProperty(FlywayPropertiesConstants.CALLBACKS, String.join(",", flywayProperties.getCallbacks()));
        }
        properties.setProperty(FlywayPropertiesConstants.SKIP_DEFAULT_CALLBACKS, String.valueOf(flywayProperties.isSkipDefaultCallbacks()));
        if (!flywayProperties.getResolvers().isEmpty()) {
            properties.setProperty(FlywayPropertiesConstants.RESOLVERS, String.join(",", flywayProperties.getResolvers()));
        }
        properties.setProperty(FlywayPropertiesConstants.SKIP_DEFAULT_RESOLVERS, String.valueOf(flywayProperties.isSkipDefaultResolvers()));
        properties.setProperty(FlywayPropertiesConstants.LOCK_RETRY_COUNT, String.valueOf(flywayProperties.getLockRetryCount()));
        properties.setProperty(FlywayPropertiesConstants.CONNECT_RETRIES, String.valueOf(flywayProperties.getConnectRetries()));

        return properties;
    }
}
