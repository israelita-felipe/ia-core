package com.ia.core.security.service.model.lgpd;

/**
 * Translator constants for LgpdAuditAccess DTO.
 * <p>
 * Contains constants for i18n keys, validation messages, and field names
 * used throughout the LgpdAuditAccess DTO processing pipeline.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO
 */
public final class LgpdAuditAccessTranslator {

    private LgpdAuditAccessTranslator() {
        // Utility class
    }

    /**
     * Help text i18n keys
     */
    public static final class HELP {
        public static final String LGPD_AUDIT_ACCESS = "lgpd.audit.access.help";
        public static final String USER_ID = "lgpd.audit.access.help.user.id";
        public static final String OPERACAO = "lgpd.audit.access.help.operacao";
        public static final String DATA_AFFECTED = "lgpd.audit.access.help.data.affected";
        public static final String LEGAL_BASIS = "lgpd.audit.access.help.legal.basis";
        public static final String EXECUTION_CONTEXT = "lgpd.audit.access.help.execution.context";
        public static final String SOURCE_IP = "lgpd.audit.access.help.source.ip";
        public static final String OPERATION_TIMESTAMP = "lgpd.audit.access.help.operation.timestamp";
        public static final String LOG_OPERATION_ID = "lgpd.audit.access.help.log.operation.id";
    }

    /**
     * DTO class canonical name
     */
    public static final String LGPD_AUDIT_ACCESS_CLASS = LgpdAuditAccessDTO.class.getCanonicalName();

    /**
     * Field name constants
     */
    public static final String LGPD_AUDIT_ACCESS = "lgpd.audit.access";
    public static final String USER_ID = "lgpd.audit.access.user.id";
    public static final String OPERACAO = "lgpd.audit.access.operacao";
    public static final String DATA_AFFECTED = "lgpd.audit.access.data.affected";
    public static final String LEGAL_BASIS = "lgpd.audit.access.legal.basis";
    public static final String EXECUTION_CONTEXT = "lgpd.audit.access.execution.context";
    public static final String SOURCE_IP = "lgpd.audit.access.source.ip";
    public static final String OPERATION_TIMESTAMP = "lgpd.audit.access.operation.timestamp";
    public static final String LOG_OPERATION_ID = "lgpd.audit.access.log.operation.id";

    /**
     * Validation message keys
     */
    public static final class VALIDATION {
        public static final String USER_ID_REQUIRED = "validation.lgpd.audit.access.user.id.required";
        public static final String OPERATION_REQUIRED = "validation.lgpd.audit.access.operation.required";
        public static final String LEGAL_BASIS_REQUIRED = "validation.lgpd.audit.access.legal.basis.required";
        public static final String DATA_AFFECTED_MAX_SIZE = "validation.lgpd.audit.access.data.affected.max.size";
        public static final String EXECUTION_CONTEXT_MAX_SIZE = "validation.lgpd.audit.access.execution.context.max.size";
        public static final String SOURCE_IP_MAX_SIZE = "validation.lgpd.audit.access.source.ip.max.size";
        public static final String OPERATION_TIMESTAMP_REQUIRED = "validation.lgpd.audit.access.operation.timestamp.required";
    }

    /**
     * Business rules message keys
     */
    public static final class RULE {
        public static final String OPERACAO_NAO_PERMITIDA = "lgpd.audit.access.rules.operacao.nao.permitida";
    }

    /**
     * Success/error message keys
     */
    public static final class MESSAGE {
        public static final String CREATED = "lgpd.audit.access.message.created";
        public static final String UPDATED = "lgpd.audit.access.message.updated";
        public static final String DELETED = "lgpd.audit.access.message.deleted";
    }

    /**
     * Domain event message keys
     */
    public static final class EVENT {
        public static final String REGISTRO_CRIADO = "lgpd.audit.access.event.registro.criado";
    }

    /**
     * Action i18n keys
     */
    public static final class ACTION {
        public static final String VIEW = "lgpd.audit.access.action.view";
        public static final String EXPORT = "lgpd.audit.access.action.export";
    }

    /**
     * Title i18n keys
     */
    public static final class TITLE {
        public static final String LGPD_AUDIT = "lgpd.audit.access.title.lgpd.audit";
    }
}