package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdConsentValidationRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdConsentValidationRule (LGPD_CONSENT_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdConsentValidationRuleTest {

  private final LgpdConsentValidationRule rule = new LgpdConsentValidationRule(null);

  @Test
  void deveRetornarResultadoValidoParaConsentimentoValido() {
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

    var result = rule.validate(consent);

    assertNotNull(result);
    assertTrue(result.isValid());
  }

  @Test
  void deveRetornarResultadoInvalidoParaConsentimentoNaoAtivo() {
    var consent = com.ia.core.security.model.lgpd.LgpdConsent.builder()
        .dataSubjectId("subj-001")
        .dataController("ctrl-001")
        .purpose("Marketing")
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
        .indicationMethod(com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod.EXPLICIT_CONSENT)
        .indicationAtTime(java.time.LocalDateTime.now())
        .consentStatus(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.WITHDRAWN)
        .termsVersion("1.0")
        .build();

    var result = rule.validate(consent);

    assertNotNull(result);
    assertFalse(result.isValid());
  }

  @Test
  void deveRetornarResultadoInvalidoSemMetodoIndicacao() {
    var consent = com.ia.core.security.model.lgpd.LgpdConsent.builder()
        .dataSubjectId("subj-001")
        .dataController("ctrl-001")
        .purpose("Marketing")
        .legalBasis(com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis.LawfulBasis.CONSENT)
        .indicationAtTime(java.time.LocalDateTime.now())
        .consentStatus(com.ia.core.security.model.lgpd.LgpdConsent.ConsentStatus.GRANTED)
        .termsVersion("1.0")
        .build();

    var result = rule.validate(consent);

    assertNotNull(result);
    assertFalse(result.isValid());
  }
}
