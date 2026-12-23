package com.ia.core.llm.view.agente.session;

import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import com.ia.core.llm.service.model.session.AgentSessionUseCase;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link AgentSessionUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AgentSessionUseCase
 * @see AgentSessionClient
 */
@Component
public class AgentSessionUseCaseFeignAdapter implements AgentSessionUseCase {

  private final AgentSessionClient client;

  /**
   * @param client cliente Feign de sessões do agente
   */
  public AgentSessionUseCaseFeignAdapter(AgentSessionClient client) {
    this.client = client;
  }

  @Override
  public AgentSessionResponseDTO run(AgentSessionRequestDTO request) {
    return client.run(request);
  }

  @Override
  public AgentSessionResponseDTO confirm(AgentConfirmationDTO confirmation) {
    return client.confirm(confirmation);
  }
}
