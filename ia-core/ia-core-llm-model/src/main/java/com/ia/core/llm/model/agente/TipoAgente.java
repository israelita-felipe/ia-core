package com.ia.core.llm.model.agente;

/**
 * Tipo de agente LLM, que determina o fluxo de diálogo aplicado.
 * <ul>
 *   <li>{@link #CONVERSACIONAL}: diálogo simples (F1).</li>
 *   <li>{@link #CONVERSACIONAL_COM_CONTEXTO}: diálogo com ontologia de contexto
 *       (F2), sem que ela seja o produto.</li>
 *   <li>{@link #ONTOLOGIA}: agente construtor cujo produto final é uma ontologia
 *       de domínio (F3).</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum TipoAgente {

  /**
   * Agente conversacional simples.
   */
  CONVERSACIONAL,

  /**
   * Agente conversacional com ontologia de contexto.
   */
  CONVERSACIONAL_COM_CONTEXTO,

  /**
   * Agente construtor de ontologia.
   */
  ONTOLOGIA
}
