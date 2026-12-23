package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;

/**
 * Serviço de agendamento para políticas de retenção de dados pessoais
 * conforme Artigo 15 da LGPD.
 * <p>
 * Verifica periodicamente dados que atingiram o período de retenção e
 * executa a eliminação conforme configurado em @LgpdRetention.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdErasureService
 * @see LgpdForgettablePayloadRepository
 */
@Service
public class LgpdRetentionScheduler {

  private final LgpdErasureService erasureService;
  private final LgpdForgettablePayloadRepositoryPort payloadRepository;

  public LgpdRetentionScheduler(LgpdErasureService erasureService,
                                LgpdForgettablePayloadRepositoryPort payloadRepository) {
    this.erasureService = erasureService;
    this.payloadRepository = payloadRepository;
  }

  /**
   * Execução agendada diária para verificar políticas de retenção.
   * Identifica dados que atingiram o período de retenção e executa eliminação.
   */
  @Scheduled(cron = "0 0 3 * * *") // Diariamente às 03:00
  @Transactional
  public void checkRetentionPolicies() {
    // Buscar payloads pendentes de eliminação
    List<LgpdForgettablePayload> pending = payloadRepository.findByProcessingStatus(
        com.ia.core.security.model.lgpd.LgpdForgettablePayload.ProcessingStatus.PENDING);

    for (LgpdForgettablePayload payload : pending) {
      erasureService.erase(
          payload.getDataSubjectId(),
          payload.getErasureStrategy(),
          payload.getLegalReason());
    }
  }

  /**
   * Executa verificação de retenção imediatamente (para testes ou execução manual).
   */
  public void runRetentionCheck() {
    checkRetentionPolicies();
  }
}
