package com.ia.core.view.theme;

/**
 * Tema ativo da camada View.
 *
 * <p>Lumo é o tema padrão do Vaadin, o Material Design 3 (MD3) é um tema
 * suportado e o Aura é o tema padrão do Vaadin 24+. Cada tema é ativado pela
 * propriedade {@code ia-core.view.theme} com os valores {@code lumo}, {@code
 * md3} ou {@code aura}. A variante semântica de um componente depende deste
 * eixo: cada intenção é mapeada para a variante/classe que o tema ativo
 * reconhece (ver {@code ViewVariant}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum ViewTheme {

  /** Tema padrão do Vaadin e do ia-core. */
  LUMO,

  /** Material Design 3, ativo com {@code data-md3-theme="active"}. */
  MD3,

  /** Aura, tema padrão do Vaadin 24+. */
  AURA;

  /**
   * Normaliza o nome configurado para o tema correspondente.
   *
   * <p>Valores desconhecidos ou nulos resolvem para {@link #LUMO}, que é o
   * tema padrão documentado.
   *
   * @param themeName nome do tema ({@code lumo}, {@code md3} ou {@code aura})
   * @return o tema correspondente, nunca {@code null}
   */
  public static ViewTheme fromName(String themeName) {
    if (themeName != null) {
      String normalized = themeName.trim().toLowerCase();
      switch (normalized) {
        case "md3":
          return MD3;
        case "aura":
          return AURA;
        default:
          return LUMO;
      }
    }
    return LUMO;
  }

  /**
   * @return {@code true} quando este é o tema Material Design 3
   */
  public boolean isMd3() {
    return this == MD3;
  }

  /**
   * @return {@code true} quando este é o tema Aura
   */
  public boolean isAura() {
    return this == AURA;
  }
}
