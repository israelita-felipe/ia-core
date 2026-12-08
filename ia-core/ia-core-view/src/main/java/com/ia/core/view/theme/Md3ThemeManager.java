package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.Map;

/**
 * Facade para gerenciar o tema visual da aplicação.
 */
public class Md3ThemeManager {

    private final UI ui;
    private ThemeState state = ThemeState.LIGHT;
    private ThemeStrategy currentStrategy = new LumoThemeStrategy();

    public Md3ThemeManager(UI ui) {
        this.ui = ui;
        applyCurrentStrategy();
    }

    public UI getUi() {
        return ui;
    }

    public void setTheme(String themeName) {
        if (themeName == null) {
            throw new IllegalArgumentException("Theme name cannot be null");
        }

        ThemeStrategy strategy = switch (themeName.toLowerCase()) {
            case "md3" -> new Md3ThemeStrategy();
            case "lumo" -> new LumoThemeStrategy();
            default -> throw new IllegalArgumentException("Unknown theme: " + themeName);
        };

        loadStrategy(strategy);
        currentStrategy = strategy;
    }

    public void toggleDarkMode() {
        state = state.toggle();
        state.apply(this);
    }

    public ThemeState getState() {
        return state;
    }

    public String getToken(String tokenName) {
        return currentStrategy.getTokens().get(tokenName);
    }

    public Map<String, String> getTokens() {
        return currentStrategy.getTokens();
    }

    public void loadStrategy(ThemeStrategy strategy) {
        if (strategy == null) {
            return;
        }
        strategy.loadStylesheets(ui);
    }

    private void applyCurrentStrategy() {
        loadStrategy(currentStrategy);
    }
}

