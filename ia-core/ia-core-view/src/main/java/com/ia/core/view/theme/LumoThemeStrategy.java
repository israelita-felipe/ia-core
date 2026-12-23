package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.theme.lumo.Lumo;
import java.util.Collections;
import java.util.Map;

/**
 * Estratégia de tema padrão do Vaadin/Lumo.
 */
public class LumoThemeStrategy implements ThemeStrategy {

    /** Id do stylesheet base Lumo carregado por esta estratégia. */
    public static final String LUMO_ID = "ia-core-lumo-base";

    @Override
    public void loadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }
        ThemeAssetLoader.upsertStylesheet(ui, LUMO_ID, Lumo.STYLESHEET);
        ThemeAssetLoader.setDocumentAttribute(ui, Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE, "inactive");
    }

    @Override
    public String getName() {
        return "lumo";
    }

    @Override
    public Map<String, String> getTokens() {
        return Collections.emptyMap();
    }
}
