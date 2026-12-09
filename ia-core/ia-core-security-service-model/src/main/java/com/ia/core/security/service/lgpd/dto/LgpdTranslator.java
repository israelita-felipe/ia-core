package com.ia.core.security.lgpd.dto;

/**
 * Translator constants for LGPD DTOs.
 * <p>
 * Contains constants for i18n keys, validation messages, field names
 * used throughout the LGPD DTO processing pipeline.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.security.lgpd.dto.ConsentRequestDTO
 * @see com.ia.core.security.lgpd.dto.ConsentResponseDTO
 * @see com.ia.core.security.lgpd.dto.ErasureRequestDTO
 * @see com.ia.core.security.lgpd.dto.TransferRequestDTO
 * @see com.ia.core.security.lgpd.dto.AccessRequestDTO
 */
public final class LgpdTranslator {

    private LgpdTranslator() {
        // Utility class
    }

    /**
     * Help text i18n keys
     */
    public static final class HELP {
        public static final String LGPD = "lgpd.help";
        public static final String DATA_SUBJECT_ID = "lgpd.help.dataSubjectId";
        public static final String DATA_CONTROLLER = "lgpd.help.dataController";
        public static final String PURPOSE = "lgpd.help.purpose";
        public static final String LEGAL_BASIS = "lgpd.help.legalBasis";
        public static final String INDICATION_METHOD = "lgpd.help.indicationMethod";
        public static final String CONSENT_STATUS = "lgpd.help.consentStatus";
        public static final String DESTINATION_COUNTRY = "lgpd.help.destinationCountry";
        public static final String HYPOTHESIS = "lgpd.help.hypothesis";
        public static final String HAS_SAFEGUARDS = "lgpd.help.hasSafeguards";
        public static final String STRATEGY = "lgpd.help.strategy";
        public static final String LEGAL_REASON = "lgpd.help.legalReason";
    }

    /**
     * Validation message keys
     */
    public static final class VALIDATION {
        public static final String DATA_SUBJECT_ID_REQUIRED = "validation.lgpd.dataSubjectId.required";
        public static final String DATA_CONTROLLER_REQUIRED = "validation.lgpd.dataController.required";
        public static final String PURPOSE_REQUIRED = "validation.lgpd.purpose.required";
        public static final String PURPOSE_SIZE = "validation.lgpd.purpose.size";
        public static final String LEGAL_BASIS_REQUIRED = "validation.lgpd.legalBasis.required";
        public static final String INDICATION_METHOD_REQUIRED = "validation.lgpd.indicationMethod.required";
        public static final String CONSENT_STATUS_REQUIRED = "validation.lgpd.consentStatus.required";
        public static final String DESTINATION_COUNTRY_REQUIRED = "validation.lgpd.destinationCountry.required";
    }

    /**
     * Error message keys
     */
    public static final class ERROR {
        public static final String NOT_FOUND = "lgpd.error.notfound";
        public static final String DUPLICATE = "lgpd.error.duplicate";
    }

    /**
     * Success message keys
     */
    public static final class MESSAGE {
        public static final String CREATED = "lgpd.message.created";
        public static final String UPDATED = "lgpd.message.updated";
        public static final String DELETED = "lgpd.message.deleted";
    }

    /**
     * Business rule message keys
     */
    public static final class RULE {
        public static final String CONSENT_REQUIRED = "lgpd.rule.consent.required";
        public static final String DATA_SUBJECT_REQUIRED = "lgpd.rule.dataSubject.required";
    }

    /**
     * Domain event message keys
     */
    public static final class EVENT {
        public static final String CONSENT_CREATED = "lgpd.event.consent.created";
        public static final String CONSENT_REVOKED = "lgpd.event.consent.revoked";
        public static final String DATA_ERASED = "lgpd.event.data.erased";
        public static final String DATA_TRANSFERRED = "lgpd.event.data.transferred";
    }

    /**
     * DTO class canonical name
     */
    public static final String CONSENT_REQUEST_CLASS = ConsentRequestDTO.class.getCanonicalName();
    public static final String CONSENT_RESPONSE_CLASS = ConsentResponseDTO.class.getCanonicalName();
    public static final String ERASURE_REQUEST_CLASS = ErasureRequestDTO.class.getCanonicalName();
    public static final String TRANSFER_REQUEST_CLASS = TransferRequestDTO.class.getCanonicalName();
    public static final String ACCESS_REQUEST_CLASS = AccessRequestDTO.class.getCanonicalName();

    /**
     * Field name constants
     */
    public static final String LGPD = "lgpd";
    public static final String DATA_SUBJECT_ID = "lgpd.dataSubjectId";
    public static final String DATA_CONTROLLER = "lgpd.dataController";
    public static final String PURPOSE = "lgpd.purpose";
    public static final String LEGAL_BASIS = "lgpd.legalBasis";
    public static final String INDICATION_METHOD = "lgpd.indicationMethod";
    public static final String CONSENT_STATUS = "lgpd.consentStatus";
    public static final String INDICATION_AT_TIME = "lgpd.indicationAtTime";
    public static final String TERMS_VERSION = "lgpd.termsVersion";
    public static final String DESTINATION_COUNTRY = "lgpd.destinationCountry";
    public static final String HYPOTHESIS = "lgpd.hypothesis";
    public static final String HAS_SAFEGUARDS = "lgpd.hasSafeguards";
    public static final String STRATEGY = "lgpd.strategy";
    public static final String LEGAL_REASON = "lgpd.legalReason";

    /**
     * Menu i18n keys
     */
    public static final class MENU {
        public static final String SECURITY = "lgpd.menu.security";
        public static final String LGPD_MENU = "lgpd.menu.lgpd";
    }
}
