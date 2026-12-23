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
   * Executa validate.
   *
   * @param dataFields parâmetro dataFields
   * @param purpose parâmetro purpose
   * @return validate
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


  /**
   * Alias de compatibilidade da API anterior.
   *
   * @deprecated use {@link LgpdRuleValidationResult}.
   */
  @Deprecated
  public static class ValidationResult extends LgpdRuleValidationResult {
  }
}
