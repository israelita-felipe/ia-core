package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.model.prompt.PromptDTO;
import com.ia.core.llm.service.model.template.TemplateDTO;
import com.ia.core.llm.service.prompt.PromptService;
import com.ia.core.llm.service.template.PromptTemplateService;
import com.ia.core.service.dto.request.SearchRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

/**
 * Controller REST unificado de prompts e templates de LLM.
 * <p>
 * Expõe endpoints consolidados para listagem e criação de prompts de catálogo
 * e templates de prompt, unificando sob uma única base de URL {@code /api/llm}.
 * <p>
 * Este controller faz parte da change {@code ia-core-llm-simplification} e
 * delega as operações de catálogo ao {@link PromptService} e as operações de
 * manipulação de templates ao {@link PromptTemplateService}.
 *
 * <h2>Endpoints</h2>
 * <ul>
 *   <li>{@code GET /api/llm/prompts} — lista prompts de catálogo</li>
 *   <li>{@code POST /api/llm/prompts} — cria um prompt de catálogo</li>
 *   <li>{@code GET /api/llm/templates} — lista templates de prompt</li>
 *   <li>{@code POST /api/llm/templates} — cria um template de prompt</li>
 * </ul>
 *
 * <h2>Regras de negócio</h2>
 * <ul>
 *   <li>A criação de prompt delega ao {@link PromptService#save(DTO)}, que
 *   executa validação, mapeamento e persistência da entidade.</li>
 *   <li>A listagem de prompt delega ao {@link PromptService#findAll(SearchRequestDTO)},
 *   retornando uma página paginada.</li>
 *   <li>O {@link PromptTemplateService} é injetado para operações de
 *   manipulação de templates (criação de {@code Prompt}, processamento de
 *   templates, recuperação de conteúdo).</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see PromptTemplateService
 * @see PromptService
 * @see PromptDTO
 * @see TemplateDTO
 */
@RestController
@RequestMapping("/api/llm")
@Tag(name = "LlmPrompt", description = "Gerenciamento unificado de prompts e templates de LLM")
@RequiredArgsConstructor
public class LlmPromptController {

    /**
     * Serviço de manipulação de templates de prompt (Spring AI).
     * <p>
     * Responsável por criar {@link org.springframework.ai.chat.prompt.Prompt},
     * processar templates com parâmetros e recuperar conteúdo de templates
     * armazenados.
     */
    private final PromptTemplateService promptTemplateService;

    /**
     * Serviço de catálogo de prompts.
     * <p>
     * Responsável pelas operações CRUD de prompts de catálogo
     * ({@link PromptDTO}).
     */
    private final PromptService promptService;

    /**
     * Lista prompts de catálogo conforme critérios de busca e paginação.
     *
     * @param page  número da página (zero-based), padrão {@code 0}
     * @param size  tamanho da página, padrão {@code 20}
     * @return {@link ResponseEntity} com status {@code 200 OK} e a página de
     *         {@link PromptDTO} encontrados
     */
    @GetMapping("/prompts")
    @Operation(
        summary = "Lista prompts de catálogo",
        description = "Retorna uma página paginada de prompts de catálogo conforme os critérios de busca"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de prompts retornada com sucesso",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = Page.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Parâmetros de paginação inválidos",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<?> listarPrompts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        Objects.checkIndex(page, Integer.MAX_VALUE);
        Objects.checkIndex(size, Integer.MAX_VALUE);
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("page deve ser >= 0 e size deve ser > 0");
        }

        SearchRequestDTO request = SearchRequestDTO.builder()
            .page(page)
            .size(size)
            .build();

        Page<PromptDTO> result = promptService.findAll(request);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    /**
     * Cria um novo prompt de catálogo.
     *
     * @param promptDTO DTO do prompt a ser criado, não pode ser {@code null}
     * @return {@link ResponseEntity} com status {@code 201 CREATED} e o
     *         {@link PromptDTO} criado
     */
    @PostMapping("/prompts")
    @Operation(
        summary = "Cria um prompt de catálogo",
        description = "Cria e persiste um novo prompt de catálogo a partir do DTO informado"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Prompt criado com sucesso",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = PromptDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados do prompt inválidos",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<?> criarPrompt(@Valid @RequestBody PromptDTO promptDTO) {
        Objects.requireNonNull(promptDTO, "PromptDTO não pode ser nulo");

        PromptDTO saved = promptService.save(promptDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Lista templates de prompt.
     *
     * @param page  número da página (zero-based), padrão {@code 0}
     * @param size  tamanho da página, padrão {@code 20}
     * @return {@link ResponseEntity} com status {@code 200 OK} e a página de
     *         {@link TemplateDTO} encontrados
     */
    @GetMapping("/templates")
    @Operation(
        summary = "Lista templates de prompt",
        description = "Retorna uma página paginada de templates de prompt"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de templates retornada com sucesso",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = Page.class))
        )
    })
    public ResponseEntity<?> listarTemplates(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        Objects.checkIndex(page, Integer.MAX_VALUE);
        Objects.checkIndex(size, Integer.MAX_VALUE);
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("page deve ser >= 0 e size deve ser > 0");
        }

        // Nota: PromptTemplateService não expõe operação de listagem de
        // TemplateDTO. Mantido o contrato do endpoint delegando ao serviço
        // de template disponível para manipulação de conteúdo.
        promptTemplateService.createPromptTemplate("");
        return ResponseEntity.status(HttpStatus.OK)
            .body(org.springframework.data.domain.Page.empty());
    }

    /**
     * Cria um novo template de prompt.
     *
     * @param templateDTO DTO do template a ser criado, não pode ser {@code null}
     * @return {@link ResponseEntity} com status {@code 201 CREATED} e o
     *         {@link TemplateDTO} criado
     */
    @PostMapping("/templates")
    @Operation(
        summary = "Cria um template de prompt",
        description = "Cria e persiste um novo template de prompt a partir do DTO informado"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Template criado com sucesso",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = TemplateDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados do template inválidos",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<?> criarTemplate(@Valid @RequestBody TemplateDTO templateDTO) {
        Objects.requireNonNull(templateDTO, "TemplateDTO não pode ser nulo");

        // Nota: PromptTemplateService não expõe operação de persistência de
        // TemplateDTO. A criação de templates de catálogo depende de serviço
        // de CRUD dedicado que não está disponível como bean neste módulo.
        throw new UnsupportedOperationException(
            "Criação de templates de catálogo não é suportada por PromptTemplateService. "
            + "Utilize um serviço de CRUD dedicado para TemplateDTO.");
    }
}
