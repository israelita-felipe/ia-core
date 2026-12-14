package com.ia.core.security.model.lgpd;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.model.lgpd.annotations.LgpdConsentAnnotation;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Entidade que representa o registro de consentimento do titular de dados
 * pessoais conforme ISO/IEC TS 27560:2023 e LGPD (Artigo 7º, inciso I).
 * <p>
 * O registro de consentimento (Consent Record) deve conter informações
 * suficientes para comprovar que o titular deu consentimento livre, informado
 * e inequívoco para o tratamento de seus dados pessoais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsent
 * @see LgpdLegalBasis
 * @see BaseEntity
 */
@Entity
@Table(name = LgpdConsent.TABLE_NAME, schema = LgpdConsent.SCHEMA_NAME,
    indexes = {
        @jakarta.persistence.Index(name = "idx_lgpd_consent_data_subject_id",
            columnList = "data_subject_id"),
        @jakarta.persistence.Index(name = "idx_lgpd_consent_consent_status",
            columnList = "consent_status")
    })
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@LgpdConsentAnnotation(purpose = "", version = "1.0")
@LgpdLegalBasis(value = com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
public class LgpdConsent extends BaseEntity {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
        + "LGBP_CONSENT";
    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

    /**
     * Identificador do titular de dados (data subject ID).
     * Deve ser um identificador estável que permita identificar o titular
     * sem expor dados pessoais diretos.
     */
    @Column(name = "data_subject_id", nullable = false, length = 255)
    private String dataSubjectId;

    /**
     * Identificador do controlador de dados.
     */
    @Column(name = "data_controller", nullable = false, length = 255)
    private String dataController;

    /**
     * Identificador do processador de dados, se houver.
     */
    @Column(name = "data_processor", length = 255)
    private String dataProcessor;

    /**
     * Jurisdição aplicável ao tratamento de dados.
     */
    @Column(name = "jurisdiction", length = 100)
    private String jurisdiction;

    /**
     * Base legal para o tratamento conforme Artigo 7º da LGPD.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "legal_basis", nullable = false, length = 50)
    private LgpdLegalBasis.LawfulBasis legalBasis;

    /**
     * Base legal para dados sensíveis conforme Artigo 11 da LGPD.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "special_category_basis", length = 50)
    private com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.SpecialCategoryBasis specialCategoryBasis;

    /**
     * Finalidade do tratamento de dados.
     */
    @Column(name = "process", nullable = false, length = 500)
    private String process;

    /**
     * Propósito específico do consentimento.
     */
    @Column(name = "purpose", nullable = false, length = 500)
    private String purpose;

    /**
     * Dados pessoais abrangidos por este consentimento.
     */
    @Column(name = "personal_data", length = 1000)
    private String personalData;

    /**
     * Status do consentimento conforme ISO/IEC TS 27560:2023.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "consent_status", nullable = false, length = 20)
    private ConsentStatus consentStatus = ConsentStatus.GRANTED;

    /**
     * Método de manifestação do consentimento pelo titular.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "indication_method", nullable = false, length = 50)
    private IndicationMethod indicationMethod;

    /**
     * Timestamp da manifestação do consentimento.
     */
    @Column(name = "indication_at_time", nullable = false)
    private LocalDateTime indicationAtTime;

    /**
     * Versão dos termos de consentimento apresentados ao titular.
     */
    @Column(name = "terms_version", nullable = false, length = 20)
    private String termsVersion = "1.0";

    /**
     * Condições de armazenamento dos dados pessoais.
     */
    @Column(name = "storage_condition", length = 500)
    private String storageCondition;

    /**
     * Duração do armazenamento em dias.
     */
    @Column(name = "storage_duration_days")
    private Integer storageDurationDays;

    /**
     * Status do consentimento conforme ISO/IEC TS 27560:2023.
     */
    public enum ConsentStatus {
        GRANTED,   // Consentimento dado
        WITHDRAWN, // Consentimento revogado
        EXPIRED    // Consentimento expirado
    }

    /**
     * Método de manifestação do consentimento.
     */
    public enum IndicationMethod {
        EXPLICIT_CONSENT,   // Consentimento explícito
        IMPLIED_CONSENT,    // Consentimento implícito
        OPT_IN,             // Opt-in
        OPT_OUT,            // Opt-out
        OTHER               // Outro
    }

    /**
     * Revoga este consentimento, alterando o status para WITHDRAWN.
     */
    public void revoke() {
        this.consentStatus = ConsentStatus.WITHDRAWN;
    }

    /**
     * Marca este consentimento como expirado.
     */
    public void expire() {
        this.consentStatus = ConsentStatus.EXPIRED;
    }
}
