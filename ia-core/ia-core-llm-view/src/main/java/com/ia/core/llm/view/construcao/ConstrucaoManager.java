package com.ia.core.llm.view.construcao;

import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ConstrucaoUseCase;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import org.springframework.stereotype.Component;

/**
 * Gerenciador do fluxo de construção de ontologia na view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ConstrucaoUseCase
 */
@Component
public class ConstrucaoManager extends DefaultBaseManager<ResultadoConstrucaoOntologiaDTO> {

  /**
   * @param config configuração do gerenciador
   */
  public ConstrucaoManager(ConstrucaoManagerConfig config) {
    super(config);
  }

  /**
   * Inicia um job de construção.
   *
   * @param requisicao parâmetros da construção
   * @return estado inicial do job
   */
  public ResultadoConstrucaoOntologiaDTO iniciar(RequisicaoConstrucaoOntologiaDTO requisicao) {
    return getUseCase().iniciar(requisicao);
  }

  /**
   * Envia uma mensagem ao job.
   *
   * @param jobId    identificador do job
   * @param mensagem mensagem do usuário
   * @return progresso após o turno
   */
  public ResultadoConstrucaoOntologiaDTO conversar(String jobId, String mensagem) {
    return getUseCase().conversar(jobId, mensagem);
  }

  /**
   * Consulta o progresso do job.
   *
   * @param jobId identificador do job
   * @return progresso atual
   */
  public ResultadoConstrucaoOntologiaDTO progresso(String jobId) {
    return getUseCase().progresso(jobId);
  }

  /**
   * Obtém o resultado do job.
   *
   * @param jobId identificador do job
   * @return resultado consolidado
   */
  public ResultadoConstrucaoOntologiaDTO resultado(String jobId) {
    return getUseCase().resultado(jobId);
  }

  /**
   * Cancela o job.
   *
   * @param jobId identificador do job
   * @return estado cancelado
   */
  public ResultadoConstrucaoOntologiaDTO cancelar(String jobId) {
    return getUseCase().cancelar(jobId);
  }

  /**
   * @return caso de uso de construção
   */
  @Override
  public ConstrucaoUseCase getUseCase() {
    return (ConstrucaoUseCase) super.getUseCase();
  }
}
