package com.ia.core.llm.model.session;

/**
 * Status de uma sessão unificada do LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum LlmSessionStatus {

  /**
   * Sessão ativa.
   */
  ATIVA,

  /**
   * Sessão encerrada.
   */
  ENCERRADA,

  /**
   * Sessão pausada.
   */
  PAUSADA,

  /**
   * Sessão pendente.
   */
  PENDENTE
}
