package com.ia.core.view.components.properties;

import com.ia.core.view.theme.ThemeState;
import com.ia.core.view.theme.ViewTheme;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasTheme;
import com.vaadin.flow.component.notification.Notification;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Resultado da resolução de {@link ViewVariant} para um tema e aparência.
 *
 * <p>Além da variante nativa e da classe CSS semântica, o resultado registra o
 * tema e a aparência usados, para que chamadores e testes verifiquem a matriz
 * intenção × tema × aparência. A aparência não altera nomes: as cores vêm dos
 * tokens {@code --ia-*} (claro/escuro) definidos em {@code ia-tokens.css}.
 *
 * @param variant     intenção semântica resolvida
 * @param theme       tema ativo usado na resolução
 * @param appearance  aparência usada na resolução
 * @param themeNames  nomes de tema nativos aplicados
 * @param cssClasses  classes CSS aplicadas (sempre inclui a semântica)
 * @param cssFallback {@code true} quando o tema não tem variante nativa
 * @author Israel Araújo
 * @since 1.0.0
 */
public record ViewVariantStyle(
  ViewVariant variant,
  ViewTheme theme,
  ThemeState appearance,
  List<String> themeNames,
  Set<String> cssClasses,
  boolean cssFallback) {

  /**
   * Valida e normaliza o resultado.
   *
   * @param variant     intenção semântica (obrigatória)
   * @param theme       tema ativo ({@code null} resolve para Lumo)
   * @param appearance  aparência ({@code null} resolve para clara)
   * @param themeNames  nomes de tema aplicados
   * @param cssClasses  classes CSS aplicadas
   * @param cssFallback indica ausência de variante nativa
   */
  public ViewVariantStyle {
    Objects.requireNonNull(variant, "variant");
    theme = theme == null ? ViewTheme.LUMO : theme;
    appearance = appearance == null ? ThemeState.LIGHT : appearance;
    themeNames = themeNames == null ? List.of() : List.copyOf(themeNames);
    cssClasses = cssClasses == null ? Set.of() : Set.copyOf(cssClasses);
  }

  /**
   * Resolve a intenção para o tema e aparência informados.
   *
   * @param variant    intenção semântica (obrigatória)
   * @param theme      tema ativo ({@code null} resolve para Lumo)
   * @param appearance aparência ({@code null} resolve para clara)
   * @return o estilo resolvido
   */
  public static ViewVariantStyle resolve(ViewVariant variant, ViewTheme theme,
                                         ThemeState appearance) {
    Objects.requireNonNull(variant, "variant");
    ViewTheme resolvedTheme = theme == null ? ViewTheme.LUMO : theme;
    ThemeState resolvedAppearance =
      appearance == null ? ThemeState.LIGHT : appearance;
    Set<String> cssClasses = new LinkedHashSet<>();
    cssClasses.add(variant.cssClassName());
    return new ViewVariantStyle(variant, resolvedTheme, resolvedAppearance,
      variant.themeNames(resolvedTheme), cssClasses,
      variant.usesCssFallback(resolvedTheme));
  }

  /**
   * Aplica o resultado ao componente: nomes de tema (quando o componente
   * implementa {@link HasTheme}) e classes CSS.
   *
   * <p>Componente {@code null} é ignorado.
   *
   * @param component componente alvo
   */
  public void applyTo(Component component) {
    if (component == null) {
      return;
    }
    if (component instanceof HasTheme themed) {
      themeNames.forEach(themed::addThemeName);
    }
    if (component instanceof Notification notification) {
      variant.notificationVariant(theme)
        .ifPresent(notification::addThemeVariants);
    }
    cssClasses.forEach(component::addClassName);
  }
}
