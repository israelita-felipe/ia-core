package com.ia.core.llm.service.chat;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.ia.core.llm.model.prompt.FinalidadePromptEnum;
import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.chat.ToolInvocationDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.template.PromptTemplateService;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Serviço unificado de chat LLM.
 * <p>
 * Substitui {@code ChatService}, {@code ChatApplicationService},
 * {@code ChatOrchestrator}, {@code ChatContextResolver} e
 * {@code ChatResponseAdapter}, consolidando 6 camadas em 1 serviço unificado.
 * <p>
 * A comunicação com o modelo LLM é feita através do protocolo ACP
 * ({@link AcpClient}), substituindo a dependência anterior do
 * {@code LLMCommunicator} com Ollama.
 * <p>
 * Implementa as regras de negócio:
 * <ul>
 *   <li><b>RN001</b>: sessão de chat é criada automaticamente se não existir,
 *       antes de qualquer processamento, através de
 *       {@link LlmSessionService#ensureSessionExists(String, String)}.</li>
 *   <li><b>RN002</b>: resposta é formatada conforme a finalidade
 *       ({@link FinalidadePromptEnum}): texto simples ou JSON.</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSessionService
 * @see AcpClient
 * @see PromptTemplateService
 * @see LlmChatRequestDTO
 * @see LlmChatResponseDTO
 * @see FinalidadePromptEnum
 * @see AcpChatRequest
 * @see AcpChatResponse
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmChatService {

    private static final Gson GSON = new Gson();

    private static final String DEFAULT_SESSION_ID = "default";

    private static final String DEFAULT_USUARIO_ID = "sistema";

    private final LlmSessionService llmSessionService;
    private final AcpClient acpClient;
    private final PromptTemplateService promptTemplateService;

    /**
     * Realiza uma pergunta simples ao modelo LLM.
     * <p>
     * Implementa <b>RN001</b>: garante que a sessão exista antes de processar.
     * Implementa <b>RN002</b>: formata a resposta como texto simples.
     *
     * @param texto      texto da pergunta do usuário (não pode ser null ou em branco)
     * @param sessionId  identificador da sessão de chat (não pode ser null ou em branco)
     * @param agenteId   identificador do agente responsável (opcional)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se texto ou sessionId forem inválidos
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO ask(String texto, String sessionId, Long agenteId) {
        Objects.requireNonNull(texto, "Texto da pergunta não pode ser null");
        Objects.requireNonNull(sessionId, "ID da sessão não pode ser null");

        validateNotBlank(texto, "texto");
        validateNotBlank(sessionId, "sessionId");

        LlmSessionDTO session = ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);

        String resposta = call(texto, session.getSessionId(), null, null);

        return buildResponse(session, resposta);
    }

    /**
     * Realiza uma pergunta usando um template de prompt do banco de dados.
     * <p>
     * Processa o template com os parâmetros fornecidos e envia para o modelo.
     *
     * @param templateId identificador do template no banco de dados (não pode ser null ou em branco)
     * @param params     mapa de parâmetros para substituição no template (opcional)
     * @param sessionId  identificador da sessão de chat (não pode ser null ou em branco)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se templateId ou sessionId forem inválidos
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO askWithTemplate(String templateId,
                                              Map<String, Object> params,
                                              String sessionId) {
        Objects.requireNonNull(templateId, "ID do template não pode ser null");
        Objects.requireNonNull(sessionId, "ID da sessão não pode ser null");

        validateNotBlank(templateId, "templateId");
        validateNotBlank(sessionId, "sessionId");

        LlmSessionDTO session = ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);

        Map<String, Object> effectiveParams = params != null ? params : Collections.emptyMap();
        String promptText = promptTemplateService.processTemplate(templateId, effectiveParams);
        String resposta = call(promptText, session.getSessionId(), null, null);

        return buildResponse(session, resposta);
    }

    /**
     * Realiza uma pergunta com system prompt sobrescrito.
     * <p>
     * Permite sobrescrever o prompt do sistema para esta requisição específica,
     * substituindo o system prompt padrão configurado. O system prompt é
     * pré-pendido ao texto enviado via ACP.
     *
     * @param texto        texto da pergunta do usuário (não pode ser null ou em branco)
     * @param systemPrompt prompt do sistema a ser usado (não pode ser null ou em branco)
     * @param sessionId    identificador da sessão de chat (não pode ser null ou em branco)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se texto, systemPrompt ou sessionId forem inválidos
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO askWithSystemPrompt(String texto,
                                                  String systemPrompt,
                                                  String sessionId) {
        Objects.requireNonNull(texto, "Texto da pergunta não pode ser null");
        Objects.requireNonNull(systemPrompt, "System prompt não pode ser null");
        Objects.requireNonNull(sessionId, "ID da sessão não pode ser null");

        validateNotBlank(texto, "texto");
        validateNotBlank(systemPrompt, "systemPrompt");
        validateNotBlank(sessionId, "sessionId");

        LlmSessionDTO session = ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);

        String textoComSystemPrompt = systemPrompt + "\n\n" + texto;
        String resposta = call(textoComSystemPrompt, session.getSessionId(), null, null);

        return buildResponse(session, resposta);
    }

    /**
     * Realiza uma pergunta com skills e tools disponíveis para o modelo.
     * <p>
     * Envia skills (ferramentas de tipo SKILL) e tools para o modelo LLM,
     * permitindo invocação de ferramentas durante a conversa.
     *
     * @param texto     texto da pergunta do usuário (não pode ser null ou em branco)
     * @param sessionId identificador da sessão de chat (não pode ser null ou em branco)
     * @param skills    lista de skills (ferramentas disponíveis para o agente)
     * @param tools     lista de invocações de tool solicitadas
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se texto ou sessionId forem inválidos
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO askWithSkills(String texto,
                                            String sessionId,
                                            List<LlmToolDTO> skills,
                                            List<ToolInvocationDTO> tools) {
        Objects.requireNonNull(texto, "Texto da pergunta não pode ser null");
        Objects.requireNonNull(sessionId, "ID da sessão não pode ser null");

        validateNotBlank(texto, "texto");
        validateNotBlank(sessionId, "sessionId");

        LlmSessionDTO session = ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);

        List<LlmToolDTO> effectiveSkills = skills != null ? skills : Collections.emptyList();
        List<ToolInvocationDTO> effectiveTools = tools != null ? tools : Collections.emptyList();

        String resposta = call(texto, session.getSessionId(), effectiveSkills, effectiveTools);

        return buildResponse(session, resposta);
    }

    /**
     * Realiza uma pergunta usando um DTO de requisição.
     * <p>
     * Método principal que suporta todas as variações de requisição de chat.
     * Implementa <b>RN001</b> e <b>RN002</b> conforme configurado no DTO.
     *
     * @param dto DTO contendo a requisição de chat (não pode ser null)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se o DTO for inválido
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO ask(LlmChatRequestDTO dto) {
        return ask(dto, null);
    }

    /**
     * Realiza uma pergunta usando um DTO de requisição com sobrescrita de system prompt.
     * <p>
     * Permite sobrescrever o prompt do sistema informado no DTO. Se
     * {@code systemPromptOverride} for fornecido, terá precedência sobre o valor
     * contido no DTO.
     *
     * @param dto                 DTO contendo a requisição de chat (não pode ser null)
     * @param systemPromptOverride sobrescrita do prompt do sistema (opcional)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     * @throws ServiceException se o DTO for inválido
     */
    @Resilient(ResilienceProfile.LLM_SERVICE)
    public LlmChatResponseDTO ask(LlmChatRequestDTO dto, String systemPromptOverride) {
        Objects.requireNonNull(dto, "DTO de requisição não pode ser null");

        String texto = dto.getTexto();
        String sessionId = dto.getSessionId() != null ? dto.getSessionId() : DEFAULT_SESSION_ID;

        validateNotBlank(texto, "texto");
        validateNotBlank(sessionId, "sessionId");

        LlmSessionDTO session = ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);

        String effectiveSystemPrompt = systemPromptOverride != null
            ? systemPromptOverride
            : dto.getSystemPromptOverride();

        // Se há templateId, usar template do banco de dados
        if (dto.getTemplateId() != null && !dto.getTemplateId().isBlank()) {
            validateNotBlank(dto.getTemplateId(), "templateId");
            Map<String, Object> params = dto.getParametros() != null
                ? dto.getParametros()
                : Collections.emptyMap();
            String promptText = promptTemplateService.processTemplate(dto.getTemplateId(), params);
            String resposta = call(promptText, session.getSessionId(),
                dto.getSkills() != null ? dto.getSkills() : Collections.emptyList(),
                dto.getTools() != null ? dto.getTools() : Collections.emptyList());
            return buildResponse(session, resposta);
        }

        // Se há system prompt override, pré-pender ao texto
        if (effectiveSystemPrompt != null && !effectiveSystemPrompt.isBlank()) {
            String textoComSystemPrompt = effectiveSystemPrompt + "\n\n" + texto;
            String resposta = call(textoComSystemPrompt, session.getSessionId(),
                dto.getSkills() != null ? dto.getSkills() : Collections.emptyList(),
                dto.getTools() != null ? dto.getTools() : Collections.emptyList());
            return buildResponse(session, resposta);
        }

        // Pergunta simples com skills/tools opcionais
        String resposta = call(texto, session.getSessionId(),
            dto.getSkills() != null ? dto.getSkills() : Collections.emptyList(),
            dto.getTools() != null ? dto.getTools() : Collections.emptyList());
        return buildResponse(session, resposta);
    }

    // ========================================================================
    // Métodos privados auxiliares
    // ========================================================================

    /**
     * Garante que a sessão exista, criando-a automaticamente se necessário.
     * <p>
     * Implementa <b>RN001</b>: sessão criada automaticamente se não existir.
     *
     * @param sessionId identificador da sessão
     * @param usuarioId ID do usuário proprietário
     * @return DTO da sessão existente ou recém-criada
     */
    private LlmSessionDTO ensureSessionExists(String sessionId, String usuarioId) {
        return llmSessionService.findBySessionId(sessionId)
            .orElseGet(() -> llmSessionService.ensureSessionExists(sessionId, usuarioId));
    }

    /**
     * Constrói um {@link LlmChatResponseDTO} a partir da sessão e resposta bruta.
     *
     * @param session  sessão associada à requisição
     * @param resposta resposta bruta do modelo LLM
     * @return DTO de resposta formatado
     */
    private LlmChatResponseDTO buildResponse(LlmSessionDTO session, String resposta) {
        return LlmChatResponseDTO.builder()
            .resposta(formatResponse(resposta))
            .sessionId(session.getSessionId())
            .agenteId(session.getAgenteId())
            .tempoExecucao(Instant.now().toEpochMilli())
            .build();
    }

    /**
     * Formata a resposta conforme a finalidade (RN002).
     * <p>
     * Se a resposta for um JSON válido (objeto ou array), retorna como está.
     * Caso contrário, retorna como texto simples.
     *
     * @param resposta resposta bruta do modelo
     * @return resposta formatada
     */
    private String formatResponse(String resposta) {
        if (resposta == null || resposta.isBlank()) {
            return resposta;
        }

        String trimmed = resposta.trim();
        boolean isJson = (trimmed.startsWith("{") && trimmed.endsWith("}"))
            || (trimmed.startsWith("[") && trimmed.endsWith("]"));

        if (isJson) {
            try {
                GSON.fromJson(trimmed, Object.class);
                return trimmed;
            } catch (JsonSyntaxException e) {
                log.debug("Resposta parece ser JSON mas não é válida: {}", e.getMessage());
                return resposta;
            }
        }

        return resposta;
    }

    /**
     * Valida que um campo obrigatório não esteja em branco.
     *
     * @param valor valor a ser validado
     * @param campo nome do campo para mensagem de erro
     * @throws ServiceException se o valor for null ou em branco
     */
    private void validateNotBlank(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ServiceException(
                "llm.chat.validation.campo.obrigatorio",
                String.format("O campo '%s' é obrigatório e não pode estar em branco", campo));
        }
    }

    /**
     * Envia uma requisição de chat via ACP e retorna o texto da resposta.
     * <p>
     * Constrói um {@link AcpChatRequest} a partir do texto, sessionId, skills e
     * tools informados, delegando o envio ao {@link AcpClient#send(AcpChatRequest)}.
     *
     * @param texto   texto da mensagem a ser enviada
     * @param sessionId identificador da sessão de chat
     * @param skills  lista de skills (pode ser null)
     * @param tools   lista de tools (pode ser null)
     * @return texto da resposta gerada pelo agente ACP
     */
    private String call(String texto, String sessionId,
                        List<LlmToolDTO> skills, List<ToolInvocationDTO> tools) {

        ensureSessionActive(sessionId);

        AcpChatRequest request = AcpChatRequest.builder()
            .texto(texto)
            .sessionId(sessionId)
            .skills(skills != null
                ? skills.stream().map(LlmToolDTO::getId).collect(Collectors.toList())
                : Collections.emptyList())
            .tools(tools != null
                ? tools.stream().map(ToolInvocationDTO::getNome).collect(Collectors.toList())
                : Collections.emptyList())
            .build();

        AcpChatResponse response = acpClient.send(request);
        return response.getResposta();
    }

    /**
     * Envia uma requisição de chat com skills e tools via ACP e retorna o texto da resposta.
     * <p>
     * Delegpara para {@link #call(String, String, List, List)}.
     *
     * @param texto   texto da mensagem a ser enviada
     * @param sessionId identificador da sessão de chat
     * @param skills  lista de skills (pode ser null)
     * @param tools   lista de tools (pode ser null)
     * @return texto da resposta gerada pelo agente ACP
     */
    private String callWithSkills(String texto, String sessionId,
                                  List<LlmToolDTO> skills, List<ToolInvocationDTO> tools) {

        return call(texto, sessionId, skills, tools);
    }

    /**
     * Garante que a sessão esteja ativa, criando-a se necessário.
     *
     * @param sessionId identificador da sessão
     */
    private void ensureSessionActive(String sessionId) {
        if (!llmSessionService.isSessionActive(sessionId)) {
            llmSessionService.ensureSessionExists(sessionId, DEFAULT_USUARIO_ID);
        }
    }
}
