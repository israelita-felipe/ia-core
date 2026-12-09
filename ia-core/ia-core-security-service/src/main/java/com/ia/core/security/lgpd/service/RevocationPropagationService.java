package com.ia.core.security.lgpd.service;

import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.security.model.lgpd.RevocationRecord.NotificationStatus;
import com.ia.core.security.lgpd.repository.RevocationRecordRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Serviço para propagação de revogação de consentimento a terceiros e
 * processadores de dados.
 * <p>
 * Quando um titular revoga seu consentimento, a revogação deve ser
 * comunicada a todos os terceiros/processadores que receberam os dados,
 * de forma consistente e uniforme.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RevocationRecord
 * @see RevocationRecordRepository
 */
@Service
public class RevocationPropagationService {

  private final RevocationRecordRepository revocationRepository;

  public RevocationPropagationService(RevocationRecordRepository revocationRepository) {
    this.revocationRepository = revocationRepository;
  }

  /**
   * Registra e propaga uma revogação de consentimento para terceiros.
   *
   * @param consentId      identificador do consentimento revogado
   * @param dataSubjectId  identificador do titular
   * @param thirdParties   lista de terceiros para notificar
   * @return registros de revogação criados
   */
  @Transactional
  public List<RevocationRecord> propagateRevocation(Long consentId, String dataSubjectId,
                                                    List<ThirdPartyInfo> thirdParties) {
    List<RevocationRecord> records = thirdParties.stream()
        .map(tp -> RevocationRecord.builder()
            .consentId(consentId)
            .dataSubjectId(dataSubjectId)
            .thirdPartyName(tp.name())
            .thirdPartyType(tp.type())
            .notificationStatus(NotificationStatus.PENDING)
            .retryCount(0)
            .maxRetries(3)
            .build())
        .map(revocationRepository::save)
        .toList();

    // Tentar notificar cada terceiro
    for (RevocationRecord record : records) {
      try {
        notifyThirdParty(record);
        record.markAcknowledged();
      } catch (Exception e) {
        record.recordFailure(e.getMessage());
      }
      revocationRepository.save(record);
    }

    return records;
  }

  /**
   * Execução agendada para retry de notificações falhadas.
   */
  @Scheduled(cron = "0 0 */6 * * *") // A cada 6 horas
  @Transactional
  public void retryFailedNotifications() {
    List<RevocationRecord> failed = revocationRepository.findByNotificationStatus(
        NotificationStatus.FAILED);
    for (RevocationRecord record : failed) {
      if (record.getRetryCount() < record.getMaxRetries()) {
        try {
          notifyThirdParty(record);
          record.markAcknowledged();
        } catch (Exception e) {
          record.recordFailure(e.getMessage());
        }
        revocationRepository.save(record);
      }
    }
  }

  private void notifyThirdParty(RevocationRecord record) {
    // Implementação futura: enviar notificação via HTTP/email para o terceiro
    record.markSent();
  }

  /**
   * Informações de um terceiro para notificação de revogação.
   */
  public record ThirdPartyInfo(String name, String type) {}
}
