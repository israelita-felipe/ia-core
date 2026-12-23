package com.ia.core.llm.view.dialogo;

import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.DialogoUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do manager de diálogo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class DialogoManagerConfig extends DefaultBaseManagerConfig<DialogoResponseDTO> {

  /**
   * @param useCase caso de uso de diálogo
   */
  public DialogoManagerConfig(DialogoUseCase useCase) {
    super(useCase);
  }
}
