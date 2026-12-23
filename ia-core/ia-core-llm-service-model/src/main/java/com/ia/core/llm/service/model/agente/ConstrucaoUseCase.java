package com.ia.core.llm.service.model.agente;

import com.ia.core.service.usecase.CrudUseCase;

/**
 * Caso de uso do fluxo de construção de ontologia por diálogo na view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see RequisicaoConstrucaoOntologiaDTO
 * @see ResultadoConstrucaoOntologiaDTO
 */
public interface ConstrucaoUseCase extends CrudUseCase<ResultadoConstrucaoOntologiaDTO> {

  /**
   * Inicia um job de construção.
   *
   * @param requisicao parâmetros da construção
   * @return estado inicial do job
   */
  ResultadoConstrucaoOntologiaDTO iniciar(RequisicaoConstrucaoOntologiaDTO requisicao);

  /**
   * Envia uma mensagem ao job.
   *
   * @param jobId    identificador do job
   * @param mensagem mensagem do usuário
   * @return progresso após o turno
   */
  ResultadoConstrucaoOntologiaDTO conversar(String jobId, String mensagem);

  /**
   * Consulta o progresso do job.
   *
   * @param jobId identificador do job
   * @return progresso atual
   */
  ResultadoConstrucaoOntologiaDTO progresso(String jobId);

  /**
   * Obtém o resultado do job.
   *
   * @param jobId identificador do job
   * @return resultado consolidado
   */
  ResultadoConstrucaoOntologiaDTO resultado(String jobId);

  /**
   * Cancela o job.
   *
   * @param jobId identificador do job
   * @return estado cancelado
   */
  ResultadoConstrucaoOntologiaDTO cancelar(String jobId);
}
