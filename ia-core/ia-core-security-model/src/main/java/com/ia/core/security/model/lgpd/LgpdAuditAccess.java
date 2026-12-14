package com.ia.core.security.model.lgpd;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Entidade de auditoria de operações de tratamento de dados pessoais conforme
 * Artigo 37 da LGPD (registro de operações).
 * <p>
 * Agregado independente de conformidade LGPD (Art. 37/ROPA). Não estende
 * {@link LogOperation} (trilha técnica genérica) — finalidades distintas,
 * retenção e constraints desacopladas. Correlação fraca opcional via
 * {@code logOperationId} (FK lógica, nullable) quando o tratamento nasce de
 * um CRUD logado; tratamentos avulsos (ex.: exportação) não têm correlação.
 * <p>
 * Distinção de enums:
 * <ul>
 *   <li>{@link #operacao} ({@link OperationType}) — domínio LGPD:
 *       CREATE, READ, UPDATE, DELETE, EXPORT, ANONYMIZE</li>
 *   <li>{@link com.ia.core.security.model.log.operation.LogOperation#operation}
 *       ({@link com.ia.core.security.model.functionality.OperationEnum}) —
 *       domínio técnico genérico: CREATE, READ, UPDATE, DELETE</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see BaseEntity
 * @see OperationType
 */
@Entity
@Table(name = LgpdAuditAccess.TABLE_NAME, schema = LgpdAuditAccess.SCHEMA_NAME,
    indexes = {
        @Index(name = "idx_lgpd_audit_access_user_id",
            columnList = "user_id"),
        @Index(name = "idx_lgpd_audit_access_operation",
            columnList = "operation"),
        @Index(name = "idx_lgpd_audit_access_operation_timestamp",
            columnList = "operation_timestamp"),
        @Index(name = "idx_lgpd_audit_access_log_operation_id",
            columnList = "log_operation_id")
    })
@Getter
@Setter
@NoArgsConstructor
@ToString
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class LgpdAuditAccess extends BaseEntity {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
        + "LGPD_AUDIT_ACCESS";
    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

    /**
     * Identificador do usuário que realizou a operação (domínio LGPD).
     */
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;

    /**
     * Tipo de operação de tratamento de dados pessoais.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "operation", nullable = false, length = 20)
    private OperationType operacao;

    /**
     * Dados pessoais afetados pela operação (campos ou entidades).
     */
    @Column(name = "data_affected", length = 2000)
    private String dataAffected;

    /**
     * Base legal para a operação conforme Artigo 7º da LGPD.
     */
    @Column(name = "legal_basis", nullable = false, length = 50)
    private String legalBasis;

    /**
     * Contexto de execução da operação (módulo, funcionalidade, etc.).
     */
    @Column(name = "execution_context", length = 500)
    private String executionContext;

    /**
     * Endereço IP de origem da operação.
     */
    @Column(name = "source_ip", length = 45)
    private String sourceIp;

    /**
     * Timestamp da operação.
     */
    @Column(name = "operation_timestamp", nullable = false)
    private LocalDateTime operationTimestamp;

    /**
     * Correlação fraca opcional com o log técnico genérico (LogOperation).
     * Nullable: nem todo tratamento LGPD nasce de um CRUD logado
     * (ex.: exportação avulsa). A retenção LGPD não deve apagar a trilha técnica.
     */
    @Column(name = "log_operation_id")
    private Long logOperationId;

    /**
     * Tipo de operação de tratamento de dados pessoais.
     */
    public enum OperationType {
        CREATE,   // Inclusão de dados pessoais
        READ,     // Consulta de dados pessoais
        UPDATE,   // Atualização de dados pessoais
        DELETE,   // Eliminação de dados pessoais
        EXPORT,   // Exportação de dados pessoais
        ANONYMIZE // Anonimização de dados pessoais
    }
}