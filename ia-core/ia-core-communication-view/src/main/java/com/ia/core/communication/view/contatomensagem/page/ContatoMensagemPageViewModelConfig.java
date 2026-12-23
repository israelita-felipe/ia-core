package com.ia.core.communication.view.contatomensagem.page;

import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemManager;
import com.ia.core.communication.view.contatomensagem.form.ContatoMensagemFormViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.PageViewModelConfig;
import com.ia.core.view.manager.DefaultBaseManager;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Component;

/**
 * Configuração do ViewModel para a página de ContatoMensagem.
 * <p>
 * Responsável por fornecer as dependências necessárias para o ViewModel da página,
 * incluindo o ContatoMensagemManager e configuração do formulário.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@UIScope
@Component
public class ContatoMensagemPageViewModelConfig
  extends PageViewModelConfig<ContatoMensagemDTO> {

  private final ContatoMensagemManager contatoMensagemManager;

  public ContatoMensagemPageViewModelConfig(DefaultBaseManager<ContatoMensagemDTO> service,
                                            ContatoMensagemManager contatoMensagemManager) {
    super(service);
    this.contatoMensagemManager = contatoMensagemManager;
  }

  @Override
  protected FormViewModelConfig<ContatoMensagemDTO> createFormViewModelConfig(boolean readOnly) {
    return new ContatoMensagemFormViewModelConfig(readOnly, contatoMensagemManager);
  }

  /**
   * @return contato mensagem gerenciador
   */
  public ContatoMensagemManager getContatoMensagemManager() {
    return contatoMensagemManager;
  }
}
