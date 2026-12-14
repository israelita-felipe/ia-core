package com.ia.core.security.model.lgpd;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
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
 * Entidade que armazena dados pessoais esquecíveis para eliminação conforme
 * Artigo 18, inciso IV da LGPD.
 * <p>
 * Quando um titular solicita eliminação de seus dados, os dados são movidos
 * para esta entidade antes de serem efetivamente eliminados, permitindo
 * auditoria e rastreamento do processo de eliminação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdErasable
 * @see BaseEntity
 */
@Entity
@Table(name = LgpdForgettablePayload.TABLE_NAME, schema = LgpdForgettablePayload.SCHEMA_NAME,
    indexes = {
        @jakarta.persistence.Index(name = "idx_lgpd_forgettable_payload_data_subject_id",
            columnList = "data_subject_id"),
        @jakarta.persistence.Index(name = "idx_lgpd_forgettable_payload_processing_status",
            columnList = "processing_status")
    })
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LgpdForgettablePayload extends BaseEntity {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
        + "LGBP_FORGETTABLE_PAYLOAD";
    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

    /**
     * Identificador do titular de dados.
     */
    @Column(name = "data_subject_id", nullable = false, length = 255)
    private String dataSubjectId;

    /**
     * Nome da entidade de origem dos dados.
     */
    @Column(name = "source_entity", nullable = false, length = 255)
    private String sourceEntity;

    /**
     * ID do registro de origem dos dados.
     */
    @Column(name = "source_entity_id", nullable = false)
    private Long sourceEntityId;

    /**
     * Dados pessoais serializados em JSON.
     */
    @Column(name = "personal_data_json", columnDefinition = "text")
    private String personalDataJson;

    /**
     * Estratégia de eliminação aplicada.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "erasure_strategy", nullable = false, length = 30)
    private ErasureStrategy erasureStrategy;

    /**
     * Status do processamento de eliminação.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false, length = 20)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;

    /**
     * Timestamp da solicitação de eliminação.
     */
    @Column(name = "request_timestamp", nullable = false)
    private LocalDateTime requestTimestamp;

    /**
     * Timestamp da conclusão da eliminação.
     */
    @Column(name = "completion_timestamp")
    private LocalDateTime completionTimestamp;

    /**
     * Motivo legal para a eliminação.
     */
    @Column(name = "legal_reason", length = 500)
    private String legalReason;

    /**
     * Estratégia de eliminação de dados pessoais.
     */
    public enum ErasureStrategy {
        DELETE,      // Exclusão física
        ANONYMIZE,   // Anonimização
        BLOCK,       // Bloqueio
        CRYPTO_SHRED // Cripto-shredding
    }

    /**
     * Status do processamento de eliminação.
     */
    public enum ProcessingStatus {
        PENDING,     // Pendente de processamento
        IN_PROGRESS, // Em processamento
        COMPLETED,   // Concluído
        FAILED       // Falhou
    }

    /**
     * Marca a eliminação como concluída.
     */
    public void complete() {
        this.processingStatus = ProcessingStatus.COMPLETED;
        this.completionTimestamp = LocalDateTime.now();
    }

    /**
     * Marca a eliminação como falhada.
     */
    public void fail() {
        this.processingStatus = ProcessingStatus.FAILED;
    }
}
