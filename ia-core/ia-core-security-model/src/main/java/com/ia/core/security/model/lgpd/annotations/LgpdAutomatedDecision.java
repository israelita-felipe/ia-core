package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca decisões automatizadas que produzem efeitos jurídicos ou afetam
 * significativamente o titular conforme Artigo 20 da LGPD.
 * <p>
 * O titular tem direito à revisão de decisões tomadas unicamente com base
 * em tratamento automatizado de dados pessoais que afetem seus interesses,
 * incluindo a definição de perfis pessoais, profissionais, de consumo e de
 * crédito ou os aspectos de sua personalidade.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdLegalBasis
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface LgpdAutomatedDecision {

  /**
   * Descrição da decisão automatizada e seus critérios.
   *
   * @return descrição da decisão
   */
  String description();

  /**
   * Critérios utilizados na tomada de decisão automatizada.
   *
   * @return critérios da decisão
   */
  String criteria() default "";

  /**
   * Indica se a decisão afeta os interesses do titular.
   *
   * @return true se afeta interesses do titular
   */
  boolean affectsInterests() default true;
}
