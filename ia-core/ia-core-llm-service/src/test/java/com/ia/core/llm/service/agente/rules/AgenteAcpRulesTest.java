package com.ia.core.llm.service.agente.rules;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("Agente ACP Business Rules Tests")
class AgenteAcpRulesTest {

  private Translator translator;

  {
    translator = Mockito.mock(Translator.class);
    // Default: retorna a própria chave como tradução para simplificar assercoes de codigo
    when(translator.getTranslation(Mockito.anyString())).thenAnswer(inv -> inv.getArgument(0));
  }

  private AgenteDTO dto(String identificador, String titulo,
                        String acpProvider, String acpApiType,
                        String acpBaseUrl, String acpApiKey) {
    return AgenteDTO.builder()
        .identificador(identificador)
        .titulo(titulo)
        .acpProvider(acpProvider)
        .acpApiType(acpApiType)
        .acpBaseUrl(acpBaseUrl)
        .acpApiKey(acpApiKey)
        .build();
  }

  @Test
  @DisplayName("AGENTE_ACP_001 - should pass when provider and base URL are not informed")
  void agp001PassesWhenNoAcpInformed() {
    AgenteChaveApiObrigatoriaAcpRule rule = new AgenteChaveApiObrigatoriaAcpRule(translator);
    AgenteDTO dto = dto("agente.sem.acp", "Agente Sem ACP", null, null, null, null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_001 - should pass when provider, base URL and API key are informed")
  void agp001PassesWhenFullAcpInformed() {
    AgenteChaveApiObrigatoriaAcpRule rule = new AgenteChaveApiObrigatoriaAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.openai", "Agente ACP", "openai", "openai",
        "https://api.openai.com/v1", "sk-1234567890");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_001 - should fail when provider informed without API key")
  void agp001FailsWhenProviderWithoutKey() {
    AgenteChaveApiObrigatoriaAcpRule rule = new AgenteChaveApiObrigatoriaAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.sem.chave", "Agente ACP Sem Chave", "openai", "openai",
        "https://api.openai.com/v1", null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors())
        .anyMatch(e -> e.getField().equals(AgenteDTO.CAMPOS.ACP_API_KEY));
  }

  @Test
  @DisplayName("AGENTE_ACP_001 - should fail when base URL informed without API key")
  void agp001FailsWhenBaseUrlWithoutKey() {
    AgenteChaveApiObrigatoriaAcpRule rule = new AgenteChaveApiObrigatoriaAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.url.sem.chave", "Agente URL Sem Chave", null, null,
        "https://api.openai.com/v1", null);
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors())
        .anyMatch(e -> e.getField().equals(AgenteDTO.CAMPOS.ACP_API_KEY));
  }

  @Test
  @DisplayName("AGENTE_ACP_002 - should pass when base URL is valid")
  void agp002PassesWhenBaseUrlValid() {
    AgenteBaseUrlValidaAcpRule rule = new AgenteBaseUrlValidaAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.valido", "Agente Valido", "openai", "openai",
        "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_002 - should pass when base URL is not informed")
  void agp002PassesWhenBaseUrlNotInformed() {
    AgenteBaseUrlValidaAcpRule rule = new AgenteBaseUrlValidaAcpRule(translator);
    AgenteDTO dto = dto("agente.sem.url", "Agente Sem URL", null, null, null, "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_002 - should fail when base URL is invalid")
  void agp002FailsWhenBaseUrlInvalid() {
    AgenteBaseUrlValidaAcpRule rule = new AgenteBaseUrlValidaAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.invalido", "Agente Invalido", "openai", "openai",
        "http:// exemplo invalido", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors())
        .anyMatch(e -> e.getField().equals(AgenteDTO.CAMPOS.ACP_BASE_URL));
  }

  @Test
  @DisplayName("AGENTE_ACP_003 - should pass when both provider and API type informed")
  void agp003PassesWhenBothInformed() {
    AgenteProviderApiTypeJuntosAcpRule rule = new AgenteProviderApiTypeJuntosAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.ambos", "Agente Ambos", "openai", "openai",
        "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_003 - should pass when neither provider nor API type informed")
  void agp003PassesWhenNeitherInformed() {
    AgenteProviderApiTypeJuntosAcpRule rule = new AgenteProviderApiTypeJuntosAcpRule(translator);
    AgenteDTO dto = dto("agente.sem.tipo", "Agente Sem Tipo", null, null, null, "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_003 - should fail when provider informed without API type")
  void agp003FailsWhenProviderWithoutApiType() {
    AgenteProviderApiTypeJuntosAcpRule rule = new AgenteProviderApiTypeJuntosAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.sem.tipo", "Agente Sem Tipo", "openai", null,
        "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors())
        .anyMatch(e -> e.getField().equals(AgenteDTO.CAMPOS.ACP_PROVIDER)
            || e.getField().equals(AgenteDTO.CAMPOS.ACP_API_TYPE));
  }

  @Test
  @DisplayName("AGENTE_ACP_003 - should fail when API type informed without provider")
  void agp003FailsWhenApiTypeWithoutProvider() {
    AgenteProviderApiTypeJuntosAcpRule rule = new AgenteProviderApiTypeJuntosAcpRule(translator);
    AgenteDTO dto = dto("agente.acp.sem.provider", "Agente Sem Provider", null, "openai",
        "https://api.openai.com/v1", "sk-key");
    ValidationResult result = ValidationResult.create();
    rule.validate(dto, result);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors())
        .anyMatch(e -> e.getField().equals(AgenteDTO.CAMPOS.ACP_PROVIDER)
            || e.getField().equals(AgenteDTO.CAMPOS.ACP_API_TYPE));
  }

  @Test
  @DisplayName("AgenteDTO toString should not expose API key")
  void dtoToStringDoesNotExposeApiKey() {
    AgenteDTO dto = dto("agente.acp.secreto", "Agente Secreto", "openai", "openai",
        "https://api.openai.com/v1", "sk-super-secret-key");
    String toString = dto.toString();
    assertThat(toString).doesNotContain("sk-super-secret-key");
    assertThat(toString).doesNotContain("acpApiKey");
  }
}
