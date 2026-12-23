package com.ia.core.communication.service.grupocontato.rules;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link GrupoContatoNomeObrigatorioRule}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GrupoContatoNomeObrigatorioRule")
class GrupoContatoNomeObrigatorioRuleTest {

  @Mock
  private Translator translator;

  private GrupoContatoNomeObrigatorioRule rule;

  @BeforeEach
  void setUp() {
    rule = new GrupoContatoNomeObrigatorioRule(translator);
  }

  @Test
  @DisplayName("deve expor código da regra")
  void deveExporCodigo() {
    assertThat(rule.getCode()).isEqualTo("GRUPO_CONTATO_RN001");
  }

  @Test
  @DisplayName("deve traduzir nome e descrição")
  void deveTraduzirNomeEDescricao() {
    when(translator.getTranslation(anyString())).thenReturn("traduzido");

    assertThat(rule.getName()).isEqualTo("traduzido");
    assertThat(rule.getDescription()).isEqualTo("traduzido");
    assertThat(rule.getTranslator()).isSameAs(translator);
  }

  @Test
  @DisplayName("deve adicionar erro para DTO nulo")
  void deveAdicionarErroParaDtoNulo() {
    ValidationResult result = ValidationResult.create();

    rule.validate(null, result);

    assertThat(result.hasErrors()).isTrue();
  }

  @Test
  @DisplayName("deve adicionar erro para nome nulo")
  void deveAdicionarErroParaNomeNulo() {
    ValidationResult result = ValidationResult.create();

    rule.validate(GrupoContatoDTO.builder().build(), result);

    assertThat(result.hasErrors()).isTrue();
  }

  @Test
  @DisplayName("deve adicionar erro para nome em branco")
  void deveAdicionarErroParaNomeEmBranco() {
    ValidationResult result = ValidationResult.create();

    rule.validate(GrupoContatoDTO.builder().nome("   ").build(), result);

    assertThat(result.hasErrors()).isTrue();
  }

  @Test
  @DisplayName("deve aceitar nome válido")
  void deveAceitarNomeValido() {
    ValidationResult result = ValidationResult.create();

    rule.validate(GrupoContatoDTO.builder().nome("Equipe").build(), result);

    assertThat(result.hasErrors()).isFalse();
  }
}
