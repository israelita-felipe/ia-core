package com.ia.core.llm.service.model.dialogo;

/**
 * Modo do fluxo de diálogo LLM.
 * <ul>
 *   <li>{@link #DIALOGO}: conversa simples com o agente.</li>
 *   <li>{@link #ENTENDIMENTO}: conversa que mantém uma ontologia de entendimento
 *       como contexto interno (não é o produto).</li>
 *   <li>{@link #CONSTRUCAO}: conversa cujo produto final é uma ontologia de
 *       domínio, direcionada pela ontologia de entendimento.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum FlowMode {

  /**
   * Diálogo simples com o agente.
   */
  DIALOGO,

  /**
   * Diálogo com ontologia de entendimento como contexto.
   */
  ENTENDIMENTO,

  /**
   * Construção de ontologia de domínio como produto.
   */
  CONSTRUCAO
}
