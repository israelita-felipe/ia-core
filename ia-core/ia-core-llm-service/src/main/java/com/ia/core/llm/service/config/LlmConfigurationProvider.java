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
        "ia-core.llm.enabled",
        "ia-core.llm.security.protected-paths",
        "ia-core.llm.agent.orchestrator-id",
        "ia-core.llm.agent.tool-scan-packages",
        "ia-core.llm.agent.enabled",
        "ia-core.llm.agent.max-sub-agent-turns",
        "ia-core.llm.agent.subagent-resolver.enabled",
        "ia-core.llm.agent.subagent-resolver.type",
        "ia-core.llm.agent.built-in-tools.web-search.enabled",
        "ia-core.llm.agent.a2a.enabled",
        "ia-core.llm.agent.a2a.server-url",
        "ia-core.llm.agent.a2a.agent-id",
        "ia-core.llm.agent.multi-model.enabled",
        "ia-core.llm.agent.multi-model.default-model",
        "ia-core.llm.ferramenta.progressive-disclosure",
        "ia-core.llm.ferramenta.discovery.enabled",
        "ia-core.llm.ferramenta.discovery.scan-packages",
        "ia-core.llm.ferramenta.discovery.refresh-on-startup",
        "ia-core.llm.audit.enabled",
        "ia-core.llm.audit.table",
        "ia-core.llm.http.read-timeout",
        "ia-core.llm.http.connect-timeout"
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
            case "ia-core.llm.http.read-timeout",
                 "ia-core.llm.http.connect-timeout":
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
            case "ia-core.llm.enabled",
                 "ia-core.llm.security.protected-paths",
                 "ia-core.llm.agent.enabled",
                 "ia-core.llm.agent.subagent-resolver.enabled",
                 "ia-core.llm.agent.built-in-tools.web-search.enabled",
                 "ia-core.llm.agent.a2a.enabled",
                 "ia-core.llm.agent.multi-model.enabled",
                 "ia-core.llm.ferramenta.progressive-disclosure",
                 "ia-core.llm.ferramenta.discovery.enabled",
                 "ia-core.llm.ferramenta.discovery.refresh-on-startup",
                 "ia-core.llm.audit.enabled":
                if (config.getValor() != null) {
                    Boolean.parseBoolean(config.getValor());
                }
                break;
            case "ia-core.llm.agent.max-sub-agent-turns":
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

        switch (chave) {
            case "ia-core.llm.enabled" -> llmModuleProperties.setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.security.protected-paths" -> security.setProtectedPaths(
                valor == null ? List.of() : List.of(valor.split(",")));
            case "ia-core.llm.agent.orchestrator-id" -> agent.setOrchestratorId(valor);
            case "ia-core.llm.agent.tool-scan-packages" -> agent.setToolScanPackages(
                valor == null ? new ArrayList<>() : new ArrayList<>(List.of(valor.split(","))));
            case "ia-core.llm.agent.enabled" -> agent.setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.agent.max-sub-agent-turns" -> agent.setMaxSubAgentTurns(Integer.parseInt(valor));
            case "ia-core.llm.agent.subagent-resolver.enabled" ->
                agent.getSubagentResolver().setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.agent.subagent-resolver.type" -> agent.getSubagentResolver().setType(valor);
            case "ia-core.llm.agent.built-in-tools.web-search.enabled" ->
                agent.getBuiltInTools().getWebSearch().setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.agent.a2a.enabled" -> agent.getA2a().setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.agent.a2a.server-url" -> agent.getA2a().setServerUrl(valor);
            case "ia-core.llm.agent.a2a.agent-id" -> agent.getA2a().setAgentId(valor);
            case "ia-core.llm.agent.multi-model.enabled" -> agent.getMultiModel().setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.agent.multi-model.default-model" -> agent.getMultiModel().setDefaultModel(valor);
            case "ia-core.llm.ferramenta.progressive-disclosure" ->
                ferramenta.setProgressiveDisclosure(Boolean.parseBoolean(valor));
            case "ia-core.llm.ferramenta.discovery.enabled" ->
                ferramenta.getDiscovery().setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.ferramenta.discovery.scan-packages" ->
                ferramenta.getDiscovery().setScanPackages(
                    valor == null ? new ArrayList<>() : new ArrayList<>(List.of(valor.split(","))));
            case "ia-core.llm.ferramenta.discovery.refresh-on-startup" ->
                ferramenta.getDiscovery().setRefreshOnStartup(Boolean.parseBoolean(valor));
            case "ia-core.llm.audit.enabled" -> audit.setEnabled(Boolean.parseBoolean(valor));
            case "ia-core.llm.audit.table" -> audit.setTable(valor);
            case "ia-core.llm.http.read-timeout" -> http.setReadTimeout(Integer.parseInt(valor));
            case "ia-core.llm.http.connect-timeout" -> http.setConnectTimeout(Integer.parseInt(valor));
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

        // Core
        add(configs, "ia-core.llm.enabled", llmModuleProperties.isEnabled(), TipoConfiguracao.BOOLEAN,
            "LLM", "Habilitar módulo LLM", false);

        // Security
        add(configs, "ia-core.llm.security.protected-paths",
            String.join(",", security.getProtectedPaths()), TipoConfiguracao.STRING,
            "Security", "Caminhos protegidos", true);

        // Agent
        add(configs, "ia-core.llm.agent.orchestrator-id", agent.getOrchestratorId(), TipoConfiguracao.STRING,
            "Agent", "ID do orquestrador", true);
        add(configs, "ia-core.llm.agent.tool-scan-packages",
            String.join(",", agent.getToolScanPackages()), TipoConfiguracao.STRING,
            "Agent", "Pacotes para escaneamento de ferramentas", true);
        add(configs, "ia-core.llm.agent.enabled", agent.isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar agentes", false);
        add(configs, "ia-core.llm.agent.max-sub-agent-turns", agent.getMaxSubAgentTurns(), TipoConfiguracao.INTEGER,
            "Agent", "Máximo de turnos de sub-agente", false);
        add(configs, "ia-core.llm.agent.subagent-resolver.enabled",
            agent.getSubagentResolver().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar resolvedor de sub-agentes", false);
        add(configs, "ia-core.llm.agent.subagent-resolver.type",
            agent.getSubagentResolver().getType(), TipoConfiguracao.STRING,
            "Agent", "Tipo do resolvedor de sub-agentes", true);
        add(configs, "ia-core.llm.agent.built-in-tools.web-search.enabled",
            agent.getBuiltInTools().getWebSearch().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar busca web integrada", false);
        add(configs, "ia-core.llm.agent.a2a.enabled", agent.getA2a().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar A2A", false);
        add(configs, "ia-core.llm.agent.a2a.server-url", agent.getA2a().getServerUrl(), TipoConfiguracao.STRING,
            "Agent", "URL do servidor A2A", true);
        add(configs, "ia-core.llm.agent.a2a.agent-id", agent.getA2a().getAgentId(), TipoConfiguracao.STRING,
            "Agent", "ID do agente A2A", true);
        add(configs, "ia-core.llm.agent.multi-model.enabled", agent.getMultiModel().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Agent", "Habilitar multi-modelo", false);
        add(configs, "ia-core.llm.agent.multi-model.default-model", agent.getMultiModel().getDefaultModel(),
            TipoConfiguracao.STRING, "Agent", "Modelo padrão", true);

        // Ferramenta
        add(configs, "ia-core.llm.ferramenta.progressive-disclosure",
            ferramenta.isProgressiveDisclosure(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Divulgação progressiva", false);
        add(configs, "ia-core.llm.ferramenta.discovery.enabled",
            ferramenta.getDiscovery().isEnabled(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Habilitar descoberta de ferramentas", false);
        add(configs, "ia-core.llm.ferramenta.discovery.scan-packages",
            String.join(",", ferramenta.getDiscovery().getScanPackages()), TipoConfiguracao.STRING,
            "Ferramenta", "Pacotes para escaneamento de ferramentas", true);
        add(configs, "ia-core.llm.ferramenta.discovery.refresh-on-startup",
            ferramenta.getDiscovery().isRefreshOnStartup(), TipoConfiguracao.BOOLEAN,
            "Ferramenta", "Atualizar na inicialização", false);

        // Audit
        add(configs, "ia-core.llm.audit.enabled", audit.isEnabled(), TipoConfiguracao.BOOLEAN,
            "Audit", "Habilitar auditoria LLM", false);
        add(configs, "ia-core.llm.audit.table", audit.getTable(), TipoConfiguracao.STRING,
            "Audit", "Tabela de auditoria", true);

        // HTTP
        add(configs, "ia-core.llm.http.read-timeout", http.getReadTimeout(), TipoConfiguracao.INTEGER,
            "HTTP", "Timeout de leitura em ms", false);
        add(configs, "ia-core.llm.http.connect-timeout", http.getConnectTimeout(), TipoConfiguracao.INTEGER,
            "HTTP", "Timeout de conexão em ms", false);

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

        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.enabled", llmModuleProperties.isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.security.protected-paths",
            String.join(",", security.getProtectedPaths()));
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.orchestrator-id", agent.getOrchestratorId());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.tool-scan-packages",
            String.join(",", agent.getToolScanPackages()));
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.agent.enabled", agent.isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.max-sub-agent-turns",
            String.valueOf(agent.getMaxSubAgentTurns()));
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.agent.subagent-resolver.enabled",
            agent.getSubagentResolver().isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.subagent-resolver.type",
            agent.getSubagentResolver().getType());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.agent.built-in-tools.web-search.enabled",
            agent.getBuiltInTools().getWebSearch().isEnabled());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.agent.a2a.enabled",
            agent.getA2a().isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.a2a.server-url", agent.getA2a().getServerUrl());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.a2a.agent-id", agent.getA2a().getAgentId());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.agent.multi-model.enabled",
            agent.getMultiModel().isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.agent.multi-model.default-model",
            agent.getMultiModel().getDefaultModel());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.ferramenta.progressive-disclosure",
            ferramenta.isProgressiveDisclosure());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.ferramenta.discovery.enabled",
            ferramenta.getDiscovery().isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.ferramenta.discovery.scan-packages",
            String.join(",", ferramenta.getDiscovery().getScanPackages()));
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.ferramenta.discovery.refresh-on-startup",
            ferramenta.getDiscovery().isRefreshOnStartup());
        ConfigPropertyUtils.setBooleanProperty(properties, "ia-core.llm.audit.enabled", audit.isEnabled());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.audit.table", audit.getTable());
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.http.read-timeout", String.valueOf(http.getReadTimeout()));
        ConfigPropertyUtils.setProperty(properties, "ia-core.llm.http.connect-timeout",
            String.valueOf(http.getConnectTimeout()));

        return properties;
    }
}
