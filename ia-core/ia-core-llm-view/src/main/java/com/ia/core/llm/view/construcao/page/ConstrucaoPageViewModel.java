package com.ia.core.llm.view.construcao.page;

import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.view.construcao.ConstrucaoManager;
import com.ia.core.view.components.IViewModel;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * ViewModel da página de construção de ontologia (F3).
 * <p>
 * Mantém o job atual e delega ao {@link ConstrucaoManager}. O progresso mostra
 * status, axiomas e turnos; a ontologia de entendimento não é exibida.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ConstrucaoPageViewModel implements IViewModel {

  private final ConstrucaoManager manager;
  private String jobId;
  private String status;
  private ResultadoConstrucaoOntologiaDTO ultimoResultado;
  private boolean readOnly;

  /**
   * @param manager gerenciador do fluxo de construção
   */
  public ConstrucaoPageViewModel(ConstrucaoManager manager) {
    this.manager = Objects.requireNonNull(manager, "manager não pode ser null");
  }

  /**
   * Inicia um job de construção para o domínio informado.
   *
   * @param dominio domínio de conhecimento (opcional)
   * @return estado inicial do job
   */
  public ResultadoConstrucaoOntologiaDTO iniciar(String dominio) {
    RequisicaoConstrucaoOntologiaDTO requisicao = RequisicaoConstrucaoOntologiaDTO.builder()
        .domain(dominio)
        .build();
    atualizar(manager.iniciar(requisicao));
    return ultimoResultado;
  }

  /**
   * Envia uma mensagem ao job atual.
   *
   * @param mensagem mensagem do usuário
   * @return progresso após o turno, ou {@code null} se nenhum job foi iniciado
   */
  public ResultadoConstrucaoOntologiaDTO enviar(String mensagem) {
    if (jobId == null) {
      return null;
    }
    atualizar(manager.conversar(jobId, mensagem));
    return ultimoResultado;
  }

  /**
   * Consulta o progresso do job atual.
   *
   * @return progresso atual, ou {@code null} se nenhum job foi iniciado
   */
  public ResultadoConstrucaoOntologiaDTO atualizarProgresso() {
    if (jobId == null) {
      return null;
    }
    atualizar(manager.progresso(jobId));
    return ultimoResultado;
  }

  /**
   * Cancela o job atual.
   *
   * @return estado cancelado, ou {@code null} se nenhum job foi iniciado
   */
  public ResultadoConstrucaoOntologiaDTO cancelar() {
    if (jobId == null) {
      return null;
    }
    atualizar(manager.cancelar(jobId));
    return ultimoResultado;
  }

  private void atualizar(ResultadoConstrucaoOntologiaDTO resultado) {
    this.ultimoResultado = resultado;
    if (resultado != null) {
      this.jobId = resultado.getJobId();
      this.status = resultado.getStatus();
    }
  }

  /**
   * @return identificador do job atual
   */
  public String getJobId() {
    return jobId;
  }

  /**
   * @return status do job atual
   */
  public String getStatus() {
    return status;
  }

  /**
   * @return último resultado recebido
   */
  public ResultadoConstrucaoOntologiaDTO getUltimoResultado() {
    return ultimoResultado;
  }

  @Override
  public boolean isReadOnly() {
    return readOnly;
  }

  @Override
  public void setReadOnly(boolean readOnly) {
    this.readOnly = readOnly;
  }
}
