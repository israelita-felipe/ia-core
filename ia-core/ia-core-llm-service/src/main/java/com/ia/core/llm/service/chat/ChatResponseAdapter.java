package com.ia.core.llm.service.chat;

import com.google.gson.Gson;
import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.prompt.FinalidadePromptEnum;
import com.ia.core.owl.service.LLMCommunicator;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Adapta a comunicação com o LLM e formata a resposta.
 * <p>
 * Responsável por:
 * <ul>
 *   <li>Gerenciar sessão de chat (criar se não ativa)</li>
 *   <li>Enviar prompt ao LLM via {@link LLMCommunicator}</li>
 *   <li>Converter resposta conforme a finalidade esperada</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class ChatResponseAdapter {

  private final LlmSessionService llmSessionService;
  private final LLMCommunicator llmCommunicator;

  /**
   * Executa uma chamada ao modelo e retorna a resposta como String.
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @return resposta do modelo como String
   */
  public String executeAndGetContent(Prompt prompt, String chatSessionId) {
    Objects.requireNonNull(chatSessionId, "ID da sessão de chat não pode ser null");
    CallResponseSpec response = call(prompt, chatSessionId, null, new Object[0]);
    return response.content();
  }

  /**
   * Executa uma chamada ao modelo com finalidade específica e retorna resposta formatada.
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @param finalidade o tipo de retorno esperado
   * @return resposta do modelo formatada conforme finalidade
   */
  public String executeAndFormat(Prompt prompt, String chatSessionId, FinalidadePromptEnum finalidade) {
    Objects.requireNonNull(chatSessionId, "ID da sessão de chat não pode ser null");
    Objects.requireNonNull(finalidade, "Finalidade não pode ser null");
    CallResponseSpec response = call(prompt, chatSessionId, null, new Object[0]);
    return formatResponse(response, finalidade);
  }

  /**
   * Executa uma chamada ao modelo com skills e tools.
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @param skills lista de skills (Ferramenta com tipo SKILL)
   * @param tools array de tools a serem registradas
   * @return resposta do modelo como String
   */
  @Resilient(ResilienceProfile.LLM_SERVICE)
  public String executeWithTools(Prompt prompt, String chatSessionId, List<Ferramenta> skills, Object...tools) {
    Objects.requireNonNull(chatSessionId, "ID da sessão de chat não pode ser null");
    CallResponseSpec response = call(prompt, chatSessionId, skills, tools);
    return response.content();
  }

  /**
   * Executa uma chamada ao modelo com skills e tools (varargs).
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @param skills lista de skills (Ferramenta com tipo SKILL)
   * @param tools lista de tools a serem registradas
   * @return resposta do modelo como String
   */
  @Resilient(ResilienceProfile.LLM_SERVICE)
  public String executeWithTools(Prompt prompt, String chatSessionId, List<Ferramenta> skills, List<Object> tools) {
    Objects.requireNonNull(chatSessionId, "ID da sessão de chat não pode ser null");
    CallResponseSpec response = call(prompt, chatSessionId, skills, tools.toArray());
    return response.content();
  }

  /**
   * Executa uma chamada ao modelo com finalidade específica, skills e tools.
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @param finalidade o tipo de retorno esperado
   * @param skills lista de skills (Ferramenta com tipo SKILL)
   * @param tools array de tools a serem registradas
   * @return resposta do modelo formatada conforme finalidade
   */
  @Resilient(ResilienceProfile.LLM_SERVICE)
  public String executeAndFormatWithTools(Prompt prompt, String chatSessionId, FinalidadePromptEnum finalidade,
                                          List<Ferramenta> skills, Object...tools) {
    Objects.requireNonNull(chatSessionId, "ID da sessão de chat não pode ser null");
    Objects.requireNonNull(finalidade, "Finalidade não pode ser null");
    CallResponseSpec response = call(prompt, chatSessionId, skills, tools);
    return formatResponse(response, finalidade);
  }

  /**
   * Executa a chamada ao LLM garantindo sessão ativa.
   *
   * @param prompt o prompt a ser enviado
   * @param chatSessionId identificador da sessão de chat
   * @param skills lista de skills
   * @param tools array de tools
   * @return especificação da resposta da chamada
   */
  private CallResponseSpec call(Prompt prompt, String chatSessionId, List<Ferramenta> skills, Object...tools) {
    if (!llmSessionService.isSessionActive(chatSessionId)) {
      llmSessionService.ensureSessionExists(chatSessionId, null);
    }
    return llmCommunicator.sendPrompt(prompt, chatSessionId, skills, tools);
  }

  /**
   * Formata a resposta conforme a finalidade esperada.
   *
   * @param response especificação da resposta
   * @param finalidade a finalidade do prompt
   * @return resposta formatada
   */
  private String formatResponse(CallResponseSpec response, FinalidadePromptEnum finalidade) {
    ParameterizedTypeReference<?> returnType = finalidade.getReturnType();
    if (returnType == null) {
      return response.content();
    }
    Object entity = response.entity(returnType);
    return new Gson().toJson(entity);
  }
}