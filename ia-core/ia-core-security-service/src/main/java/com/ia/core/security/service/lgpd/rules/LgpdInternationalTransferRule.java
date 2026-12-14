package com.ia.core.security.service.lgpd.rules;

import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_XFER_001: Transferência internacional conforme Artigo 33 da LGPD.
 * <p>
 * Valida que a transferência internacional de dados pessoais atenda a uma
 * das hipóteses do Artigo 33: país com nível de proteção adequado, garantias
 * contratuais, regras corporativas vinculantes, selos, certificações,
 * autorização da ANPD, acordo internacional, política pública ou consentimento
 * específico do titular.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdInternationalTransferRule {

  /**
   * Valida se uma transferência internacional está conforme a LGPD.
   *
   * @param hasAdequacy      se o país tem nível de proteção adequado
   * @param hasSafeguards    se há garantias contratuais
   * @param hasExplicitConsent se há consentimento específico do titular
   * @return ValidationResult com o resultado
   */
  public ValidationResult validate(boolean hasAdequacy, boolean hasSafeguards, boolean hasExplicitConsent) {
    ValidationResult result = new ValidationResult();

    if (!hasAdequacy && !hasSafeguards && !hasExplicitConsent) {
      result.addViolation("Transferência internacional requer hipótese do Artigo 33 da LGPD");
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
