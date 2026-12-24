package com.ia.core.view.theme;

/**
 * Tema ativo da camada View.
 *
 * <p>Lumo é o tema padrão do ia-core e o Material Design 3 (MD3) é um tema
 * suportado, ativado por {@code ia-core.view.theme=md3}. A variante semântica
 * de um componente depende deste eixo: cada intenção é mapeada para a
 * variante/classe que o tema ativo reconhece (ver {@code ViewVariant}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum ViewTheme {

  /** Tema padrão do Vaadin e do ia-core. */
  LUMO,

  /** Material Design 3, ativo com {@code data-md3-theme="active"}. */
  MD3;

  /**
   * Normaliza o nome configurado para o tema correspondente.
   *
   * <p>Valores desconhecidos ou nulos resolvem para {@link #LUMO}, que é o
   * tema padrão documentado.
   *
   * @param themeName nome do tema ({@code lumo} ou {@code md3})
   * @return o tema correspondente, nunca {@code null}
   */
  public static ViewTheme fromName(String themeName) {
    if (themeName != null
        && Md3ThemeStrategy.NAME.equalsIgnoreCase(themeName.trim())) {
      return MD3;
    }
    return LUMO;
  }

  /**
   * @return {@code true} quando este é o tema Material Design 3
   */
  public boolean isMd3() {
    return this == MD3;
  }
}
