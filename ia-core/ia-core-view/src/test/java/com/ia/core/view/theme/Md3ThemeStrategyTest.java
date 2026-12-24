package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Md3ThemeStrategyTest {

    private UI ui;
    private Page page;

    @BeforeEach
    void setUp() {
        ui = mock(UI.class);
        page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);
    }

    @Test
    void shouldLoadAssetsIdempotently() {
        Md3ThemeStrategy strategy = new Md3ThemeStrategy();

        strategy.loadStylesheets(ui);
        strategy.loadStylesheets(ui);

        verify(page, never()).addStyleSheet(anyString());
        verify(page, times(2)).executeJs(eq(ThemeAssetLoader.JS_UPSERT_STYLESHEET),
            eq(Md3ThemeStrategy.TOKENS_ID), eq("themes/core/md3-tokens.css"));
        verify(page, times(2)).executeJs(eq(ThemeAssetLoader.JS_SET_ATTRIBUTE),
            eq(Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE), eq("active"));
    }

    @Test
    void shouldRemoveAssets_whenUnloaded() {
        Md3ThemeStrategy strategy = new Md3ThemeStrategy();

        strategy.unloadStylesheets(ui);

        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq(Md3ThemeStrategy.TOKENS_ID));
        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq(Md3ThemeStrategy.BRIDGE_ID));
        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq(Md3ThemeStrategy.COMPONENTS_ID));
        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq(Md3ThemeStrategy.UTILITIES_ID));
        verify(page).executeJs(eq(ThemeAssetLoader.JS_SET_ATTRIBUTE),
            eq(Md3ThemeManager.DOCUMENT_THEME_ATTRIBUTE), eq("inactive"));
    }

    @Test
    void shouldReturnTokensFromCssSource() {
        Map<String, String> tokens = new Md3ThemeStrategy().getTokens();

        assertEquals("#6750A4", tokens.get("--md-sys-color-primary"));
        assertEquals("#FFFFFF", tokens.get("--md-sys-color-on-primary"));
        assertEquals("#FFFBFE", tokens.get("--md-sys-color-surface"));
        assertEquals("#1C1B1F", tokens.get("--md-sys-color-on-surface"));
        assertEquals("8px", tokens.get("--md3-shape-small"));
        assertEquals("12px", tokens.get("--md3-shape-medium"));
        assertEquals(Md3TokenRegistry.defaultTokens(false), tokens);
    }
}
