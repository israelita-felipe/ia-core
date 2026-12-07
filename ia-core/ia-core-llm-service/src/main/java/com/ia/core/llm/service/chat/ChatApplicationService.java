package com.ia.core.llm.service.chat;

import com.ia.core.llm.service.model.chat.ChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.prompt.PromptRepository;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

/**
 * Serviço de aplicação de chat que delega para {@link LlmChatService}.
 * <p>
 * Atua como fachada de alto nível, preservando a assinatura pública dos
 * métodos {@code ask} para compatibilidade com consumidores existentes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatService
 */
@Service
@RequiredArgsConstructor
public class ChatApplicationService {
  private final LlmChatService llmChatService;
  private final PromptRepository promptRepository;

  /**
   * Realiza uma pergunta ao modelo LLM.
   *
   * @param dto requisição de chat
   * @return resposta textual do modelo
   */
  @Resilient(ResilienceProfile.LLM_SERVICE)
  public String ask(ChatRequestDTO dto) {
    return ask(dto, null);
  }

  /**
   * Realiza uma pergunta ao modelo LLM, permitindo sobrescrita do prompt do sistema.
   *
   * @param dto                 requisição de chat
   * @param systemPromptOverride sobrescrita do prompt do sistema (opcional)
   * @return resposta textual do modelo
   */
  @Resilient(ResilienceProfile.LLM_SERVICE)
  public String ask(ChatRequestDTO dto, String systemPromptOverride) {
    String text = dto.getRequest() != null ? dto.getRequest() : dto.getText();
    if (text == null || text.isBlank()) {
      return "";
    }
    Long promptId = dto.getPromptId();
    String sessionId = dto.getSessionId() != null ? dto.getSessionId() : "default";
    if (promptId != null) {
      promptRepository.findById(promptId).ifPresent(prompt -> {
        if (prompt.getTemplate() != null) {
          String system = systemPromptOverride != null ? systemPromptOverride : prompt.getTemplate().getConteudo();
          llmChatService.askWithSystemPrompt(text, system, sessionId);
        }
      });
    }
    if (systemPromptOverride != null) {
      return llmChatService.askWithSystemPrompt(text, systemPromptOverride, sessionId).getResposta();
    }
    return llmChatService.ask(text, sessionId, null).getResposta();
  }
}
