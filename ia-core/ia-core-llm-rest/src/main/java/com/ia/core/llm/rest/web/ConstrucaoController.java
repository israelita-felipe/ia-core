package com.ia.core.llm.rest.web;

import com.ia.core.llm.service.dialogo.ConstrucaoOntologiaService;
import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints do fluxo de construção de ontologia por diálogo (F3).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ConstrucaoOntologiaService
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/${api.version}/llm/construcao")
@Tag(name = "Construção de Ontologia", description = "Fluxo de construção de ontologia por diálogo")
public class ConstrucaoController {

  private final ConstrucaoOntologiaService construcaoOntologiaService;

  /**
   * Inicia um job de construção.
   *
   * @param requisicao parâmetros da construção
   * @return estado inicial do job
   */
  @PostMapping("/iniciar")
  @Operation(summary = "Inicia um job de construção de ontologia")
  public ResponseEntity<ResultadoConstrucaoOntologiaDTO> iniciar(
      @RequestBody RequisicaoConstrucaoOntologiaDTO requisicao) {
    return ResponseEntity.ok(construcaoOntologiaService.iniciar(requisicao));
  }

  /**
   * Envia uma mensagem ao job de construção.
   *
   * @param jobId    identificador do job
   * @param mensagem mensagem do usuário
   * @return progresso após o turno
   */
  @PostMapping("/{jobId}/mensagem")
  @Operation(summary = "Envia uma mensagem ao job de construção")
  public ResponseEntity<ResultadoConstrucaoOntologiaDTO> conversar(
      @PathVariable String jobId, @RequestParam String mensagem) {
    return ResponseEntity.ok(construcaoOntologiaService.conversar(jobId, mensagem));
  }

  /**
   * Consulta o progresso do job.
   *
   * @param jobId identificador do job
   * @return progresso atual
   */
  @GetMapping("/{jobId}/progresso")
  @Operation(summary = "Consulta o progresso do job de construção")
  public ResponseEntity<ResultadoConstrucaoOntologiaDTO> progresso(@PathVariable String jobId) {
    return ResponseEntity.ok(construcaoOntologiaService.obterProgresso(jobId));
  }

  /**
   * Obtém o resultado consolidado do job.
   *
   * @param jobId identificador do job
   * @return resultado com a ontologia produto
   */
  @GetMapping("/{jobId}/resultado")
  @Operation(summary = "Obtém o resultado do job de construção")
  public ResponseEntity<ResultadoConstrucaoOntologiaDTO> resultado(@PathVariable String jobId) {
    return ResponseEntity.ok(construcaoOntologiaService.obterResultado(jobId));
  }

  /**
   * Cancela o job.
   *
   * @param jobId identificador do job
   * @return estado cancelado
   */
  @PostMapping("/{jobId}/cancelar")
  @Operation(summary = "Cancela o job de construção")
  public ResponseEntity<ResultadoConstrucaoOntologiaDTO> cancelar(@PathVariable String jobId) {
    return ResponseEntity.ok(construcaoOntologiaService.cancelar(jobId));
  }
}
