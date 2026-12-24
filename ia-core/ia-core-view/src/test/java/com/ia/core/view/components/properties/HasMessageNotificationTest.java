package com.ia.core.view.components.properties;

import com.ia.core.view.theme.ThemeState;
import com.ia.core.view.theme.ViewTheme;
import com.ia.core.view.theme.ViewThemeContext;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

/**
 * Testes de {@link HasMessageNotification}: as mensagens usam
 * {@link ViewVariant} e nenhuma variante {@code LUMO_*} é referenciada pela
 * classe base compartilhada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasMessageNotification")
class HasMessageNotificationTest {

  /** Implementação mínima para exercitar os métodos default. */
  static class TestView implements HasMessageNotification {
  }

  private final TestView view = new TestView();

  /** Referência forte: UI.setCurrent guarda apenas referência fraca. */
  private UI ui;

  @BeforeEach
  void setUp() {
    ui = new UI();
    UI.setCurrent(ui);
  }

  @AfterEach
  void tearDown() {
    UI.setCurrent(null);
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("erro usa a variante de erro do Lumo por padrão")
  void shouldUseLumoErrorByDefault() {
    Notification notification = view.showErrorMessage("Falha");

    assertThat(notification.hasThemeName("error")).isTrue();
    assertThat(notification.hasThemeName("md3")).isFalse();
    assertThat(notification.getElement().getClassList())
      .contains("ia-variant-error");
    assertThat(notification.isOpened()).isTrue();
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("mapeia cada atalho para a sua intenção")
  void shouldMapEachHelperToItsIntent() {
    assertThat(view.showErrorMessage("x").getThemeNames()).contains("error");
    assertThat(view.showMessage("x").getThemeNames()).contains("contrast");
    assertThat(view.showPrimaryMessage("x").getThemeNames()).contains("primary");
    assertThat(view.showSucessMessage("x").getThemeNames()).contains("success");
    assertThat(view.showWarnMessage("x").getThemeNames()).contains("warning");
    // Lumo não tem variante de informação: a primária é o fallback documentado
    assertThat(view.showInfoMessage("x").getThemeNames()).contains("primary");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("com MD3 ativo usa os nomes de tema do MD3")
  void shouldUseMd3ThemeNamesWhenMd3Active() {
    try (MockedStatic<ViewThemeContext> context =
           mockStatic(ViewThemeContext.class)) {
      context.when(ViewThemeContext::getTheme).thenReturn(ViewTheme.MD3);
      context.when(ViewThemeContext::getAppearance).thenReturn(ThemeState.DARK);

      Notification notification = view.showErrorMessage("Falha");

      assertThat(notification.getThemeNames()).contains("md3", "error");
      assertThat(notification.getElement().getClassList())
        .contains("ia-variant-error");
    }
  }
}
