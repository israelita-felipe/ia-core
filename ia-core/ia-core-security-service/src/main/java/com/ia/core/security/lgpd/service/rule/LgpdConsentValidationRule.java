package com.ia.core.security.lgpd.service.rule;

import com.ia.core.security.lgpd.model.LgpdConsent;
import com.ia.core.security.lgpd.repository.LgpdConsentRepository;
import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_CONSENT_001: Consentimento deve ser livre, informado
 * e inequívoco conforme Artigo 7º, inciso I e Artigo 11 da LGPD.
 * <p>
 * Valida que o consentimento não seja condicionado, que informações tenham
 * sido fornecidas e que haja manifestação positiva do titular.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdConsentValidationRule {

  private final LgpdConsentRepository consentRepository;

  public LgpdConsentValidationRule(LgpdConsentRepository consentRepository) {
    this.consentRepository = consentRepository;
  }

  /**
   * Valida se um consentimento atende aos requisitos da LGPD.
   *
   * @param consent consentimento a ser validado
   * @return ValidationResult com o resultado da validação
   */
  public ValidationResult validate(LgpdConsent consent) {
    ValidationResult result = new ValidationResult();

    if (consent.getConsentStatus() != LgpdConsent.ConsentStatus.GRANTED) {
      result.addViolation("Consentimento não está ativo (status: " + consent.getConsentStatus() + ")");
    }

    if (consent.getIndicationMethod() == null) {
      result.addViolation("Método de indicação do consentimento não informado");
    }

    if (consent.getTermsVersion() == null || consent.getTermsVersion().isEmpty()) {
      result.addViolation("Versão dos termos de consentimento não informada");
    }

    if (consent.getPurpose() == null || consent.getPurpose().isEmpty()) {
      result.addViolation("Finalidade do consentimento não informada");
    }

    return result;
  }

  /**
   * Resultado de validação de regra de negócio.
   */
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
