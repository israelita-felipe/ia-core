package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ThemeStateTest {

    private UI ui;
    private Page page;
    private Md3ThemeManager manager;

    @BeforeEach
    void setUp() {
        ui = mock(UI.class);
        page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);
        manager = new Md3ThemeManager(ui);
        manager.setTheme(Md3ThemeStrategy.NAME);
        clearInvocations(page);
    }

    @Test
    void shouldNotLoadLumo_whenApplyingStateToMd3Manager() {
        ThemeState.DARK.apply(manager);

        verify(page, never()).addStyleSheet(anyString());
        assertEquals(ThemeState.DARK, manager.getState());
        assertEquals(Md3ThemeStrategy.NAME, manager.getCurrentStrategy().getName());
    }

    @Test
    void shouldKeepMd3Strategy_whenTogglingDarkMode() {
        manager.toggleDarkMode();

        assertTrue(manager.getTokens().containsKey("--md-sys-color-primary"));
        assertEquals(Md3ThemeStrategy.NAME, manager.getCurrentStrategy().getName());
        verify(page, never()).addStyleSheet(anyString());
    }

    @Test
    void shouldApplyDarkAttributes_whenStateIsDark() {
        ThemeState.DARK.apply(manager);

        verify(page).executeJs(anyString(), eq("dark"), eq(true));
    }

    @Test
    void shouldApplyLightAttributes_whenStateIsLight() {
        ThemeState.DARK.apply(manager);
        clearInvocations(page);

        ThemeState.LIGHT.apply(manager);

        verify(page).executeJs(anyString(), eq("light"), eq(false));
    }
}
