package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Estratégia concreta para aplicar o tema Material Design 3.
 */
public class Md3ThemeStrategy implements ThemeStrategy {

    private static final String[] STYLESHEETS = {
        "themes/core/md3-tokens.css",
        "themes/core/md3-bridge.css",
        "themes/core/md3-components.css",
        "themes/core/md3-utilities.css"
    };

    @Override
    public void loadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }

        for (String stylesheet : STYLESHEETS) {
            ui.getPage().addStyleSheet(stylesheet);
        }
    }

    @Override
    public String getName() {
        return "md3";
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

