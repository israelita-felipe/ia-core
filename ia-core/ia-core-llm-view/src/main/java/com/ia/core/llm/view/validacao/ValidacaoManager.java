package com.ia.core.llm.view.validacao;

import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import org.springframework.stereotype.Component;

/**
 * Gerenciador da view de validação de ontologia.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ValidacaoManager extends DefaultBaseManager<ResultadoValidacaoDTO> {

  public ValidacaoManager(ValidacaoManagerConfig config) {
    super(config);
  }
}
