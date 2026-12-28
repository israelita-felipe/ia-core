package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.Map;

/**
 * Facade para gerenciar o tema visual da aplicação.
 *
 * <p>Mantém a estratégia corrente ({@link ThemeStrategy}) e o estado de
 * aparência ({@link ThemeState}). Alternar claro/escuro reaplica a mesma
 * estratégia, sem trocar o tema ativo.</p>
 */
public class Md3ThemeManager {

    /** Atributo do documento raiz que indica o modo de tokens ativo. */
    public static final String DOCUMENT_THEME_ATTRIBUTE = "data-md3-theme";

    private final UI ui;
    private ThemeState state = ThemeState.LIGHT;
    private ThemeStrategy currentStrategy = new LumoThemeStrategy();

    /**
     * Cria o manager para a UI informada e aplica o tema padrão (Lumo).
     *
     * @param ui UI gerenciada
     */
    public Md3ThemeManager(UI ui) {
        this.ui = ui;
        loadStrategy(currentStrategy);
        state.applyAttributes(ui);
        syncViewThemeContext();
    }

    /**
     * @return interface
     */
    public UI getUi() {
        return ui;
    }

    /**
     * Executa conjunto tema.
     *
     * @param themeName parâmetro themeName
     */
    public void setTheme(String themeName) {
        if (themeName == null) {
            throw new IllegalArgumentException("Theme name cannot be null");
        }

        ThemeStrategy strategy = switch (themeName.toLowerCase()) {
            case Md3ThemeStrategy.NAME -> new Md3ThemeStrategy();
            case "lumo" -> new LumoThemeStrategy();
            case "aura" -> new AuraThemeStrategy();
            default -> throw new IllegalArgumentException("Unknown theme: " + themeName);
        };

        applyTheme(strategy);
    }

    /**
     * Aplica uma estratégia de tema, removendo os assets da anterior quando
     * forem de temas diferentes.
     *
     * @param strategy estratégia a aplicar ({@code null} é ignorado)
     */
    public void applyTheme(ThemeStrategy strategy) {
        if (strategy == null) {
            return;
        }
        if (currentStrategy != null && !currentStrategy.getName().equals(strategy.getName())) {
            currentStrategy.unloadStylesheets(ui);
        }
        currentStrategy = strategy;
        loadStrategy(strategy);
        state.applyAttributes(ui);
        syncViewThemeContext();
    }

    /**
     * Reaplica a estratégia corrente e o estado de aparência.
     */
    public void reapply() {
        loadStrategy(currentStrategy);
        state.applyAttributes(ui);
    }

    /**
     * Define o estado de aparência e reaplica o tema.
     *
     * @param state novo estado ({@code null} é ignorado)
     */
    public void setState(ThemeState state) {
        if (state == null) {
            return;
        }
        this.state = state;
        reapply();
        syncViewThemeContext();
    }

    /**
     * Executa toggle dark mode.
     */
    public void toggleDarkMode() {
        setState(state.toggle());
    }

    /**
     * Sincroniza o tema e a aparência correntes no
     * {@link ViewThemeContext}, para resolução de variantes agnósticas.
     */
    private void syncViewThemeContext() {
        ViewThemeContext.setTheme(ui, ViewTheme.fromName(currentStrategy.getName()));
        ViewThemeContext.setAppearance(ui, state);
    }

    /**
     * @return state
     */
    public ThemeState getState() {
        return state;
    }

    /**
     * @return estratégia de tema corrente
     */
    public ThemeStrategy getCurrentStrategy() {
        return currentStrategy;
    }

    /**
     * @return token
     */
    public String getToken(String tokenName) {
        return currentStrategy.getTokens().get(tokenName);
    }

    /**
     * @return tokens
     */
    public Map<String, String> getTokens() {
        return currentStrategy.getTokens();
    }

    /**
     * Executa carregar estratégia.
     *
     * @param strategy parâmetro strategy
     */
    public void loadStrategy(ThemeStrategy strategy) {
        if (strategy == null) {
            return;
        }
        strategy.loadStylesheets(ui);
    }
}
