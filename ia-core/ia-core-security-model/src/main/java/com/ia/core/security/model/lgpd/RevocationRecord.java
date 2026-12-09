package com.ia.core.security.model.lgpd;

import com.ia.core.model.BaseEntity;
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
 * Entidade que registra a propagação de revogação de consentimento a
 * terceiros e processadores de dados.
 * <p>
 * Quando um titular revoga seu consentimento, a revogação deve ser
 * comunicada a todos os terceiros/processadores que receberam os dados,
 * de forma consistente e uniforme, conforme evidenciado em pesquisas sobre
 * compliance de revogação de consentimento.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsent
 * @see BaseEntity
 */
@Entity
@Table(name = "revocation_record")
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class RevocationRecord extends BaseEntity {

  /**
   * Identificador do consentimento revogado.
   */
  @Column(name = "consent_id", nullable = false)
  private Long consentId;

  /**
   * Identificador do titular de dados.
   */
  @Column(name = "data_subject_id", nullable = false, length = 255)
  private String dataSubjectId;

  /**
   * Nome do terceiro/processador notificado.
   */
  @Column(name = "third_party_name", nullable = false, length = 255)
  private String thirdPartyName;

  /**
   * Tipo do terceiro (processador, controlador conjunto, etc.).
   */
  @Column(name = "third_party_type", nullable = false, length = 100)
  private String thirdPartyType;

  /**
   * Status da notificação de revogação.
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "notification_status", nullable = false, length = 20)
  private NotificationStatus notificationStatus = NotificationStatus.PENDING;

  /**
   * Timestamp da notificação de revogação.
   */
  @Column(name = "notification_timestamp", nullable = false)
  private LocalDateTime notificationTimestamp;

  /**
   * Timestamp de confirmação de recebimento pelo terceiro.
   */
  @Column(name = "acknowledgment_timestamp")
  private LocalDateTime acknowledgmentTimestamp;

  /**
   * Número de tentativas de notificação.
   */
  @Column(name = "retry_count", nullable = false)
  private int retryCount = 0;

  /**
   * Máximo de tentativas de notificação.
   */
  @Column(name = "max_retries", nullable = false)
  private int maxRetries = 3;

  /**
   * Erro na última tentativa de notificação, se houver.
   */
  @Column(name = "last_error", length = 1000)
  private String lastError;

  /**
   * Status da notificação de revogação.
   */
  public enum NotificationStatus {
    PENDING,     // Pendente de envio
    SENT,        // Enviado
    ACKNOWLEDGED, // Confirmado pelo terceiro
    FAILED       // Falhou após todas as tentativas
  }

  /**
   * Incrementa o contador de tentativas e registra erro.
   *
   * @param error mensagem de erro
   */
  public void recordFailure(String error) {
    this.retryCount++;
    this.lastError = error;
    if (this.retryCount >= this.maxRetries) {
      this.notificationStatus = NotificationStatus.FAILED;
    }
  }

  /**
   * Marca a notificação como enviada.
   */
  public void markSent() {
    this.notificationStatus = NotificationStatus.SENT;
    this.notificationTimestamp = java.time.LocalDateTime.now();
  }

  /**
   * Marca a notificação como reconhecida pelo terceiro.
   */
  public void markAcknowledged() {
    this.notificationStatus = NotificationStatus.ACKNOWLEDGED;
    this.acknowledgmentTimestamp = java.time.LocalDateTime.now();
  }
}
