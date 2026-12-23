package com.ia.core.llm.view.validacao.page;

import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.llm.view.validacao.ValidacaoManager;
import com.ia.core.view.components.IViewModel;
/**
 * ViewModel para ValidacaoPageView.
 * <p>
 * Segue o padrão ADR-008 MVVM com separação View-ViewModel.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ValidacaoPageViewModel implements IViewModel {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ValidacaoPageViewModel.class);


  private final ValidacaoManager manager;
  private ResultadoValidacaoDTO resultadoAtual;

  public ValidacaoPageViewModel(ValidacaoManager manager) {
    this.manager = manager;
  }

  /**
   * Valida a ontologia atual.
   */
  public void validarOntologia() {
    // Na implementação completa, chamaria o serviço de validação
  }

  /**
   * @return último resultado da validação
   */
  public ResultadoValidacaoDTO getResultadoAtual() {
    return resultadoAtual;
  }

  @Override
  public boolean isReadOnly() {
    return true;
  }

  @Override
  public void setReadOnly(boolean readOnly) {
    // Validação é sempre read-only
  }
}
