package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ThemeAssetLoaderTest {

    private UI ui;
    private Page page;

    @BeforeEach
    void setUp() {
        ui = mock(UI.class);
        page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);
    }

    @Test
    void shouldUpsertStylesheetWithStableId() {
        ThemeAssetLoader.upsertStylesheet(ui, "md3-tokens", "themes/core/md3-tokens.css");

        verify(page).executeJs(eq(ThemeAssetLoader.JS_UPSERT_STYLESHEET),
            eq("md3-tokens"), eq("themes/core/md3-tokens.css"));
    }

    @Test
    void shouldUpsertStyleWithStableId() {
        ThemeAssetLoader.upsertStyle(ui, "md3-dynamic", ":root { --x: 1; }");

        verify(page).executeJs(eq(ThemeAssetLoader.JS_UPSERT_STYLE),
            eq("md3-dynamic"), eq(":root { --x: 1; }"));
    }

    @Test
    void shouldIgnoreInvalidArguments() {
        ThemeAssetLoader.upsertStylesheet(null, "id", "href");
        ThemeAssetLoader.upsertStylesheet(ui, null, "href");
        ThemeAssetLoader.upsertStylesheet(ui, "id", null);
        ThemeAssetLoader.remove(ui, " ");
        ThemeAssetLoader.setDocumentAttribute(ui, null, "dark");

        verify(page, never()).executeJs(anyString(), org.mockito.ArgumentMatchers.<java.io.Serializable>any());
    }

    @Test
    void shouldRemoveAttribute_whenValueIsBlank() {
        ThemeAssetLoader.setDocumentAttribute(ui, "theme", "");

        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE_ATTRIBUTE), eq("theme"));
    }

    @Test
    void shouldSetAttribute_whenValueIsPresent() {
        ThemeAssetLoader.setDocumentAttribute(ui, "data-theme", "dark");

        verify(page).executeJs(eq(ThemeAssetLoader.JS_SET_ATTRIBUTE), eq("data-theme"), eq("dark"));
    }

    @Test
    void shouldRemoveAssetById() {
        ThemeAssetLoader.remove(ui, "md3-tokens");

        verify(page).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq("md3-tokens"));
    }
}
