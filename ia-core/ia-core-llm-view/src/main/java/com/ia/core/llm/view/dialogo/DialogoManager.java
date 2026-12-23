package com.ia.core.llm.view.dialogo;

import com.ia.core.llm.service.model.dialogo.DialogoRequestDTO;
import com.ia.core.llm.service.model.dialogo.DialogoUseCase;
import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import org.springframework.stereotype.Component;

/**
 * Gerenciador do fluxo de diálogo LLM na view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoUseCase
 */
@Component
public class DialogoManager extends DefaultBaseManager<DialogoResponseDTO> {

  /**
   * @param config configuração do gerenciador
   */
  public DialogoManager(DialogoManagerConfig config) {
    super(config);
  }

  /**
   * Executa um turno de diálogo.
   *
   * @param request requisição do diálogo
   * @return resposta do diálogo
   */
  public DialogoResponseDTO dialogar(DialogoRequestDTO request) {
    return getUseCase().dialogar(request);
  }

  /**
   * @return caso de uso de diálogo
   */
  @Override
  public DialogoUseCase getUseCase() {
    return (DialogoUseCase) super.getUseCase();
  }
}
