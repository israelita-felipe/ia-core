package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdInternationalTransferRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdInternationalTransferRule (LGPD_XFER_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdInternationalTransferRuleTest {

  private final LgpdInternationalTransferRule rule = new LgpdInternationalTransferRule();

  @Test
  void deveAprovarPaisComAdequacao() {
    var result = rule.validate(true, false, false);

    assertTrue(result.isValid());
  }

  @Test
  void deveAprovarComGarantiasContratuais() {
    var result = rule.validate(false, true, false);

    assertTrue(result.isValid());
  }

  @Test
  void deveAprovarComConsentimentoEspecifico() {
    var result = rule.validate(false, false, true);

    assertTrue(result.isValid());
  }

  @Test
  void deveRejeitarSemNenhumaHipotese() {
    var result = rule.validate(false, false, false);

    assertFalse(result.isValid());
    assertTrue(result.getViolations().stream().anyMatch(v -> v.contains("Artigo 33")));
  }
}
