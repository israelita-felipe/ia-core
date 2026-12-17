package com.ia.core.view.theme;

import com.vaadin.flow.component.Component;

/**
 * Utilitário para aplicar o design system (tokens MD3 / Lumo) aos componentes
 * de view de forma consistente e não destrutiva.
 *
 * <p>As classes CSS aplicadas mapeiam para os tokens definidos em
 * {@code docs/design-system/md3.md} e nos arquivos CSS do tema
 * {@code themes/core/md3-*.css}. A aplicação é incremental: classes são apenas
 * adicionadas, nunca removidas, preservando o comportamento existente das
 * views que usam Lumo ou Aura diretamente (RN MD3_003 - Retrocompatibilidade).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class DesignSystemApplier {

    private DesignSystemApplier() {
        // Utility class
    }

    /** Classe CSS que identifica uma página com design system aplicado. */
    public static final String CSS_PAGE = "ds-page";

    /** Classe CSS que identifica um formulário com design system aplicado. */
    public static final String CSS_FORM = "ds-form";

    /** Classe CSS que identifica uma lista com design system aplicado. */
    public static final String CSS_LIST = "ds-list";

    /** Classe CSS que identifica um componente com tema MD3 ativo. */
    public static final String CSS_MD3 = "md3-theme";

    /**
     * Aplica o design system a uma página {@link PageView}.
     *
     * <p>Adiciona classes CSS ao layout raiz e ao wrapper de dados sem alterar
     * a estrutura existente da view.
     *
     * @param component componente raiz da página (ex: {@code VerticalLayout})
     */
    public static void applyToPage(Component component) {
        if (component == null) {
            return;
        }
        component.addClassName(CSS_PAGE);
        component.addClassName(CSS_MD3);
    }

    /**
     * Aplica o design system a um formulário {@link FormView}.
     *
     * <p>Adiciona classes CSS ao {@link FormLayout} do formulário.
     *
     * @param component componente de layout do formulário
     */
    public static void applyToForm(Component component) {
        if (component == null) {
            return;
        }
        component.addClassName(CSS_FORM);
        component.addClassName(CSS_MD3);
    }

    /**
     * Aplica o design system a uma lista {@link Grid}.
     *
     * @param component componente de lista/grid
     */
    public static void applyToList(Component component) {
        if (component == null) {
            return;
        }
        component.addClassName(CSS_LIST);
        component.addClassName(CSS_MD3);
    }

    /**
     * Aplica classes de acessibilidade WCAG 2.2 AA a um componente interativo.
     *
     * @param component componente a receber os atributos de acessibilidade
     */
    public static void applyAccessibility(Component component) {
        if (component == null) {
            return;
        }
        component.getElement().setAttribute("aria-live", "polite");
    }
}
