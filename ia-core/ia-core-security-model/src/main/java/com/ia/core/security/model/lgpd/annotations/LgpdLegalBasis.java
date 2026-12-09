package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Define a base legal para tratamento de dados pessoais conforme Artigo 7º da LGPD.
 * <p>
 * A base legal é o fundamento que autoriza o tratamento de dados pessoais.
 * A LGPD prevê 10 hipóteses de base legal no Artigo 7º, incluindo uma
 * exclusiva do LGPD (proteção do crédito - inciso X).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdPersonalData
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdLegalBasis {

  /**
   * Base legal para o tratamento conforme Artigo 7º da LGPD.
   *
   * @return base legal aplicável
   */
  LawfulBasis value();

  /**
   * Base legal para dados sensíveis conforme Artigo 11 da LGPD.
   * Obrigatória quando specialCategory=true em @LgpdPersonalData.
   *
   * @return base legal para dados sensíveis
   */
  SpecialCategoryBasis specialCategoryBasis() default SpecialCategoryBasis.NONE;

  /**
   * Hipóteses de base legal conforme Artigo 7º da LGPD.
   */
  enum LawfulBasis {
    CONSENT,                    // Inciso I - Consentimento do titular
    LEGAL_OBLIGATION,           // Inciso II - Cumprimento de obrigação legal
    PUBLIC_POLICY,              // Inciso III - Policías públicas
    RESEARCH,                   // Inciso IV - Estudos por pesquisa
    CONTRACT,                   // Inciso V - Execução de contrato
    REGULAR_EXERCISE_OF_RIGHTS, // Inciso VI - Exercício regular de direitos
    PROTECTION_OF_LIFE,         // Inciso VII - Proteção da vida
    HEALTH_PROTECTION,          // Inciso VIII - Tutela da saúde
    LEGITIMATE_INTEREST,        // Inciso IX - Legítimo interesse
    CREDIT_PROTECTION           // Inciso X - Proteção do crédito (exclusivo LGPD)
  }

  /**
   * Base legal para dados sensíveis conforme Artigo 11 da LGPD.
   */
  enum SpecialCategoryBasis {
    NONE,
    CONSENT,                    // Inciso I - Consentimento específico
    LEGAL_OBLIGATION,           // Inciso II - Obrigação legal
    PUBLIC_POLICY,              // Inciso III - Policías públicas
    RESEARCH,                   // Inciso IV - Estudos por pesquisa
    CONTRACT,                   // Inciso V - Execução de contrato
    REGULAR_EXERCISE_OF_RIGHTS, // Inciso VI - Exercício regular de direitos
    PROTECTION_OF_LIFE,         // Inciso VII - Proteção da vida
    HEALTH_PROTECTION,          // Inciso VIII - Tutela da saúde com consentimento
    LEGITIMATE_INTEREST         // Inciso IX - Legítimo interesse
  }
}
