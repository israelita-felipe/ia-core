package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdConsent;
import com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus;
import com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.service.lgpd.port.LgpdConsentRepositoryPort;
import com.ia.core.security.service.lgpd.spi.SubjectDataProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link LgpdConsentService}: registro, consulta,
 * revogação e comprovante de consentimento.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdConsentService")
class LgpdConsentServiceTest {

    @Mock
    private LgpdConsentRepositoryPort consentRepository;

    private List<SubjectDataProvider> providers;

    private LgpdConsentService service;

    @BeforeEach
    void setUp() {
        providers = new ArrayList<>();
        service = new LgpdConsentService(consentRepository, providers);
    }

    @Test
    @DisplayName("Registra consentimento concedido com data e status")
    void registerConsent() {
        when(consentRepository.save(any(LgpdConsent.class))).thenAnswer(inv -> inv.getArgument(0));

        LgpdConsent consent = service.registerConsent("titular", "controlador", "marketing",
            LgpdLegalBasis.LawfulBasis.CONSENT.name(), IndicationMethod.EXPLICIT_CONSENT);

        assertThat(consent.getDataSubjectId()).isEqualTo("titular");
        assertThat(consent.getDataController()).isEqualTo("controlador");
        assertThat(consent.getPurpose()).isEqualTo("marketing");
        assertThat(consent.getLegalBasis()).isEqualTo(LgpdLegalBasis.LawfulBasis.CONSENT);
        assertThat(consent.getIndicationMethod()).isEqualTo(IndicationMethod.EXPLICIT_CONSENT);
        assertThat(consent.getIndicationAtTime()).isNotNull();
        assertThat(consent.getConsentStatus()).isEqualTo(ConsentStatus.GRANTED);
    }

    @Test
    @DisplayName("Consulta o consentimento ativo (GRANTED)")
    void getActiveConsent() {
        LgpdConsent consent = LgpdConsent.builder().build();
        when(consentRepository.findByDataSubjectIdAndConsentStatus("titular", ConsentStatus.GRANTED))
            .thenReturn(Optional.of(consent));

        assertThat(service.getActiveConsent("titular")).containsSame(consent);
    }

    @Test
    @DisplayName("Revoga e persiste o consentimento ativo")
    void revokeConsent() {
        LgpdConsent consent = LgpdConsent.builder().consentStatus(ConsentStatus.GRANTED).build();
        when(consentRepository.findByDataSubjectIdAndConsentStatus("titular", ConsentStatus.GRANTED))
            .thenReturn(Optional.of(consent));
        when(consentRepository.save(consent)).thenReturn(consent);

        Optional<LgpdConsent> result = service.revokeConsent("titular");

        assertThat(result).containsSame(consent);
        assertThat(consent.getConsentStatus()).isEqualTo(ConsentStatus.WITHDRAWN);
        verify(consentRepository).save(consent);
    }

    @Test
    @DisplayName("Revogação sem consentimento ativo retorna vazio")
    void revokeConsentSemAtivo() {
        when(consentRepository.findByDataSubjectIdAndConsentStatus("titular", ConsentStatus.GRANTED))
            .thenReturn(Optional.empty());

        assertThat(service.revokeConsent("titular")).isEmpty();
    }

    @Test
    @DisplayName("Lista os consentimentos do titular")
    void listConsents() {
        List<LgpdConsent> consents = List.of(LgpdConsent.builder().build());
        when(consentRepository.findByDataSubjectId("titular")).thenReturn(consents);

        assertThat(service.listConsents("titular")).isSameAs(consents);
    }

    @Test
    @DisplayName("Gera comprovante de consentimento em JSON")
    void generateConsentReceipt() {
        LgpdConsent consent = LgpdConsent.builder()
            .dataSubjectId("titular")
            .dataController("controlador")
            .purpose("marketing")
            .legalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
            .consentStatus(ConsentStatus.GRANTED)
            .indicationAtTime(java.time.LocalDateTime.of(2026, 1, 1, 10, 0))
            .termsVersion("1.0")
            .build();
        consent.setId(7L);
        when(consentRepository.findById(7L)).thenReturn(Optional.of(consent));

        String receipt = service.generateConsentReceipt(7L);

        assertThat(receipt)
            .contains("\"consentId\":7")
            .contains("\"dataSubjectId\":\"titular\"")
            .contains("\"termsVersion\":\"1.0\"");
    }

    @Test
    @DisplayName("Comprovante de consentimento inexistente retorna erro em JSON")
    void generateConsentReceiptInexistente() {
        when(consentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(service.generateConsentReceipt(1L))
            .isEqualTo("{\"error\":\"Consentimento não encontrado\"}");
    }

    @Test
    @DisplayName("Registra um provedor de dados do titular")
    void registerSubjectDataProvider() {
        SubjectDataProvider provider = org.mockito.Mockito.mock(SubjectDataProvider.class);

        service.registerSubjectDataProvider(provider);

        assertThat(providers).containsExactly(provider);
    }
}
