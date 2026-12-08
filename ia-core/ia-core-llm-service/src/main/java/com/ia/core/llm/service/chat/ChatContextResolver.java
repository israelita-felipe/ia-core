package com.ia.core.llm.service.chat;

import com.ia.core.llm.model.prompt.FinalidadePromptEnum;
import com.ia.core.llm.service.prompt.PromptRepository;
import com.ia.core.llm.service.template.PromptTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Resolve o contexto necessário para execução de uma requisição de chat.
 * <p>
 * Responsável por:
 * <ul>
 *   <li>Preparar parâmetros a partir do DTO</li>
 *   <li>Buscar prompts do banco de dados</li>
 *   <li>Criar prompts via {@link PromptTemplateService}</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class ChatContextResolver {

  private static final String DEFAULT_SESSION_ID = "default";

  private final PromptTemplateService promptTemplateService;
  private final PromptRepository promptRepository;

  /**
   * Prepara os parâmetros da requisição de chat a partir do DTO.
   *
   * @param dto DTO da requisição de chat
   * @param systemPromptOverride Override do prompt de sistema
   * @return Parâmetros preparados para a requisição
   */
  public ChatRequestParams prepareChatRequestParams(com.ia.core.llm.service.model.chat.ChatRequestDTO dto,
                                                    String systemPromptOverride) {
    String text = dto.getRequest() != null ? dto.getRequest() : dto.getText();
    String sessionId = dto.getSessionId() != null ? dto.getSessionId() : DEFAULT_SESSION_ID;
    return new ChatRequestParams(dto.getPromptId(), text, sessionId, systemPromptOverride);
  }

  /**
   * Cria um prompt simples a partir de documento e texto.
   *
   * @param document o documento base
   * @param text a pergunta/texto
   * @return prompt criado
   */
  public Prompt createSimplePrompt(String document, String text) {
    Objects.requireNonNull(text, "Texto da pergunta não pode ser null");
    return promptTemplateService.createSimplePrompt(document, text);
  }

  /**
   * Cria um prompt com template de sistema.
   *
   * @param document o documento base
   * @param text a pergunta/texto
   * @param systemTemplate o template do sistema
   * @param finalidade o tipo de retorno esperado
   * @param params parâmetros adicionais
   * @return prompt criado
   */
  public Prompt createSystemPrompt(String document, String text, String systemTemplate,
                                   FinalidadePromptEnum finalidade, Map<String, Object> params) {
    Objects.requireNonNull(text, "Texto da pergunta não pode ser null");
    Objects.requireNonNull(finalidade, "Finalidade não pode ser null");
    return promptTemplateService.createSystemPrompt(document, text, systemTemplate, finalidade, params);
  }

  /**
   * Processa um template do banco de dados e cria prompt simples.
   *
   * @param templateId identificador do template no banco
   * @param params mapa de parâmetros para o template
   * @return prompt criado
   */
  public Prompt createPromptFromTemplate(String templateId, Map<String, Object> params) {
    Objects.requireNonNull(templateId, "ID do template não pode ser null");
    String promptText = promptTemplateService.processTemplate(templateId, params);
    return promptTemplateService.createSimplePrompt("", promptText);
  }

  /**
   * Executa a busca de prompt no banco de dados e retorna o prompt resolvido.
   *
   * @param params Parâmetros da requisição preparados
   * @return Optional contendo o prompt resolvido, ou empty se não encontrado
   */
  public Optional<ResolvedPrompt> resolvePromptFromDatabase(ChatRequestParams params) {
    if (params.promptId() == null) {
      return Optional.empty();
    }

    return promptRepository.findById(params.promptId())
        .filter(prompt -> prompt.getTemplate() != null)
        .map(prompt -> {
          String system = params.systemPromptOverride() != null
              ? params.systemPromptOverride()
              : prompt.getTemplate().getConteudo();
          Prompt resolvedPrompt = promptTemplateService.createSystemPrompt(
              "", params.text(), system, prompt.getFinalidade(), Collections.emptyMap());
          return new ResolvedPrompt(resolvedPrompt, prompt.getFinalidade(), params.sessionId());
        });
  }

  /**
   * Record para encapsular os parâmetros preparados de uma requisição de chat.
   *
   * @param promptId ID do prompt no banco de dados
   * @param text Texto da pergunta/requisição
   * @param sessionId ID da sessão de chat
   * @param systemPromptOverride Override do prompt de sistema
   */
  public record ChatRequestParams(Long promptId, String text, String sessionId, String systemPromptOverride) {}

  /**
   * Record para encapsular um prompt resolvido do banco de dados.
   *
   * @param prompt o prompt resolvido
   * @param finalidade a finalidade do prompt
   * @param sessionId ID da sessão de chat
   */
  public record ResolvedPrompt(Prompt prompt, FinalidadePromptEnum finalidade, String sessionId) {}
}