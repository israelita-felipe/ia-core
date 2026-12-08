package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.theme.lumo.Lumo;
import java.util.Collections;
import java.util.Map;

/**
 * Estratégia de tema padrão do Vaadin/Lumo.
 */
public class LumoThemeStrategy implements ThemeStrategy {

    @Override
    public void loadStylesheets(UI ui) {
        if (ui == null || ui.getPage() == null) {
            return;
        }
        ui.getPage().addStyleSheet(Lumo.STYLESHEET);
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

