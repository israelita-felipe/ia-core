package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca o Encarregado de Proteção de Dados (DPO) conforme Artigo 41 da LGPD.
 * <p>
 * O encarregado é o profissional indicado pelo controlador e operador para atuar
 * como canal de comunicação entre o controlador, os titulares de dados e a ANPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface LgpdDpo {

  /**
   * Nome completo do Encarregado de Proteção de Dados.
   *
   * @return nome do DPO
   */
  String name();

  /**
   * E-mail de contato do Encarregado de Proteção de Dados.
   *
   * @return email do DPO
   */
  String email();

  /**
   * Telefone de contato do Encarregado de Proteção de Dados.
   *
   * @return telefone do DPO
   */
  String phone() default "";

  /**
   * Endereço do Encarregado de Proteção de Dados.
   *
   * @return endereço do DPO
   */
  String address() default "";

  /**
   * Indica se os dados de contato do DPO são divulgados publicamente.
   *
   * @return true se divulgado publicamente
   */
  boolean publiclyDisclosed() default true;
}
