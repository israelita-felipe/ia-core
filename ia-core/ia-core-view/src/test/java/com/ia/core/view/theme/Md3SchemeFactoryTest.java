package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Md3SchemeFactoryTest {

    private static final int PURPLE_6750A4 = 0xFF6750A4;

    @Test
    void shouldReuseSingleDynamicStyleElement() {
        UI ui = mock(UI.class);
        Page page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);
        ThemeStrategy strategy = Md3SchemeFactory.createDynamicStrategy("#6750A4", false);

        strategy.loadStylesheets(ui);
        strategy.loadStylesheets(ui);

        verify(page, times(2)).executeJs(eq(ThemeAssetLoader.JS_UPSERT_STYLE),
            eq(Md3SchemeFactory.DYNAMIC_STYLE_ID), anyString());
        verify(page, never()).addStyleSheet(anyString());
    }

    @Test
    void shouldGenerateTokensForLightTheme() {
        Md3TokenRegistry registry = Md3SchemeFactory.generateTokens(PURPLE_6750A4, false);

        assertNotNull(registry.get("--md-sys-color-primary"));
        assertNotNull(registry.get("--md-sys-color-on-primary"));
        assertNotNull(registry.get("--md-sys-color-secondary"));
        assertNotNull(registry.get("--md-sys-color-tertiary"));
        assertNotNull(registry.get("--md-sys-color-error"));
        assertNotNull(registry.get("--md-sys-color-background"));
        assertNotNull(registry.get("--md-sys-color-surface"));
        assertNotNull(registry.get("--md-sys-color-outline"));
    }

    @Test
    void shouldGenerateTokensForDarkTheme() {
        Md3TokenRegistry registry = Md3SchemeFactory.generateTokens(PURPLE_6750A4, true);

        assertNotNull(registry.get("--md-sys-color-primary"));
        // Em tema escuro, primary deve ser diferente
        assertNotEquals("#6750A4", registry.get("--md-sys-color-primary"));
    }

    @Test
    void shouldGenerateValidCss() {
        String css = Md3SchemeFactory.generateCss(PURPLE_6750A4, false);

        assertTrue(css.startsWith(":root {"));
        assertTrue(css.contains("--md-sys-color-primary:"));
        assertTrue(css.endsWith("}\n"));
    }

    @Test
    void shouldCreateDynamicStrategy() {
        ThemeStrategy strategy = Md3SchemeFactory.createDynamicStrategy("#6750A4", false);

        assertNotNull(strategy);
        assertEquals("md3-dynamic-6750A4", strategy.getName());
    }

    @Test
    void shouldParseHexColor() {
        var strategy = Md3SchemeFactory.createDynamicStrategy("#FF0000", false);
        var tokens = strategy.getTokens();

        assertEquals("#FF0000", tokens.get("--md-sys-color-primary").toUpperCase());
    }

    @Test
    void shouldParseHexColorWith0xPrefix() {
        var strategy = Md3SchemeFactory.createDynamicStrategy("0xFF00FF00", false);
        var tokens = strategy.getTokens();

        assertEquals("#00FF00", tokens.get("--md-sys-color-primary").toUpperCase());
    }

    @Test
    void shouldUseDefaultColor_whenInvalidColor() {
        var strategy = Md3SchemeFactory.createDynamicStrategy("invalid", false);
        var tokens = strategy.getTokens();

        assertEquals("#6750A4", tokens.get("--md-sys-color-primary"));
    }

    @Test
    void shouldGenerateAllRequiredTokens() {
        Md3TokenRegistry registry = Md3SchemeFactory.generateTokens(PURPLE_6750A4, false);

        // Verifica tokens essenciais
        String[] requiredTokens = {
            "--md-sys-color-primary",
            "--md-sys-color-on-primary",
            "--md-sys-color-primary-container",
            "--md-sys-color-on-primary-container",
            "--md-sys-color-secondary",
            "--md-sys-color-on-secondary",
            "--md-sys-color-tertiary",
            "--md-sys-color-error",
            "--md-sys-color-background",
            "--md-sys-color-surface",
            "--md-sys-color-surface-variant",
            "--md-sys-color-on-surface",
            "--md-sys-color-outline",
            "--md-sys-color-outline-variant"
        };

        for (String token : requiredTokens) {
            assertNotNull(registry.get(token), "Token missing: " + token);
        }
    }

    @Test
    void shouldGenerateDifferentTokensForDarkMode() {
        int sourceColor = 0xFF6750A4;

        Md3TokenRegistry lightRegistry = Md3SchemeFactory.generateTokens(sourceColor, false);
        Md3TokenRegistry darkRegistry = Md3SchemeFactory.generateTokens(sourceColor, true);

        // Primary color deve ser diferente entre light e dark
        assertNotEquals(
            lightRegistry.get("--md-sys-color-primary"),
            darkRegistry.get("--md-sys-color-primary")
        );
    }

    @Test
    void shouldReadBasePaletteFromCssRegistry() {
        Md3TokenRegistry light = Md3SchemeFactory.generateTokens(PURPLE_6750A4, false);
        Md3TokenRegistry dark = Md3SchemeFactory.generateTokens(PURPLE_6750A4, true);

        assertEquals("#B3261E", light.get("--md-sys-color-error"));
        assertEquals("#F2B8B5", dark.get("--md-sys-color-error"));
        assertEquals("#FFFBFE", light.get("--md-sys-color-surface"));
        assertEquals("#1C1B1F", dark.get("--md-sys-color-surface"));
        assertEquals("#161618", dark.get("--md-sys-color-surface-container-lowest"));
        assertEquals("8px", light.get("--md3-shape-small"));
    }
}
