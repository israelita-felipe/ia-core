package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link ViewThemeContext}: padrões sem sessão e sincronização do
 * tema/aparência na sessão Vaadin.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ViewThemeContext")
class ViewThemeContextTest {

  @Test
  @DisplayName("sem sessão usa os padrões Lumo e aparência clara")
  void shouldDefaultToLumoAndLightWithoutSession() {
    try (MockedStatic<VaadinSession> session =
           mockStatic(VaadinSession.class)) {
      session.when(VaadinSession::getCurrent).thenReturn(null);

      assertThat(ViewThemeContext.getTheme()).isEqualTo(ViewTheme.LUMO);
      assertThat(ViewThemeContext.getAppearance()).isEqualTo(ThemeState.LIGHT);
    }
  }

  @Test
  @DisplayName("lê tema e aparência da sessão corrente")
  void shouldReadThemeAndAppearanceFromSession() {
    VaadinSession session = mock(VaadinSession.class);
    when(session.getAttribute(ViewTheme.class)).thenReturn(ViewTheme.MD3);
    when(session.getAttribute(ThemeState.class)).thenReturn(ThemeState.DARK);

    try (MockedStatic<VaadinSession> current =
           mockStatic(VaadinSession.class)) {
      current.when(VaadinSession::getCurrent).thenReturn(session);

      assertThat(ViewThemeContext.getTheme()).isEqualTo(ViewTheme.MD3);
      assertThat(ViewThemeContext.getAppearance()).isEqualTo(ThemeState.DARK);
    }
  }

  @Test
  @DisplayName("sincroniza tema e aparência na sessão da UI")
  void shouldSyncThemeAndAppearanceInSession() {
    UI ui = mock(UI.class);
    VaadinSession session = mock(VaadinSession.class);
    when(ui.getSession()).thenReturn(session);

    ViewThemeContext.setTheme(ui, ViewTheme.MD3);
    ViewThemeContext.setAppearance(ui, ThemeState.DARK);

    verify(session).setAttribute(ViewTheme.class, ViewTheme.MD3);
    verify(session).setAttribute(ThemeState.class, ThemeState.DARK);
  }

  @Test
  @DisplayName("ignora UI sem sessão e valores nulos")
  void shouldIgnoreUiWithoutSessionAndNullValues() {
    UI ui = mock(UI.class);
    when(ui.getSession()).thenReturn(null);

    assertThatCode(() -> {
      ViewThemeContext.setTheme(ui, ViewTheme.MD3);
      ViewThemeContext.setAppearance(null, ThemeState.DARK);
    }).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("normaliza o nome do tema")
  void shouldNormalizeThemeName() {
    assertThat(ViewTheme.fromName("MD3")).isEqualTo(ViewTheme.MD3);
    assertThat(ViewTheme.fromName(" md3 ")).isEqualTo(ViewTheme.MD3);
    assertThat(ViewTheme.fromName("lumo")).isEqualTo(ViewTheme.LUMO);
    assertThat(ViewTheme.fromName(null)).isEqualTo(ViewTheme.LUMO);
  }
}
