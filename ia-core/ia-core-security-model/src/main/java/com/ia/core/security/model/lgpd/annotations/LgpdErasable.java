package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca um dado pessoal como passível de eliminação conforme Artigo 18, inciso IV da LGPD.
 * <p>
 * O titular tem direito à eliminação de dados pessoais tratados com base em
 * seu consentimento, exceto quando houver obrigação legal de retenção.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdPersonalData
 * @see LgpdRetention
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdErasable {

  /**
   * Estratégia de eliminação aplicada a este dado.
   *
   * @return estratégia de eliminação
   */
  ErasableStrategy strategy() default ErasableStrategy.FORGETTABLE;

  /**
   * Ordem de eliminação quando há dependências entre dados.
   * Dados com ordem menor são eliminados primeiro.
   *
   * @return ordem de eliminação
   */
  int order() default 0;

  /**
   * IDs de dados dos quais este dado depende para eliminação.
   * Dados dependentes são eliminados após suas dependências.
   *
   * @return IDs de dependências
   */
  String[] dependsOn() default {};

  /**
   * Estratégias de eliminação de dados pessoais.
   */
  enum ErasableStrategy {
    FORGETTABLE,    // Dados movidos para ForgettablePayload antes da eliminação
    CRYPTO_SHRED,   // Destruição irreversível da chave de criptografia
    DIRECT          // Eliminação direta sem intermediário
  }
}
