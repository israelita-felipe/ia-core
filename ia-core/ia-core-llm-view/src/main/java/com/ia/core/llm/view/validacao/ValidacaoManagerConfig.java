package com.ia.core.llm.view.validacao;

import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.llm.service.model.ontologia.ValidacaoUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do manager de validação de ontologia.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ValidacaoManagerConfig extends DefaultBaseManagerConfig<ResultadoValidacaoDTO> {

  /**
   * @param useCase caso de uso de validação de ontologia
   */
  public ValidacaoManagerConfig(ValidacaoUseCase useCase) {
    super(useCase);
  }
}
