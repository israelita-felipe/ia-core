package com.ia.core.llm.view.agenteconversacional;

import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import org.springframework.stereotype.Component;

@Component
public class AgenteConversacionalManagerConfig extends DefaultBaseManagerConfig<LlmSessionDTO> {

  public AgenteConversacionalManagerConfig(AgenteConversacionalClient client) {
    super(client);
  }
}
