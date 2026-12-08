package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RespostaAgenteDTO;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.template.TemplateService;
import com.ia.core.llm.service.tool.owl.OwlTool;
import com.ia.core.llm.model.tool.OwlToolType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Serviço para agente conversacional guiado por ontologia.
 * <p>
 * Implementa agente conversacional que:
 * - Extrai conceitos da mensagem do usuário
 * - Atualiza ontologia de contexto dinamicamente usando tools OWL
 * - Constrói prompt enriquecido com contexto da ontologia
 * - Usa templates do banco para prompts
 * <p>
 * Utiliza {@link LlmChatService} para comunicação com o modelo LLM,
 * substituindo o legado {@code ChatService}.
 * <p>
 * Delega persistência de sessão para {@link LlmSessionService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmChatService
 * @see LlmChatRequestDTO
 * @see LlmChatResponseDTO
 * @see LlmToolDTO
 */
@Service
@RequiredArgsConstructor
public class ConversationalAgentService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ConversationalAgentService.class);

    private final LlmChatService llmChatService;
    private final LlmSessionService llmSessionService;
    private final TemplateService templateService;
    private final OwlTool owlTool;

    public LlmSessionDTO createSession(String userId, String dominio) {
        String sessionId = java.util.UUID.randomUUID().toString();
        log.debug("Criando sessão conversacional: sessionId={}, userId={}, dominio={}",
            sessionId, userId, dominio);

        return llmSessionService.createOntologySession(sessionId, userId, dominio);
    }

    public RespostaAgenteDTO processMessage(String sessionId, String mensagem) {
        log.debug("Processando mensagem: sessionId={}", sessionId);

        Optional<LlmSessionDTO> optionalContext = llmSessionService.findOntologySession(sessionId);
        if (optionalContext.isEmpty()) {
            throw new IllegalArgumentException("Sessão não encontrada: " + sessionId);
        }

        LlmSessionDTO contexto = optionalContext.get();

        String enrichedPrompt = buildEnrichedPrompt(contexto, mensagem);

        LlmChatRequestDTO request = LlmChatRequestDTO.builder()
            .texto(enrichedPrompt)
            .sessionId(contexto.getSessionId())
            .systemPromptOverride(buildSystemPrompt(contexto.getDominio()))
            .skills(convertOwlToolsToLlmToolDTOs(owlTool))
            .build();

        LlmChatResponseDTO responseDto = llmChatService.ask(request);
        String response = responseDto.getResposta();

        // Atualiza última atividade via service
        contexto.setUltimaAtividade(OffsetDateTime.now());
        llmSessionService.updateOntologyFromDTO(sessionId, toOntologiaDTO(contexto));

        return RespostaAgenteDTO.builder()
            .agentResponse(response)
            .ontologyStatus(EstatisticasOntologiaDTO.builder()
                .classeCount(contexto.getTotalAxiomasExtraidos() / 2)
                .axiomCount(contexto.getTotalAxiomasExtraidos())
                .build())
            .build();
    }

    /**
     * Converte uma {@link OwlTool} para {@link LlmToolDTO},
     * permitindo que a tool OWL seja passada como skill para o {@link LlmChatService}.
     *
     * @param tool tool OWL (pode ser null)
     * @return lista de {@link LlmToolDTO} correspondente, nunca null
     */
    private List<LlmToolDTO> convertOwlToolsToLlmToolDTOs(OwlTool tool) {
        if (tool == null) {
            return List.of();
        }
        return List.of(LlmToolDTO.builder()
            .id(tool.getClass().getSimpleName())
            .nome(tool.getClass().getSimpleName())
            .descricao("Tool OWL 2 DL genérica - " + tool.getTipo())
            .tipo("owl-tool")
            .parametros(Map.of("tipo", tool.getTipo() != null ? tool.getTipo().name() : "unknown"))
            .build());
    }

    private String buildEnrichedPrompt(LlmSessionDTO contexto, String mensagem) {
        try {
            return templateService.loadById("conversational-context-enrichment")
                .map(template -> templateService.processTemplate(
                template,
                Map.of(
                    "domain", contexto.getDominio(),
                    "ontologyContent", getOntologyContent(contexto),
                    "userMessage", mensagem,
                    "historySize", 0
                )
            )).orElseGet(() -> buildDefaultEnrichedPrompt(contexto, mensagem));
        } catch (Exception e) {
            log.warn("Não foi possível obter template do banco, usando prompt padrão: {}", e.getMessage());
            return buildDefaultEnrichedPrompt(contexto, mensagem);
        }
    }

    private String buildDefaultEnrichedPrompt(LlmSessionDTO contexto, String mensagem) {
        StringBuilder sb = new StringBuilder();
        sb.append("Contexto da ontologia atual:\n");
        sb.append(getOntologyContent(contexto));
        sb.append("\n\n");
        sb.append("Mensagem do usuário: ").append(mensagem);
        sb.append("\n\n");
        sb.append("Use as tools OWL disponíveis para extrair conceitos e relações da mensagem ");
        sb.append("e adicioná-los à ontologia de contexto.");
        return sb.toString();
    }

    private String getOntologyContent(LlmSessionDTO contexto) {
        if (contexto.getContextoOntologia() == null) {
            return "Ontologia vazia.";
        }
        return contexto.getContextoOntologia();
    }

    private String buildSystemPrompt(String dominio) {
        try {
            return templateService.loadById("conversational-system")
                .map(template -> templateService.processTemplate(
                    template,
                    Map.of("domain", dominio)
                ))
                .orElseGet(() -> {
                    log.warn("Template 'conversational-system' não encontrado, usando prompt padrão");
                    return String.format("""
                        Você é um especialista em ontologias OWL 2 DL no domínio de %s.

                        Sua tarefa é:
                        1. Analisar a mensagem do usuário
                        """, dominio);
                });
        } catch (Exception e) {
            log.warn("Não foi possível obter template system, usando prompt padrão: {}", e.getMessage());
            return String.format("""
                Você é um especialista em ontologias OWL 2 DL no domínio de %s.

                Sua tarefa é:
                1. Analisar a mensagem do usuário
                2. Extrair conceitos e relações relevantes
                3. Usar as tools OWL disponíveis para adicionar axiomas à ontologia
                4. Responder ao usuário de forma clara e concisa

                Use as tools OWL disponíveis para criar:
                - Classes (SubClassOfTool, OwlClassCreatorTool)
                - Propriedades (ObjectPropertyDomainTool, DataPropertyDomainTool, etc.)
                - Axiomas de classe e restrições

                Garanta que a ontologia permaneça consistente após cada modificação.
                """, dominio);
        }
    }

    /**
     * Converte LlmSessionDTO para OntologiaDTO.
     */
    private OntologiaDTO toOntologiaDTO(LlmSessionDTO session) {
        return OntologiaDTO.builder()
            .conteudo(session.getContextoOntologia())
            .formato(com.ia.core.llm.model.ontologia.OntologyFormat.MANCHESTER)
            .iri("http://example.com/ontologia/" + session.getSessionId())
            .prefixo("ctx")
            .namespace("http://example.com/ontologia/" + session.getSessionId() + "#")
            .versao("1.0")
            .consistente(session.getOntologiaConsistente())
            .dataCriacao(LocalDateTime.now())
            .ultimaModificacao(LocalDateTime.now())
            .build();
    }

    public void endSession(String sessionId) {
        log.debug("Encerrando sessão: sessionId={}", sessionId);
        llmSessionService.endSession(sessionId);
    }
}
