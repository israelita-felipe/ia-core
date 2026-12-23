package com.ia.core.llm.service.mcp;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Camada de autorização das tools expostas pelo servidor MCP.
 * <p>
 * Regras aplicadas antes de cada chamada de tool:
 * <ul>
 *   <li><b>Autenticação</b>: exige um {@link Authentication} autenticado no
 *       {@link SecurityContextHolder} (o endpoint {@code /mcp} é protegido pela
 *       cadeia de segurança da aplicação).</li>
 *   <li><b>Autorização</b>: se {@code ia-core.llm.mcp.allowed-tools} estiver
 *       configurado, somente as tools listadas podem ser chamadas.</li>
 *   <li><b>Rate limit</b>: janela fixa de um minuto por usuário
 *       ({@code ia-core.llm.mcp.rate-limit-per-minute});</li>
 *   <li><b>Auditoria</b>: registra tool e usuário, sem os argumentos.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.llm.service.config.McpServerConfiguration
 */
@Component
public class McpToolAuthorization {

  private static final Logger log = LoggerFactory.getLogger(McpToolAuthorization.class);
  private static final long JANELA_MS = 60_000L;

  private final LlmConfigurationProvider configurationProvider;
  private final Map<String, Deque<Long>> chamadasPorUsuario = new ConcurrentHashMap<>();

  /**
   * @param configurationProvider provedor da configuração do módulo LLM
   */
  public McpToolAuthorization(LlmConfigurationProvider configurationProvider) {
    this.configurationProvider = configurationProvider;
  }

  /**
   * Autoriza (ou nega) a execução de uma tool MCP.
   *
   * @param toolName nome da tool a executar
   * @throws AccessDeniedException se o cliente não estiver autenticado, a tool
   *                               não for permitida ou o limite for excedido
   */
  public void check(String toolName) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new AccessDeniedException("Cliente MCP não autenticado");
    }
    LlmModuleProperties.Mcp mcp = configurationProvider.getLlmModuleProperties().getMcp();
    List<String> permitidas = mcp.getAllowedTools();
    if (permitidas != null && !permitidas.isEmpty() && !permitidas.contains(toolName)) {
      throw new AccessDeniedException("Tool MCP não autorizada: " + toolName);
    }
    limitar(authentication.getName(), mcp.getRateLimitPerMinute());
    log.info("MCP tool={} usuario={} autorizada", toolName, authentication.getName());
  }

  /**
   * Aplica a janela fixa de rate limit por usuário.
   *
   * @param usuario identificador do cliente
   * @param limite  máximo de chamadas por minuto (0 desabilita)
   */
  private void limitar(String usuario, int limite) {
    if (limite <= 0) {
      return;
    }
    long agora = System.currentTimeMillis();
    Deque<Long> chamadas = chamadasPorUsuario.computeIfAbsent(usuario,
        key -> new ArrayDeque<>());
    synchronized (chamadas) {
      while (!chamadas.isEmpty() && agora - chamadas.peekFirst() >= JANELA_MS) {
        chamadas.pollFirst();
      }
      if (chamadas.size() >= limite) {
        throw new AccessDeniedException("Limite de chamadas MCP excedido para o usuário " + usuario);
      }
      chamadas.addLast(agora);
    }
  }
}
