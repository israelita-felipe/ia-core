package com.ia.core.llm.view.dialogo.page;

import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import com.ia.core.llm.view.dialogo.DialogoManager;
import com.ia.core.view.components.IViewModel;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

/**
 * ViewModel da página de diálogo LLM.
 * <p>
 * Mantém a sessão do diálogo e delega o envio ao {@link DialogoManager}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class DialogoPageViewModel implements IViewModel {

  private final DialogoManager manager;
  private final String sessionId = UUID.randomUUID().toString();
  private boolean readOnly;

  /**
   * @param manager gerenciador do fluxo de diálogo
   */
  public DialogoPageViewModel(DialogoManager manager) {
    this.manager = Objects.requireNonNull(manager, "manager não pode ser null");
  }

  /**
   * Envia uma mensagem no modo informado.
   *
   * @param texto texto do usuário
   * @param mode  modo do fluxo (nulo usa {@link FlowMode#DIALOGO})
   * @return resposta do diálogo
   */
  public DialogoResponseDTO enviar(String texto, FlowMode mode) {
    DialogoRequestDTO request = DialogoRequestDTO.builder()
        .texto(texto)
        .sessionId(sessionId)
        .flowMode(mode != null ? mode : FlowMode.DIALOGO)
        .build();
    return manager.dialogar(request);
  }

  /**
   * @return identificador da sessão de diálogo
   */
  public String getSessionId() {
    return sessionId;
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
