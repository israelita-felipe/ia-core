package com.ia.core.llm.view.agente;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.view.manager.DefaultBaseManager;
/**
 * Manager Feign para CRUD de agentes.
 * <p>
 * Implementa o padrão dual hosting do ia-core, permitindo acesso remoto
 * ao serviço de agentes através de REST.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AgenteManager
  extends DefaultBaseManager<AgenteDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AgenteManager.class);


  public AgenteManager(AgenteManagerConfig config) {
    super(config);
  }
}
