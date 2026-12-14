package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdAutomatedDecisionRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdAutomatedDecisionRule (LGPD_AUTO_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdAutomatedDecisionRuleTest {

  private final LgpdAutomatedDecisionRule rule = new LgpdAutomatedDecisionRule();

  @Test
  void deveRetornarResultadoValidoParaDecisaoValida() {
    var result = rule.validate(true, true, true);

    assertNotNull(result);
    assertTrue(result.isValid());
  }

  @Test
  void deveRetornarResultadoInvalidoSemRevisaoHumana() {
    var result = rule.validate(true, false, true);

    assertNotNull(result);
    assertFalse(result.isValid());
  }

  @Test
  void deveRetornarResultadoInvalidoSemCriterios() {
    var result = rule.validate(true, true, false);

    assertNotNull(result);
    assertFalse(result.isValid());
  }
}
