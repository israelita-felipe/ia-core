package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdServiceValidator.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdServiceValidatorTest {

  private final LgpdServiceValidator validator = new LgpdServiceValidator(
      null,
      new com.ia.core.security.lgpd.service.rule.LgpdConsentValidationRule(null),
      new com.ia.core.security.lgpd.service.rule.LgpdDataMinimizationRule(),
      new com.ia.core.security.lgpd.service.rule.LgpdSpecialCategoryRule(),
      new com.ia.core.security.lgpd.service.rule.LgpdMinorConsentRule(),
      new com.ia.core.security.lgpd.service.rule.LgpdRetentionComplianceRule(),
      new com.ia.core.security.lgpd.service.rule.LgpdAutomatedDecisionRule(),
      new com.ia.core.security.lgpd.service.rule.LgpdInternationalTransferRule());

  @Test
  void deveValidarConsentimentoValido() {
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

    var result = validator.validateConsent(consent);

    assertTrue(result.isValid());
  }

  @Test
  void deveValidarMinimizacao() {
    var result = validator.validateMinimization(java.util.List.of("nome", "email"), "Marketing");

    assertTrue(result.isValid());
  }

  @Test
  void deveValidarTransferenciaComAdequacao() {
    var result = validator.validateTransfer(true, false, false);

    assertTrue(result.isValid());
  }
}
