package com.ia.core.llm.service.acp;

import com.agentclientprotocol.sdk.agent.AcpAgent;
import com.agentclientprotocol.sdk.agent.AcpAgentFactory;
import com.agentclientprotocol.sdk.agent.transport.StreamableHttpAcpAgentTransport;
import com.agentclientprotocol.sdk.spec.AcpSchema;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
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
 * Teste de comunicação ACP via HTTP (Streamable HTTP), sem rede externa: sobe um
 * agente ACP em processo no transporte HTTP do SDK oficial e conversa com ele
 * usando o {@link AcpSdkClient}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Comunicação ACP via HTTP")
class AcpWebCommunicationTest {

  @Mock
  private LlmConfigurationProvider configurationProvider;

  @Mock
  private Translator translator;

  @Test
  @Timeout(60)
  @DisplayName("conversa com um agente ACP servido por HTTP")
  void deveConversarComAgenteAcpViaHttp() {
    AcpAgentFactory factory = AcpAgentFactory.sync(transport -> AcpAgent.sync(transport)
        .promptHandler((request, context) -> {
          context.sendMessage("Recebi: " + request.prompt().size() + " bloco(s)");
          return AcpSchema.PromptResponse.endTurn();
        })
        .build());
    StreamableHttpAcpAgentTransport server = new StreamableHttpAcpAgentTransport(0, factory);
    server.start().block();
    try {
      String url = "http://127.0.0.1:" + server.getPort()
          + StreamableHttpAcpAgentTransport.DEFAULT_ACP_PATH;
      AcpSdkClient client = new AcpSdkClient(configurationProvider, translator, url, "");

      AcpChatResponse response = client.send(AcpChatRequest.builder()
          .texto("Olá via HTTP")
          .sessionId("web-1")
          .build());

      assertThat(response.getSessionId()).isEqualTo("web-1");
      assertThat(response.getResposta()).contains("Recebi:");
      client.close();
    } finally {
      server.closeGracefully().block();
    }
  }

  @Test
  @Timeout(60)
  @DisplayName("autentica via HTTP com o token configurado")
  void deveAutenticarComTokenViaHttp() {
    AtomicReference<String> metodoAutenticado = new AtomicReference<>();
    AcpAgentFactory factory = AcpAgentFactory.sync(transport -> AcpAgent.sync(transport)
        .initializeHandler(request -> new AcpSchema.InitializeResponse(
            1, new AcpSchema.AgentCapabilities(),
            List.of(new AcpSchema.AuthMethodAgent("acp-login", "Login ACP",
                "Token do provider"))))
        .authenticateHandler(request -> {
          metodoAutenticado.set(request.methodId());
          return new AcpSchema.AuthenticateResponse();
        })
        .promptHandler((request, context) -> AcpSchema.PromptResponse.endTurn())
        .build());
    StreamableHttpAcpAgentTransport server = new StreamableHttpAcpAgentTransport(0, factory);
    server.start().block();
    try {
      String url = "http://127.0.0.1:" + server.getPort()
          + StreamableHttpAcpAgentTransport.DEFAULT_ACP_PATH;
      AcpSdkClient client = new AcpSdkClient(configurationProvider, translator, url,
          "token-de-teste");

      client.send(AcpChatRequest.builder()
          .texto("Olá autenticado")
          .sessionId("web-auth")
          .build());

      assertThat(metodoAutenticado.get()).isEqualTo("acp-login");
      client.close();
    } finally {
      server.closeGracefully().block();
    }
  }
}
