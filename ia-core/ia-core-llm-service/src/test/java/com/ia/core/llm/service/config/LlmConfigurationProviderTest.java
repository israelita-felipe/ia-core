package com.ia.core.llm.service.config;

import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.ConfigPropertyUtils;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LlmConfigurationProviderTest {

  private LlmModuleProperties properties;
  private LlmConfigurationProvider provider;

  @BeforeEach
  void setUp() {
    properties = new LlmModuleProperties();
    provider = new LlmConfigurationProvider(properties);
  }

  private ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
    if (valor == null) {
      return ConfiguracaoSistemaDTO.builder()
          .modulo("LLM").chave(chave).tipo(TipoConfiguracao.STRING)
          .categoria("Teste").descricao("Teste").somenteLeitura(false)
          .build();
    }
    return ConfigPropertyUtils.criarConfiguracao("LLM", chave, valor,
        TipoConfiguracao.STRING, "Teste", "Teste", false);
  }

  @Test
  @DisplayName("getModulo retorna o nome do módulo LLM")
  void getModulo() {
    assertThat(provider.getModulo()).isEqualTo("LLM");
  }

  @Test
  @DisplayName("constrói as configurações e propriedades a partir do LlmModuleProperties")
  void constroiConfiguracoes() {
    assertThat(provider.getConfigurations()).isNotEmpty();
    assertThat(provider.getProperties()).isNotEmpty();
    assertThat(provider.getLlmModuleProperties()).isSameAs(properties);
  }

  @Test
  @DisplayName("todas as configurações padrão geradas passam na validação")
  void configuracoesPadraoPassamNaValidacao() {
    for (ConfiguracaoSistemaDTO<?> configuracao : provider.getConfigurations()) {
      assertThatCode(() -> provider.validar(configuracao))
          .as("configuração %s deveria ser válida", configuracao.getChave())
          .doesNotThrowAnyException();
    }
  }

  @Test
  @DisplayName("chave desconhecida é ignorada na validação")
  void chaveDesconhecidaIgnorada() {
    assertThatCode(() -> provider.validar(config("chave.desconhecida", "x")))
        .doesNotThrowAnyException();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      LlmPropertiesConstants.ENABLED,
      LlmPropertiesConstants.AGENT_ENABLED,
      LlmPropertiesConstants.ACP_ENABLED
  })
  @DisplayName("chaves booleanas aceitam true e false")
  void chavesBooleanasValidas(String chave) {
    assertThatCode(() -> provider.validar(config(chave, "true"))).doesNotThrowAnyException();
    assertThatCode(() -> provider.validar(config(chave, "FALSE"))).doesNotThrowAnyException();
    assertThatCode(() -> provider.validar(config(chave, null))).doesNotThrowAnyException();
    assertThatThrownBy(() -> provider.validar(config(chave, "talvez")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("booleano");
  }

  @Test
  @DisplayName("caminhos protegidos são validados como texto, não como booleano")
  void caminhosProtegidosNaoSaoBooleanos() {
    assertThatCode(() -> provider.validar(
        config(LlmPropertiesConstants.SECURITY_PROTECTED_PATHS, "/mcp/**,/.well-known/agent-card.json")))
        .doesNotThrowAnyException();
  }

  @Test
  @DisplayName("valida inteiros com mínimo")
  void validaInteiros() {
    String[] chaves = {
        LlmPropertiesConstants.HTTP_READ_TIMEOUT,
        LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT,
        LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS,
        LlmPropertiesConstants.MAX_TOKENS,
        LlmPropertiesConstants.TIMEOUT_SECONDS,
        LlmPropertiesConstants.RETRY_ATTEMPTS,
        LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES,
        LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION
    };
    for (String chave : chaves) {
      assertThatCode(() -> provider.validar(config(chave, "10")))
          .as("chave %s com valor válido", chave)
          .doesNotThrowAnyException();
      assertThatCode(() -> provider.validar(config(chave, null)))
          .as("chave %s com valor nulo", chave)
          .doesNotThrowAnyException();
      assertThatThrownBy(() -> provider.validar(config(chave, "abc")))
          .as("chave %s com valor não numérico", chave)
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Valor inválido");
    }
    assertThatThrownBy(() -> provider.validar(config(LlmPropertiesConstants.MAX_TOKENS, "0")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("maxTokens");
    assertThatThrownBy(() -> provider.validar(config(LlmPropertiesConstants.TIMEOUT_SECONDS, "-1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("timeoutSeconds");
  }

  @Test
  @DisplayName("valida a temperatura entre 0 e 2")
  void validaTemperatura() {
    assertThatCode(() -> provider.validar(config(LlmPropertiesConstants.TEMPERATURE, "1.5")))
        .doesNotThrowAnyException();
    assertThatCode(() -> provider.validar(config(LlmPropertiesConstants.TEMPERATURE, null)))
        .doesNotThrowAnyException();
    assertThatThrownBy(() -> provider.validar(config(LlmPropertiesConstants.TEMPERATURE, "-0.1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("temperatura");
    assertThatThrownBy(() -> provider.validar(config(LlmPropertiesConstants.TEMPERATURE, "2.1")))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> provider.validar(config(LlmPropertiesConstants.TEMPERATURE, "quente")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Valor inválido");
  }

  @Test
  @DisplayName("aplicar atualiza as propriedades tipadas para todas as chaves mapeadas")
  void aplicarTodasAsChavesMapeadas() {
    Map<String, String> valores = Map.ofEntries(
        Map.entry(LlmPropertiesConstants.ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.SECURITY_PROTECTED_PATHS, "/a/**,/b/**"),
        Map.entry(LlmPropertiesConstants.AGENT_ORCHESTRATOR_ID, "orq"),
        Map.entry(LlmPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES, "com.a,com.b"),
        Map.entry(LlmPropertiesConstants.AGENT_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AGENT_MAX_SUB_AGENT_TURNS, "7"),
        Map.entry(LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AGENT_SUBAGENT_RESOLVER_TYPE, "llm"),
        Map.entry(LlmPropertiesConstants.AGENT_BUILT_IN_TOOLS_WEB_SEARCH_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AGENT_A2A_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AGENT_A2A_SERVER_URL, "http://a2a"),
        Map.entry(LlmPropertiesConstants.AGENT_A2A_AGENT_ID, "agente-a2a"),
        Map.entry(LlmPropertiesConstants.AGENT_MULTI_MODEL_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AGENT_MULTI_MODEL_DEFAULT_MODEL, "modelo"),
        Map.entry(LlmPropertiesConstants.FERRAMENTA_PROGRESSIVE_DISCLOSURE, "false"),
        Map.entry(LlmPropertiesConstants.FERRAMENTA_DISCOVERY_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.FERRAMENTA_DISCOVERY_SCAN_PACKAGES, "com.c"),
        Map.entry(LlmPropertiesConstants.FERRAMENTA_DISCOVERY_REFRESH_ON_STARTUP, "false"),
        Map.entry(LlmPropertiesConstants.AUDIT_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.AUDIT_TABLE, "AUDIT"),
        Map.entry(LlmPropertiesConstants.HTTP_READ_TIMEOUT, "1000"),
        Map.entry(LlmPropertiesConstants.HTTP_CONNECT_TIMEOUT, "2000"),
        Map.entry(LlmPropertiesConstants.ACP_KILOCODE_CLI_PATH, "/bin/kilo"),
        Map.entry(LlmPropertiesConstants.ACP_WORKING_DIRECTORY, "/tmp"),
        Map.entry(LlmPropertiesConstants.ACP_DEFAULT_MODEL, "modelo-acp"),
        Map.entry(LlmPropertiesConstants.ACP_ENABLED, "false"),
        Map.entry(LlmPropertiesConstants.ACP_SESSION_TIMEOUT_MINUTES, "5"),
        Map.entry(LlmPropertiesConstants.ACP_MAX_SESSIONS_PER_INTEGRATION, "2")
    );

    valores.forEach((chave, valor) -> provider.aplicar(config(chave, valor)));

    assertThat(properties.isEnabled()).isFalse();
    assertThat(properties.getSecurity().getProtectedPaths()).containsExactly("/a/**", "/b/**");
    assertThat(properties.getAgent().getOrchestratorId()).isEqualTo("orq");
    assertThat(properties.getAgent().getToolScanPackages()).containsExactly("com.a", "com.b");
    assertThat(properties.getAgent().isEnabled()).isFalse();
    assertThat(properties.getAgent().getMaxSubAgentTurns()).isEqualTo(7);
    assertThat(properties.getAgent().getSubagentResolver().isEnabled()).isFalse();
    assertThat(properties.getAgent().getSubagentResolver().getType()).isEqualTo("llm");
    assertThat(properties.getAgent().getBuiltInTools().getWebSearch().isEnabled()).isFalse();
    assertThat(properties.getAgent().getA2a().isEnabled()).isFalse();
    assertThat(properties.getAgent().getA2a().getServerUrl()).isEqualTo("http://a2a");
    assertThat(properties.getAgent().getA2a().getAgentId()).isEqualTo("agente-a2a");
    assertThat(properties.getAgent().getMultiModel().isEnabled()).isFalse();
    assertThat(properties.getAgent().getMultiModel().getDefaultModel()).isEqualTo("modelo");
    assertThat(properties.getFerramenta().isProgressiveDisclosure()).isFalse();
    assertThat(properties.getFerramenta().getDiscovery().isEnabled()).isFalse();
    assertThat(properties.getFerramenta().getDiscovery().getScanPackages()).containsExactly("com.c");
    assertThat(properties.getFerramenta().getDiscovery().isRefreshOnStartup()).isFalse();
    assertThat(properties.getAudit().isEnabled()).isFalse();
    assertThat(properties.getAudit().getTable()).isEqualTo("AUDIT");
    assertThat(properties.getHttp().getReadTimeout()).isEqualTo(1000);
    assertThat(properties.getHttp().getConnectTimeout()).isEqualTo(2000);
    assertThat(properties.getAcp().getKilocodeCliPath()).isEqualTo("/bin/kilo");
    assertThat(properties.getAcp().getWorkingDirectory()).isEqualTo("/tmp");
    assertThat(properties.getAcp().getDefaultModel()).isEqualTo("modelo-acp");
    assertThat(properties.getAcp().isEnabled()).isFalse();
    assertThat(properties.getAcp().getSessionTimeoutMinutes()).isEqualTo(5);
    assertThat(properties.getAcp().getMaxSessionsPerIntegration()).isEqualTo(2);
  }

  @Test
  @DisplayName("aplicar com chave permitida mas não mapeada apenas atualiza a lista de configurações")
  void aplicarChaveNaoMapeada() {
    provider.aplicar(config(LlmPropertiesConstants.TEMPERATURE, "1.2"));

    assertThat(provider.getConfigurations())
        .anyMatch(c -> LlmPropertiesConstants.TEMPERATURE.equals(c.getChave())
            && "1.2".equals(c.getValor()));
  }

  @Test
  @DisplayName("aplicar com chave desconhecida não altera o modelo de propriedades")
  void aplicarChaveDesconhecida() {
    String antes = provider.getProperties().getProperty(LlmPropertiesConstants.ENABLED);

    provider.aplicar(config("chave.desconhecida", "x"));

    assertThat(provider.getProperties().getProperty(LlmPropertiesConstants.ENABLED)).isEqualTo(antes);
  }

  @Test
  @DisplayName("caminhos protegidos nulos viram lista vazia ao aplicar")
  void aplicarCaminhosNulos() {
    provider.aplicar(config(LlmPropertiesConstants.SECURITY_PROTECTED_PATHS, null));
    assertThat(properties.getSecurity().getProtectedPaths()).isEmpty();
  }

  @Test
  @DisplayName("caminhos protegidos são divididos por vírgula ao aplicar")
  void aplicarCaminhosPorVirgula() {
    provider.aplicar(config(LlmPropertiesConstants.SECURITY_PROTECTED_PATHS, "/x/**,/y/**"));
    assertThat(properties.getSecurity().getProtectedPaths()).containsExactly("/x/**", "/y/**");
  }
}
