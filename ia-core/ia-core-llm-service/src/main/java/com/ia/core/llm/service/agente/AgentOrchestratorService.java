package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serviço de orquestração de agentes.
 * <p>
 * Responsável por orquestrar a execução de sessões de agentes, gerenciando
 * confirmações pendentes e integração com ferramentas e chat.
 * <p>
 * **Padrão de encapsulamento:** este serviço delega as operações de chat ao
 * {@link LlmChatService}, que fala o protocolo ACP. Não há dependência de
 * spring-ai-agent-utils.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AgentOrchestratorService {

  private final LlmChatService llmChatService;
  private final LlmConfigurationProvider llmConfigurationProvider;

  private final Map<String, PendingSession> pendingSessions = new ConcurrentHashMap<>();

  /**
   * Executa executar.
   *
   * @param request requisição
   * @return executar
   */
  public AgentSessionResponseDTO run(AgentSessionRequestDTO request) {
    String sessionId = request.getSessionId() != null ? request.getSessionId() : UUID.randomUUID().toString();
    String systemPrompt = buildSystemPrompt();
    String response = llmChatService.askWithSystemPrompt(
        request.getUserMessage(), systemPrompt, sessionId).getResposta();
    if (requiresConfirmation(response)) {
      pendingSessions.put(sessionId, new PendingSession(request, response));
      return AgentSessionResponseDTO.builder()
          .sessionId(sessionId)
          .message(response)
          .pendingConfirmation(true)
          .build();
    }
    return AgentSessionResponseDTO.builder()
        .sessionId(sessionId)
        .message(response)
        .pendingConfirmation(false)
        .build();
  }

  /**
   * Confirma uma ação pendente do agente.
   *
   * @param confirmation confirmação do usuário
   * @return resposta atualizada da sessão
   */
  public AgentSessionResponseDTO confirm(AgentConfirmationDTO confirmation) {
    PendingSession pending = pendingSessions.remove(confirmation.getSessionId());
    if (pending == null) {
      return AgentSessionResponseDTO.builder()
          .sessionId(confirmation.getSessionId())
          .message("Sessão expirada ou inexistente.")
          .pendingConfirmation(false)
          .build();
    }
    if (!confirmation.isConfirmed()) {
      return AgentSessionResponseDTO.builder()
          .sessionId(confirmation.getSessionId())
          .message("Ação cancelada pelo utilizador.")
          .pendingConfirmation(false)
          .build();
    }
    return run(AgentSessionRequestDTO.builder()
        .sessionId(confirmation.getSessionId())
        .userMessage(confirmation.getUserMessage() != null
            ? confirmation.getUserMessage()
            : pending.request().getUserMessage())
        .build());
  }


  private String buildSystemPrompt() {
    return "Você é o orquestrador "
        + llmConfigurationProvider.getLlmModuleProperties().getAgent().getOrchestratorId()
        + ". Delegue tarefas às ferramentas disponíveis quando necessário.";
  }

  private boolean requiresConfirmation(String response) {
    return response != null && response.contains("[[CONFIRM]]");
  }

  private record PendingSession(AgentSessionRequestDTO request, String lastResponse) {}
}
