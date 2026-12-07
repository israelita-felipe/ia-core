package com.ia.core.llm.view.agenteconversacional.dialog;

import com.ia.core.llm.service.model.agente.RespostaAgenteDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.view.agenteconversacional.AgenteConversacionalManager;
import com.ia.core.view.components.IViewModel;
/**
 * ViewModel para ChatOntologiaDialog.
 * <p>
 * Segue o padrão ADR-008 MVVM com separação View-ViewModel.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ChatOntologiaDialogViewModel implements IViewModel {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChatOntologiaDialogViewModel.class);


  private final AgenteConversacionalManager manager;
  private LlmSessionDTO contextoAtual;
  private RespostaAgenteDTO ultimaResposta;

  public ChatOntologiaDialogViewModel(AgenteConversacionalManager manager) {
    this.manager = manager;
  }

  public void criarNovaSessao(String userId, String dominio) {
    // Na implementação completa, chamaria o serviço REST
  }

  public void enviarMensagem(String mensagem) {
    // Na implementação completa, chamaria o serviço REST
  }

  public LlmSessionDTO getContextoAtual() {
    return contextoAtual;
  }

  public RespostaAgenteDTO getUltimaResposta() {
    return ultimaResposta;
  }

  @Override
  public boolean isReadOnly() {
    return false;
  }

  @Override
  public void setReadOnly(boolean readOnly) {
    // Implementação opcional
  }
}
