package com.ia.core.llm.view.agente.session;

import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import com.ia.core.llm.service.model.session.AgentSessionUseCase;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

/**
 * Adapter de entrada Feign para o {@link AgentSessionUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AgentSessionUseCase
 * @see AgentSessionClient
 */
@Component
@RequiredArgsConstructor
public class AgentSessionUseCaseFeignAdapter implements AgentSessionUseCase {

  private final AgentSessionClient client;

  @Override
  public AgentSessionResponseDTO run(AgentSessionRequestDTO request) {
    return client.run(request);
  }

  @Override
  public AgentSessionResponseDTO confirm(AgentConfirmationDTO confirmation) {
    return client.confirm(confirmation);
  }
}
