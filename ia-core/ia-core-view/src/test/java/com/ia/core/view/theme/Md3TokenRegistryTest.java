package com.ia.core.view.theme;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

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
    void shouldLoadEveryCssSection_whenLoadDefaultsCalled() {
        registry.loadDefaults();

        assertEquals("57px", registry.get("--md-sys-typescale-display-large-size"));
        assertEquals("4px", registry.get("--md3-shape-extra-small"));
        assertNotNull(registry.get("--md3-elevation-5"));
        assertEquals("cubic-bezier(0.2, 0, 0, 1)", registry.get("--md3-easing-standard"));
        assertEquals("0.08", registry.get("--md-sys-state-hover"));
    }

    @Test
    void shouldLoadDarkOverrides_whenLoadDefaultsInDarkMode() {
        registry.loadDefaults(true);

        assertEquals("#D0BCFF", registry.get("--md-sys-color-primary"));
        assertEquals("#381E72", registry.get("--md-sys-color-on-primary"));
        assertEquals("#1C1B1F", registry.get("--md-sys-color-surface"));
        // Tokens não sobrescritos pelo bloco escuro continuam vindos do :root
        assertEquals("8px", registry.get("--md3-shape-small"));
    }

    @Test
    void shouldUseCssAsSingleSource_whenDefaultsLoaded() throws Exception {
        String css = readTokensCss();

        registry.loadDefaults();

        Map<String, String> tokens = registry.asMap();
        assertFalse(tokens.isEmpty());
        tokens.forEach((name, value) ->
            assertTrue(css.contains(name + ": " + value + ";"),
                () -> "token ausente no CSS: " + name));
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

    private static String readTokensCss() throws Exception {
        try (InputStream in = Md3TokenRegistryTest.class
            .getResourceAsStream(Md3TokenRegistry.MD3_TOKENS_RESOURCE)) {
            assertNotNull(in, Md3TokenRegistry.MD3_TOKENS_RESOURCE);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
