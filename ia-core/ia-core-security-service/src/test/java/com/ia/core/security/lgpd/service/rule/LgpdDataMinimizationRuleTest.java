package com.ia.core.security.lgpd.service.rule;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.rules.LgpdDataMinimizationRule;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdDataMinimizationRule (LGPD_MINIM_001).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdDataMinimizationRuleTest {

  private final LgpdDataMinimizationRule rule = new LgpdDataMinimizationRule();

  @Test
  void deveAprovarDadosComFinalidade() {
    var result = rule.validate(java.util.List.of("nome", "email"), "Marketing");

    assertTrue(result.isValid());
  }

  @Test
  void deveRejeitarSemDados() {
    var result = rule.validate(java.util.List.of(), "Marketing");

    assertFalse(result.isValid());
    assertTrue(result.getViolations().stream().anyMatch(v -> v.contains("Nenhum dado pessoal")));
  }

  @Test
  void deveRejeitarSemFinalidade() {
    var result = rule.validate(java.util.List.of("nome"), "");

    assertFalse(result.isValid());
    assertTrue(result.getViolations().stream().anyMatch(v -> v.contains("Finalidade")));
  }
}
