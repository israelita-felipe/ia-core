package com.ia.core.llm.service.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Propriedades de configuração do módulo LLM.
 * <p>
 * Define as propriedades configuráveis para o módulo de Large Language Model,
 * incluindo segurança, agentes, skills, ferramentas, auditoria, HTTP e os
 * parâmetros de geração (temperatura, max tokens, endpoints MCP, timeout e retry).
 * <p>
 * Esta classe é a fonte única de configuração do módulo LLM, seguindo o padrão
 * {@code *ModuleProperties} adotado pelos demais módulos do ia-core. É envolvida
 * por {@link LlmConfigurationProvider}, que implementa {@code ConfigurationProvider}
 * e expõe essas propriedades de forma tipada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfigurationProvider
 */
@ConfigurationProperties(prefix = "ia-core.llm")
@Getter
@Setter
public class LlmModuleProperties {

  private boolean enabled = true;
  private Security security = new Security();
  private Agent agent = new Agent();
  private Ferramenta ferramenta = new Ferramenta();
  private Audit audit = new Audit();
  private HttpConfig http = new HttpConfig();
  private Acp acp = new Acp();

  @Min(value = 0, message = "A temperatura deve estar entre 0 e 2")
  @Max(value = 2, message = "A temperatura deve estar entre 0 e 2")
  private Double temperature = 0.7;

  @Positive(message = "O maxTokens deve ser um valor positivo")
  private Integer maxTokens = 2048;

  private List<String> mcpEndpoints = new ArrayList<>();

  @Positive(message = "O timeoutSeconds deve ser um valor positivo")
  private Integer timeoutSeconds = 30;

  @Min(value = 0, message = "O retryAttempts deve ser um valor não negativo")
  private Integer retryAttempts = 3;

  @Getter
  @Setter
  public static class Security {
    private List<String> protectedPaths = List.of("/mcp/**", "/.well-known/agent-card.json");

  }

  @Getter
  @Setter
  public static class Agent {
    private String orchestratorId = "ia-core-orchestrator";
    private List<String> toolScanPackages = new ArrayList<>(List.of("com.ia"));
    private boolean enabled = true;
    private int maxSubAgentTurns = 10;
    private SubagentResolver subagentResolver = new SubagentResolver();
    private BuiltInTools builtInTools = new BuiltInTools();
    private A2A a2a = new A2A();
    private MultiModel multiModel = new MultiModel();

    @Getter
    @Setter
    public static class SubagentResolver {
      private boolean enabled = true;
      private String type = "database";

    }

    @Getter
    @Setter
    public static class BuiltInTools {
      private WebSearch webSearch = new WebSearch();

      @Getter
      @Setter
      public static class WebSearch {
        private boolean enabled = true;

      }
    }

    @Getter
    @Setter
    public static class A2A {
      private boolean enabled = true;
      private String serverUrl = "http://localhost:8080";
      private String agentId = "ia-core-llm-agent";

    }

    @Getter
    @Setter
    public static class MultiModel {
      private boolean enabled = true;
      private String defaultModel = "llama3.2-vision";

    }
  }

  @Getter
  @Setter
  public static class Ferramenta {
    private boolean progressiveDisclosure = true;
    private Discovery discovery = new Discovery();

    @Getter
    @Setter
    public static class Discovery {
      private boolean enabled = true;
      private List<String> scanPackages = new ArrayList<>(List.of("com.ia"));
      private boolean refreshOnStartup = true;

    }
  }

  @Getter
  @Setter
  public static class Audit {
    private boolean enabled = true;
    private String table = "LLM_AI_INTERACTION_LOG";

  }

  @Getter
  @Setter
  public static class HttpConfig {
    private int readTimeout = 600000;
    private int connectTimeout = 600000;

  }

  @Getter
  @Setter
  public static class Acp {
    private String kilocodeCliPath = "kilo";
    private String workingDirectory;

    /** URL base do endpoint ACP. */
    private String baseUrl = "http://localhost:8080";

    /** Token de API do provider (preferir ACP_API_KEY em ambiente). */
    private String apiKey = "";
    private String defaultModel;
    private boolean enabled = true;
    private int sessionTimeoutMinutes = 60;
    private int maxSessionsPerIntegration = 1;

  }

  /**
   * Configuração do servidor MCP do harness.
   */
  @Getter
  @Setter
  public static class Mcp {

    /** Tools permitidas (vazio permite todas as tools autenticadas). */
    private List<String> allowedTools = new ArrayList<>();

    /** Limite de chamadas por minuto por cliente (0 desabilita). */
    private int rateLimitPerMinute = 60;
  }

  /** Configuração do MCP. */
  private Mcp mcp = new Mcp();
}
