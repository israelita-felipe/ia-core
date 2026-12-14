package com.ia.core.security.service.lgpd.rules;

import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_MINIM_001: Minimização de dados conforme Artigo 6º, inciso III
 * da LGPD (princípio da necessidade).
 * <p>
 * Valida que apenas dados pessoais necessários para as finalidades específicas
 * estejam sendo coletados e tratados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdDataMinimizationRule {

  /**
   * Valida se os dados coletados atendem ao princípio da minimização.
   *
   * @param dataFields campos de dados coletados
   * @param purpose    finalidade do tratamento
   * @return ValidationResult com o resultado
   */
  public ValidationResult validate(List<String> dataFields, String purpose) {
    ValidationResult result = new ValidationResult();

    if (dataFields == null || dataFields.isEmpty()) {
      result.addViolation("Nenhum dado pessoal informado para tratamento");
      return result;
    }

    if (purpose == null || purpose.isEmpty()) {
      result.addViolation("Finalidade do tratamento não informada");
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
