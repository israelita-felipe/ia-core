package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.model.chat.ToolInvocationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * Controller REST unificado para chat com modelos LLM.
 * <p>
 * Expõe endpoints para diferentes modalidades de interação com o modelo de linguagem:
 * <ul>
 *   <li>Pergunta simples (texto direto)</li>
 *   <li>Pergunta com template de prompt do banco de dados</li>
 *   <li>Pergunta com system prompt sobrescrito</li>
 *   <li>Pergunta com skills e tools disponíveis</li>
 * </ul>
 * <p>
 * Todos os endpoints requerem autenticação via JWT (bearer token).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatService
 * @see LlmChatRequestDTO
 * @see LlmChatResponseDTO
 */
@RestController
@RequestMapping("/api/${api.version}/llm/chat")
@Tag(name = "LLM Chat", description = "Chat unificado com modelos de linguagem (LLM)")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
public class LlmChatController {

    private final LlmChatService llmChatService;

    /**
     * Realiza uma pergunta simples ao modelo LLM.
     * <p>
     * Envia o texto da pergunta diretamente para o modelo, mantendo o contexto
     * da sessão de chat informada.
     * <p>
     * Implementa a regra de negócio <b>RN001</b>: a sessão de chat é criada
     * automaticamente se não existir antes do processamento.
     *
     * @param request DTO contendo o texto da pergunta, sessionId e agenteId opcional
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/ask")
    @Operation(
        summary = "Pergunta simples ao LLM",
        description = "Envia uma pergunta em texto simples para o modelo LLM, mantendo o contexto da sessão"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (texto ou sessionId ausentes)"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento do LLM")
    })
    public ResponseEntity<LlmChatResponseDTO> ask(
            @Parameter(description = "Requisição de chat com texto da pergunta", required = true)
            @Valid @RequestBody LlmChatRequestDTO request) {

        log.debug("Recebida pergunta simples: sessionId={}, agenteId={}",
            request.getSessionId(), request.getAgenteId());

        LlmChatResponseDTO response = llmChatService.ask(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Realiza uma pergunta usando um template de prompt armazenado no banco de dados.
     * <p>
     * O template é processado com os parâmetros fornecidos antes de ser enviado ao modelo.
     * Permite reutilização de prompts complexos com variáveis dinâmicas.
     *
     * @param request DTO contendo templateId, parâmetros e sessionId
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/template")
    @Operation(
        summary = "Pergunta com template de prompt",
        description = "Processa um template de prompt do banco de dados com parâmetros dinâmicos e envia ao modelo"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (templateId ou sessionId ausentes)"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "404", description = "Template não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithTemplate(
            @Parameter(description = "Requisição com templateId, parâmetros e sessionId", required = true)
            @RequestBody LlmChatRequestDTO request) {

        log.debug("Recebida pergunta com template: templateId={}, sessionId={}",
            request.getTemplateId(), request.getSessionId());

        LlmChatResponseDTO response = llmChatService.ask(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Realiza uma pergunta com system prompt sobrescrito para esta requisição.
     * <p>
     * Permite definir um system prompt específico que substitui o padrão configurado,
     * útil para alterar o comportamento do modelo apenas para esta interação.
     *
     * @param request DTO contendo texto, systemPromptOverride e sessionId
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/system-prompt")
    @Operation(
        summary = "Pergunta com system prompt sobrescrito",
        description = "Envia uma pergunta com system prompt personalizado que sobrescreve o padrão da sessão"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (texto, systemPromptOverride ou sessionId ausentes)"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithSystemPrompt(
            @Parameter(description = "Requisição com texto, systemPromptOverride e sessionId", required = true)
            @RequestBody LlmChatRequestDTO request) {

        log.debug("Recebida pergunta com system prompt override: sessionId={}",
            request.getSessionId());

        LlmChatResponseDTO response = llmChatService.ask(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Realiza uma pergunta com skills (ferramentas) e tools disponíveis para o modelo.
     * <p>
     * Envia uma lista de skills (ferramentas do tipo SKILL) e/ou invocações de tool
     * solicitadas, permitindo que o modelo invoque ferramentas durante a resposta.
     *
     * @param request DTO contendo texto, sessionId, skills e tools
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/skills")
    @Operation(
        summary = "Pergunta com skills e tools",
        description = "Envia pergunta com lista de skills (ferramentas) e tools disponíveis para invocação pelo modelo"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (texto ou sessionId ausentes)"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento ou invocação de ferramentas")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithSkills(
            @Parameter(description = "Requisição com texto, sessionId, skills e tools", required = true)
            @RequestBody LlmChatRequestDTO request) {

        log.debug("Recebida pergunta com skills/tools: sessionId={}, skillsCount={}, toolsCount={}",
            request.getSessionId(),
            request.getSkills() != null ? request.getSkills().size() : 0,
            request.getTools() != null ? request.getTools().size() : 0);

        LlmChatResponseDTO response = llmChatService.ask(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint alternativo para pergunta simples usando parâmetros individuais.
     * <p>
     * Útil para clientes que preferem enviar parâmetros simples em vez de um DTO completo.
     *
     * @param texto     texto da pergunta do usuário (obrigatório)
     * @param sessionId identificador da sessão de chat (obrigatório)
     * @param agenteId  identificador do agente responsável (opcional)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/ask/simple")
    @Operation(
        summary = "Pergunta simples (parâmetros individuais)",
        description = "Endpoint alternativo para pergunta simples usando parâmetros de query/form em vez de DTO"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros obrigatórios ausentes"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<LlmChatResponseDTO> askSimple(
            @Parameter(description = "Texto da pergunta", required = true)
            @RequestParam String texto,

            @Parameter(description = "ID da sessão de chat", required = true)
            @RequestParam String sessionId,

            @Parameter(description = "ID do agente (opcional)")
            @RequestParam(required = false) Long agenteId) {

        log.debug("Recebida pergunta simples (parâmetros): sessionId={}, agenteId={}",
            sessionId, agenteId);

        LlmChatResponseDTO response = llmChatService.ask(texto, sessionId, agenteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint alternativo para pergunta com template usando parâmetros individuais.
     *
     * @param templateId identificador do template no banco de dados (obrigatório)
     * @param sessionId  identificador da sessão de chat (obrigatório)
     * @param params     parâmetros para o template (opcional, JSON)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/template/simple")
    @Operation(
        summary = "Pergunta com template (parâmetros individuais)",
        description = "Endpoint alternativo para template usando parâmetros de query/form"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros obrigatórios ausentes"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "404", description = "Template não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithTemplateSimple(
            @Parameter(description = "ID do template", required = true)
            @RequestParam String templateId,

            @Parameter(description = "ID da sessão de chat", required = true)
            @RequestParam String sessionId,

            @Parameter(description = "Parâmetros do template (JSON)", required = false)
            @RequestParam(required = false) Map<String, Object> params) {

        log.debug("Recebida pergunta com template (parâmetros): templateId={}, sessionId={}",
            templateId, sessionId);

        LlmChatResponseDTO response = llmChatService.askWithTemplate(templateId, params, sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint alternativo para pergunta com system prompt override usando parâmetros individuais.
     *
     * @param texto         texto da pergunta do usuário (obrigatório)
     * @param systemPrompt  system prompt a ser usado (obrigatório)
     * @param sessionId     identificador da sessão de chat (obrigatório)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/system-prompt/simple")
    @Operation(
        summary = "Pergunta com system prompt (parâmetros individuais)",
        description = "Endpoint alternativo para system prompt override usando parâmetros de query/form"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros obrigatórios ausentes"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithSystemPromptSimple(
            @Parameter(description = "Texto da pergunta", required = true)
            @RequestParam String texto,

            @Parameter(description = "System prompt a ser usado", required = true)
            @RequestParam String systemPrompt,

            @Parameter(description = "ID da sessão de chat", required = true)
            @RequestParam String sessionId) {

        log.debug("Recebida pergunta com system prompt (parâmetros): sessionId={}", sessionId);

        LlmChatResponseDTO response = llmChatService.askWithSystemPrompt(texto, systemPrompt, sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint alternativo para pergunta com skills/tools usando parâmetros individuais.
     *
     * @param texto     texto da pergunta do usuário (obrigatório)
     * @param sessionId identificador da sessão de chat (obrigatório)
     * @param skills    lista de skills disponíveis (opcional, JSON array)
     * @param tools     lista de tools solicitadas (opcional, JSON array)
     * @return resposta do modelo LLM encapsulada em {@link LlmChatResponseDTO}
     */
    @PostMapping("/skills/simple")
    @Operation(
        summary = "Pergunta com skills/tools (parâmetros individuais)",
        description = "Endpoint alternativo para skills/tools usando parâmetros de query/form"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso",
            content = @Content(schema = @Schema(implementation = LlmChatResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros obrigatórios ausentes"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento ou invocação de ferramentas")
    })
    public ResponseEntity<LlmChatResponseDTO> askWithSkillsSimple(
            @Parameter(description = "Texto da pergunta", required = true)
            @RequestParam String texto,

            @Parameter(description = "ID da sessão de chat", required = true)
            @RequestParam String sessionId,

            @Parameter(description = "Lista de skills (ferramentas)", required = false)
            @RequestParam(required = false) List<LlmToolDTO> skills,

            @Parameter(description = "Lista de invocações de tool", required = false)
            @RequestParam(required = false) List<ToolInvocationDTO> tools) {

        log.debug("Recebida pergunta com skills/tools (parâmetros): sessionId={}, skillsCount={}, toolsCount={}",
            sessionId,
            skills != null ? skills.size() : 0,
            tools != null ? tools.size() : 0);

        LlmChatResponseDTO response = llmChatService.askWithSkills(texto, sessionId, skills, tools);
        return ResponseEntity.ok(response);
    }
}