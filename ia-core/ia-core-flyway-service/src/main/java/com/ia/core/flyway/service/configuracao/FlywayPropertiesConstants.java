package com.ia.core.flyway.service.configuracao;

import org.flywaydb.core.internal.configuration.ConfigUtils;

/**
 * Constantes para as chaves de propriedades do módulo Flyway.
 *
 * <p>Estas constantes são usadas internamente por {@link FlywayProperties}
 * e podem ser usadas para referenciar as chaves de configuração.</p>
 *
 * <p>As constantes referenciam diretamente as constantes de {@link ConfigUtils}
 * para garantir paridade com as propriedades reconhecidas pelo Flyway.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class FlywayPropertiesConstants {

    // =========================================================================
    // Connection Properties
    // =========================================================================
    /**
     * Property key: flyway.url
     */
    public static final String URL = ConfigUtils.URL;

    /**
     * Property key: flyway.user
     */
    public static final String USER = ConfigUtils.USER;

    /**
     * Property key: flyway.password
     */
    public static final String PASSWORD = ConfigUtils.PASSWORD;

    /**
     * Property key: flyway.driver
     */
    public static final String DRIVER = ConfigUtils.DRIVER;

    // =========================================================================
    // Location Properties
    // =========================================================================
    /**
     * Property key: flyway.locations
     */
    public static final String LOCATIONS = ConfigUtils.LOCATIONS;

    /**
     * Property key: flyway.failOnMissingLocations
     */
    public static final String FAIL_ON_MISSING_LOCATIONS = ConfigUtils.FAIL_ON_MISSING_LOCATIONS;

    /**
     * Property key: flyway.jarDirs
     */
    public static final String JAR_DIRS = ConfigUtils.JAR_DIRS;

    /**
     * Property key: flyway.configFileEncoding
     */
    public static final String CONFIG_FILE_ENCODING = ConfigUtils.CONFIG_FILE_ENCODING;

    // =========================================================================
    // Schema Properties
    // =========================================================================
    /**
     * Property key: flyway.table
     */
    public static final String TABLE = ConfigUtils.TABLE;

    /**
     * Property key: flyway.schemas
     */
    public static final String SCHEMAS = ConfigUtils.SCHEMAS;

    /**
     * Property key: flyway.defaultSchema
     */
    public static final String DEFAULT_SCHEMA = ConfigUtils.DEFAULT_SCHEMA;

    /**
     * Property key: flyway.createSchemas
     */
    public static final String CREATE_SCHEMAS = ConfigUtils.CREATE_SCHEMAS;

    /**
     * Property key: flyway.tablespace
     */
    public static final String TABLESPACE = ConfigUtils.TABLESPACE;

    // =========================================================================
    // SQL Migration Properties
    // =========================================================================
    /**
     * Property key: flyway.sqlMigrationPrefix
     */
    public static final String SQL_MIGRATION_PREFIX = ConfigUtils.SQL_MIGRATION_PREFIX;

    /**
     * Property key: flyway.repeatableSqlMigrationPrefix
     */
    public static final String REPEATABLE_SQL_MIGRATION_PREFIX = ConfigUtils.REPEATABLE_SQL_MIGRATION_PREFIX;

    /**
     * Property key: flyway.sqlMigrationSeparator
     */
    public static final String SQL_MIGRATION_SEPARATOR = ConfigUtils.SQL_MIGRATION_SEPARATOR;

    /**
     * Property key: flyway.sqlMigrationSuffixes
     */
    public static final String SQL_MIGRATION_SUFFIXES = ConfigUtils.SQL_MIGRATION_SUFFIXES;

    // =========================================================================
    // Baseline Properties
    // =========================================================================
    /**
     * Property key: flyway.baselineVersion
     */
    public static final String BASELINE_VERSION = ConfigUtils.BASELINE_VERSION;

    /**
     * Property key: flyway.baselineDescription
     */
    public static final String BASELINE_DESCRIPTION = ConfigUtils.BASELINE_DESCRIPTION;

    /**
     * Property key: flyway.baselineOnMigrate
     */
    public static final String BASELINE_ON_MIGRATE = ConfigUtils.BASELINE_ON_MIGRATE;

    // =========================================================================
    // Encoding Properties
    // =========================================================================
    /**
     * Property key: flyway.encoding
     */
    public static final String ENCODING = ConfigUtils.ENCODING;

    /**
     * Property key: flyway.detectEncoding
     */
    public static final String DETECT_ENCODING = ConfigUtils.DETECT_ENCODING;

    // =========================================================================
    // Placeholder Properties
    // =========================================================================
    /**
     * Property key: flyway.placeholderReplacement
     */
    public static final String PLACEHOLDER_REPLACEMENT = ConfigUtils.PLACEHOLDER_REPLACEMENT;

    /**
     * Property key: flyway.placeholderPrefix
     */
    public static final String PLACEHOLDER_PREFIX = ConfigUtils.PLACEHOLDER_PREFIX;

    /**
     * Property key: flyway.placeholderSuffix
     */
    public static final String PLACEHOLDER_SUFFIX = ConfigUtils.PLACEHOLDER_SUFFIX;

    /**
     * Property key: flyway.placeholderSeparator
     */
    public static final String PLACEHOLDER_SEPARATOR = ConfigUtils.PLACEHOLDER_SEPARATOR;

    /**
     * Property key: flyway.scriptPlaceholderPrefix
     */
    public static final String SCRIPT_PLACEHOLDER_PREFIX = ConfigUtils.SCRIPT_PLACEHOLDER_PREFIX;

    /**
     * Property key: flyway.scriptPlaceholderSuffix
     */
    public static final String SCRIPT_PLACEHOLDER_SUFFIX = ConfigUtils.SCRIPT_PLACEHOLDER_SUFFIX;

    /**
     * Property key: flyway.placeholders.<chave> - placeholder key prefix
     */
    public static final String PLACEHOLDERS_PREFIX = ConfigUtils.PLACEHOLDERS_PROPERTY_PREFIX;

    // =========================================================================
    // Validation Properties
    // =========================================================================
    /**
     * Property key: flyway.validateOnMigrate
     */
    public static final String VALIDATE_ON_MIGRATE = ConfigUtils.VALIDATE_ON_MIGRATE;

    /**
     * Property key: flyway.validateMigrationNaming
     */
    public static final String VALIDATE_MIGRATION_NAMING = ConfigUtils.VALIDATE_MIGRATION_NAMING;

    // =========================================================================
    // Clean Properties
    // =========================================================================
    /**
     * Property key: flyway.cleanDisabled
     */
    public static final String CLEAN_DISABLED = ConfigUtils.CLEAN_DISABLED;

    /**
     * Property key: flyway.cleanOnValidationError
     */
    public static final String CLEAN_ON_VALIDATION_ERROR = ConfigUtils.CLEAN_ON_VALIDATION_ERROR;

    // =========================================================================
    // Execution Properties
    // =========================================================================
    /**
     * Property key: flyway.batch
     */
    public static final String BATCH = ConfigUtils.BATCH;

    /**
     * Property key: flyway.group
     */
    public static final String GROUP = ConfigUtils.GROUP;

    /**
     * Property key: flyway.mixed
     */
    public static final String MIXED = ConfigUtils.MIXED;

    /**
     * Property key: flyway.outOfOrder
     */
    public static final String OUT_OF_ORDER = ConfigUtils.OUT_OF_ORDER;

    /**
     * Property key: flyway.executeInTransaction
     */
    public static final String EXECUTE_IN_TRANSACTION = ConfigUtils.EXECUTE_IN_TRANSACTION;

    // =========================================================================
    // Target Properties
    // =========================================================================
    /**
     * Property key: flyway.target
     */
    public static final String TARGET = ConfigUtils.TARGET;

    /**
     * Property key: flyway.installedBy
     */
    public static final String INSTALLED_BY = ConfigUtils.INSTALLED_BY;

    // =========================================================================
    // Callback Properties
    // =========================================================================
    /**
     * Property key: flyway.callbacks
     */
    public static final String CALLBACKS = ConfigUtils.CALLBACKS;

    /**
     * Property key: flyway.callbackLocations
     */
    public static final String CALLBACK_LOCATIONS = ConfigUtils.CALLBACK_LOCATIONS;

    /**
     * Property key: flyway.skipDefaultCallbacks
     */
    public static final String SKIP_DEFAULT_CALLBACKS = ConfigUtils.SKIP_DEFAULT_CALLBACKS;

    // =========================================================================
    // Resolver Properties
    // =========================================================================
    /**
     * Property key: flyway.resolvers
     */
    public static final String RESOLVERS = ConfigUtils.RESOLVERS;

    /**
     * Property key: flyway.skipDefaultResolvers
     */
    public static final String SKIP_DEFAULT_RESOLVERS = ConfigUtils.SKIP_DEFAULT_RESOLVERS;

    // =========================================================================
    // Error Handling Properties
    // =========================================================================
    /**
     * Property key: flyway.errorOverrides
     */
    public static final String ERROR_OVERRIDES = ConfigUtils.ERROR_OVERRIDES;

    // =========================================================================
    // Retry Properties
    // =========================================================================
    /**
     * Property key: flyway.lockRetryCount
     */
    public static final String LOCK_RETRY_COUNT = ConfigUtils.LOCK_RETRY_COUNT;

    /**
     * Property key: flyway.connectRetries
     */
    public static final String CONNECT_RETRIES = ConfigUtils.CONNECT_RETRIES;

    /**
     * Property key: flyway.connectRetriesInterval
     */
    public static final String CONNECT_RETRIES_INTERVAL = ConfigUtils.CONNECT_RETRIES_INTERVAL;

    // =========================================================================
    // Migration Ignore Properties
    // =========================================================================
    /**
     * Property key: flyway.ignoreMigrationPatterns
     */
    public static final String IGNORE_MIGRATION_PATTERNS = ConfigUtils.IGNORE_MIGRATION_PATTERNS;

    // =========================================================================
    // Init SQL Properties
    // =========================================================================
    /**
     * Property key: flyway.initSql
     */
    public static final String INIT_SQL = ConfigUtils.INIT_SQL;

    // =========================================================================
    // Oracle Specific Properties
    // =========================================================================
    /**
     * Property key: flyway.powershellExecutable
     */
    public static final String POWERSHELL_EXECUTABLE = ConfigUtils.POWERSHELL_EXECUTABLE;

    // =========================================================================
    // Core Properties
    // =========================================================================
    /**
     * Property key: flyway.reportEnabled
     */
    public static final String REPORT_ENABLED = ConfigUtils.REPORT_ENABLED;

    /**
     * Property key: flyway.reportFilename
     */
    public static final String REPORT_FILENAME = ConfigUtils.REPORT_FILENAME;

    /**
     * Property key: flyway.outputType
     */
    public static final String OUTPUT_TYPE = ConfigUtils.OUTPUT_TYPE;

    /**
     * Property key: flyway.outputQueryResults
     */
    public static final String OUTPUT_QUERY_RESULTS = ConfigUtils.OUTPUT_QUERY_RESULTS;

    /**
     * Property key: flyway.outputProgress
     */
    public static final String OUTPUT_PROGRESS = ConfigUtils.OUTPUT_PROGRESS;

    /**
     * Property key: flyway.stream
     */
    public static final String STREAM = ConfigUtils.STREAM;

    /**
     * Property key: flyway.licenseKey
     */
    public static final String LICENSE_KEY = ConfigUtils.LICENSE_KEY;

    /**
     * Property key: flyway.loggers
     */
    public static final String LOGGERS = ConfigUtils.LOGGERS;

    /**
     * Property key: flyway.kerberosConfigFile
     */
    public static final String KERBEROS_CONFIG_FILE = ConfigUtils.KERBEROS_CONFIG_FILE;

    /**
     * Property key: flyway.jdbcProperties.<key> - JDBC properties prefix
     */
    public static final String JDBC_PROPERTIES_PREFIX = ConfigUtils.JDBC_PROPERTIES_PREFIX;

    /**
     * Property key: flyway.plugins.<key> - plugins prefix
     */
    public static final String FLYWAY_PLUGINS_PREFIX = ConfigUtils.FLYWAY_PLUGINS_PREFIX;

    /**
     * Property key: flyway.configurations
     */
    public static final String CONFIGURATIONS = ConfigUtils.CONFIGURATIONS;

    /**
     * Property key: flyway.undoSqlMigrationPrefix
     */
    public static final String UNDO_SQL_MIGRATION_PREFIX = ConfigUtils.UNDO_SQL_MIGRATION_PREFIX;

    /**
     * Property key: flyway.skipExecutingMigrations
     */
    public static final String SKIP_EXECUTING_MIGRATIONS = ConfigUtils.SKIP_EXECUTING_MIGRATIONS;

    /**
     * Property key: flyway.communityDBSupportEnabled
     */
    public static final String COMMUNITY_DB_SUPPORT_ENABLED = ConfigUtils.COMMUNITY_DB_SUPPORT_ENABLED;

    // =========================================================================
    // Custom Properties (not in ConfigUtils)
    // =========================================================================
    /**
     * Property key: flyway.enabled (Spring Boot specific)
     */
    public static final String ENABLED = "flyway.enabled";

    /**
     * Property key: flyway.repairOnFailure (not in ConfigUtils)
     */
    public static final String REPAIR_ON_FAILURE = "flyway.repairOnFailure";

    /**
     * Property key: flyway.baselineOnEmpty (not in ConfigUtils)
     */
    public static final String BASELINE_ON_EMPTY = "flyway.baselineOnEmpty";

    /**
     * Property key: flyway.quoteIdentifiers (custom property)
     */
    public static final String QUOTE_IDENTIFIERS = "flyway.quoteIdentifiers";

    /**
     * Property key: flyway.sqlMigrationSuffix (deprecated, use sqlMigrationSuffixes)
     */
    public static final String SQL_MIGRATION_SUFFIX = "flyway.sqlMigrationSuffix";

    /**
     * Property key: flyway.cherryPick (not in ConfigUtils)
     */
    public static final String CHERRY_PICK = "flyway.cherryPick";

    /**
     * Property key: flyway.ignoreMissingMigrations (deprecated, use ignoreMigrationPatterns)
     */
    public static final String IGNORE_MISSING_MIGRATIONS = "flyway.ignoreMissingMigrations";

    /**
     * Property key: flyway.ignoreFutureMigrations (not in ConfigUtils)
     */
    public static final String IGNORE_FUTURE_MIGRATIONS = "flyway.ignoreFutureMigrations";

    /**
     * Property key: flyway.initSqls (deprecated, use initSql)
     */
    public static final String INIT_SQLS = "flyway.initSqls";

    /**
     * Property key: flyway.oracle.sqlplus (deprecated, use powershellExecutable)
     */
    public static final String ORACLE_SQLPLUS = "flyway.oracle.sqlplus";

    /**
     * Property key: flyway.oracle.sqlplusWarn (deprecated)
     */
    public static final String ORACLE_SQLPLUS_WARN = "flyway.oracle.sqlplusWarn";

    // =========================================================================
    // Multi-Module Properties (custom)
    // =========================================================================
    /**
     * Property key: flyway.modules (multi-module configuration)
     */
    public static final String MODULES = "flyway.modules";

    private FlywayPropertiesConstants() {
        // Utility class
    }
}
