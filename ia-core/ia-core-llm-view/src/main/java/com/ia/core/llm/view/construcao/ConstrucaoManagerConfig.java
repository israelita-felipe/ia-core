package com.ia.core.llm.view.construcao;

import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ConstrucaoUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

/**
 * Configuração do manager de construção.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ConstrucaoManagerConfig extends DefaultBaseManagerConfig<ResultadoConstrucaoOntologiaDTO> {

  /**
   * @param useCase caso de uso de construção
   */
  public ConstrucaoManagerConfig(ConstrucaoUseCase useCase) {
    super(useCase);
  }
}
