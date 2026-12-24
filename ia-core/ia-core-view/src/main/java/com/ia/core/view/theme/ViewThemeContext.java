package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

/**
 * Contexto corrente de tema e aparência da camada View.
 *
 * <p>O tema é configurado por aplicação ({@code ia-core.view.theme}) e aplicado
 * por UI em {@link ThemeRuntimeInitializer}; o {@link Md3ThemeManager}
 * sincroniza o tema e a aparência correntes na sessão para que classes base
 * (por exemplo as que implementam {@code HasViewVariants}) resolvam a variante
 * do tema ativo sem depender de JavaScript ou do DOM do cliente.
 *
 * <p>Sem sessão Vaadin ativa - como em testes unitários puros - os padrões
 * documentados são {@link ViewTheme#LUMO} e {@link ThemeState#LIGHT}.
 *
 * <p>Limitação documentada: o contexto é armazenado por sessão. Múltiplas UIs
 * da mesma sessão (abas do navegador) compartilham o último tema/aparência
 * sincronizados; alternar o dark mode em uma aba atualiza o contexto de todas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class ViewThemeContext {

  private ViewThemeContext() {
    // Classe utilitária
  }

  /**
   * @return o tema ativo, {@link ViewTheme#LUMO} quando não há contexto
   */
  public static ViewTheme getTheme() {
    Object value = getAttribute(ViewTheme.class);
    return value instanceof ViewTheme theme ? theme : ViewTheme.LUMO;
  }

  /**
   * @return a aparência ativa, {@link ThemeState#LIGHT} quando não há contexto
   */
  public static ThemeState getAppearance() {
    Object value = getAttribute(ThemeState.class);
    return value instanceof ThemeState state ? state : ThemeState.LIGHT;
  }

  /**
   * Sincroniza o tema ativo na sessão da UI informada.
   *
   * @param ui    UI alvo ({@code null} ou sem sessão é ignorado)
   * @param theme tema ativo ({@code null} é ignorado)
   */
  public static void setTheme(UI ui, ViewTheme theme) {
    setAttribute(ui, ViewTheme.class, theme);
  }

  /**
   * Sincroniza a aparência ativa na sessão da UI informada.
   *
   * @param ui         UI alvo ({@code null} ou sem sessão é ignorado)
   * @param appearance aparência ativa ({@code null} é ignorado)
   */
  public static void setAppearance(UI ui, ThemeState appearance) {
    setAttribute(ui, ThemeState.class, appearance);
  }

  private static Object getAttribute(Class<?> type) {
    VaadinSession session = VaadinSession.getCurrent();
    return session == null ? null : session.getAttribute(type);
  }

  private static <T> void setAttribute(UI ui, Class<T> type, T value) {
    if (ui == null || ui.getSession() == null || value == null) {
      return;
    }
    ui.getSession().setAttribute(type, value);
  }
}
