package com.ia.core.view.components.properties;

import com.ia.core.view.theme.ThemeState;
import com.ia.core.view.theme.ViewTheme;
import com.ia.core.view.theme.ViewThemeContext;
import com.vaadin.flow.component.Component;

/**
 * Resolve e aplica variantes semânticas agnósticas de tema.
 *
 * <p>Classes base compartilhadas usam esta abstração em vez de referenciar
 * variantes nativas de um tema diretamente: a intenção ({@link ViewVariant}) é
 * mapeada para a variante nativa ou classe CSS do tema ativo (Lumo ou MD3) e
 * para a aparência clara/escura. O tema e a aparência correntes vêm de
 * {@link ViewThemeContext}; quando não há contexto valem os padrões Lumo e
 * aparência clara.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasViewVariants {

  /**
   * Resolve a intenção para o tema e aparência correntes.
   *
   * @param variant intenção semântica (obrigatória)
   * @return o estilo resolvido
   */
  default ViewVariantStyle resolveViewVariant(ViewVariant variant) {
    return resolveViewVariant(variant, ViewThemeContext.getTheme(),
      ViewThemeContext.getAppearance());
  }

  /**
   * Resolve a intenção para o tema e aparência informados.
   *
   * @param variant    intenção semântica (obrigatória)
   * @param theme      tema ativo ({@code null} resolve para Lumo)
   * @param appearance aparência ({@code null} resolve para clara)
   * @return o estilo resolvido
   */
  default ViewVariantStyle resolveViewVariant(ViewVariant variant,
                                              ViewTheme theme,
                                              ThemeState appearance) {
    return ViewVariantStyle.resolve(variant, theme, appearance);
  }

  /**
   * Aplica a intenção ao componente usando o tema e aparência correntes.
   *
   * @param component componente alvo (pode ser null, quando nada é feito)
   * @param variant   intenção semântica
   * @return o estilo aplicado, ou {@code null} quando o componente é null
   */
  default ViewVariantStyle applyViewVariant(Component component,
                                            ViewVariant variant) {
    return applyViewVariant(component, variant, ViewThemeContext.getTheme(),
      ViewThemeContext.getAppearance());
  }

  /**
   * Aplica a intenção ao componente usando o tema e aparência informados.
   *
   * @param component  componente alvo (pode ser null, quando nada é feito)
   * @param variant    intenção semântica
   * @param theme      tema ativo ({@code null} resolve para Lumo)
   * @param appearance aparência ({@code null} resolve para clara)
   * @return o estilo aplicado, ou {@code null} quando o componente é null
   */
  default ViewVariantStyle applyViewVariant(Component component,
                                            ViewVariant variant,
                                            ViewTheme theme,
                                            ThemeState appearance) {
    if (component == null) {
      return null;
    }
    ViewVariantStyle style = resolveViewVariant(variant, theme, appearance);
    style.applyTo(component);
    return style;
  }
}
