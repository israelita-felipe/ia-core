package com.ia.core.view.theme;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Garante a direção do bridge de tokens: MD3 é a fonte quando ativo e Lumo é a
 * fonte quando inativo. Nunca as duas direções no mesmo escopo.
 */
class Md3BridgeCssTest {

    private static final Pattern ACTIVE_MAPS_LUMO_FROM_MD3 = Pattern.compile(
        "html\\[data-md3-theme=\"active\"\\][^{]*\\{[^}]*--lumo-primary-color:\\s*var\\(--md-sys-color-primary\\)",
        Pattern.DOTALL);

    private static final Pattern ROOT_MAPS_MD3_FROM_LUMO = Pattern.compile(
        ":root[^{]*\\{[^}]*--md-sys-color-primary:\\s*var\\(--lumo-primary-color",
        Pattern.DOTALL);

    private String css(String name) throws IOException {
        try (InputStream in = getClass()
            .getResourceAsStream("/META-INF/resources/themes/core/" + name)) {
            assertNotNull(in, name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void shouldMapLumoFromMd3_whenMd3IsActive() throws IOException {
        assertTrue(ACTIVE_MAPS_LUMO_FROM_MD3.matcher(css("md3-bridge.css")).find());
    }

    @Test
    void shouldNotMapMd3FromLumoAtRoot() throws IOException {
        assertFalse(ROOT_MAPS_MD3_FROM_LUMO.matcher(css("md3-bridge.css")).find());
    }

    @Test
    void shouldMapMd3FromLumo_whenMd3IsInactive() throws IOException {
        String css = css("md3-bridge.css");

        assertTrue(css.contains("html[data-md3-theme=\"inactive\"]"));
        assertTrue(css.contains("--md-sys-color-primary: var(--lumo-primary-color"));
    }
}
