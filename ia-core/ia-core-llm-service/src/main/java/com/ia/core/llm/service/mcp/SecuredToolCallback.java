package com.ia.core.llm.service.mcp;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.util.Objects;

/**
 * Decora uma {@link ToolCallback} aplicando a autorização do
 * {@link McpToolAuthorization} antes da execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class SecuredToolCallback implements ToolCallback {

  private final ToolCallback delegate;
  private final McpToolAuthorization authorization;

  /**
   * @param delegate      tool a executar
   * @param authorization camada de autorização
   */
  public SecuredToolCallback(ToolCallback delegate, McpToolAuthorization authorization) {
    this.delegate = Objects.requireNonNull(delegate, "delegate não pode ser null");
    this.authorization = Objects.requireNonNull(authorization, "authorization não pode ser null");
  }

  @Override
  public ToolDefinition getToolDefinition() {
    return delegate.getToolDefinition();
  }

  @Override
  public String call(String toolInput) {
    authorization.check(delegate.getToolDefinition().name());
    return delegate.call(toolInput);
  }
}
