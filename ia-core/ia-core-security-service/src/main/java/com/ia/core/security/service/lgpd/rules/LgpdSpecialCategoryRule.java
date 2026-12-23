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
   * Executa validate.
   *
   * @param isSpecialCategory parâmetro isSpecialCategory
   * @param legalBasis parâmetro legalBasis
   * @return validate
   */
  public ValidationResult validate(boolean isSpecialCategory, String legalBasis) {
    ValidationResult result = new ValidationResult();

    if (isSpecialCategory && (legalBasis == null || legalBasis.isEmpty())) {
      result.addViolation("Dado sensível (Art. 11) requer base legal específica");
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
