package com.ia.core.llm.model.agente;

import java.util.Locale;

/**
 * Provider ACP do agente.
 * <p>
 * O ACP é primariamente local: o cliente (editor/IDE) lança o agente como
 * subprocesso e conversa por JSON-RPC via stdio. Por isso cada provider possui o
 * comando padrão que inicia o agente em modo ACP, a variável de ambiente usada
 * para o token e, quando o provider expõe um servidor HTTP próprio, a URL padrão
 * desse servidor (que não é o endpoint ACP; ACP sobre HTTP exige um bridge
 * servindo o endpoint {@code /acp}).
 * </p>
 * <p>
 * Fontes oficiais: {@code agentclientprotocol.com/get-started/agents} (comandos
 * ACP por agente), documentação de OpenCode ({@code opencode acp}) e Kilo
 * ({@code kilo acp}).
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TipoAgente
 */
public enum ProviderType {

  /**
   * OpenCode ({@code opencode acp}); servidor HTTP local em
   * {@code http://127.0.0.1:4096} ({@code opencode serve}).
   */
  OPENCODE("opencode acp", "ACP_API_KEY", "http://127.0.0.1:4096"),

  /**
   * Kilo Code ({@code kilo acp}); servidor HTTP local em
   * {@code http://127.0.0.1:4096} ({@code kilo serve}).
   */
  KILO("kilo acp", "ACP_API_KEY", "http://127.0.0.1:4096"),

  /**
   * Gemini CLI ({@code gemini --acp}).
   */
  GEMINI("gemini --acp", "GEMINI_API_KEY", ""),

  /**
   * Claude Code via adapter ACP ({@code claude-agent-acp}).
   */
  CLAUDE("claude-agent-acp", "ANTHROPIC_API_KEY", ""),

  /**
   * Codex via adapter ACP ({@code codex-acp}).
   */
  CODEX("codex-acp", "OPENAI_API_KEY", ""),

  /**
   * Junie da JetBrains ({@code junie --acp true}).
   */
  JUNIE("junie --acp true", "JUNIE_API_KEY", ""),

  /**
   * Endpoint compatível com OpenAPI/HTTP customizado (URL obrigatória).
   */
  OPENAPI("", "ACP_API_KEY", ""),

  /**
   * Provider não mapeado.
   */
  OUTRO("", "ACP_API_KEY", "");

  private final String comando;
  private final String variavelChave;
  private final String urlServidor;

  ProviderType(String comando, String variavelChave, String urlServidor) {
    this.comando = comando;
    this.variavelChave = variavelChave;
    this.urlServidor = urlServidor;
  }

  /**
   * @return comando padrão que inicia o agente em modo ACP (stdio)
   */
  public String getComando() {
    return comando;
  }

  /**
   * @return variável de ambiente do token do provider
   */
  public String getVariavelChave() {
    return variavelChave;
  }

  /**
   * @return URL do servidor HTTP do provider, ou vazio quando o provider é
   *         somente stdio
   */
  public String getUrlServidor() {
    return urlServidor;
  }

  /**
   * Resolve o provider pelo nome informado no cadastro.
   *
   * @param valor nome do provider (case-insensitive)
   * @return provider correspondente ou {@link #OUTRO}
   */
  public static ProviderType from(String valor) {
    if (valor == null || valor.isBlank()) {
      return OUTRO;
    }
    try {
      return valueOf(valor.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException ex) {
      return OUTRO;
    }
  }
}
