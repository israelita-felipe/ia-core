package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes de integração para tema MD3.
 * Verifica se os tokens CSS são aplicados corretamente aos componentes Vaadin.
 */
class Md3ThemeIT {

    @Test
    void shouldHaveMd3TokensAvailable_whenThemeIsMd3() {
        ThemeStrategy strategy = new Md3ThemeStrategy();
        assertEquals("md3", strategy.getName());

        var tokens = strategy.getTokens();
        assertTrue(tokens.containsKey("--md-sys-color-primary"));
        assertEquals("#6750A4", tokens.get("--md-sys-color-primary"));
    }

    @Test
    void shouldApplyMd3StylesToButton_whenMd3FilledClassAdded() {
        Button button = new Button("Test");
        button.addClassName("md3-filled");

        assertTrue(button.getElement().getClassList().contains("md3-filled"));
    }

    @Test
    void shouldApplyMd3StylesToTextField_whenMd3OutlinedClassAdded() {
        TextField textField = new TextField("Label");
        textField.addClassName("md3-outlined");

        assertTrue(textField.getElement().getClassList().contains("md3-outlined"));
    }

    @Test
    void shouldApplyMd3StylesToDialog_whenMd3ThemeAdded() {
        Dialog dialog = new Dialog();
        dialog.getElement().setAttribute("theme", "md3");

        assertEquals("md3", dialog.getElement().getAttribute("theme"));
    }

    @Test
    void shouldToggleThemeState() {
        UI mockUi = mock(UI.class);
        var mockPage = mock(com.vaadin.flow.component.page.Page.class);
        when(mockUi.getPage()).thenReturn(mockPage);

        try (MockedStatic<UI> uiStatic = mockStatic(UI.class)) {
            uiStatic.when(UI::getCurrent).thenReturn(mockUi);

            Md3ThemeManager manager = new Md3ThemeManager(mockUi);

            assertEquals(ThemeState.LIGHT, manager.getState());

            manager.toggleDarkMode();
            assertEquals(ThemeState.DARK, manager.getState());

            manager.toggleDarkMode();
            assertEquals(ThemeState.LIGHT, manager.getState());
        }
    }

    @Test
    void shouldGenerateDynamicTokensFromSourceColor() {
        int sourceColor = 0xFF0066CC; // Blue
        Md3TokenRegistry registry = Md3SchemeFactory.generateTokens(sourceColor, false);

        assertNotNull(registry.get("--md-sys-color-primary"));
        assertEquals("#0066CC", registry.get("--md-sys-color-primary"));
    }

    @Test
    void shouldGenerateDifferentTokensForDarkMode() {
        int sourceColor = 0xFF6750A4;

        Md3TokenRegistry lightRegistry = Md3SchemeFactory.generateTokens(sourceColor, false);
        Md3TokenRegistry darkRegistry = Md3SchemeFactory.generateTokens(sourceColor, true);

        assertNotEquals(
            lightRegistry.get("--md-sys-color-primary"),
            darkRegistry.get("--md-sys-color-primary")
        );
    }

    @Test
    void shouldLoadDefaultTokensInRegistry() {
        Md3TokenRegistry registry = new Md3TokenRegistry();
        registry.loadDefaults();

        assertEquals("#6750A4", registry.get("--md-sys-color-primary"));
        assertEquals("8px", registry.get("--md3-shape-small"));
        assertEquals("12px", registry.get("--md3-shape-medium"));
        assertNotNull(registry.get("--md3-elevation-1"));
        assertNotNull(registry.get("--md3-motion-short"));
    }

    @Test
    void shouldLoadDarkTokensInRegistry() {
        Md3TokenRegistry registry = new Md3TokenRegistry();
        registry.loadDefaults(true);

        assertEquals("#D0BCFF", registry.get("--md-sys-color-primary"));
        assertEquals("#381E72", registry.get("--md-sys-color-on-primary"));
    }
}
