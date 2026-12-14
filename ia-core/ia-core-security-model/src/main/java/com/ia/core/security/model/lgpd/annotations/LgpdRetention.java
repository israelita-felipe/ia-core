package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Define a política de retenção de dados pessoais conforme Artigo 15 da LGPD.
 * <p>
 * Dados pessoais devem ser eliminados após o término do período de tratamento,
 * exceto em casos específicos de obrigação legal, pesquisa, transferência para
 * terceiro com requisitos legais ou uso exclusivo do controlador com dados
 * anonimizados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdPersonalData
 * @see LgpdErasable
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdRetention {

  /**
   * Período de retenção em dias. Zero ou negativo indica retenção indefinida
   * (apenas quando houver obrigação legal).
   *
   * @return período de retenção em dias
   */
  int period() default 0;

  /**
   * Estratégia de eliminação após o término do tratamento.
   *
   * @return estratégia de eliminação
   */
  RetentionStrategy strategy() default RetentionStrategy.DELETE;

  /**
   * Base legal que justifica a retenção além do término do tratamento.
   *
   * @return base legal de retenção
   */
  String legalBasis() default "";

  /**
   * Estratégias de eliminação de dados pessoais conforme LGPD.
   */
  enum RetentionStrategy {
    DELETE,      // Exclusão física dos dados
    ANONYMIZE,   // Anonimização (dados deixam de identificar o titular)
    BLOCK,       // Bloqueio (dados ficam inacessíveis mas não excluídos)
    CRYPTO_SHRED // Cripto-shredding (destruição da chave de criptografia)
  }
}
