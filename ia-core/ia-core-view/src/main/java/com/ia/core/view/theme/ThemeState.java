package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;

/**
 * Estado do tema da aplicação.
 */
public enum ThemeState {
    LIGHT {
        @Override
        public void apply(Md3ThemeManager manager) {
            if (manager == null) {
                return;
            }
            UI ui = manager.getUi();
            if (ui != null && ui.getPage() != null) {
                ui.getPage().executeJs("document.documentElement.setAttribute('data-theme', 'light');");
            }
            manager.loadStrategy(new LumoThemeStrategy());
        }

        @Override
        public ThemeState toggle() {
            return DARK;
        }
    },
    DARK {
        @Override
        public void apply(Md3ThemeManager manager) {
            if (manager == null) {
                return;
            }
            UI ui = manager.getUi();
            if (ui != null && ui.getPage() != null) {
                ui.getPage().executeJs("document.documentElement.setAttribute('data-theme', 'dark');");
            }
            manager.loadStrategy(new LumoThemeStrategy());
        }

        @Override
        public ThemeState toggle() {
            return LIGHT;
        }
    };

    public abstract void apply(Md3ThemeManager manager);

    public abstract ThemeState toggle();
}
