package com.ia.core.llm.service.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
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

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public Security getSecurity() {
    return security;
  }

  public void setSecurity(Security security) {
    this.security = security;
  }

  public Agent getAgent() {
    return agent;
  }

  public void setAgent(Agent agent) {
    this.agent = agent;
  }

  public Ferramenta getFerramenta() {
    return ferramenta;
  }

  public void setFerramenta(Ferramenta ferramenta) {
    this.ferramenta = ferramenta;
  }

  public Audit getAudit() {
    return audit;
  }

  public void setAudit(Audit audit) {
    this.audit = audit;
  }

  public HttpConfig getHttp() {
    return http;
  }

  public void setHttp(HttpConfig http) {
    this.http = http;
  }

  public Acp getAcp() {
    return acp;
  }

  public void setAcp(Acp acp) {
    this.acp = acp;
  }

  public Double getTemperature() {
    return temperature;
  }

  public void setTemperature(Double temperature) {
    this.temperature = temperature;
  }

  public Integer getMaxTokens() {
    return maxTokens;
  }

  public void setMaxTokens(Integer maxTokens) {
    this.maxTokens = maxTokens;
  }

  public List<String> getMcpEndpoints() {
    return mcpEndpoints;
  }

  public void setMcpEndpoints(List<String> mcpEndpoints) {
    this.mcpEndpoints = mcpEndpoints;
  }

  public Integer getTimeoutSeconds() {
    return timeoutSeconds;
  }

  public void setTimeoutSeconds(Integer timeoutSeconds) {
    this.timeoutSeconds = timeoutSeconds;
  }

  public Integer getRetryAttempts() {
    return retryAttempts;
  }

  public void setRetryAttempts(Integer retryAttempts) {
    this.retryAttempts = retryAttempts;
  }

  public static class Security {
    private List<String> protectedPaths = List.of("/mcp/**", "/.well-known/agent-card.json");

    public List<String> getProtectedPaths() {
      return protectedPaths;
    }

    public void setProtectedPaths(List<String> protectedPaths) {
      this.protectedPaths = protectedPaths;
    }
  }

  public static class Agent {
    private String orchestratorId = "ia-core-orchestrator";
    private List<String> toolScanPackages = new ArrayList<>(List.of("com.ia"));
    private boolean enabled = true;
    private int maxSubAgentTurns = 10;
    private SubagentResolver subagentResolver = new SubagentResolver();
    private BuiltInTools builtInTools = new BuiltInTools();
    private A2A a2a = new A2A();
    private MultiModel multiModel = new MultiModel();

    public String getOrchestratorId() {
      return orchestratorId;
    }

    public void setOrchestratorId(String orchestratorId) {
      this.orchestratorId = orchestratorId;
    }

    public List<String> getToolScanPackages() {
      return toolScanPackages;
    }

    public void setToolScanPackages(List<String> toolScanPackages) {
      this.toolScanPackages = toolScanPackages;
    }

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public int getMaxSubAgentTurns() {
      return maxSubAgentTurns;
    }

    public void setMaxSubAgentTurns(int maxSubAgentTurns) {
      this.maxSubAgentTurns = maxSubAgentTurns;
    }

    public SubagentResolver getSubagentResolver() {
      return subagentResolver;
    }

    public void setSubagentResolver(SubagentResolver subagentResolver) {
      this.subagentResolver = subagentResolver;
    }

    public BuiltInTools getBuiltInTools() {
      return builtInTools;
    }

    public void setBuiltInTools(BuiltInTools builtInTools) {
      this.builtInTools = builtInTools;
    }

    public A2A getA2a() {
      return a2a;
    }

    public void setA2a(A2A a2a) {
      this.a2a = a2a;
    }

    public MultiModel getMultiModel() {
      return multiModel;
    }

    public void setMultiModel(MultiModel multiModel) {
      this.multiModel = multiModel;
    }

    public static class SubagentResolver {
      private boolean enabled = true;
      private String type = "database";

      public boolean isEnabled() {
        return enabled;
      }

      public void setEnabled(boolean enabled) {
        this.enabled = enabled;
      }

      public String getType() {
        return type;
      }

      public void setType(String type) {
        this.type = type;
      }
    }

    public static class BuiltInTools {
      private WebSearch webSearch = new WebSearch();

      public WebSearch getWebSearch() {
        return webSearch;
      }

      public void setWebSearch(WebSearch webSearch) {
        this.webSearch = webSearch;
      }

      public static class WebSearch {
        private boolean enabled = true;

        public boolean isEnabled() {
          return enabled;
        }

        public void setEnabled(boolean enabled) {
          this.enabled = enabled;
        }
      }
    }

    public static class A2A {
      private boolean enabled = true;
      private String serverUrl = "http://localhost:8080";
      private String agentId = "ia-core-llm-agent";

      public boolean isEnabled() {
        return enabled;
      }

      public void setEnabled(boolean enabled) {
        this.enabled = enabled;
      }

      public String getServerUrl() {
        return serverUrl;
      }

      public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
      }

      public String getAgentId() {
        return agentId;
      }

      public void setAgentId(String agentId) {
        this.agentId = agentId;
      }
    }

    public static class MultiModel {
      private boolean enabled = true;
      private String defaultModel = "llama3.2-vision";

      public boolean isEnabled() {
        return enabled;
      }

      public void setEnabled(boolean enabled) {
        this.enabled = enabled;
      }

      public String getDefaultModel() {
        return defaultModel;
      }

      public void setDefaultModel(String defaultModel) {
        this.defaultModel = defaultModel;
      }
    }
  }

  public static class Ferramenta {
    private boolean progressiveDisclosure = true;
    private Discovery discovery = new Discovery();

    public boolean isProgressiveDisclosure() {
      return progressiveDisclosure;
    }

    public void setProgressiveDisclosure(boolean progressiveDisclosure) {
      this.progressiveDisclosure = progressiveDisclosure;
    }

    public Discovery getDiscovery() {
      return discovery;
    }

    public void setDiscovery(Discovery discovery) {
      this.discovery = discovery;
    }

    public static class Discovery {
      private boolean enabled = true;
      private List<String> scanPackages = new ArrayList<>(List.of("com.ia"));
      private boolean refreshOnStartup = true;

      public boolean isEnabled() {
        return enabled;
      }

      public void setEnabled(boolean enabled) {
        this.enabled = enabled;
      }

      public List<String> getScanPackages() {
        return scanPackages;
      }

      public void setScanPackages(List<String> scanPackages) {
        this.scanPackages = scanPackages;
      }

      public boolean isRefreshOnStartup() {
        return refreshOnStartup;
      }

      public void setRefreshOnStartup(boolean refreshOnStartup) {
        this.refreshOnStartup = refreshOnStartup;
      }
    }
  }

  public static class Audit {
    private boolean enabled = true;
    private String table = "LLM_AI_INTERACTION_LOG";

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public String getTable() {
      return table;
    }

    public void setTable(String table) {
      this.table = table;
    }
  }

  public static class HttpConfig {
    private int readTimeout = 600000;
    private int connectTimeout = 600000;

    public int getReadTimeout() {
      return readTimeout;
    }

    public void setReadTimeout(int readTimeout) {
      this.readTimeout = readTimeout;
    }

    public int getConnectTimeout() {
      return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
      this.connectTimeout = connectTimeout;
    }
  }

  public static class Acp {
    private String kilocodeCliPath = "kilo";
    private String workingDirectory;
    private String defaultModel;
    private boolean enabled = true;
    private int sessionTimeoutMinutes = 60;
    private int maxSessionsPerIntegration = 1;

    public String getKilocodeCliPath() {
      return kilocodeCliPath;
    }

    public void setKilocodeCliPath(String kilocodeCliPath) {
      this.kilocodeCliPath = kilocodeCliPath;
    }

    public String getWorkingDirectory() {
      return workingDirectory;
    }

    public void setWorkingDirectory(String workingDirectory) {
      this.workingDirectory = workingDirectory;
    }

    public String getDefaultModel() {
      return defaultModel;
    }

    public void setDefaultModel(String defaultModel) {
      this.defaultModel = defaultModel;
    }

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public int getSessionTimeoutMinutes() {
      return sessionTimeoutMinutes;
    }

    public void setSessionTimeoutMinutes(int sessionTimeoutMinutes) {
      this.sessionTimeoutMinutes = sessionTimeoutMinutes;
    }

    public int getMaxSessionsPerIntegration() {
      return maxSessionsPerIntegration;
    }

    public void setMaxSessionsPerIntegration(int maxSessionsPerIntegration) {
      this.maxSessionsPerIntegration = maxSessionsPerIntegration;
    }
  }
}
