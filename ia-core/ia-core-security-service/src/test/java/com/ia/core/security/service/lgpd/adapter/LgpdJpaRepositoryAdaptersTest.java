package com.ia.core.security.service.lgpd.adapter;

import com.ia.core.security.model.lgpd.LgpdConsent;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.model.lgpd.RevocationRecord;
import com.ia.core.security.service.lgpd.LgpdConsentRepository;
import com.ia.core.security.service.lgpd.LgpdForgettablePayloadRepository;
import com.ia.core.security.service.lgpd.RevocationRecordRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos adaptadores JPA das portas LGPD: as consultas específicas
 * delegam ao repositório Spring Data subjacente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Adaptadores JPA LGPD")
class LgpdJpaRepositoryAdaptersTest {

    @Nested
    @DisplayName("LgpdConsentJpaRepositoryAdapter")
    class ConsentAdapter {

        @Mock
        private LgpdConsentRepository repository;

        @Test
        @DisplayName("Delega as consultas por titular e status")
        void delega() {
            LgpdConsentJpaRepositoryAdapter adapter = new LgpdConsentJpaRepositoryAdapter(repository);
            LgpdConsent consent = new LgpdConsent();
            when(repository.findByDataSubjectId("titular")).thenReturn(List.of(consent));
            when(repository.findByDataSubjectIdAndConsentStatus("titular", LgpdConsent.ConsentStatus.GRANTED))
                .thenReturn(Optional.of(consent));

            assertThat(adapter.findByDataSubjectId("titular")).containsExactly(consent);
            assertThat(adapter.findByDataSubjectIdAndConsentStatus("titular", LgpdConsent.ConsentStatus.GRANTED))
                .contains(consent);
        }
    }

    @Nested
    @DisplayName("LgpdForgettablePayloadJpaRepositoryAdapter")
    class PayloadAdapter {

        @Mock
        private LgpdForgettablePayloadRepository repository;

        @Test
        @DisplayName("Delega as consultas por titular e status de processamento")
        void delega() {
            LgpdForgettablePayloadJpaRepositoryAdapter adapter =
                new LgpdForgettablePayloadJpaRepositoryAdapter(repository);
            LgpdForgettablePayload payload = new LgpdForgettablePayload();
            when(repository.findByDataSubjectId("titular")).thenReturn(List.of(payload));
            when(repository.findByProcessingStatus(LgpdForgettablePayload.ProcessingStatus.PENDING))
                .thenReturn(List.of(payload));

            assertThat(adapter.findByDataSubjectId("titular")).containsExactly(payload);
            assertThat(adapter.findByProcessingStatus(LgpdForgettablePayload.ProcessingStatus.PENDING))
                .containsExactly(payload);
        }
    }

    @Nested
    @DisplayName("RevocationRecordJpaRepositoryAdapter")
    class RevocationAdapter {

        @Mock
        private RevocationRecordRepository repository;

        @Test
        @DisplayName("Delega as consultas por titular e status de notificação")
        void delega() {
            RevocationRecordJpaRepositoryAdapter adapter =
                new RevocationRecordJpaRepositoryAdapter(repository);
            RevocationRecord record = new RevocationRecord();
            when(repository.findByDataSubjectId("titular")).thenReturn(List.of(record));
            when(repository.findByNotificationStatus(RevocationRecord.NotificationStatus.FAILED))
                .thenReturn(List.of(record));

            assertThat(adapter.findByDataSubjectId("titular")).containsExactly(record);
            assertThat(adapter.findByNotificationStatus(RevocationRecord.NotificationStatus.FAILED))
                .containsExactly(record);
            verify(repository).findByNotificationStatus(RevocationRecord.NotificationStatus.FAILED);
        }
    }
}
