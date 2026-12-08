package com.ia.core.security.lgpd.service;

import com.ia.core.security.lgpd.service.anonymization.AnonymizationStrategy;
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
import java.util.UUID;

/**
 * Registro de decisão de privacidade para auditoria perante a ANPD.
 * <p>
 * Documenta a seleção de estratégias de privacidade (anonimização, eliminação,
 * transferência) incluindo o trade-off entre utilidade dos dados e privacidade
 * do titular. Esses registros são imutáveis e servem como evidência de
 * conformidade em auditorias.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Entity
@Table(name = "privacy_decision_record")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class PrivacyDecisionRecord extends com.ia.core.model.BaseEntity {

  /**
   * Identificador único da decisão de privacidade.
   */
  @Column(name = "decision_id", nullable = false, length = 255, unique = true)
  private String decisionId;

  /**
   * Tipo de entidade afetada pela decisão.
   */
  @Column(name = "entity_type", nullable = false, length = 255)
  private String entityType;

  /**
   * Identificador da entidade afetada.
   */
  @Column(name = "entity_id", nullable = false, length = 255)
  private String entityId;

  /**
   * Tipo de dado pessoal envolvido.
   */
  @Column(name = "data_type", nullable = false, length = 100)
  private String dataType;

  /**
   * Estratégia de privacidade selecionada.
   */
  @Column(name = "privacy_strategy", nullable = false, length = 50)
  private String privacyStrategy;

  /**
   * Base legal para a decisão.
   */
  @Column(name = "legal_basis", nullable = false, length = 100)
  private String legalBasis;

  /**
   * Trade-off entre utilidade dos dados e privacidade do titular.
   */
  @Column(name = "utility_privacy_tradeoff", length = 1000)
  private String utilityPrivacyTradeoff;

  /**
   * Justificativa da decisão tomada.
   */
  @Column(name = "justification", length = 2000)
  private String justification;

  /**
   * Status da decisão.
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "decision_status", nullable = false, length = 30)
  private DecisionStatus decisionStatus = DecisionStatus.APPROVED;

  /**
   * Usuário que tomou a decisão.
   */
  @Column(name = "decided_by", nullable = false, length = 255)
  private String decidedBy;

  /**
   * Timestamp da decisão.
   */
  @Column(name = "decision_timestamp", nullable = false)
  private LocalDateTime decisionTimestamp;

  /**
   * Status da decisão de privacidade.
   */
  public enum DecisionStatus {
    PROPOSED,   // Proposta
    APPROVED,   // Aprovada
    REJECTED,   // Rejeitada
    REVOKED     // Revogada
  }

  /**
   * Construtor de conveniência.
   */
  public PrivacyDecisionRecord(String entityType, String entityId, String dataType,
                               String privacyStrategy, String legalBasis,
                               String utilityPrivacyTradeoff, String justification,
                               String decidedBy) {
    this.decisionId = "PDR-" + UUID.randomUUID().toString();
    this.entityType = entityType;
    this.entityId = entityId;
    this.dataType = dataType;
    this.privacyStrategy = privacyStrategy;
    this.legalBasis = legalBasis;
    this.utilityPrivacyTradeoff = utilityPrivacyTradeoff;
    this.justification = justification;
    this.decidedBy = decidedBy;
    this.decisionTimestamp = java.time.LocalDateTime.now();
  }

  /**
   * Construtor padrão requerido pelo JPA.
   */
  public PrivacyDecisionRecord() {
    this.decisionId = "PDR-" + UUID.randomUUID().toString();
    this.decisionTimestamp = java.time.LocalDateTime.now();
  }

  /**
   * Registra a decisão de privacidade em um repositório.
   *
   * @param repository repositório para persistência
   */
  public void record(java.util.function.Consumer<PrivacyDecisionRecord> repository) {
    repository.accept(this);
  }
}
