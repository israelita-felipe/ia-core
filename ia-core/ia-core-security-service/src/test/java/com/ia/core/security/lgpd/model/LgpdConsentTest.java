package com.ia.core.security.model.lgpd;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes para a entidade LgpdConsent.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdConsentTest {

  @Test
  void deveCriarConsentimentoComBuilder() {
    var consent = com.ia.core.security.model.lgpd.LgpdConsent.builder()
        .dataSubjectId("subj-001")
        .dataController("ctrl-001")
        .purpose("Marketing")
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
        .indicationMethod(com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod.EXPLICIT_CONSENT)
        .indicationAtTime(java.time.LocalDateTime.now())
        .consentStatus(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.GRANTED)
        .termsVersion("1.0")
        .build();

    assertNotNull(consent.getDataSubjectId());
    assertEquals("subj-001", consent.getDataSubjectId());
    assertEquals("ctrl-001", consent.getDataController());
    assertEquals("Marketing", consent.getPurpose());
    assertEquals(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.GRANTED, consent.getConsentStatus());
    assertNotNull(consent.getTermsVersion());
  }

  @Test
  void deveRevogarConsentimento() {
    var consent = com.ia.core.security.model.lgpd.LgpdConsent.builder()
        .dataSubjectId("subj-001")
        .dataController("ctrl-001")
        .purpose("Marketing")
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
        .indicationMethod(com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod.EXPLICIT_CONSENT)
        .indicationAtTime(java.time.LocalDateTime.now())
        .consentStatus(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.GRANTED)
        .termsVersion("1.0")
        .build();

    consent.revoke();

    assertEquals(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.WITHDRAWN, consent.getConsentStatus());
  }

  @Test
  void deveExpirarConsentimento() {
    var consent = com.ia.core.security.model.lgpd.LgpdConsent.builder()
        .dataSubjectId("subj-001")
        .dataController("ctrl-001")
        .purpose("Marketing")
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
        .indicationMethod(com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod.EXPLICIT_CONSENT)
        .indicationAtTime(java.time.LocalDateTime.now())
        .consentStatus(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.GRANTED)
        .termsVersion("1.0")
        .build();

    consent.expire();

    assertEquals(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.EXPIRED, consent.getConsentStatus());
  }
}
