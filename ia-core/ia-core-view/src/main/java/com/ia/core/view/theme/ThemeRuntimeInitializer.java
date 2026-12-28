package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.UIInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;

/**
 * Aplica o tema configurado em cada UI criada.
 *
 * <p>Registrado como bean Spring (ver {@link ThemeConfiguration}) e descoberto
 * pelo Vaadin Spring. A aplicação ocorre no {@link UIInitEvent}, antes da
 * primeira resposta da UI, evitando flash de tema não estilizado.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ThemeRuntimeInitializer implements VaadinServiceInitListener {

    private static final long serialVersionUID = 1L;

    private final IaCoreViewThemeProperties properties;

    /**
     * @param properties propriedades do tema
     */
    public ThemeRuntimeInitializer(IaCoreViewThemeProperties properties) {
        this.properties = properties;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        if (event == null || event.getSource() == null) {
            return;
        }
        event.getSource().addUIInitListener(this::initializeUi);
    }

    /**
     * Aplica o tema e a aparência inicial na UI recém-criada.
     *
     * @param event evento de inicialização da UI
     */
    void initializeUi(UIInitEvent event) {
        if (event == null) {
            return;
        }
        UI ui = event.getUI();
        if (ui == null) {
            return;
        }
        Md3ThemeManager manager = new Md3ThemeManager(ui);
        manager.applyTheme(createStrategy());
        if (properties != null && properties.isDarkMode()) {
            manager.setState(ThemeState.DARK);
        }
    }

    /**
     * @return estratégia correspondente ao tema configurado
     */
    ThemeStrategy createStrategy() {
        if (properties != null) {
            String theme = properties.getTheme();
            if (IaCoreViewThemeProperties.THEME_MD3.equalsIgnoreCase(theme)) {
                return new Md3ThemeStrategy();
            }
            if (IaCoreViewThemeProperties.THEME_AURA.equalsIgnoreCase(theme)) {
                return new AuraThemeStrategy();
            }
        }
        return new LumoThemeStrategy();
    }
}
