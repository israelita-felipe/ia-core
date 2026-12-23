package com.ia.core.llm.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link ViewLlmAutoConfiguration} e {@link ViewLlmModuleProperties}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("Configuração automática da view LLM")
class ViewLlmAutoConfigurationTest {

  @Test
  @DisplayName("a auto configuração pode ser instanciada")
  void autoConfiguration_deveSerInstanciavel() {
    assertThat(new ViewLlmAutoConfiguration()).isNotNull();
  }

  @Test
  @DisplayName("as propriedades têm os valores padrão esperados")
  void properties_deveTerValoresPadrao() {
    ViewLlmModuleProperties properties = new ViewLlmModuleProperties();

    assertThat(properties.isEnabled()).isTrue();
    assertThat(properties.getSecurity().getProtectedPaths())
        .containsExactly("/mcp/**", "/.well-known/agent-card.json");
    assertThat(properties.getAgent().getOrchestratorId())
        .isEqualTo("ia-core-view-orchestrator");
    assertThat(properties.getAgent().getToolScanPackages()).containsExactly("com.ia");
    assertThat(properties.getAgent().isEnabled()).isTrue();
    assertThat(properties.getAgent().getMaxSubAgentTurns()).isEqualTo(10);
  }

  @Test
  @DisplayName("as propriedades aninhadas são mutáveis")
  void properties_devePermitirAlteracao() {
    ViewLlmModuleProperties properties = new ViewLlmModuleProperties();
    properties.setEnabled(false);
    properties.getAgent().setEnabled(false);
    properties.getAgent().setMaxSubAgentTurns(3);

    assertThat(properties.isEnabled()).isFalse();
    assertThat(properties.getAgent().isEnabled()).isFalse();
    assertThat(properties.getAgent().getMaxSubAgentTurns()).isEqualTo(3);
  }
}
