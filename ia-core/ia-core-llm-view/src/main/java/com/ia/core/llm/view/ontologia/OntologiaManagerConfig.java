package com.ia.core.llm.view.ontologia;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do manager de ontologias.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class OntologiaManagerConfig extends DefaultBaseManagerConfig<OntologiaDTO> {

  /**
   * @param useCase caso de uso de ontologias
   */
  public OntologiaManagerConfig(OntologiaUseCase useCase) {
    super(useCase);
  }
}
