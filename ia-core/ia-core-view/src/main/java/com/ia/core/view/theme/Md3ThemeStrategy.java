package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Estratégia concreta para aplicar o tema Material Design 3.
 *
 * <p>Os stylesheets são carregados de forma idempotente por
 * {@link ThemeAssetLoader} e o documento raiz recebe
 * {@code data-md3-theme="active"}, seletor usado pelo bridge de tokens para
 * tratar o MD3 como fonte da verdade.</p>
 */
public class Md3ThemeStrategy implements ThemeStrategy {

    /** Nome do tema. */
    public static final String NAME = "md3";

    /** Id do stylesheet de tokens. */
    public static final String TOKENS_ID = "md3-tokens";
    /** Id do stylesheet de bridge de tokens. */
    public static final String BRIDGE_ID = "md3-bridge";
    /** Id do stylesheet de componentes. */
    public static final String COMPONENTS_ID = "md3-components";
    /** Id do stylesheet de utilitários. */
    public static final String UTILITIES_ID = "md3-utilities";

    private static final Map<String, String> STYLESHEETS = new LinkedHashMap<>();

    static {
        STYLESHEETS.put(TOKENS_ID, "themes/core/md3-tokens.css");
        STYLESHEETS.put(BRIDGE_ID, "themes/core/md3-bridge.css");
        STYLESHEETS.put(COMPONENTS_ID, "themes/core/md3-components.css");
        STYLESHEETS.put(UTILITIES_ID, "themes/core/md3-utilities.css");
    }

    @Override
    public void loadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }

        STYLESHEETS.forEach((id, href) -> ThemeAssetLoader.upsertStylesheet(ui, id, href));
        ThemeAssetLoader.setDocumentAttribute(ui, Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE, "active");
    }

    @Override
    public void unloadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }

        STYLESHEETS.keySet().forEach(id -> ThemeAssetLoader.remove(ui, id));
        ThemeAssetLoader.setDocumentAttribute(ui, Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE, "inactive");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Map<String, String> getTokens() {
        Map<String, String> tokens = new LinkedHashMap<>();
        tokens.put("--md-sys-color-primary", "#6750A4");
        tokens.put("--md-sys-color-on-primary", "#FFFFFF");
        tokens.put("--md-sys-color-surface", "#FFFBFE");
        tokens.put("--md-sys-color-on-surface", "#1C1B1F");
        tokens.put("--md3-shape-small", "8px");
        tokens.put("--md3-shape-medium", "12px");
        return tokens;
    }
}
