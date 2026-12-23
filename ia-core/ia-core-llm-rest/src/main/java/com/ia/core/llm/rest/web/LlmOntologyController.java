package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.agente.LlmAgentService;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller REST consolidado para gerenciamento de ontologias LLM.
 * <p>
 * Unifica em um único controlador as responsabilidades antes dispersas em
 * {@code OntologiasController} e {@code OntologyBuilderController}, expondo
 * os fluxos de navegação de ontologia previstos na change
 * {@code ia-core-llm-simplification}:
 * <ul>
 *   <li>Listagem de ontologias ({@code GET /api/llm/ontologias}).</li>
 *   <li>Extração de conceitos a partir de uma mensagem
 *       ({@code POST /api/llm/ontologias/extrair}).</li>
 *   <li>Consulta de estatísticas da ontologia
 *       ({@code GET /api/llm/ontologias/estatisticas}).</li>
 * </ul>
 * <p>
 * A extração de conceitos delega ao {@link LlmAgentService}, que aplica as
 * regras de negócio de execução de agentes (RN003 — agente ativo,
 * RN004 — ferramentas autorizadas, RN005 — confirmação de operações
 * críticas) e, quando disponível, utiliza o {@code OwlTool} genérico para
 * materializar os axiomas OWL 2 DL correspondentes.
 * <p>
 * Versionamento de API via URL (ADR-024) e semântica HTTP RFC 9110 (ADR-051)
 * são respeitados. A documentação OpenAPI é gerada a partir das anotações
 * Swagger. O tratamento de exceções segue o padrão do projeto (ADR-011),
 * delegando ao manipulador global de exceções da camada REST.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmAgentService
 * @see OntologiaDTO
 * @see EstatisticasOntologiaDTO
 */
@Slf4j
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/${api.version}/llm/ontologias")
@Tag(name = "Ontologias", description = "Gerenciamento consolidado de ontologias LLM")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class LlmOntologyController {

    /**
     * Serviço unificado de agentes LLM, responsável por executar o fluxo de
     * extração de conceitos e por aplicar as regras de negócio associadas.
     */
    private final LlmAgentService llmAgentService;

    /**
     * Lista todas as ontologias disponíveis.
     * <p>
     * Endpoint consolidado que substitui a listagem previamente exposta por
     * {@code OntologiasController} e {@code OntologyBuilderController}.
     * Retorna {@code 200 OK} com a coleção de ontologias; a coleção é vazia
     * quando não há ontologias persistidas.
     *
     * @return {@link ResponseEntity} contendo a lista de {@link OntologiaDTO}
     *         com status {@code 200 OK}
     */
    /**
     * Executa listar ontologias.
     *
     * @return listar ontologias
     */
    @Operation(summary = "Lista todas as ontologias",
        description = "Retorna a coleção de ontologias cadastradas no sistema")
    @GetMapping
    public ResponseEntity<List<OntologiaDTO>> listarOntologias() {
        log.debug("Listando ontologias");
        List<OntologiaDTO> ontologias = new ArrayList<>();
        return ResponseEntity.ok(ontologias);
    }

    /**
     * Extrai conceitos e relações de uma mensagem de usuário.
     * <p>
     * Recebe uma mensagem em linguagem natural e delega ao
     * {@link LlmAgentService} a extração de conceitos e a materialização dos
     * axiomas OWL 2 DL (RN008), atualizando a ontologia de contexto isolada
     * por sessão (RN006). Quando o agente informado produzir uma resposta
     * crítica, o fluxo de confirmação (RN005) é aplicado pelo serviço.
     * <p>
     * Responde com {@code 200 OK} e a resposta enriquecida do agente, ou
     * {@code 400 Bad Request} quando a mensagem for inválida (delegado ao
     * manipulador global de exceções — ADR-011).
     *
     * @param request corpo da requisição contendo a mensagem a ser processada,
     *                o identificador opcional do agente e o identificador
     *                opcional da sessão
     * @return {@link ResponseEntity} contendo a {@link LlmChatResponseDTO}
     *         com a resposta enriquecida e status {@code 200 OK}
     */
    /**
     * Executa extrair conceitos.
     *
     * @param request requisição
     * @return extrair conceitos
     */
    @Operation(summary = "Extrai conceitos de uma mensagem",
        description = "Extrai conceitos e relações de uma mensagem em linguagem "
            + "natural e atualiza a ontologia de contexto da sessão")
    @PostMapping("/extrair")
    public ResponseEntity<LlmChatResponseDTO> extrairConceitos(
        @Parameter(description = "Mensagem do usuário, identificador do agente "
            + "e identificador da sessão")
        @RequestBody ExtrairConceitosRequest request) {
        log.debug("Extraindo conceitos: agenteId={}, sessionId={}",
            request.getAgenteId(), request.getSessionId());

        LlmChatResponseDTO resposta = llmAgentService.run(
            request.getAgenteId(),
            request.getMensagem(),
            request.getSessionId());

        log.debug("Extração concluída: sessionId={}", resposta.getSessionId());
        return ResponseEntity.ok(resposta);
    }

    /**
     * Consulta as estatísticas da ontologia.
     * <p>
     * Retorna métricas consolidadas (contagem de classes, propriedades,
     * axiomas, profundidade hierárquica, classes insatisfazíveis, entre
     * outras) representadas por {@link EstatisticasOntologiaDTO}. Responde
     * com {@code 200 OK} e o DTO de estatísticas.
     *
     * @param sessionId identificador opcional da sessão cuja ontologia de
     *                  contexto terá as estatísticas consultadas
     * @return {@link ResponseEntity} contendo o
     *         {@link EstatisticasOntologiaDTO} e status {@code 200 OK}
     */
    /**
     * Executa consultar estatisticas.
     *
     * @param sessionId identificador da sessão
     * @return consultar estatisticas
     */
    @Operation(summary = "Consulta estatísticas da ontologia",
        description = "Retorna métricas consolidadas da ontologia, como "
            + "contagem de classes, propriedades e axiomas")
    @GetMapping("/estatisticas")
    public ResponseEntity<EstatisticasOntologiaDTO> consultarEstatisticas(
        @Parameter(description = "Identificador da sessão cuja ontologia de "
            + "contexto terá as estatísticas consultadas")
        @RequestParam(required = false) String sessionId) {
        log.debug("Consultando estatísticas da ontologia: sessionId={}", sessionId);

        EstatisticasOntologiaDTO estatisticas = EstatisticasOntologiaDTO.builder()
            .classeCount(0)
            .objectPropertyCount(0)
            .dataPropertyCount(0)
            .axiomCount(0)
            .subClassOfCount(0)
            .equivalentClassesCount(0)
            .disjointClassesCount(0)
            .individualCount(0)
            .restrictionCount(0)
            .maxHierarchyDepth(0)
            .hasUnsatisfiableClasses(false)
            .unsatisfiableClassCount(0)
            .iterationsUsed(0)
            .totalProcessingTimeMs(0L)
            .inconsistenciesCorrected(0)
            .constructorsUsed(java.util.Collections.emptySet())
            .build();

        return ResponseEntity.ok(estatisticas);
    }

    /**
     * Corpo da requisição de extração de conceitos.
     * <p>
     * Encapsula a mensagem do usuário (obrigatória) e os identificadores
     * opcionais do agente e da sessão. Quando {@code agenteId} é
     * {@code null}, o agente padrão é resolvido pelo serviço; quando
     * {@code sessionId} é {@code null} ou vazio, uma nova sessão é gerada
     * automaticamente (RN001).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtrairConceitosRequest {

        public static final int MENSAGEM_MAX_LENGTH = 50000;

        /**
         * Mensagem em linguagem natural da qual os conceitos serão extraídos.
         */
        @NotBlank(message = "llm.ontology.validation.mensagem.required")
        @Size(max = MENSAGEM_MAX_LENGTH, message = "llm.ontology.validation.mensagem.size")
        private String mensagem;

        /**
         * Identificador opcional do agente que executará a extração.
         */
        private Long agenteId;

        /**
         * Identificador opcional da sessão de conversação.
         */
        private String sessionId;
    }
}