package com.ia.core.llm.view.agente.session;

import com.ia.core.llm.service.model.session.AgentConfirmationDTO;
import com.ia.core.llm.service.model.session.AgentSessionRequestDTO;
import com.ia.core.llm.service.model.session.AgentSessionResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link AgentSessionUseCaseFeignAdapter}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Sessão do agente")
class AgentSessionUseCaseFeignAdapterTest {

  @Mock
  private AgentSessionClient client;

  @Test
  @DisplayName("o adapter Feign delega run e confirm ao client")
  void adapter_deveDelegarAoClient() {
    AgentSessionUseCaseFeignAdapter adapter = new AgentSessionUseCaseFeignAdapter(client);
    AgentSessionRequestDTO request = AgentSessionRequestDTO.builder().build();
    AgentConfirmationDTO confirmation = AgentConfirmationDTO.builder().build();
    AgentSessionResponseDTO response = AgentSessionResponseDTO.builder().build();
    when(client.run(request)).thenReturn(response);
    when(client.confirm(confirmation)).thenReturn(response);

    assertThat(adapter.run(request)).isSameAs(response);
    assertThat(adapter.confirm(confirmation)).isSameAs(response);
    verify(client).run(request);
    verify(client).confirm(confirmation);
  }
}
