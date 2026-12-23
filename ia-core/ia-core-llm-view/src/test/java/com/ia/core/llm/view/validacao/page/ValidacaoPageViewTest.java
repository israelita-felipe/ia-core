package com.ia.core.llm.view.validacao.page;

import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.ia.core.llm.view.validacao.ValidacaoManager;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Pre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes da {@link ValidacaoPageView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("ValidacaoPageView")
class ValidacaoPageViewTest extends LlmVaadinViewTestBase {

  private ValidacaoPageView view;

  @BeforeEach
  void setUp() {
    view = new ValidacaoPageView(mock(ValidacaoManager.class));
    addToUI(view);
  }

  @Test
  @DisplayName("valida a ontologia ao clicar no botão")
  void validar_deveExibirResultado() {
    Pre resultado = descendants(view, Pre.class).get(0);
    assertThat(resultado.getText()).contains("Clique em 'Validar'");

    button("Validar Ontologia Atual").click();

    assertThat(resultado.getText())
        .contains("consistente=true");
  }

  private Button button(String text) {
    return descendants(view, Button.class).stream()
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
