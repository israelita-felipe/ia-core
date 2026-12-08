package com.ia.core.llm.model.session;

/**
 * Tipo de sessão unificada do LLM.
 * <p>
 * Define o tipo de sessão utilizada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum SessionType {

  /**
   * Sessão de chat simples.
   */
  CHAT,

  /**
   * Sessão de orquestração de agente.
   */
  AGENTE,

  /**
   * Conversa guiada por ontologia.
   */
  CONVERSA_ONTOLOGIA
}
