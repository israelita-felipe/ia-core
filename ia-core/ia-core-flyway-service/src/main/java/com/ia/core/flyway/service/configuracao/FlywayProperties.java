package com.ia.core.flyway.service.configuracao;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Propriedades de configuração centralizada para o módulo Flyway.
 *
 * <p>Permite configuração via YAML (application.yml) e programática.
 * Cada propriedade do Flyway pode ser configurada individualmente.</p>
 *
 * <p>Estrutura de configuração YAML:</p>
 * <pre>
 * spring:
 *   flyway:
 *     enabled: true
 *     url: jdbc:postgresql://localhost:5432/database
 *     user: ${DB_USER}
 *     password: ${DB_PASSWORD}
 *     driver: org.postgresql.Driver
 *     locations: classpath:db/migrations/{vendor}
 *     fail-on-missing-locations: true
 *     baseline-version: 1
 *     baseline-description: Baseline migration
 *     baseline-on-migrate: true
 *     baseline-on-empty: false
 *     clean-disabled: false
 *     out-of-order: false
 *     validate-on-migrate: true
 *     validate-migration-naming: false
 *     schemas:
 *       - public
 *     default-schema: public
 *     create-schemas: true
 *     table: flyway_schema_history
 *     tablespace: null
 *     sql-migration-prefix: V
 *     repeatable-sql-migration-prefix: R
 *     sql-migration-separator: __
 *     sql-migration-suffix: .sql
 *     encoding: UTF-8
 *     placeholder-replacement: true
 *     placeholder-prefix: ${
 *     placeholder-suffix: }
 *     placeholder-separator: :
 *     placeholders:
 *       key1: value1
 *     batch: true
 *     group: false
 *     mixed: true
 *     out-of-order: false
 *     execute-in-transaction: true
 *     target: latest
 *     installed-by: null
 *     cherry-pick: null
 *     callbacks: null
 *     skip-default-callbacks: false
 *     resolvers: null
 *     skip-default-resolvers: false
 *     error-overrides: null
 *     dry-run-output: null
 *     lock-retry-count: 0
 *     connect-retries: 0
 *     ignore-missing-migrations: false
 *     ignore-future-migrations: false
 *     init-sqls: null
 *     oracle-sqlplus: false
 *     oracle-sqlplus-warn: false
 * </pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "spring.flyway")
public class FlywayProperties {

    /**
     * Habilitar Flyway.
     */
    private boolean enabled = true;

    // =========================================================================
    // Connection Properties
    // =========================================================================

    /**
     * URL de conexão com o banco de dados.
     */
    private String url;

    /**
     * Usuário de conexão com o banco de dados.
     */
    private String user;

    /**
     * Senha de conexão com o banco de dados.
     */
    private String password;

    /**
     * Driver JDBC para conexão com o banco de dados.
     */
    private String driver;

    // =========================================================================
    // Location Properties
    // =========================================================================

    /**
     * Locais de scripts de migração.
     */
    private List<String> locations = new ArrayList<>(List.of("classpath:db/migrations/{vendor}"));

    /**
     * Falhar se locais de migração não encontrados.
     */
    private boolean failOnMissingLocations = true;

    /**
     * Diretórios de JARs contendo migrações.
     */
    private List<String> jarDirs = new ArrayList<>();

    /**
     * Arquivos de configuração adicionais.
     */
    private List<String> configFiles = new ArrayList<>();

    /**
     * Codificação dos arquivos de configuração.
     */
    private String configFileEncoding = "UTF-8";

    // =========================================================================
    // Schema Properties
    // =========================================================================

    /**
     * Tabela de histórico de migrações.
     */
    private String table = "flyway_schema_history";

    /**
     * Quote identifiers in SQL statements.
     */
    private boolean quoteIdentifiers = false;

    /**
     * Schemas gerenciados.
     */
    private List<String> schemas = new ArrayList<>(List.of("public"));

    /**
     * Schema padrão.
     */
    private String defaultSchema = "public";

    /**
     * Criar schemas automaticamente.
     */
    private boolean createSchemas = true;

    /**
     * Tablespace para tabelas do Flyway.
     */
    private String tablespace;

    // =========================================================================
    // SQL Migration Properties
    // =========================================================================

    /**
     * Prefixo para migrações versionadas.
     */
    private String sqlMigrationPrefix = "V";

    /**
     * Prefixo para migrações repetíveis.
     */
    private String repeatableSqlMigrationPrefix = "R";

    /**
     * Separador para nome de migrações.
     */
    private String sqlMigrationSeparator = "__";

    /**
     * Sufixo para arquivos de migração.
     */
    private String sqlMigrationSuffix = ".sql";

    // =========================================================================
    // Baseline Properties
    // =========================================================================

    /**
     * Versão do baseline.
     */
    private String baselineVersion = "1";

    /**
     * Descrição do baseline.
     */
    private String baselineDescription = "Baseline migration";

    /**
     * Baseline ao executar migrações.
     */
    private boolean baselineOnMigrate = true;

    /**
     * Baseline se vazio.
     */
    private boolean baselineOnEmpty = false;

    // =========================================================================
    // Encoding Properties
    // =========================================================================

    /**
     * Codificação dos scripts SQL.
     */
    private String encoding = "UTF-8";

    // =========================================================================
    // Placeholder Properties
    // =========================================================================

    /**
     * Habilitar substituição de placeholders.
     */
    private boolean placeholderReplacement = true;

    /**
     * Prefixo de placeholder.
     */
    private String placeholderPrefix = "${";

    /**
     * Sufixo de placeholder.
     */
    private String placeholderSuffix = "}";

    /**
     * Separador de placeholder.
     */
    private String placeholderSeparator = ":";

    /**
     * Placeholders personalizados.
     */
    private Map<String, String> placeholders = new HashMap<>();

    // =========================================================================
    // Validation Properties
    // =========================================================================

    /**
     * Validar em migração.
     */
    private boolean validateOnMigrate = true;

    /**
     * Validar nomenclatura de migrations.
     */
    private boolean validateMigrationNaming = false;

    // =========================================================================
    // Clean Properties
    // =========================================================================

    /**
     * Desabilitar comando clean.
     */
    private boolean cleanDisabled = false;

    /**
     * Limpar em caso de erro de validação.
     */
    private boolean cleanOnValidationError = false;

    // =========================================================================
    // Execution Properties
    // =========================================================================

    /**
     * Executar migrações em lote.
     */
    private boolean batch = true;

    /**
     * Agrupar migrações em transação única.
     */
    private boolean group = false;

    /**
     * Permitir migrações versionadas e repetíveis misturadas.
     */
    private boolean mixed = true;

    /**
     * Permitir migrações out-of-order.
     */
    private boolean outOfOrder = false;

    /**
     * Executar migrações em transação.
     */
    private boolean executeInTransaction = true;

    // =========================================================================
    // Target Properties
    // =========================================================================

    /**
     * Versão alvo para migração.
     */
    private String target = "latest";

    /**
     * Nome do instalador no histórico.
     */
    private String installedBy;

    /**
     * Versões específicas para migração (cherry-pick).
     */
    private String cherryPick;

    // =========================================================================
    // Callback Properties
    // =========================================================================

    /**
     * Classes de callback personalizadas.
     */
    private List<String> callbacks = new ArrayList<>();

    /**
     * Ignorar callbacks padrão.
     */
    private boolean skipDefaultCallbacks = false;

    // =========================================================================
    // Resolver Properties
    // =========================================================================

    /**
     * Classes de resolver personalizadas.
     */
    private List<String> resolvers = new ArrayList<>();

    /**
     * Ignorar resolvers padrão.
     */
    private boolean skipDefaultResolvers = false;

    // =========================================================================
    // Error Handling Properties
    // =========================================================================

    /**
     * Sobrescrever erros de migração.
     */
    private String errorOverrides;

    // =========================================================================
    // Retry Properties
    // =========================================================================

    /**
     * Tentativas de retry para lock.
     */
    private int lockRetryCount = 0;

    /**
     * Tentativas de reconexão.
     */
    private int connectRetries = 0;

    // =========================================================================
    // Migration Ignore Properties
    // =========================================================================

    /**
     * Ignorar migrações ausentes.
     */
    private boolean ignoreMissingMigrations = false;

    /**
     * Ignorar migrações futuras.
     */
    private boolean ignoreFutureMigrations = false;

    // =========================================================================
    // Init SQL Properties
    // =========================================================================

    /**
     * SQLs iniciais para executar.
     */
    private List<String> initSqls = new ArrayList<>();

    // =========================================================================
    // Oracle Specific Properties
    // =========================================================================

    /**
     * Habilitar SQL*Plus para Oracle.
     */
    private boolean oracleSqlplus = false;

    /**
     * Avisar sobre SQL*Plus para Oracle.
     */
    private boolean oracleSqlplusWarn = false;

    /**
     * Reparar em falha.
     */
    private boolean repairOnFailure = false;

    /**
     * Mapeamento de módulos para prefixos Flyway.
     * <p>
     * Cada entrada define um módulo com seu prefixo específico,
     * permitindo suporte a múltiplos prefixos em uma única aplicação.
     * </p>
     *
     * <p>Exemplo:</p>
     * <pre>
     * modules:
     *   biblia:
     *     prefix: VBBL
     *     schemas: BIBLIA
     *     locations: classpath:db/migrations/hsqldb
     * </pre>
     */
    private Map<String, ModuleFlywayProperties> modules = new LinkedHashMap<>();
}
