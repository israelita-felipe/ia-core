package com.ia.core.view.theme;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Md3TokenRegistryTest {

    private Md3TokenRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new Md3TokenRegistry();
    }

    @Test
    void shouldRegisterAndGetToken() {
        registry.register("--test-color", "#FF0000");

        assertEquals("#FF0000", registry.get("--test-color"));
    }

    @Test
    void shouldReturnNull_whenTokenNotRegistered() {
        assertNull(registry.get("--non-existent"));
    }

    @Test
    void shouldReturnAllTokens_whenAsMapCalled() {
        registry.register("--color-1", "#111111");
        registry.register("--color-2", "#222222");

        var map = registry.asMap();

        assertEquals(2, map.size());
        assertEquals("#111111", map.get("--color-1"));
        assertEquals("#222222", map.get("--color-2"));
    }

    @Test
    void shouldGenerateValidCss_whenAsCssCalled() {
        registry.register("--md-sys-color-primary", "#6750A4");
        registry.register("--md3-shape-small", "8px");

        String css = registry.asCss();

        assertTrue(css.startsWith(":root {"));
        assertTrue(css.contains("--md-sys-color-primary: #6750A4;"));
        assertTrue(css.contains("--md3-shape-small: 8px;"));
        assertTrue(css.endsWith("}\n"));
    }

    @Test
    void shouldLoadDefaults_whenLoadDefaultsCalled() {
        registry.loadDefaults();

        assertEquals("#6750A4", registry.get("--md-sys-color-primary"));
        assertEquals("#FFFFFF", registry.get("--md-sys-color-on-primary"));
        assertEquals("8px", registry.get("--md3-shape-small"));
        assertEquals("12px", registry.get("--md3-shape-medium"));
        assertNotNull(registry.get("--md3-elevation-1"));
        assertNotNull(registry.get("--md3-motion-short"));
    }

    @Test
    void shouldNotAllowNullKey() {
        registry.register(null, "#FF0000");

        assertEquals(0, registry.asMap().size());
    }

    @Test
    void shouldNotAllowNullValue() {
        registry.register("--test", null);

        assertEquals(0, registry.asMap().size());
    }

    @Test
    void shouldStoreAllTokens() {
        registry.register("--first", "#111111");
        registry.register("--second", "#222222");
        registry.register("--third", "#333333");

        var map = registry.asMap();

        assertEquals(3, map.size());
        assertTrue(map.containsKey("--first"));
        assertTrue(map.containsKey("--second"));
        assertTrue(map.containsKey("--third"));
    }
}
