package com.ia.core.llm.view.agente;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do manager de Agentes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class AgenteManagerConfig extends DefaultBaseManagerConfig<AgenteDTO> {

  /**
   * @param useCase caso de uso de Agentes
   */
  public AgenteManagerConfig(AgenteUseCase useCase) {
    super(useCase);
  }
}
