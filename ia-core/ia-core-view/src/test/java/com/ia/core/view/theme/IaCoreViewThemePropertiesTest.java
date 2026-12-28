package com.ia.core.view.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IaCoreViewThemePropertiesTest {

    @Test
    void shouldDefaultToLumoAndLight() {
        IaCoreViewThemeProperties properties = new IaCoreViewThemeProperties();

        assertEquals(IaCoreViewThemeProperties.THEME_LUMO, properties.getTheme());
        assertFalse(properties.isDarkMode());
    }

    @Test
    void shouldNormalizeThemeToLowerCase() {
        IaCoreViewThemeProperties properties = new IaCoreViewThemeProperties();

        properties.setTheme(" MD3 ");

        assertEquals(IaCoreViewThemeProperties.THEME_MD3, properties.getTheme());
    }

    @Test
    void shouldAcceptAuraTheme() {
        IaCoreViewThemeProperties properties = new IaCoreViewThemeProperties();

        properties.setTheme("AURA");

        assertEquals(IaCoreViewThemeProperties.THEME_AURA, properties.getTheme());
    }

    @Test
    void shouldRejectUnknownTheme() {
        IaCoreViewThemeProperties properties = new IaCoreViewThemeProperties();

        assertThrows(IllegalArgumentException.class, () -> properties.setTheme("invalido"));
    }

    @Test
    void shouldRejectNullTheme() {
        IaCoreViewThemeProperties properties = new IaCoreViewThemeProperties();

        assertThrows(IllegalArgumentException.class, () -> properties.setTheme(null));
    }
}
