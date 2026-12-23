package com.ia.core.llm.service.config;

import com.ia.core.llm.service.mcp.McpToolAuthorization;
import com.ia.core.llm.service.mcp.SecuredToolCallback;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Configuração do servidor MCP do harness.
 * <p>
 * Expõe como tools MCP os beans do contexto que possuem métodos anotados com
 * {@link Tool}, decorando cada uma com a camada de autorização
 * {@link McpToolAuthorization}.
 * <p>
 * O transporte/endpoint do servidor MCP é configurado pelo
 * {@code spring-ai-starter-mcp-server-webmvc} (padrão {@code /mcp}), e a
 * autenticação HTTP é feita pela cadeia de segurança da aplicação, que já
 * protege {@code /mcp/**}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see McpToolAuthorization
 */
@Configuration
public class McpServerConfiguration {

  private final ApplicationContext applicationContext;
  private final McpToolAuthorization authorization;

  /**
   * @param applicationContext contexto da aplicação
   * @param authorization      camada de autorização das tools
   */
  public McpServerConfiguration(ApplicationContext applicationContext,
                                McpToolAuthorization authorization) {
    this.applicationContext = applicationContext;
    this.authorization = authorization;
  }

  /**
   * Registra as tools anotadas com {@link Tool} como tools MCP autorizadas.
   *
   * @return provider das tools MCP
   */
  @Bean
  public ToolCallbackProvider mcpToolCallbackProvider() {
    List<ToolCallback> callbacks = new ArrayList<>();
    for (String name : applicationContext.getBeanDefinitionNames()) {
      Class<?> type = applicationContext.getType(name);
      if (type == null) {
        continue;
      }
      Class<?> userType = ClassUtils.getUserClass(type);
      // Mesmo critério do MethodToolCallbackProvider do Spring AI:
      // apenas métodos DECLARADOS na classe (métodos @Tool herdados não são expostos).
      boolean hasTool;
      try {
        hasTool = Arrays.stream(ReflectionUtils.getDeclaredMethods(userType))
            .map(Method::getDeclaredAnnotations)
            .flatMap(Arrays::stream)
            .anyMatch(annotation -> annotation.annotationType() == Tool.class);
      } catch (LinkageError | RuntimeException ex) {
        // Classe com dependências opcionais ausentes no classpath: não expõe tools.
        hasTool = false;
      }
      if (!hasTool) {
        continue;
      }
      try {
        ToolCallbackProvider provider = MethodToolCallbackProvider.builder()
            .toolObjects(applicationContext.getBean(name))
            .build();
        callbacks.addAll(Arrays.asList(provider.getToolCallbacks()));
      } catch (RuntimeException ex) {
        // Bean declara @Tool mas não expõe métodos utilizáveis: ignora.
      }
    }
    return () -> callbacks.stream()
        .map(callback -> (ToolCallback) new SecuredToolCallback(callback, authorization))
        .toArray(ToolCallback[]::new);
  }
}
