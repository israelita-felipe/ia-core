package com.ia.core.llm.service.acp;

import com.agentclientprotocol.sdk.agent.transport.InMemoryTransportPair;
import com.agentclientprotocol.sdk.test.MockAcpAgent;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração do {@link AcpSdkClient} com o SDK oficial e os mocks do
 * {@code acp-test}, sobre transporte em memória (sem rede).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Cliente ACP via SDK oficial")
class AcpSdkClientTest {

  @Mock
  private LlmConfigurationProvider configurationProvider;

  @Mock
  private Translator translator;

  @Test
  @Timeout(30)
  @DisplayName("envia o prompt pelo fluxo ACP oficial")
  void send_deveExecutarFluxoAcp() {
    InMemoryTransportPair pair = InMemoryTransportPair.create();
    MockAcpAgent agent = MockAcpAgent.createDefault(pair.agentTransport());
    agent.start();
    AcpSdkClient client = new AcpSdkClient(configurationProvider, translator,
        pair.clientTransport());

    AcpChatResponse response = client.send(AcpChatRequest.builder()
        .texto("Olá, agente")
        .sessionId("sessao-1")
        .skills(java.util.List.of("skill-1"))
        .tools(java.util.List.of("tool-1"))
        .build());

    assertThat(response).isNotNull();
    assertThat(response.getSessionId()).isEqualTo("sessao-1");
    assertThat(agent.getReceivedPrompts()).hasSize(1);
    assertThat(agent.getReceivedPrompts().get(0).prompt()).isNotEmpty();
    assertThat(agent.getReceivedPrompts().get(0).meta())
        .containsEntry("skills", java.util.List.of("skill-1"))
        .containsEntry("tools", java.util.List.of("tool-1"));
    agent.closeGracefully();
  }
}
