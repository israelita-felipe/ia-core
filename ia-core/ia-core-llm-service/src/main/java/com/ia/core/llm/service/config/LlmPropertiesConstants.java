package com.ia.core.llm.service.config;

/**
 * Constantes para as chaves de propriedades do módulo LLM.
 * <p>
 * Estas constantes são usadas internamente por {@link LlmModuleProperties}
 * e {@link LlmConfigurationProvider} para padronizar as chaves de configuração.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class LlmPropertiesConstants {

    private LlmPropertiesConstants() {
        // Utility class
    }

    // =========================================================================
    // Core Properties (ia-core.llm.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.enabled
     */
    public static final String ENABLED = "ia-core.llm.enabled";

    /**
     * Property key: ia-core.llm.temperature
     */
    public static final String TEMPERATURE = "ia-core.llm.temperature";

    /**
     * Property key: ia-core.llm.maxTokens
     */
    public static final String MAX_TOKENS = "ia-core.llm.maxTokens";

    /**
     * Property key: ia-core.llm.mcpEndpoints
     */
    public static final String MCP_ENDPOINTS = "ia-core.llm.mcpEndpoints";

    /**
     * Property key: ia-core.llm.timeoutSeconds
     */
    public static final String TIMEOUT_SECONDS = "ia-core.llm.timeoutSeconds";

    /**
     * Property key: ia-core.llm.retryAttempts
     */
    public static final String RETRY_ATTEMPTS = "ia-core.llm.retryAttempts";

    // =========================================================================
    // Security Properties (ia-core.llm.security.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.security.protected-paths
     */
    public static final String SECURITY_PROTECTED_PATHS = "ia-core.llm.security.protected-paths";

    // =========================================================================
    // Agent Properties (ia-core.llm.agent.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.agent.orchestrator-id
     */
    public static final String AGENT_ORCHESTRATOR_ID = "ia-core.llm.agent.orchestrator-id";

    /**
     * Property key: ia-core.llm.agent.tool-scan-packages
     */
    public static final String AGENT_TOOL_SCAN_PACKAGES = "ia-core.llm.agent.tool-scan-packages";

    /**
     * Property key: ia-core.llm.agent.enabled
     */
    public static final String AGENT_ENABLED = "ia-core.llm.agent.enabled";

    /**
     * Property key: ia-core.llm.agent.max-sub-agent-turns
     */
    public static final String AGENT_MAX_SUB_AGENT_TURNS = "ia-core.llm.agent.max-sub-agent-turns";

    /**
     * Property key: ia-core.llm.agent.subagent-resolver.enabled
     */
    public static final String AGENT_SUBAGENT_RESOLVER_ENABLED = "ia-core.llm.agent.subagent-resolver.enabled";

    /**
     * Property key: ia-core.llm.agent.subagent-resolver.type
     */
    public static final String AGENT_SUBAGENT_RESOLVER_TYPE = "ia-core.llm.agent.subagent-resolver.type";

    /**
     * Property key: ia-core.llm.agent.built-in-tools.web-search.enabled
     */
    public static final String AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED = "ia-core.llm.agent.built-in-tools.web-search.enabled";

    /**
     * Property key: ia-core.llm.agent.a2a.enabled
     */
    public static final String AGENT_A2A_ENABLED = "ia-core.llm.agent.a2a.enabled";

    /**
     * Property key: ia-core.llm.agent.a2a.server-url
     */
    public static final String AGENT_A2A_SERVER_URL = "ia-core.llm.agent.a2a.server-url";

    /**
     * Property key: ia-core.llm.agent.a2a.agent-id
     */
    public static final String AGENT_A2A_AGENT_ID = "ia-core.llm.agent.a2a.agent-id";

    /**
     * Property key: ia-core.llm.agent.multi-model.enabled
     */
    public static final String AGENT_MULTI_MODEL_ENABLED = "ia-core.llm.agent.multi-model.enabled";

    /**
     * Property key: ia-core.llm.agent.multi-model.default-model
     */
    public static final String AGENT_MULTI_MODEL_DEFAULT_MODEL = "ia-core.llm.agent.multi-model.default-model";

    // =========================================================================
    // Ferramenta Properties (ia-core.llm.ferramenta.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.ferramenta.progressive-disclosure
     */
    public static final String FERRAMENTA_PROGRESSIVE_DISCLOSURE = "ia-core.llm.ferramenta.progressive-disclosure";

    /**
     * Property key: ia-core.llm.ferramenta.discovery.enabled
     */
    public static final String FERRAMENTA_DISCOVERY_ENABLED = "ia-core.llm.ferramenta.discovery.enabled";

    /**
     * Property key: ia-core.llm.ferramenta.discovery.scan-packages
     */
    public static final String FERRAMENTA_DISCOVERY_SCAN_PACKAGES = "ia-core.llm.ferramenta.discovery.scan-packages";

    /**
     * Property key: ia-core.llm.ferramenta.discovery.refresh-on-startup
     */
    public static final String FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP = "ia-core.llm.ferramenta.discovery.refresh-on-startup";

    // =========================================================================
    // Audit Properties (ia-core.llm.audit.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.audit.enabled
     */
    public static final String AUDIT_ENABLED = "ia-core.llm.audit.enabled";

    /**
     * Property key: ia-core.llm.audit.table
     */
    public static final String AUDIT_TABLE = "ia-core.llm.audit.table";

    // =========================================================================
    // HTTP Properties (ia-core.llm.http.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.http.read-timeout
     */
    public static final String HTTP_READ_TIMEOUT = "ia-core.llm.http.read-timeout";

    /**
     * Property key: ia-core.llm.http.connect-timeout
     */
    public static final String HTTP_CONNECT_TIMEOUT = "ia-core.llm.http.connect-timeout";

    // =========================================================================
    // ACP Properties (ia-core.llm.acp.*)
    // =========================================================================
    /**
     * Property key: ia-core.llm.acp.kilocode-cli-path
     */
    public static final String ACP_KILOCODE_CLI_PATH = "ia-core.llm.acp.kilocode-cli-path";

    /**
     * Property key: ia-core.llm.acp.working-directory
     */
    public static final String ACP_WORKING_DIRECTORY = "ia-core.llm.acp.working-directory";

    /**
     * Property key: ia-core.llm.acp.default-model
     */
    public static final String ACP_DEFAULT_MODEL = "ia-core.llm.acp.default-model";

    /**
     * Property key: ia-core.llm.acp.enabled
     */
    public static final String ACP_ENABLED = "ia-core.llm.acp.enabled";

    /**
     * Property key: ia-core.llm.acp.session-timeout-minutes
     */
    public static final String ACP_SESSION_TIMEOUT_MINUTES = "ia-core.llm.acp.session-timeout-minutes";

    /**
     * Property key: ia-core.llm.acp.max-sessions-per-integration
     */
    public static final String ACP_MAX_SESSIONS_PER_INTEGRATION = "ia-core.llm.acp.max-sessions-per-integration";
}
