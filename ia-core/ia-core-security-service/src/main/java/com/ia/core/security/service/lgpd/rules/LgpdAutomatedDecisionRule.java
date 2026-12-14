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
   * Valida se uma decisão automatizada atende aos requisitos da LGPD.
   *
   * @param affectsInterests se a decisão afeta interesses do titular
   * @param hasHumanReview   se há revisão humana disponível
   * @param hasCriteria      se os critérios são explicados
   * @return ValidationResult com o resultado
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

  public static class ValidationResult {
    private final java.util.List<String> violations = new java.util.ArrayList<>();

    public void addViolation(String message) {
      violations.add(message);
    }

    public java.util.List<String> getViolations() {
      return violations;
    }

    public boolean isValid() {
      return violations.isEmpty();
    }
  }
}
