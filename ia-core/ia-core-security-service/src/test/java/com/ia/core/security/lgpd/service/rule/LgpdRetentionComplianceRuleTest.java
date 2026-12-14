package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdRetentionComplianceRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdRetentionComplianceRule (LGPD_RET_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdRetentionComplianceRuleTest {

  private final LgpdRetentionComplianceRule rule = new LgpdRetentionComplianceRule();

  @Test
  void deveAprovarComObrigacaoLegal() {
    var result = rule.validate(true, 0);

    assertTrue(result.isValid());
  }

  @Test
  void deveAprovarSemObrigacaoComPeriodoDefinido() {
    var result = rule.validate(false, 365);

    assertTrue(result.isValid());
  }

  @Test
  void deveRejeitarSemObrigacaoESemPeriodo() {
    var result = rule.validate(false, 0);

    assertFalse(result.isValid());
    assertTrue(result.getViolations().stream().anyMatch(v -> v.contains("eliminados")));
  }
}
