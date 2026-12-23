package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.security.model.lgpd.RevocationRecord.NotificationStatus;
import com.ia.core.security.service.lgpd.port.RevocationRecordRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de cobertura de {@link RevocationPropagationService}: propagação da
 * revogação a terceiros, retry de notificações falhadas e tratamento de erro
 * de notificação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RevocationPropagationService")
class RevocationPropagationServiceCoverageTest {

    @Mock
    private RevocationRecordRepositoryPort revocationRepository;

    private RevocationPropagationService service() {
        return new RevocationPropagationService(revocationRepository);
    }

    @Test
    @DisplayName("Propaga a revogação para cada terceiro e confirma a notificação")
    void propagateRevocation() {
        when(revocationRepository.save(any(RevocationRecord.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        List<RevocationRecord> records = service().propagateRevocation(1L, "titular",
            List.of(new RevocationPropagationService.ThirdPartyInfo("Parceiro A", "PROCESSADOR"),
                new RevocationPropagationService.ThirdPartyInfo("Parceiro B", "CONTROLADOR")));

        assertThat(records).hasSize(2);
        assertThat(records).allSatisfy(record -> {
            assertThat(record.getConsentId()).isEqualTo(1L);
            assertThat(record.getDataSubjectId()).isEqualTo("titular");
            assertThat(record.getNotificationStatus()).isEqualTo(NotificationStatus.ACKNOWLEDGED);
            assertThat(record.getNotificationTimestamp()).isNotNull();
            assertThat(record.getAcknowledgmentTimestamp()).isNotNull();
            assertThat(record.getMaxRetries()).isEqualTo(3);
        });
        assertThat(records).extracting(RevocationRecord::getThirdPartyName)
            .containsExactly("Parceiro A", "Parceiro B");
    }

    @Test
    @DisplayName("Falha ao notificar registra o erro e persiste o registro")
    void propagateRevocationComFalha() {
        RevocationRecord failing = mock(RevocationRecord.class);
        doThrow(new IllegalStateException("canal indisponível")).when(failing).markSent();
        when(revocationRepository.save(any(RevocationRecord.class))).thenReturn(failing);

        List<RevocationRecord> records = service().propagateRevocation(1L, "titular",
            List.of(new RevocationPropagationService.ThirdPartyInfo("Parceiro A", "PROCESSADOR")));

        assertThat(records).containsExactly(failing);
        verify(failing).recordFailure("canal indisponível");
        verify(revocationRepository, times(2)).save(any(RevocationRecord.class));
    }

    @Test
    @DisplayName("Retry reenvia notificações falhadas com tentativas disponíveis")
    void retryFailedNotifications() {
        RevocationRecord pendente = RevocationRecord.builder()
            .notificationStatus(NotificationStatus.FAILED)
            .retryCount(1)
            .maxRetries(3)
            .build();
        RevocationRecord esgotado = RevocationRecord.builder()
            .notificationStatus(NotificationStatus.FAILED)
            .retryCount(3)
            .maxRetries(3)
            .build();
        when(revocationRepository.findByNotificationStatus(NotificationStatus.FAILED))
            .thenReturn(List.of(pendente, esgotado));

        service().retryFailedNotifications();

        assertThat(pendente.getNotificationStatus()).isEqualTo(NotificationStatus.ACKNOWLEDGED);
        assertThat(esgotado.getNotificationStatus()).isEqualTo(NotificationStatus.FAILED);
        verify(revocationRepository, times(1)).save(pendente);
    }

    @Test
    @DisplayName("Retry registra falha quando a notificação lança exceção")
    void retryComFalha() {
        RevocationRecord failing = mock(RevocationRecord.class);
        when(failing.getRetryCount()).thenReturn(1);
        when(failing.getMaxRetries()).thenReturn(3);
        doThrow(new IllegalStateException("erro")).when(failing).markSent();
        when(revocationRepository.findByNotificationStatus(NotificationStatus.FAILED))
            .thenReturn(List.of(failing));

        service().retryFailedNotifications();

        verify(failing).recordFailure("erro");
        verify(revocationRepository).save(failing);
    }
}
