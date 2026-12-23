package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ErasureStrategy;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ProcessingStatus;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes de cobertura de {@link LgpdRetentionScheduler}: busca de payloads
 * pendentes e execução da eliminação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdRetentionScheduler")
class LgpdRetentionSchedulerCoverageTest {

    @Mock
    private LgpdErasureService erasureService;

    @Mock
    private LgpdForgettablePayloadRepositoryPort payloadRepository;

    @Test
    @DisplayName("Elimina cada payload pendente com sua estratégia e motivo legal")
    void checkRetentionPolicies() {
        LgpdRetentionScheduler scheduler = new LgpdRetentionScheduler(erasureService, payloadRepository);
        LgpdForgettablePayload payload = LgpdForgettablePayload.builder()
            .dataSubjectId("titular")
            .erasureStrategy(ErasureStrategy.DELETE)
            .legalReason("consentimento revogado")
            .processingStatus(ProcessingStatus.PENDING)
            .build();
        when(payloadRepository.findByProcessingStatus(ProcessingStatus.PENDING))
            .thenReturn(List.of(payload));

        scheduler.checkRetentionPolicies();

        verify(erasureService).erase("titular", ErasureStrategy.DELETE, "consentimento revogado");
    }

    @Test
    @DisplayName("Sem payloads pendentes não executa eliminação")
    void semPendentes() {
        LgpdRetentionScheduler scheduler = new LgpdRetentionScheduler(erasureService, payloadRepository);
        when(payloadRepository.findByProcessingStatus(ProcessingStatus.PENDING)).thenReturn(List.of());

        scheduler.runRetentionCheck();

        verify(payloadRepository).findByProcessingStatus(ProcessingStatus.PENDING);
        verifyNoInteractions(erasureService);
    }
}
