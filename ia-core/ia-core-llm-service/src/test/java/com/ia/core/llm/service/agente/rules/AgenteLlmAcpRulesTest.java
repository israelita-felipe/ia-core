package com.ia.core.llm.service.agente.rules;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("Agente LLM ACP Business Rules Tests (LLM_ACP_004, LLM_ACP_005, LLM_ACP_006)")
class AgenteLlmAcpRulesTest {

  private Translator translator;

  {
    translator = mock(Translator.class);
    when(translator.getTranslation(Mockito.anyString())).thenAnswer(inv -> inv.getArgument(0));
  }

  private AgenteDTO dto(String identificador, String titulo,
                        Boolean ativo,
                        String acpProvider, String acpApiType,
                        String acpBaseUrl, String acpApiKey) {
    return AgenteDTO.builder()
        .identificador(identificador)
        .titulo(titulo)
        .ativo(ativo)
        .acpProvider(acpProvider)
        .acpApiType(acpApiType)
        .acpBaseUrl(acpBaseUrl)
        .acpApiKey(acpApiKey)
        .build();
  }

  private LlmConfigurationProvider createLlmConfigurationProvider(Object... fieldValues) throws Exception {
    LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
    LlmModuleProperties properties = new LlmModuleProperties();
    when(provider.getLlmModuleProperties()).thenReturn(properties);
    for (int i = 0; i < fieldValues.length; i += 2) {
      String fieldName = (String) fieldValues[i];
      Object value = fieldValues[i + 1];
      Field field = LlmModuleProperties.class.getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(properties, value);
    }
    return provider;
  }

  // ========================================================================
  // LLM_ACP_004 - AgenteEndpointAcpObrigatorioRule (ERRO)
  // ========================================================================

  @Test
  @DisplayName("LLM_ACP_004 - should pass when agent is not active")
  void llmAcp004PassesWhenAgentNotActive() {
    AgenteEndpointAcpObrigatorioRule rule = new AgenteEndpointAcpObrigatorioRule(translator);
    AgenteDTO dto = dto("agente.inativo", "Agente Inativo", false,
        "openai", "openai", "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_004 - should pass when agent is active and ACP base URL is informed")
  void llmAcp004PassesWhenActiveWithBaseUrl() {
    AgenteEndpointAcpObrigatorioRule rule = new AgenteEndpointAcpObrigatorioRule(translator);
    AgenteDTO dto = dto("agente.ativo.acp", "Agente Ativo ACP", true,
        "openai", "openai", "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_004 - should pass when agent is active but no ACP communication requested")
  void llmAcp004PassesWhenActiveWithoutAcp() {
    AgenteEndpointAcpObrigatorioRule rule = new AgenteEndpointAcpObrigatorioRule(translator);
    AgenteDTO dto = dto("agente.ativo.sem.acp", "Agente Ativo Sem ACP", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_004 - should fail when agent is active, ACP requested, but base URL is missing")
  void llmAcp004FailsWhenActiveAcpWithoutBaseUrl() {
    AgenteEndpointAcpObrigatorioRule rule = new AgenteEndpointAcpObrigatorioRule(translator);
    AgenteDTO dto = dto("agente.ativo.acp.sem.url", "Agente Ativo ACP Sem URL", true,
        "openai", "openai", null, "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrorsByField(AgenteDTO.CAMPOS.ACP_BASE_URL))
        .isNotEmpty();
    assertThat(result.getErrorsByField(AgenteDTO.CAMPOS.ACP_BASE_URL).get(0).getSeverity())
        .isEqualTo(com.ia.core.service.validators.Severity.ERROR);
  }

  // ========================================================================
  // LLM_ACP_005 - AgenteTimeoutRetryAcpConfiguradoRule (AVISO)
  // ========================================================================

  @Test
  @DisplayName("LLM_ACP_005 - should pass when LlmConfig has timeout and retry configured")
  void llmAcp005PassesWhenLlmConfigConfigured() throws Exception {
    LlmConfigurationProvider llmConfig = createLlmConfigurationProvider("timeoutSeconds", 30, "retryAttempts", 3);

    AgenteTimeoutRetryAcpConfiguradoRule rule = new AgenteTimeoutRetryAcpConfiguradoRule(translator, llmConfig);
    AgenteDTO dto = dto("agente.qualquer", "Agente Qualquer", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_005 - should warn when LlmConfig timeoutSeconds is not configured")
  void llmAcp005WarnsWhenTimeoutNotConfigured() throws Exception {
    LlmConfigurationProvider llmConfig = createLlmConfigurationProvider("timeoutSeconds", null, "retryAttempts", 3);

    AgenteTimeoutRetryAcpConfiguradoRule rule = new AgenteTimeoutRetryAcpConfiguradoRule(translator, llmConfig);
    AgenteDTO dto = dto("agente.qualquer", "Agente Qualquer", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrorsBySeverity(com.ia.core.service.validators.Severity.WARNING))
        .isNotEmpty();
  }

  @Test
  @DisplayName("LLM_ACP_005 - should warn when LlmConfig retryAttempts is not configured")
  void llmAcp005WarnsWhenRetryNotConfigured() throws Exception {
    LlmConfigurationProvider llmConfig = createLlmConfigurationProvider("timeoutSeconds", 30, "retryAttempts", null);

    AgenteTimeoutRetryAcpConfiguradoRule rule = new AgenteTimeoutRetryAcpConfiguradoRule(translator, llmConfig);
    AgenteDTO dto = dto("agente.qualquer", "Agente Qualquer", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrorsBySeverity(com.ia.core.service.validators.Severity.WARNING))
        .isNotEmpty();
  }

  @Test
  @DisplayName("LLM_ACP_005 - should warn when both timeoutSeconds and retryAttempts are not configured")
  void llmAcp005WarnsWhenBothNotConfigured() throws Exception {
    LlmConfigurationProvider llmConfig = createLlmConfigurationProvider("timeoutSeconds", null, "retryAttempts", null);

    AgenteTimeoutRetryAcpConfiguradoRule rule = new AgenteTimeoutRetryAcpConfiguradoRule(translator, llmConfig);
    AgenteDTO dto = dto("agente.qualquer", "Agente Qualquer", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrorsBySeverity(com.ia.core.service.validators.Severity.WARNING))
        .hasSize(2);
  }

  // ========================================================================
  // LLM_ACP_006 - AgenteChaveApiNaoExpostaRule (ERRO)
  // ========================================================================

  @Test
  @DisplayName("LLM_ACP_006 - should pass when agent is not active")
  void llmAcp006PassesWhenAgentNotActive() {
    AgenteChaveApiNaoExpostaRule rule = new AgenteChaveApiNaoExpostaRule(translator);
    AgenteDTO dto = dto("agente.inativo", "Agente Inativo", false,
        "openai", "openai", "https://api.openai.com/v1", null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_006 - should pass when agent is active, ACP configured, and API key is present")
  void llmAcp006PassesWhenActiveAcpWithKey() {
    AgenteChaveApiNaoExpostaRule rule = new AgenteChaveApiNaoExpostaRule(translator);
    AgenteDTO dto = dto("agente.ativo.acp", "Agente Ativo ACP", true,
        "openai", "openai", "https://api.openai.com/v1", "sk-1234567890");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_006 - should pass when agent is active but no ACP configured")
  void llmAcp006PassesWhenActiveWithoutAcp() {
    AgenteChaveApiNaoExpostaRule rule = new AgenteChaveApiNaoExpostaRule(translator);
    AgenteDTO dto = dto("agente.ativo.sem.acp", "Agente Ativo Sem ACP", true,
        null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_006 - should fail when agent is active, ACP configured, but API key is missing")
  void llmAcp006FailsWhenActiveAcpWithoutKey() {
    AgenteChaveApiNaoExpostaRule rule = new AgenteChaveApiNaoExpostaRule(translator);
    AgenteDTO dto = dto("agente.ativo.acp.sem.chave", "Agente Ativo ACP Sem Chave", true,
        "openai", "openai", "https://api.openai.com/v1", null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrorsByField(AgenteDTO.CAMPOS.ACP_API_KEY))
        .isNotEmpty();
    assertThat(result.getErrorsByField(AgenteDTO.CAMPOS.ACP_API_KEY).get(0).getSeverity())
        .isEqualTo(com.ia.core.service.validators.Severity.ERROR);
  }
}
