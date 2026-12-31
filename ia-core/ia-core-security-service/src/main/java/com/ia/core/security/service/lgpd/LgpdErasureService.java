package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ErasureStrategy;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ProcessingStatus;
import com.ia.core.security.service.lgpd.spi.ErasureHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;
import com.ia.core.service.annotations.TransactionalWrite;

/**
 * Serviço para eliminação, anonimização e bloqueio de dados pessoais conforme
 * Artigo 18, inciso IV da LGPD.
 * <p>
 * Coordena handlers de eliminação para executar estratégias DELETE, ANONYMIZE,
 * BLOCK e CRYPTO_SHRED conforme configurado em @LgpdErasable.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ErasureHandler
 * @see LgpdForgettablePayload
 */
@Service
public class LgpdErasureService {

  private final List<ErasureHandler> erasureHandlers;
  private final LgpdForgettablePayloadRepositoryPort payloadRepository;

  public LgpdErasureService(List<ErasureHandler> erasureHandlers,
                            LgpdForgettablePayloadRepositoryPort payloadRepository) {
    this.erasureHandlers = erasureHandlers;
    this.payloadRepository = payloadRepository;
  }

  /**
   * Executa eliminação de dados pessoais de um titular conforme estratégia especificada.
   *
   * @param dataSubjectId identificador do titular
   * @param strategy      estratégia de eliminação
   * @param legalReason   motivo legal para a eliminação
   * @return resultado da eliminação
   */
  @TransactionalWrite
  public ErasureResult erase(String dataSubjectId, ErasureStrategy strategy, String legalReason) {
    LgpdForgettablePayload payload = LgpdForgettablePayload.builder()
        .dataSubjectId(dataSubjectId)
        .sourceEntity("system")
        .sourceEntityId(0L)
        .erasureStrategy(strategy)
        .processingStatus(ProcessingStatus.IN_PROGRESS)
        .requestTimestamp(LocalDateTime.now())
        .legalReason(legalReason)
        .build();
    payloadRepository.save(payload);

    boolean success = false;
    for (ErasureHandler handler : erasureHandlers) {
      try {
        if (handler.erase(dataSubjectId)) {
          success = true;
          break;
        }
      } catch (ErasureHandler.ErasureHandlerException e) {
        // Continua tentando outros handlers
      }
    }

    if (success) {
      payload.complete();
    } else {
      payload.fail();
    }
    payloadRepository.save(payload);

    return new ErasureResult(success, payload.getId(), strategy);
  }

  /**
   * Execução agendada de eliminação de dados conforme políticas de retenção.
   * Verifica dados que atingiram o período de retenção e executa eliminação.
   */
  @Scheduled(cron = "0 0 2 * * *") // Diariamente às 02:00
  @TransactionalWrite
  public void executeRetentionPolicies() {
    // Implementação futura: verificar dados com retenção expirada
    // e executar eliminação conforme @LgpdRetention
  }

  /**
   * Resultado de uma operação de eliminação.
   */
  public record ErasureResult(boolean success, Long payloadId, ErasureStrategy strategy) {}
}
