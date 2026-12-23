package com.ia.core.llm.service.agente.rules;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Cobre os metadados e os ramos defensivos (DTO nulo, campos opcionais) das
 * regras de negócio de {@link AgenteDTO}.
 */
class AgenteRulesMetadataTest {

  private Translator translator;
  private LlmConfigurationProvider configurationProvider;

  @BeforeEach
  void setUp() {
    translator = mock(Translator.class);
    when(translator.getTranslation(anyString())).thenAnswer(inv -> inv.getArgument(0));
    configurationProvider = mock(LlmConfigurationProvider.class);
    when(configurationProvider.getLlmModuleProperties()).thenReturn(new LlmModuleProperties());
  }

  private List<BusinessRule<AgenteDTO>> regrasQueIgnoramDtoNulo() {
    return List.of(
        new AgenteBaseUrlValidaAcpRule(translator),
        new AgenteChaveApiObrigatoriaAcpRule(translator),
        new AgenteChaveApiNaoExpostaRule(translator),
        new AgenteEndpointAcpObrigatorioRule(translator),
        new AgenteIdentificadorUnicoRule(translator),
        new AgenteProviderApiTypeJuntosAcpRule(translator),
        new AgenteTimeoutRetryAcpConfiguradoRule(translator, configurationProvider));
  }

  @Test
  @DisplayName("todas as regras expõem código, nome e descrição")
  void metadados() {
    List<BusinessRule<AgenteDTO>> regras = new java.util.ArrayList<>(regrasQueIgnoramDtoNulo());
    regras.add(new AgenteTituloObrigatorioRule(translator));
    for (BusinessRule<AgenteDTO> regra : regras) {
      assertThat(regra.getCode()).isNotBlank();
      assertThat(regra.getName()).isNotBlank();
      assertThat(regra.getDescription()).isNotBlank();
    }
  }

  @Test
  @DisplayName("regras que ignoram DTO nulo não falham com DTO nulo")
  void ignoraDtoNulo() {
    for (BusinessRule<AgenteDTO> regra : regrasQueIgnoramDtoNulo()) {
      ValidationResult result = ValidationResult.create();
      regra.validate(null, result);
      assertThat(result.hasErrors())
          .as("regra %s não deve falhar com DTO nulo", regra.getCode())
          .isFalse();
    }
  }

  @Test
  @DisplayName("AGENTE_RN002 - título válido passa, título em branco e DTO nulo falham")
  void tituloObrigatorio() {
    AgenteTituloObrigatorioRule regra = new AgenteTituloObrigatorioRule(translator);

    ValidationResult valido = ValidationResult.create();
    regra.validate(AgenteDTO.builder().titulo("Agente").build(), valido);
    assertThat(valido.hasErrors()).isFalse();

    ValidationResult emBranco = ValidationResult.create();
    regra.validate(AgenteDTO.builder().titulo("   ").build(), emBranco);
    assertThat(emBranco.hasErrors()).isTrue();
    assertThat(emBranco.getErrorsByField(AgenteDTO.CAMPOS.TITULO)).isNotEmpty();

    ValidationResult nulo = ValidationResult.create();
    regra.validate(null, nulo);
    assertThat(nulo.hasErrors()).isTrue();
  }

  @Test
  @DisplayName("AGENTE_RN001 - identificador nulo ou informado não gera erro")
  void identificadorUnico() {
    AgenteIdentificadorUnicoRule regra = new AgenteIdentificadorUnicoRule(translator);

    ValidationResult semIdentificador = ValidationResult.create();
    regra.validate(AgenteDTO.builder().build(), semIdentificador);
    assertThat(semIdentificador.hasErrors()).isFalse();

    ValidationResult comIdentificador = ValidationResult.create();
    regra.validate(AgenteDTO.builder().identificador("agente-1").build(), comIdentificador);
    assertThat(comIdentificador.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("LLM_ACP_004 - ativo nulo passa; ACP solicitado por modelo/sessão/chave exige base URL")
  void endpointAcpObrigatorio() {
    AgenteEndpointAcpObrigatorioRule regra = new AgenteEndpointAcpObrigatorioRule(translator);

    ValidationResult ativoNulo = ValidationResult.create();
    regra.validate(AgenteDTO.builder().ativo(null).build(), ativoNulo);
    assertThat(ativoNulo.hasErrors()).isFalse();

    for (AgenteDTO dto : List.of(
        AgenteDTO.builder().ativo(true).acpModel("gpt").build(),
        AgenteDTO.builder().ativo(true).acpSessionMode("stream").build(),
        AgenteDTO.builder().ativo(true).acpApiKey("sk").build())) {
      ValidationResult result = ValidationResult.create();
      regra.validate(dto, result);
      assertThat(result.hasErrors()).isTrue();
      assertThat(result.getErrorsByField(AgenteDTO.CAMPOS.ACP_BASE_URL)).isNotEmpty();
    }
  }

  @Test
  @DisplayName("LLM_ACP_006 - ativo nulo passa; base URL configurada sem chave falha")
  void chaveApiNaoExposta() {
    AgenteChaveApiNaoExpostaRule regra = new AgenteChaveApiNaoExpostaRule(translator);

    ValidationResult ativoNulo = ValidationResult.create();
    regra.validate(AgenteDTO.builder().ativo(null).build(), ativoNulo);
    assertThat(ativoNulo.hasErrors()).isFalse();

    ValidationResult comUrlSemChave = ValidationResult.create();
    regra.validate(AgenteDTO.builder().ativo(true)
        .acpBaseUrl("https://api.openai.com/v1").build(), comUrlSemChave);
    assertThat(comUrlSemChave.getErrorsByField(AgenteDTO.CAMPOS.ACP_API_KEY)).isNotEmpty();
  }

  @Test
  @DisplayName("LLM_ACP_005 - provider nulo é ignorado")
  void timeoutRetryProviderNulo() {
    AgenteTimeoutRetryAcpConfiguradoRule regra =
        new AgenteTimeoutRetryAcpConfiguradoRule(translator, null);
    ValidationResult result = ValidationResult.create();
    regra.validate(AgenteDTO.builder().build(), result);
    assertThat(result.hasErrors()).isFalse();
  }

  @Test
  @DisplayName("AGENTE_ACP_002 - base URL nula ou em branco passa")
  void baseUrlNulaOuEmBranco() {
    AgenteBaseUrlValidaAcpRule regra = new AgenteBaseUrlValidaAcpRule(translator);

    ValidationResult nula = ValidationResult.create();
    regra.validate(AgenteDTO.builder().build(), nula);
    assertThat(nula.hasErrors()).isFalse();

    ValidationResult emBranco = ValidationResult.create();
    regra.validate(AgenteDTO.builder().acpBaseUrl("   ").build(), emBranco);
    assertThat(emBranco.hasErrors()).isFalse();
  }
}
