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
   * Executa validate.
   *
   * @param hasLegalObligation parâmetro hasLegalObligation
   * @param retentionPeriod parâmetro retentionPeriod
   * @return validate
   */
  public ValidationResult validate(boolean hasLegalObligation, int retentionPeriod) {
    ValidationResult result = new ValidationResult();

    if (!hasLegalObligation && retentionPeriod <= 0) {
      result.addViolation("Dados devem ser eliminados após término do tratamento (Art. 15)");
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
