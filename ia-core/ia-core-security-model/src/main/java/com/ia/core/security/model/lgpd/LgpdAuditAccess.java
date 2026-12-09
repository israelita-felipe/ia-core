package com.ia.core.security.model.lgpd;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.log.operation.LogOperation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Entidade de auditoria de operações de tratamento de dados pessoais conforme
 * Artigo 37 da LGPD (registro de operações).
 * <p>
 * Estende {@link LogOperation} para registrar todas as operações de tratamento
 * de dados pessoais, garantindo rastreabilidade completa para auditoria
 * perante a ANPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LogOperation
 * @see BaseEntity
 */
@Entity
@Table(name = "lgpd_audit_access")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class LgpdAuditAccess extends BaseEntity {

  /**
   * Identificador do usuário que realizou a operação.
   */
  @Column(name = "user_id", nullable = false, length = 255)
  private String userId;

  /**
   * Tipo de operação realizada (CREATE, READ, UPDATE, DELETE, EXPORT, DELETE).
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "operation", nullable = false, length = 20)
  private OperationType operation;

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

  /**
   * Construtor de conveniência para criar registro de auditoria.
   *
   * @param userId         identificador do usuário
   * @param operation      tipo de operação
   * @param dataAffected   dados afetados
   * @param legalBasis     base legal
   * @param executionContext contexto de execução
   * @param sourceIp       IP de origem
   */
  public LgpdAuditAccess(String userId, OperationType operation, String dataAffected,
                         String legalBasis, String executionContext, String sourceIp) {
    this.userId = userId;
    this.operation = operation;
    this.dataAffected = dataAffected;
    this.legalBasis = legalBasis;
    this.executionContext = executionContext;
    this.sourceIp = sourceIp;
    this.operationTimestamp = LocalDateTime.now();
  }

  /**
   * Construtor padrão requerido pelo JPA.
   */
  public LgpdAuditAccess() {
    this.operationTimestamp = LocalDateTime.now();
  }
}
