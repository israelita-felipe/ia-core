package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdMinorConsentRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdMinorConsentRule (LGPD_MINOR_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdMinorConsentRuleTest {

  private final LgpdMinorConsentRule rule = new LgpdMinorConsentRule();

  @Test
  void deveRetornarResultadoValidoParaMaiorDeIdade() {
    var result = rule.validate(false, false);

    assertNotNull(result);
    assertTrue(result.isValid());
  }

  @Test
  void deveRetornarResultadoValidoParaMenorComConsentimentoPais() {
    var result = rule.validate(true, true);

    assertNotNull(result);
    assertTrue(result.isValid());
  }

  @Test
  void deveRetornarResultadoInvalidoParaMenorSemConsentimentoPais() {
    var result = rule.validate(true, false);

    assertNotNull(result);
    assertFalse(result.isValid());
  }
}
