package com.ia.core.security.service.lgpd.rules;

import org.springframework.stereotype.Component;

/**
 * Regra de negócio LGPD_RET_001: Eliminação após término do tratamento
 * conforme Artigos 15 e 16 da LGPD.
 * <p>
 * Valida que dados pessoais sejam eliminados após o término do período de
 * tratamento, exceto nos casos de obrigação legal, pesquisa, transferência
 * para terceiro com requisitos legais ou uso exclusivo do controlador com
 * dados anonimizados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdRetentionComplianceRule {

  /**
   * Valida se a retenção de dados está conforme a LGPD.
   *
   * @param hasLegalObligation se há obrigação legal de retenção
   * @param retentionPeriod    período de retenção em dias
   * @return ValidationResult com o resultado
   */
  public ValidationResult validate(boolean hasLegalObligation, int retentionPeriod) {
    ValidationResult result = new ValidationResult();

    if (!hasLegalObligation && retentionPeriod <= 0) {
      result.addViolation("Dados devem ser eliminados após término do tratamento (Art. 15)");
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
