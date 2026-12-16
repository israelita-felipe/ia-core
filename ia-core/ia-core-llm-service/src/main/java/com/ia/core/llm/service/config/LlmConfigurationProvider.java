package com.ia.core.llm.service.config;

import com.ia.core.llm.model.LLMModel;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.ConfigurationProvider;
import com.ia.core.service.configuracao.ConfigPropertyUtils;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import lombok.Getter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Provider de configuração para o módulo LLM.
 * <p>
 * Fornece configurações específicas para o módulo de Large Language Model,
 * incluindo segurança, agentes, ferramentas, auditoria e HTTP.
 * Segue o padrão {@code *ModuleProperties} + {@code ConfigurationProvider}
 * utilizado por todos os módulos do ia-core.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmModuleProperties
 * @see ConfigurationProvider
 */
@Component
@EnableConfigurationProperties(LlmModuleProperties.class)
public class LlmConfigurationProvider implements ConfigurationProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LlmConfigurationProvider.class);

    private static final Set<String> ALLOWED_CHAVES = Set.of(
        LlmPropertiesConstants.ENABLED,
        LlmPropertiesConstants.TEMPERATURE,
        LlmPropertiesConstants.MAX_TOKENS,
        LlmPropertiesConstants.MCP_ENDPOINTS,
        LlmPropertiesConstants.TIMEOUT_SECONDS,
        LlmPropertiesConstants.RETRY_ATTEMPTS,
        LlmPropertiesConstants.SECURITY_PROTECTED_PATHS,
        LlmPropertiesConstants.AGENT_ORCHESTRATOR_ID,
        LlmPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES,
        LlmPropertiesConstants.AGENT_ENABLED,
        LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS,
        LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED,
        LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_TYPE,
        LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED,
        LlmPropertiesConstants.AGENT_A2A_ENABLED,
        LlmPropertiesConstants.AGENT_A2A_SERVER_URL,
        LlmPropertiesConstants.AGENT_A2A_AGENT_ID,
        LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED,
        LlmPropertiesConstants.AGENT_MULTI_MODEL_DEFAULT_MODEL,
        LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE,
        LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED,
        LlmPropertiesConstants.FERRAMENTA_DISCOVERY_SCAN_PACKAGES,
        LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP,
        LlmPropertiesConstants.AUDIT_ENABLED,
        LlmPropertiesConstants.AUDIT_TABLE,
        LlmPropertiesConstants.HTTP_READ_TIMEOUT,
        LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT,
        LlmPropertiesConstants.ACP_KILOCODE_CLI_PATH,
        LlmPropertiesConstants.ACP_WORKING_DIRECTORY,
        LlmPropertiesConstants.ACP_DEFAULT_MODEL,
        LlmPropertiesConstants.ACP_ENABLED,
        LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES,
        LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION
    );

    @Getter
    private final LlmModuleProperties llmModuleProperties;

    @Getter
    private final Properties properties;

    @Getter
    private final List<ConfiguracaoSistemaDTO<?>> configurations;

    public LlmConfigurationProvider(LlmModuleProperties llmModuleProperties) {
        this.llmModuleProperties = llmModuleProperties;
        this.properties = createProperties();
        this.configurations = buildConfigurations();
    }


    @Override
    public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
        return configurations;
    }

    @Override
    public String getModulo() {
        return LLMModel.NAME;
    }

    @Override
    public void validar(ConfiguracaoSistemaDTO<?> config) {
        if (!ALLOWED_CHAVES.contains(config.getChave())) {
            log.debug("Chave de configuração ignorada: {}", config.getChave());
            return;
        }

        switch (config.getChave()) {
            case LlmPropertiesConstants.HTTP_READ_TIMEOUT,
                 LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 0) {
                            throw new IllegalArgumentException(
                                "Valor deve ser não negativo: " + config.getValor());
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.ENABLED,
                 LlmPropertiesConstants.SECURITY_PROTECTED_PATHS,
                 LlmPropertiesConstants.AGENT_ENABLED,
                 LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED,
                 LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED,
                 LlmPropertiesConstants.AGENT_A2A_ENABLED,
                 LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED,
                 LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE,
                 LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED,
                 LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP,
                 LlmPropertiesConstants.AUDIT_ENABLED,
                 LlmPropertiesConstants.ACP_ENABLED:
                if (config.getValor() != null) {
                    Boolean.parseBoolean(config.getValor());
                }
                break;
            case LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 1) {
                            throw new IllegalArgumentException(
                                "Valor deve ser positivo: " + config.getValor());
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.TEMPERATURE:
                if (config.getValor() != null) {
                    try {
                        double value = Double.parseDouble(config.getValor());
                        if (value < 0 || value > 2) {
                            throw new IllegalArgumentException(
                                "A temperatura deve estar entre 0 e 2. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para temperatura: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.MAX_TOKENS:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value <= 0) {
                            throw new IllegalArgumentException(
                                "O maxTokens deve ser um valor positivo. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para maxTokens: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.TIMEOUT_SECONDS:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value <= 0) {
                            throw new IllegalArgumentException(
                                "O timeoutSeconds deve ser um valor positivo. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para timeoutSeconds: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.RETRY_ATTEMPTS:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 0) {
                            throw new IllegalArgumentException(
                                "O retryAttempts deve ser um valor não negativo. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para retryAttempts: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 1) {
                            throw new IllegalArgumentException(
                                "O session timeout deve ser um valor positivo. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para session timeout: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 1) {
                            throw new IllegalArgumentException(
                                "O max sessions deve ser um valor positivo. Valor atual: " + value);
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido para max sessions: " + config.getValor());
                    }
                }
                break;
            case LlmPropertiesConstants.MCP_ENDPOINTS:
                // Lista de strings, não requer validação numérica
                break;
            default:
                break;
        }
        log.debug("Validação concluída para configuração LLM: {}", config.getChave());
    }

    @Override
    public void aplicar(ConfiguracaoSistemaDTO<?> config) {
        validar(config);

        String chave = config.getChave();
        String valor = config.getValor();

        ConfigPropertyUtils.aplicarConfiguracao(configurations, config);

        LlmModuleProperties.Security security = llmModuleProperties.getSecurity();
        LlmModuleProperties.Agent agent = llmModuleProperties.getAgent();
        LlmModuleProperties.Ferramenta ferramenta = llmModuleProperties.getFerramenta();
        LlmModuleProperties.Audit audit = llmModuleProperties.getAudit();
        LlmModuleProperties.HttpConfig http = llmModuleProperties.getHttp();
        LlmModuleProperties.Acp acp = llmModuleProperties.getAcp();

        switch (chave) {
            case LlmPropertiesConstants.ENABLED -> llmModuleProperties.setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.SECURITY_PROTECTED_PATHS -> security.setProtectedPaths(
                valor == null ? List.of() : List.of(valor.split(",")));
            case LlmPropertiesConstants.AGENT_ORCHESTRATOR_ID -> agent.setOrchestratorId(valor);
            case LlmPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES -> agent.setToolScanPackages(
                valor == null ? new ArrayList<>() : new ArrayList<>(List.of(valor.split(","))));
            case LlmPropertiesConstants.AGENT_ENABLED -> agent.setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS -> agent.setMaxSubAgentTurns(Integer.parseInt(valor));
            case LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED ->
                agent.getSubagentResolver().setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_TYPE -> agent.getSubagentResolver().setType(valor);
            case LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED ->
                agent.getBuiltInTools().getWebSearch().setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AGENT_A2A_ENABLED -> agent.getA2a().setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AGENT_A2A_SERVER_URL -> agent.getA2a().setServerUrl(valor);
            case LlmPropertiesConstants.AGENT_A2A_AGENT_ID -> agent.getA2a().setAgentId(valor);
            case LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED -> agent.getMultiModel().setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AGENT_MULTI_MODEL_DEFAULT_MODEL -> agent.getMultiModel().setDefaultModel(valor);
            case LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE ->
                ferramenta.setProgressiveDisclosure(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED ->
                ferramenta.getDiscovery().setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.FERRAMENTA_DISCOVERY_SCAN_PACKAGES ->
                ferramenta.getDiscovery().setScanPackages(
                    valor == null ? new ArrayList<>() : new ArrayList<>(List.of(valor.split(","))));
            case LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP ->
                ferramenta.getDiscovery().setRefreshOnStartup(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AUDIT_ENABLED -> audit.setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.AUDIT_TABLE -> audit.setTable(valor);
            case LlmPropertiesConstants.HTTP_READ_TIMEOUT -> http.setReadTimeout(Integer.parseInt(valor));
            case LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT -> http.setConnectTimeout(Integer.parseInt(valor));
            case LlmPropertiesConstants.ACP_KILOCODE_CLI_PATH -> acp.setKilocodeCliPath(valor);
            case LlmPropertiesConstants.ACP_WORKING_DIRECTORY -> acp.setWorkingDirectory(valor);
            case LlmPropertiesConstants.ACP_DEFAULT_MODEL -> acp.setDefaultModel(valor);
            case LlmPropertiesConstants.ACP_ENABLED -> acp.setEnabled(Boolean.parseBoolean(valor));
            case LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES -> acp.setSessionTimeoutMinutes(Integer.parseInt(valor));
            case LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION -> acp.setMaxSessionsPerIntegration(Integer.parseInt(valor));
            default -> {
                log.debug("Chave de configuração LLM não mapeada para aplicação: {}", chave);
                return;
            }
        }

        this.properties.clear();
        this.properties.putAll(createProperties());

        log.info("Configuração LLM aplicada: chave={}, valor={}", chave, valor);
    }

    private List<ConfiguracaoSistemaDTO<?>> buildConfigurations() {
        List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();

        LlmModuleProperties.Security security = llmModuleProperties.getSecurity();
        LlmModuleProperties.Agent agent = llmModuleProperties.getAgent();
        LlmModuleProperties.Ferramenta ferramenta = llmModuleProperties.getFerramenta();
        LlmModuleProperties.Audit audit = llmModuleProperties.getAudit();
        LlmModuleProperties.HttpConfig http = llmModuleProperties.getHttp();
        LlmModuleProperties.Acp acp = llmModuleProperties.getAcp();

        // Core
        add(configs, LlmPropertiesConstants.ENABLED, llmModuleProperties.isEnabled(), TipoConfiguracao.BOOLEAN,
            "LLM", "Habilitar módulo LLM", false);

        // Security
        add(configs, LlmPropertiesConstants.SECURITY_PROTECTED_PATHS,
            String.join(",", security.getProtectedPaths()), TipoConfiguracao.STRING,
            "Security", "Caminhos protegidos", true);

        // Agent
        add(configs, LlmPropertiesConstants.AGENT_ORCHESTRATOR_ID, agent.getOrchestratorId(), TipoConfiguracao.STRING,
            "Agent", "ID do orquestrador", true);
        add(configs, LlmPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES,
            String.join(",", agent.getToolScanPackages()), TipoConfiguracao.STRING,
            "Agent", "Pacotes para escaneamento de ferramentas", true);
        add(configs, LlmPropertiesConstants.AGENT_ENABLED, agent.isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar agentes", false);
        add(configs, LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS, agent.getMaxSubAgentTurns(), TipoConfiguracao.INTEGER,
            "Agent", "Máximo de turnos de sub-agente", false);
        add(configs, LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED,
            agent.getSubagentResolver().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar resolvedor de sub-agentes", false);
        add(configs, LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_TYPE,
            agent.getSubagentResolver().getType(), TipoConfiguracao.STRING,
            "Agent", "Tipo do resolvedor de sub-agentes", true);
        add(configs, LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED,
            agent.getBuiltInTools().getWebSearch().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar busca web integrada", false);
        add(configs, LlmPropertiesConstants.AGENT_A2A_ENABLED, agent.getA2a().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar A2A", false);
        add(configs, LlmPropertiesConstants.AGENT_A2A_SERVER_URL, agent.getA2a().getServerUrl(), TipoConfiguracao.STRING,
            "Agent", "URL do servidor A2A", true);
        add(configs, LlmPropertiesConstants.AGENT_A2A_AGENT_ID, agent.getA2a().getAgentId(), TipoConfiguracao.STRING,
            "Agent", "ID do agente A2A", true);
        add(configs, LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED, agent.getMultiModel().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar multi-modelo", false);
        add(configs, LlmPropertiesConstants.AGENT_MULTI_MODEL_DEFAULT_MODEL, agent.getMultiModel().getDefaultModel(),
            TipoConfiguracao.STRING, "Agent", "Modelo padrão", true);

        // Ferramenta
        add(configs, LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE,
            ferramenta.isProgressiveDisclosure(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Divulgação progressiva", false);
        add(configs, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED,
            ferramenta.getDiscovery().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Habilitar descoberta de ferramentas", false);
        add(configs, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_SCAN_PACKAGES,
            String.join(",", ferramenta.getDiscovery().getScanPackages()), TipoConfiguracao.STRING,
            "Ferramenta", "Pacotes para escaneamento de ferramentas", true);
        add(configs, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP,
            ferramenta.getDiscovery().isRefreshOnStartup(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Atualizar na inicialização", false);

        // Audit
        add(configs, LlmPropertiesConstants.AUDIT_ENABLED, audit.isEnabled(), TipoConfiguracao.BOOLEAN,
            "Audit", "Habilitar auditoria LLM", false);
        add(configs, LlmPropertiesConstants.AUDIT_TABLE, audit.getTable(), TipoConfiguracao.STRING,
            "Audit", "Tabela de auditoria", true);

        // HTTP
        add(configs, LlmPropertiesConstants.HTTP_READ_TIMEOUT, http.getReadTimeout(), TipoConfiguracao.INTEGER,
            "HTTP", "Timeout de leitura em ms", false);
        add(configs, LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT, http.getConnectTimeout(), TipoConfiguracao.INTEGER,
            "HTTP", "Timeout de conexão em ms", false);

        // ACP
        add(configs, LlmPropertiesConstants.ACP_KILOCODE_CLI_PATH, acp.getKilocodeCliPath(), TipoConfiguracao.STRING,
            "ACP", "Caminho do CLI KiloCode", true);
        add(configs, LlmPropertiesConstants.ACP_WORKING_DIRECTORY, acp.getWorkingDirectory(), TipoConfiguracao.STRING,
            "ACP", "Diretório de trabalho", true);
        add(configs, LlmPropertiesConstants.ACP_DEFAULT_MODEL, acp.getDefaultModel(), TipoConfiguracao.STRING,
            "ACP", "Modelo padrão", true);
        add(configs, LlmPropertiesConstants.ACP_ENABLED, acp.isEnabled(), TipoConfiguracao.BOOLEAN,
            "ACP", "Habilitar ACP", false);
        add(configs, LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES, acp.getSessionTimeoutMinutes(), TipoConfiguracao.INTEGER,
            "ACP", "Timeout de sessão em minutos", false);
        add(configs, LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION, acp.getMaxSessionsPerIntegration(), TipoConfiguracao.INTEGER,
            "ACP", "Máximo de sessões por integração", false);

        return configs;
    }

    private void add(List<ConfiguracaoSistemaDTO<?>> configs, String chave, Object valor, TipoConfiguracao tipo,
                     String categoria, String descricao, boolean somenteLeitura) {
        configs.add(ConfigPropertyUtils.criarConfiguracao(
                getModulo(), chave, valor, tipo, categoria, descricao, somenteLeitura));
    }

    private Properties createProperties() {
        Properties properties = new Properties();

        LlmModuleProperties.Security security = llmModuleProperties.getSecurity();
        LlmModuleProperties.Agent agent = llmModuleProperties.getAgent();
        LlmModuleProperties.Ferramenta ferramenta = llmModuleProperties.getFerramenta();
        LlmModuleProperties.Audit audit = llmModuleProperties.getAudit();
        LlmModuleProperties.HttpConfig http = llmModuleProperties.getHttp();
        LlmModuleProperties.Acp acp = llmModuleProperties.getAcp();

        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.ENABLED, llmModuleProperties.isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.SECURITY_PROTECTED_PATHS,
            String.join(",", security.getProtectedPaths()));
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_ORCHESTRATOR_ID, agent.getOrchestratorId());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES,
            String.join(",", agent.getToolScanPackages()));
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AGENT_ENABLED, agent.isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS,
            String.valueOf(agent.getMaxSubAgentTurns()));
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED,
            agent.getSubagentResolver().isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_TYPE,
            agent.getSubagentResolver().getType());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED,
            agent.getBuiltInTools().getWebSearch().isEnabled());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AGENT_A2A_ENABLED,
            agent.getA2a().isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_A2A_SERVER_URL, agent.getA2a().getServerUrl());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_A2A_AGENT_ID, agent.getA2a().getAgentId());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED,
            agent.getMultiModel().isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AGENT_MULTI_MODEL_DEFAULT_MODEL,
            agent.getMultiModel().getDefaultModel());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE,
            ferramenta.isProgressiveDisclosure());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED,
            ferramenta.getDiscovery().isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_SCAN_PACKAGES,
            String.join(",", ferramenta.getDiscovery().getScanPackages()));
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP,
            ferramenta.getDiscovery().isRefreshOnStartup());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.AUDIT_ENABLED, audit.isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.AUDIT_TABLE, audit.getTable());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.HTTP_READ_TIMEOUT, String.valueOf(http.getReadTimeout()));
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT,
            String.valueOf(http.getConnectTimeout()));
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.ACP_KILOCODE_CLI_PATH, acp.getKilocodeCliPath());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.ACP_WORKING_DIRECTORY, acp.getWorkingDirectory());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.ACP_DEFAULT_MODEL, acp.getDefaultModel());
        ConfigPropertyUtils.setBooleanProperty(properties, LlmPropertiesConstants.ACP_ENABLED, acp.isEnabled());
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES,
            String.valueOf(acp.getSessionTimeoutMinutes()));
        ConfigPropertyUtils.setProperty(properties, LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION,
            String.valueOf(acp.getMaxSessionsPerIntegration()));

        return properties;
    }
}
