package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.dialogo.DialogoService;
import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint do fluxo de diálogo LLM.
 * <p>
 * Expõe o {@link DialogoService} (F1) e servirá de entrada para os fluxos de
 * entendimento e construção.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoService
 * @see DialogoRequestDTO
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/${api.version}/llm/dialogo")
@Tag(name = "Diálogo LLM", description = "Fluxo de diálogo com o agente LLM")
public class DialogoController {

  private final DialogoService dialogoService;

  /**
   * Executa um turno de diálogo.
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   */
  @PostMapping
  @Operation(summary = "Executa um turno de diálogo",
      description = "Envia uma mensagem ao agente no modo indicado e retorna a resposta")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Resposta gerada com sucesso"),
      @ApiResponse(responseCode = "400", description = "Requisição inválida"),
      @ApiResponse(responseCode = "401", description = "Não autenticado"),
      @ApiResponse(responseCode = "500", description = "Erro no processamento do LLM")
  })
  public ResponseEntity<DialogoResponseDTO> dialogar(
      @Valid @RequestBody DialogoRequestDTO request) {
    log.debug("Recebido diálogo: sessionId={}, flowMode={}",
        request.getSessionId(), request.getFlowMode());
    return ResponseEntity.ok(dialogoService.dialogar(request));
  }
}
