package com.ia.core.llm.service.config;

import com.ia.core.llm.service.mcp.McpToolAuthorization;
import com.ia.core.llm.service.mcp.SecuredToolCallback;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes da configuração do servidor MCP: descoberta de tools {@code @Tool} do
 * contexto e aplicação da camada de autorização.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Configuração do servidor MCP")
class McpServerConfigurationTest {

  /**
   * Bean de teste com uma tool.
   */
  static class StubTools {

    /**
     * Tool de exemplo.
     *
     * @param entrada texto
     * @return texto processado
     */
    @Tool(description = "tool de exemplo")
    public String stubTool(String entrada) {
      return "ok:" + entrada;
    }

    /**
     * Método sem anotação: não deve virar tool.
     *
     * @return texto
     */
    public String semAnotacao() {
      return "não é tool";
    }
  }

  @Test
  @DisplayName("descobre beans @Tool e decora com autorização")
  void deveExporToolsComAutorizacao() {
    try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
      context.registerBean("stubTools", StubTools.class, StubTools::new);
      context.registerBean("authorization", McpToolAuthorization.class,
          () -> mock(McpToolAuthorization.class));
      context.refresh();
      McpServerConfiguration configuration = new McpServerConfiguration(
          context, context.getBean(McpToolAuthorization.class));

      ToolCallback[] callbacks = configuration.mcpToolCallbackProvider().getToolCallbacks();

      assertThat(callbacks).hasSize(1);
      assertThat(callbacks[0]).isInstanceOf(SecuredToolCallback.class);
      assertThat(callbacks[0].getToolDefinition().name()).isEqualTo("stubTool");
    }
  }
}
