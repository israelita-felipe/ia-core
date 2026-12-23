package com.ia.core.llm.service.mcp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do decorator de autorização das tools MCP.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SecuredToolCallback")
class SecuredToolCallbackTest {

  @Test
  @DisplayName("autoriza pelo nome da tool antes de executar e delega")
  void deveAutorizarEDelegar() {
    ToolCallback delegate = mock(ToolCallback.class);
    McpToolAuthorization authorization = mock(McpToolAuthorization.class);
    when(delegate.getToolDefinition()).thenReturn(ToolDefinition.builder()
        .name("enviarMensagem").description("envia").inputSchema("{}").build());
    when(delegate.call("input")).thenReturn("resultado");

    SecuredToolCallback secured = new SecuredToolCallback(delegate, authorization);

    assertThat(secured.getToolDefinition().name()).isEqualTo("enviarMensagem");
    assertThat(secured.call("input")).isEqualTo("resultado");
    verify(authorization).check("enviarMensagem");
    verify(delegate).call("input");
  }
}
