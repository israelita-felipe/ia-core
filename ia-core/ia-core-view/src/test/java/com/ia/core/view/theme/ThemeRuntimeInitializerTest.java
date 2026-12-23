package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.Page;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.UIInitEvent;
import com.vaadin.flow.server.UIInitListener;
import com.vaadin.flow.server.VaadinService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ThemeRuntimeInitializerTest {

    private IaCoreViewThemeProperties properties;
    private ThemeRuntimeInitializer initializer;
    private VaadinService service;

    @BeforeEach
    void setUp() {
        properties = new IaCoreViewThemeProperties();
        initializer = new ThemeRuntimeInitializer(properties);
        service = mock(VaadinService.class);
    }

    @Test
    void shouldCreateMd3Strategy_whenConfigured() {
        properties.setTheme(IaCoreViewThemeProperties.THEME_MD3);

        assertInstanceOf(Md3ThemeStrategy.class, initializer.createStrategy());
    }

    @Test
    void shouldCreateLumoStrategy_byDefault() {
        assertInstanceOf(LumoThemeStrategy.class, initializer.createStrategy());
    }

    @Test
    void shouldRegisterUiInitListener_onServiceInit() {
        initializer.serviceInit(new ServiceInitEvent(service));

        verify(service).addUIInitListener(any(UIInitListener.class));
    }

    @Test
    void shouldApplyConfiguredTheme_onUiInit() {
        properties.setTheme(IaCoreViewThemeProperties.THEME_MD3);
        UI ui = mock(UI.class);
        Page page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);

        initializer.initializeUi(new UIInitEvent(ui, service));

        verify(page).executeJs(eq(ThemeAssetLoader.JS_UPSERT_STYLESHEET),
            eq(Md3ThemeStrategy.TOKENS_ID), eq("themes/core/md3-tokens.css"));
    }

    @Test
    void shouldApplyDarkMode_onUiInit() {
        properties.setDarkMode(true);
        UI ui = mock(UI.class);
        Page page = mock(Page.class);
        when(ui.getPage()).thenReturn(page);

        initializer.initializeUi(new UIInitEvent(ui, service));

        verify(page).executeJs(anyString(), eq("dark"), eq(true));
    }
}
