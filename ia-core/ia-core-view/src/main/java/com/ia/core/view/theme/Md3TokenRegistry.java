package com.ia.core.view.theme;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry para tokens MD3 - Composite Pattern.
 * Trata tokens individuais e sistemas compostos de forma uniforme.
 */
public class Md3TokenRegistry {

    private final Map<String, String> tokens = new LinkedHashMap<>();

    /**
     * Executa registrar.
     *
     * @param key chave
     * @param value valor
     */
    public void register(String key, String value) {
        if (key != null && value != null) {
            tokens.put(key, value);
        }
    }

    /**
     * Executa get.
     *
     * @param key chave
     * @return get
     */
    public String get(String key) {
        return tokens.get(key);
    }

    /**
     * Executa como mapa.
     *
     * @return como mapa
     */
    public Map<String, String> asMap() {
        return Map.copyOf(tokens);
    }

    /**
     * Executa como css.
     *
     * @return como css
     */
    public String asCss() {
        StringBuilder sb = new StringBuilder(":root {\n");
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            sb.append("  ")
              .append(entry.getKey())
              .append(": ")
              .append(entry.getValue())
              .append(";\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    /**
     * Executa carregar padrões.
     */
    public void loadDefaults() {
        // Color tokens
        register("--md-sys-color-primary", "#6750A4");
        register("--md-sys-color-on-primary", "#FFFFFF");
        register("--md-sys-color-primary-container", "#EADDFF");
        register("--md-sys-color-on-primary-container", "#21005D");
        register("--md-sys-color-secondary", "#625B71");
        register("--md-sys-color-on-secondary", "#FFFFFF");
        register("--md-sys-color-secondary-container", "#E8DEF8");
        register("--md-sys-color-on-secondary-container", "#1C1B1F");
        register("--md-sys-color-tertiary", "#7D5260");
        register("--md-sys-color-on-tertiary", "#FFFFFF");
        register("--md-sys-color-tertiary-container", "#FFD8E4");
        register("--md-sys-color-on-tertiary-container", "#31111D");
        register("--md-sys-color-error", "#B3261E");
        register("--md-sys-color-on-error", "#FFFFFF");
        register("--md-sys-color-error-container", "#F9DEDC");
        register("--md-sys-color-on-error-container", "#410E0B");
        register("--md-sys-color-background", "#FFFBFE");
        register("--md-sys-color-surface", "#FFFBFE");
        register("--md-sys-color-surface-variant", "#E7E0EC");
        register("--md-sys-color-on-surface", "#1C1B1F");
        register("--md-sys-color-on-surface-variant", "#49454F");
        register("--md-sys-color-outline", "#79747E");
        register("--md-sys-color-outline-variant", "#CAC4D0");

        // Shape tokens
        register("--md3-shape-extra-small", "4px");
        register("--md3-shape-small", "8px");
        register("--md3-shape-medium", "12px");
        register("--md3-shape-large", "16px");
        register("--md3-shape-extra-large", "28px");
        register("--md3-shape-full", "9999px");

        // Elevation tokens
        register("--md3-elevation-0", "none");
        register("--md3-elevation-1", "0 1px 2px rgba(0,0,0,0.3), 0 1px 3px 1px rgba(0,0,0,0.15)");
        register("--md3-elevation-2", "0 1px 2px rgba(0,0,0,0.3), 0 2px 6px 2px rgba(0,0,0,0.15)");
        register("--md3-elevation-3", "0 4px 8px 3px rgba(0,0,0,0.15), 0 1px 3px rgba(0,0,0,0.3)");
        register("--md3-elevation-4", "0 6px 10px 4px rgba(0,0,0,0.15), 0 2px 3px rgba(0,0,0,0.3)");
        register("--md3-elevation-5", "0 8px 12px 6px rgba(0,0,0,0.15), 0 4px 4px rgba(0,0,0,0.3)");

        // Typography tokens
        register("--md-sys-typescale-headline-medium-size", "28px");
        register("--md-sys-typescale-headline-medium-line-height", "36px");
        register("--md-sys-typescale-title-large-size", "22px");
        register("--md-sys-typescale-title-large-line-height", "28px");
        register("--md-sys-typescale-body-large-size", "16px");
        register("--md-sys-typescale-body-large-line-height", "24px");
        register("--md-sys-typescale-label-large-size", "14px");
        register("--md-sys-typescale-label-large-weight", "500");

        // Motion tokens
        register("--md3-motion-short", "150ms");
        register("--md3-motion-medium", "250ms");
        register("--md3-motion-long", "400ms");
        register("--md3-easing-standard", "cubic-bezier(0.2, 0, 0, 1)");
        register("--md3-easing-emphasized", "cubic-bezier(0.05, 0.7, 0.1, 1)");
    }
}
