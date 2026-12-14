package com.ia.core.flyway.service.model.flywayexecution.dto;

/**
 * Translator constants for FlywayExecution DTO.
 * <p>
 * Contains constants for i18n keys, validation messages, and field names
 * used throughout the FlywayExecution DTO processing pipeline.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see FlywayExecutionDTO
 */
public final class FlywayExecutionTranslator {

    private FlywayExecutionTranslator() {
        // Utility class
    }

    /**
     * Validation message keys
     */
    public static final class VALIDATION {
        public static final String VERSION_REQUIRED = "flyway.execution.validation.version.required";
        public static final String SCRIPT_REQUIRED = "flyway.execution.validation.script.required";
    }

    /**
     * Help text i18n keys
     */
    public static final class HELP {
        public static final String FLYWAY_EXECUTION = "flyway.execution.help";
        public static final String VERSION = "flyway.execution.help.migration.version";
        public static final String DESCRIPTION = "flyway.execution.help.description";
        public static final String TYPE = "flyway.execution.help.type";
        public static final String SCRIPT = "flyway.execution.help.script";
        public static final String CHECKSUM = "flyway.execution.help.checksum";
        public static final String INSTALLED_BY = "flyway.execution.help.installed.by";
        public static final String INSTALLED_ON = "flyway.execution.help.installed.on";
        public static final String EXECUTION_TIME = "flyway.execution.help.execution.time";
        public static final String SUCCESS = "flyway.execution.help.success";
    }

    /**
     * Error message keys
     */
    public static final class ERROR {
        public static final String NOT_FOUND = "flyway.execution.error.notfound";
        public static final String DUPLICATE = "flyway.execution.error.duplicate";
    }

    /**
     * Success message keys
     */
    public static final class MESSAGE {
        public static final String MIGRATION_APPLIED = "flyway.execution.message.migration.applied";
        public static final String MIGRATION_FAILED = "flyway.execution.message.migration.failed";
        public static final String REPAIR_SUCCESS = "flyway.execution.message.repair.success";
        public static final String CLEAN_SUCCESS = "flyway.execution.message.clean.success";
        public static final String BASELINE_SUCCESS = "flyway.execution.message.baseline.success";
        public static final String VALIDATE_SUCCESS = "flyway.execution.message.validate.success";
        public static final String VALIDATE_FAILED = "flyway.execution.message.validate.failed";
    }

    /**
     * Business rules message keys
     */
    public static final class RULE {
        public static final String MIGRACAO_JA_APLICADA = "flyway.execution.rule.migracao.ja.aplicada";
        public static final String VERSAO_INVALIDA = "flyway.execution.rule.versao.invalida";
    }

    /**
     * Domain event message keys
     */
    public static final class EVENT {
        public static final String MIGRACAO_EXECUTADA = "flyway.execution.event.migracao.executada";
    }

    /**
     * DTO class canonical name
     */
    public static final String FLYWAY_EXECUTION_CLASS = FlywayExecutionDTO.class.getCanonicalName();

    /**
     * Field name constants
     */
    public static final String FLYWAY_EXECUTION = "flyway.execution";
    public static final String VERSION = "flyway.execution.migration.version";
    public static final String DESCRIPTION = "flyway.execution.description";
    public static final String TYPE = "flyway.execution.type";
    public static final String SCRIPT = "flyway.execution.script";
    public static final String CHECKSUM = "flyway.execution.checksum";
    public static final String INSTALLED_BY = "flyway.execution.installed.by";
    public static final String INSTALLED_ON = "flyway.execution.installed.on";
    public static final String EXECUTION_TIME = "flyway.execution.execution_time";
    public static final String SUCCESS = "flyway.execution.success";
    public static final String RANK = "flyway.execution.installed_rank";
    public static final String STATUS = "flyway.execution.status";
    public static final String STATUS_SUCCESS = "flyway.execution.status.success";
    public static final String STATUS_FAILURE = "flyway.execution.status.failure";

    /**
     * Action labels para botoes da pagina.
     */
    public static final class ACTION {
        public static final String MIGRATE = "flyway.execution.action.migrate";
        public static final String MIGRATE_TO_VERSION = "flyway.execution.action.migrate.to.version";
        public static final String REPAIR = "flyway.execution.action.repair";
        public static final String BASELINE = "flyway.execution.action.baseline";
        public static final String CLEAN = "flyway.execution.action.clean";
        public static final String VALIDATE = "flyway.execution.action.validate";
    }

    /**
     * Help texts para actions.
     */
    public static final class HELP_ACTION {
        public static final String MIGRATE = "flyway.execution.help.action.migrate";
        public static final String MIGRATE_TO_VERSION = "flyway.execution.help.action.migrate.to.version";
        public static final String REPAIR = "flyway.execution.help.action.repair";
        public static final String BASELINE = "flyway.execution.help.action.baseline";
        public static final String CLEAN = "flyway.execution.help.action.clean";
        public static final String VALIDATE = "flyway.execution.help.action.validate";
    }
}
