package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca o registro de consentimento do titular de dados pessoais conforme Artigo 7º, inciso I da LGPD.
 * <p>
 * O consentimento deve ser livre, informado e inequívoco. O titular pode
 * revogar o consentimento a qualquer momento, com facilidade equivalente à
 * da manifestação inicial.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdLegalBasis
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdConsentAnnotation {

  /**
   * Finalidade para a qual o consentimento foi dado.
   *
   * @return propósito do consentimento
   */
  String purpose();

  /**
   * Versão dos termos de consentimento apresentados ao titular.
   *
   * @return versão dos termos
   */
  String version() default "1.0";

  /**
   * Indica se o consentimento é granular (o titular pode escolher quais
   * finalidades aceitar).
   *
   * @return true se o consentimento é granular
   */
  boolean granular() default false;

  /**
   * Indica se o consentimento é revogável.
   *
   * @return true se é revogável
   */
  boolean revocable() default true;

  /**
   * Método de manifestação do consentimento.
   *
   * @return método de manifestação
   */
  WithdrawalMethod withdrawalMethod() default WithdrawalMethod.ELECTRONIC;

  /**
   * Cláusula destacada no termo de consentimento (conforme Artigo 8º da LGPD).
   *
   * @return cláusula destacada
   */
  String highlightedClause() default "";

  /**
   * Indica se o ônus da prova do consentimento é do controlador.
   *
   * @return true se o ônus é do controlador
   */
  boolean proofBurdenOnController() default true;

  /**
   * Métodos de manifestação e retirada de consentimento.
   */
  enum WithdrawalMethod {
    ELECTRONIC,    // Meio eletrônico (site, app, email)
    PHYSICAL,      // Meio físico (escritório, correio)
    BOTH           // Ambos os meios
  }
}
