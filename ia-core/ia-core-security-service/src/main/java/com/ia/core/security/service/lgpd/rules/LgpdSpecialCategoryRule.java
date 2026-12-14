package com.ia.core.security.service.lgpd.rules;

import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_SENS_001: Dados sensíveis conforme Artigo 11 da LGPD.
 * <p>
 * Valida que dados sensíveis (origem racial/étnica, convicção religiosa,
 * opinião política, filiação sindical, saúde, vida sexual, genético,
 * biométrico) tenham base legal específica conforme Artigo 11.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdSpecialCategoryRule {

  /**
   * Valida se dados sensíveis têm base legal adequada.
   *
   * @param isSpecialCategory se o dado é sensível
   * @param legalBasis        base legal para dados sensíveis
   * @return ValidationResult com o resultado
   */
  public ValidationResult validate(boolean isSpecialCategory, String legalBasis) {
    ValidationResult result = new ValidationResult();

    if (isSpecialCategory && (legalBasis == null || legalBasis.isEmpty())) {
      result.addViolation("Dado sensível (Art. 11) requer base legal específica");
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
