package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Md3ThemeManagerTest {

    private UI mockUi;
    private Page mockPage;
    private Md3ThemeManager themeManager;

    @BeforeEach
    void setUp() {
        mockUi = mock(UI.class);
        mockPage = mock(Page.class);
        when(mockUi.getPage()).thenReturn(mockPage);

        // Mock VaadinSession and UI for static access
        try (MockedStatic<UI> uiStatic = mockStatic(UI.class)) {
            uiStatic.when(UI::getCurrent).thenReturn(mockUi);
        }

        themeManager = new Md3ThemeManager(mockUi);
    }

    @Test
    void shouldInitializeWithLightState() {
        assertEquals(ThemeState.LIGHT, themeManager.getState());
    }

    @Test
    void shouldToggleLightToDark_whenToggleDarkMode() {
        themeManager.toggleDarkMode();

        assertEquals(ThemeState.DARK, themeManager.getState());
    }

    @Test
    void shouldToggleDarkToLight_whenToggleDarkModeTwice() {
        themeManager.toggleDarkMode();
        themeManager.toggleDarkMode();

        assertEquals(ThemeState.LIGHT, themeManager.getState());
    }

    @Test
    void shouldReturnTokens_whenGetTokensCalled() {
        themeManager.setTheme("md3");

        var tokens = themeManager.getTokens();

        assertNotNull(tokens);
        assertTrue(tokens.containsKey("--md-sys-color-primary"));
    }

    @Test
    void shouldReturnToken_whenGetTokenCalled() {
        themeManager.setTheme("md3");

        String primary = themeManager.getToken("--md-sys-color-primary");

        assertEquals("#6750A4", primary);
    }

    @Test
    void shouldReturnNull_whenTokenNotExists() {
        themeManager.setTheme("md3");

        String token = themeManager.getToken("--non-existent-token");

        assertNull(token);
    }

    @Test
    void shouldUseLumoStrategyByDefault() {
        assertEquals("lumo", themeManager.getCurrentStrategy().getName());
    }

    @Test
    void shouldKeepMd3Strategy_whenTogglingDarkMode() {
        themeManager.setTheme("md3");
        clearInvocations(mockPage);

        themeManager.toggleDarkMode();

        assertEquals("md3", themeManager.getCurrentStrategy().getName());
        assertEquals(ThemeState.DARK, themeManager.getState());
        verify(mockPage, never()).addStyleSheet(anyString());
    }

    @Test
    void shouldRemoveMd3Assets_whenSwitchingBackToLumo() {
        themeManager.setTheme("md3");
        clearInvocations(mockPage);

        themeManager.setTheme("lumo");

        verify(mockPage).executeJs(eq(ThemeAssetLoader.JS_REMOVE), eq(Md3ThemeStrategy.TOKENS_ID));
        assertEquals("lumo", themeManager.getCurrentStrategy().getName());
    }
}
