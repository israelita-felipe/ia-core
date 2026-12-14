package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdSpecialCategoryRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdSpecialCategoryRule (LGPD_SENS_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdSpecialCategoryRuleTest {

  private final LgpdSpecialCategoryRule rule = new LgpdSpecialCategoryRule();

  @Test
  void deveAprovarDadoNaoSensivel() {
    var result = rule.validate(false, "");

    assertTrue(result.isValid());
  }

  @Test
  void deveAprovarDadoSensivelComBaseLegal() {
    var result = rule.validate(true, "CONSENT");

    assertTrue(result.isValid());
  }

  @Test
  void deveRejeitarDadoSensivelSemBaseLegal() {
    var result = rule.validate(true, "");

    assertFalse(result.isValid());
    assertTrue(result.getViolations().stream().anyMatch(v -> v.contains("base legal específica")));
  }
}
