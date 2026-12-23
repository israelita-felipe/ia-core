package com.ia.core.llm.view.construcao;

import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.view.client.DefaultBaseClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Cliente Feign do fluxo de construção de ontologia (F3).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ConstrucaoManager
 */
@FeignClient(name = ConstrucaoClient.NOME, url = ConstrucaoClient.URL)
public interface ConstrucaoClient extends DefaultBaseClient<ResultadoConstrucaoOntologiaDTO> {

  /**
   * Nome do cliente Feign.
   */
  String NOME = "construcao";

  /**
   * URL base da API de construção.
   */
  String URL = "${feign.host}/api/${api.version}/llm/construcao";

  /**
   * Inicia um job de construção.
   *
   * @param requisicao parâmetros da construção
   * @return estado inicial do job
   */
  @PostMapping("/iniciar")
  ResultadoConstrucaoOntologiaDTO iniciar(@RequestBody RequisicaoConstrucaoOntologiaDTO requisicao);

  /**
   * Envia uma mensagem ao job.
   *
   * @param jobId    identificador do job
   * @param mensagem mensagem do usuário
   * @return progresso após o turno
   */
  @PostMapping("/{jobId}/mensagem")
  ResultadoConstrucaoOntologiaDTO conversar(@PathVariable("jobId") String jobId,
                                            @RequestParam("mensagem") String mensagem);

  /**
   * Consulta o progresso do job.
   *
   * @param jobId identificador do job
   * @return progresso atual
   */
  @GetMapping("/{jobId}/progresso")
  ResultadoConstrucaoOntologiaDTO progresso(@PathVariable("jobId") String jobId);

  /**
   * Obtém o resultado do job.
   *
   * @param jobId identificador do job
   * @return resultado consolidado
   */
  @GetMapping("/{jobId}/resultado")
  ResultadoConstrucaoOntologiaDTO resultado(@PathVariable("jobId") String jobId);

  /**
   * Cancela o job.
   *
   * @param jobId identificador do job
   * @return estado cancelado
   */
  @PostMapping("/{jobId}/cancelar")
  ResultadoConstrucaoOntologiaDTO cancelar(@PathVariable("jobId") String jobId);
}
