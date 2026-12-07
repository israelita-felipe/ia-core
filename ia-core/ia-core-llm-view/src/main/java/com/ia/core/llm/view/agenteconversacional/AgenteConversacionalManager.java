package com.ia.core.llm.view.agenteconversacional;

import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import org.springframework.stereotype.Component;

@Component
public class AgenteConversacionalManager extends DefaultBaseManager<LlmSessionDTO> {

  public AgenteConversacionalManager(AgenteConversacionalManagerConfig config) {
    super(config);
  }
}
