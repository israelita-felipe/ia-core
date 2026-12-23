package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;

/**
 * Estado de aparência (claro/escuro) do tema aplicado.
 *
 * <p>O estado não conhece a estratégia de tema: ele apenas atualiza o
 * documento raiz e delega ao {@link Md3ThemeManager} a reaplicação do tema
 * corrente.</p>
 */
public enum ThemeState {
    /** Aparência clara. */
    LIGHT(false),
    /** Aparência escura. */
    DARK(true);

    private final boolean dark;

    ThemeState(boolean dark) {
        this.dark = dark;
    }

    /**
     * @return {@code true} para aparência escura
     */
    public boolean isDark() {
        return dark;
    }

    /**
     * Aplica este estado ao manager informado.
     *
     * @param manager manager do tema
     */
    public void apply(Md3ThemeManager manager) {
        if (manager != null) {
            manager.setState(this);
        }
    }

    /**
     * Alterna entre claro e escuro.
     *
     * @return o estado oposto
     */
    public ThemeState toggle() {
        return this == LIGHT ? DARK : LIGHT;
    }

    /**
     * Atualiza os atributos do documento raiz para refletir este estado.
     *
     * <p>Define {@code data-theme} (consumido pelos tokens MD3) e mantém o
     * atributo {@code theme} do Vaadin/Lumo sincronizado, preservando outras
     * variantes de tema existentes.</p>
     *
     * @param ui UI alvo ({@code null} é ignorado)
     */
    public void applyAttributes(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }
        ui.getPage().executeJs(
            "var root = document.documentElement;"
                + " root.setAttribute('data-theme', $0);"
                + " var themes = (root.getAttribute('theme') || '').split(/\\s+/)"
                + "   .filter(function (t) { return t && t !== 'dark'; });"
                + " if ($1) { themes.push('dark'); }"
                + " if (themes.length) { root.setAttribute('theme', themes.join(' ')); }"
                + " else { root.removeAttribute('theme'); }",
            dark ? "dark" : "light",
            dark);
    }
}
