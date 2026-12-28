package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.theme.aura.Aura;
import java.util.Collections;
import java.util.Map;

/**
 * Estratégia de tema padrão do Vaadin/Aura.
 *
 * <p>Aura é o tema padrão do Vaadin 24+. Os stylesheets são carregados via
 * {@link ThemeAssetLoader} com o stylesheet base do {@link Aura}. Não há
 * stylesheets adicionais para remover ao trocar de tema, portanto
 * {@link #unloadStylesheets(UI)} não faz nada.</p>
 */
public class AuraThemeStrategy implements ThemeStrategy {

    /** Id do stylesheet base Aura carregado por esta estratégia. */
    public static final String AURA_ID = "ia-core-aura-base";

    @Override
    public void loadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }
        ThemeAssetLoader.upsertStylesheet(ui, AURA_ID, Aura.STYLESHEET);
        ThemeAssetLoader.setDocumentAttribute(ui, Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE, "inactive");
    }

    @Override
    public String getName() {
        return "aura";
    }

    @Override
    public Map<String, String> getTokens() {
        return Collections.emptyMap();
    }
}
