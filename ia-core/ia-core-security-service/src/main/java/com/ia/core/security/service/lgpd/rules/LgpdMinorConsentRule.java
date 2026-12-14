package com.ia.core.security.service.lgpd.rules;

import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_MINOR_001: Consentimento de crianças e adolescentes
 * conforme Artigo 14 da LGPD.
 * <p>
 * Valida que o tratamento de dados de crianças e adolescentes seja feito em
 * seu melhor interesse, com consentimento específico dos pais ou responsável.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdMinorConsentRule {

  /**
   * Valida se o consentimento de menor de idade está adequado.
   *
   * @param isMinor           se o titular é menor de idade
   * @param parentalConsent   se há consentimento dos pais/responsável
   * @return ValidationResult com o resultado
   */
  public ValidationResult validate(boolean isMinor, boolean parentalConsent) {
    ValidationResult result = new ValidationResult();

    if (isMinor && !parentalConsent) {
      result.addViolation("Tratamento de dados de menor requer consentimento dos pais/responsável (Art. 14)");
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
