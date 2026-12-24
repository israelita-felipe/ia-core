package com.ia.core.view.components.properties;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasButtonCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasButtonCreator")
class HasButtonCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("cria botão com label, ajuda e largura natural")
  void deveCriarBotaoComLabelEAjuda() {
    Button button = creator.createButton("Salvar", "Grava o registro");

    assertThat(button.getText()).isEqualTo("Salvar");
    assertThat(button.getTooltip().getText()).isEqualTo("Grava o registro");
    assertThat(button.getWidth()).isNotEqualTo("100%");
  }

  @Test
  @DisplayName("não cria tooltip quando a ajuda é nula ou vazia")
  void naoDeveCriarTooltipSemAjuda() {
    assertThat(creator.createButton("Ok", null).getTooltip().getText()).isNull();
    assertThat(creator.createButton("Ok", "   ").getTooltip().getText())
      .isNull();
  }

  @Test
  @DisplayName("ícone é decorativo e a variante é aplicada")
  void deveCriarBotaoComIconeDecorativoEVariante() {
    Icon icon = VaadinIcon.SEARCH.create();

    Button button = creator.createButton("Buscar", null, icon,
                                         ButtonVariant.LUMO_PRIMARY);

    assertThat(button.getIcon()).isSameAs(icon);
    assertThat(icon.getElement().getAttribute("aria-hidden")).isEqualTo("true");
    assertThat(button.getThemeNames()).contains("primary");
  }

  @Test
  @DisplayName("botão somente ícone tem aria-label como nome acessível")
  void deveCriarBotaoSomenteIconeComAriaLabel() {
    Icon icon = VaadinIcon.CLOSE.create();

    Button button = creator.createIconButton("Fechar", "Fecha o diálogo",
                                             icon,
                                             ButtonVariant.LUMO_TERTIARY);

    assertThat(button.getText()).isEmpty();
    assertThat(button.getAriaLabel()).contains("Fechar");
    assertThat(button.getTooltip().getText()).isEqualTo("Fecha o diálogo");
    assertThat(icon.getElement().getAttribute("aria-hidden")).isEqualTo("true");
    assertThat(button.getThemeNames()).contains("tertiary");
  }
}
