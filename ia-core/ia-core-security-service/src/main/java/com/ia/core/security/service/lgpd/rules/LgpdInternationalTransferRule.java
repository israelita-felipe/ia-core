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
   * Executa validate.
   *
   * @param hasAdequacy parâmetro hasAdequacy
   * @param hasSafeguards parâmetro hasSafeguards
   * @param hasExplicitConsent parâmetro hasExplicitConsent
   * @return validate
   */
  public ValidationResult validate(boolean hasAdequacy, boolean hasSafeguards, boolean hasExplicitConsent) {
    ValidationResult result = new ValidationResult();

    if (!hasAdequacy && !hasSafeguards && !hasExplicitConsent) {
      result.addViolation("Transferência internacional requer hipótese do Artigo 33 da LGPD");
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
