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
   * Executa validate.
   *
   * @param isMinor parâmetro isMinor
   * @param parentalConsent parâmetro parentalConsent
   * @return validate
   */
  public ValidationResult validate(boolean isMinor, boolean parentalConsent) {
    ValidationResult result = new ValidationResult();

    if (isMinor && !parentalConsent) {
      result.addViolation("Tratamento de dados de menor requer consentimento dos pais/responsável (Art. 14)");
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
