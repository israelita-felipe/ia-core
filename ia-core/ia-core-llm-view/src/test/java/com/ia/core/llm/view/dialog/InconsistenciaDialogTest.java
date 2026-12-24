package com.ia.core.llm.view.dialog;

import com.ia.core.llm.service.model.ontologia.ExplicacaoInconsistenciaDTO;
import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do {@link InconsistenciaDialog}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("InconsistenciaDialog")
class InconsistenciaDialogTest extends LlmVaadinViewTestBase {

  private InconsistenciaDialog dialog;

  @BeforeEach
  void setUp() {
    dialog = new InconsistenciaDialog();
    addToUI(dialog);
  }

  @Test
  @DisplayName("monta o layout com os campos e botões esperados")
  void deveMontarLayout() {
    assertThat(textArea("Explicação")).isNotNull();
    assertThat(textArea("Axiomas Causadores")).isNotNull();
    assertThat(textArea("Sugestões de Correção")).isNotNull();
    assertThat(button("Corrigir Automaticamente")).isNotNull();
    assertThat(button("Fechar")).isNotNull();
    assertThat(descendants(dialog, Span.class)).isNotEmpty();
  }

  @Test
  @DisplayName("usa os tokens de tamanho do diálogo e das áreas de texto")
  void deveUsarTokensDeTamanho() {
    assertThat(dialog.getElement().getProperty("width"))
        .isEqualTo("var(--ia-size-dialog-width-m)");
    assertThat(dialog.getElement().getProperty("height"))
        .isEqualTo("var(--ia-size-dialog-height-m)");
    assertThat(textArea("Explicação").getClassNames())
        .contains("inconsistencia-text-area");
    assertThat(textArea("Axiomas Causadores").getClassNames())
        .contains("inconsistencia-text-area--axiomas");
    assertThat(textArea("Sugestões de Correção").getClassNames())
        .contains("inconsistencia-text-area");
    assertThat(descendants(dialog, HorizontalLayout.class))
        .anyMatch(layout -> layout.getClassNames()
            .contains("inconsistencia-actions"));
  }

  @Test
  @DisplayName("setExplicacao preenche os campos e a gravidade")
  void setExplicacao_devePreencherCampos() {
    dialog.setExplicacao(explicacao("ERROR"));

    assertThat(textArea("Explicação").getValue()).isEqualTo("Explicação natural");
    assertThat(textArea("Axiomas Causadores").getValue())
        .isEqualTo("Axioma 1\nAxioma 2");
    assertThat(textArea("Sugestões de Correção").getValue())
        .isEqualTo("Sugestão 1\nSugestão 2");
    Span gravidade = gravidade();
    assertThat(gravidade.getText()).isEqualTo("Gravidade: ERROR");
    assertThat(gravidade.getClassNames()).contains("inconsistencia-gravidade--error");
  }

  @Test
  @DisplayName("classes por gravidade: WARNING, INFO, desconhecida e nula")
  void getClasseGravidade_deveCobrirTodosOsCasos() {
    assertClasse("WARNING", "inconsistencia-gravidade--warning");
    assertClasse("INFO", "inconsistencia-gravidade--info");
    assertClasse("DEBUG", null);
    assertClasse(null, null);
  }

  @Test
  @DisplayName("gravidade em minúsculas é normalizada")
  void getClasseGravidade_deveNormalizarCaixa() {
    assertClasse("error", "inconsistencia-gravidade--error");
  }

  @Test
  @DisplayName("setExplicacao nula não altera os campos")
  void setExplicacaoNula_naoDeveAlterar() {
    dialog.setExplicacao(explicacao("ERROR"));
    dialog.setExplicacao(null);

    assertThat(textArea("Explicação").getValue()).isEqualTo("Explicação natural");
  }

  @Test
  @DisplayName("corrigir sem explicação não faz nada")
  void corrigirSemExplicacao_naoDeveAlterarSugestoes() {
    button("Corrigir Automaticamente").click();

    assertThat(textArea("Sugestões de Correção").getValue()).isEmpty();
  }

  @Test
  @DisplayName("corrigir com explicação acrescenta o aviso de correção")
  void corrigirComExplicacao_deveAcrescentarAviso() {
    dialog.setExplicacao(explicacao("ERROR"));

    button("Corrigir Automaticamente").click();

    assertThat(textArea("Sugestões de Correção").getValue())
        .contains("[Correção automática iniciada...]");
  }

  @Test
  @DisplayName("fechar fecha o dialog")
  void fechar_deveFechar() {
    dialog.open();

    button("Fechar").click();

    assertThat(dialog.isOpened()).isFalse();
  }

  @Test
  @DisplayName("setTitulo altera o título")
  void setTitulo_deveAlterar() {
    dialog.setTitulo("Novo título");

    assertThat(descendants(dialog, H3.class).get(0).getText())
        .isEqualTo("Novo título");
  }

  @Test
  @DisplayName("limpar zera os campos e a gravidade")
  void limpar_deveZerarCampos() {
    dialog.setExplicacao(explicacao("ERROR"));

    dialog.limpar();

    assertThat(gravidade().getText()).isEmpty();
    assertThat(textArea("Explicação").getValue()).isEmpty();
    assertThat(textArea("Axiomas Causadores").getValue()).isEmpty();
    assertThat(textArea("Sugestões de Correção").getValue()).isEmpty();
  }

  private void assertClasse(String gravidade, String classeEsperada) {
    dialog.setExplicacao(ExplicacaoInconsistenciaDTO.builder()
        .gravidade(gravidade)
        .explicacaoNatural("e")
        .build());

    if (classeEsperada == null) {
      assertThat(gravidade().getClassNames()).doesNotContain(
          "inconsistencia-gravidade--error",
          "inconsistencia-gravidade--warning",
          "inconsistencia-gravidade--info");
    } else {
      assertThat(gravidade().getClassNames()).contains(classeEsperada);
    }
  }

  private ExplicacaoInconsistenciaDTO explicacao(String gravidade) {
    return ExplicacaoInconsistenciaDTO.builder()
        .gravidade(gravidade)
        .explicacaoNatural("Explicação natural")
        .axiomasCausadores(List.of("Axioma 1", "Axioma 2"))
        .sugestoesCorrecao(List.of("Sugestão 1", "Sugestão 2"))
        .build();
  }

  private Span gravidade() {
    return descendants(dialog, Span.class).get(0);
  }

  private TextArea textArea(String label) {
    return descendants(dialog, TextArea.class).stream()
        .filter(area -> label.equals(area.getLabel()))
        .findFirst()
        .orElse(null);
  }

  private Button button(String text) {
    return descendants(dialog, Button.class).stream()
        .filter(b -> text.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static <T extends Component> List<T> descendants(Component root, Class<T> type) {
    List<T> result = new ArrayList<>();
    collect(root, type, result);
    return result;
  }

  private static <T extends Component> void collect(Component component, Class<T> type, List<T> result) {
    if (type.isInstance(component)) {
      result.add(type.cast(component));
    }
    component.getChildren().forEach(child -> collect(child, type, result));
  }
}
