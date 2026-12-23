package com.ia.core.security.service.lgpd.rules;

import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_AUTO_001: Decisões automatizadas conforme Artigo 20 da LGPD.
 * <p>
 * Valida que decisões automatizadas que produzem efeitos jurídicos ou afetam
 * significativamente o titular tenham revisão humana e explicação de critérios.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdAutomatedDecisionRule {

  /**
   * Executa validate.
   *
   * @param affectsInterests parâmetro affectsInterests
   * @param hasHumanReview parâmetro hasHumanReview
   * @param hasCriteria parâmetro hasCriteria
   * @return validate
   */
  public ValidationResult validate(boolean affectsInterests, boolean hasHumanReview, boolean hasCriteria) {
    ValidationResult result = new ValidationResult();

    if (affectsInterests && !hasHumanReview) {
      result.addViolation("Decisão automatizada que afeta interesses requer revisão humana (Art. 20)");
    }

    if (affectsInterests && !hasCriteria) {
      result.addViolation("Critérios da decisão automatizada devem ser explicados ao titular (Art. 20)");
    }

    return result;
  }


  /**
   * Alias de compatibilidade da API anterior.
   *
   * @deprecated use {@link LgpdRuleValidationResult}.
   */
  @Deprecated
  public static class ValidationResult extends LgpdRuleValidationResult {
  }
}
