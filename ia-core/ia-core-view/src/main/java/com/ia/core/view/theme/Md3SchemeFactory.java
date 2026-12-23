package com.ia.core.view.theme;

import com.vaadin.flow.component.UI;
import java.util.Map;

/**
 * Factory para criação de esquemas de cores MD3 a partir de uma cor fonte.
 * 
 * <p>Esta implementação fornece uma API simplificada para geração de tokens MD3.
 * A dependência {@code com.materialkolor:material-color-utilities-jvm} está disponível
 * para implementações futuras mais completas usando a biblioteca oficial do Google.</p>
 *
 * <p>Implementa Factory Method (ADR-087) para criar esquemas de cor a partir de uma cor fonte.</p>
 */
public final class Md3SchemeFactory {

    /** Id do bloco de estilo dinâmico injetado no documento. */
    public static final String DYNAMIC_STYLE_ID = "md3-dynamic";

    private Md3SchemeFactory() {
        // Utility class
    }

    /**
     * Gera um Md3TokenRegistry com tokens derivados de uma cor fonte.
     * Implementação simplificada que calcula variações básicas (containers, on-colors).
     *
     * @param sourceColorArgb Cor fonte em ARGB (ex: 0xFF6750A4)
     * @param darkMode        true para tema escuro, false para claro
     * @return Registry populado com tokens de cor MD3
     */
    public static Md3TokenRegistry generateTokens(int sourceColorArgb, boolean darkMode) {
        return generateTokens(sourceColorArgb, darkMode, 0.0);
    }

    /**
     * Gera um Md3TokenRegistry com tokens derivados de uma cor fonte.
     *
     * @param sourceColorArgb  Cor fonte em ARGB
     * @param darkMode         true para tema escuro
     * @param contrastLevel    Nível de contraste (0.0 = padrão)
     * @return Registry populado com tokens de cor MD3
     */
    public static Md3TokenRegistry generateTokens(int sourceColorArgb, boolean darkMode, double contrastLevel) {
        Md3TokenRegistry registry = new Md3TokenRegistry();

        int r = (sourceColorArgb >> 16) & 0xFF;
        int g = (sourceColorArgb >> 8) & 0xFF;
        int b = sourceColorArgb & 0xFF;

        // Para tema escuro, inverte a luminosidade aproximada
        if (darkMode) {
            r = 255 - r;
            g = 255 - g;
            b = 255 - b;
        }

        // Primary colors
        String primary = toHex(0xFF000000 | (r << 16) | (g << 8) | b);
        String onPrimary = darkMode ? "#FFFFFF" : "#000000";
        String primaryContainer = lighten(primary, 0.85);
        String onPrimaryContainer = darken(primary, 0.85);

        // Secondary (desaturated primary)
        int sr = (int) (r * 0.7 + 128 * 0.3);
        int sg = (int) (g * 0.7 + 128 * 0.3);
        int sb = (int) (b * 0.7 + 128 * 0.3);
        String secondary = toHex(0xFF000000 | (sr << 16) | (sg << 8) | sb);
        String onSecondary = darkMode ? "#FFFFFF" : "#000000";
        String secondaryContainer = lighten(secondary, 0.85);
        String onSecondaryContainer = darken(secondary, 0.85);

        // Tertiary (hue shifted)
        int tr = (int) (r * 0.5 + g * 0.3 + b * 0.2);
        int tg = (int) (r * 0.2 + g * 0.5 + b * 0.3);
        int tb = (int) (r * 0.3 + g * 0.2 + b * 0.5);
        String tertiary = toHex(0xFF000000 | (tr << 16) | (tg << 8) | tb);
        String onTertiary = darkMode ? "#FFFFFF" : "#000000";
        String tertiaryContainer = lighten(tertiary, 0.85);
        String onTertiaryContainer = darken(tertiary, 0.85);

        // Error (fixed)
        String error = darkMode ? "#F2B8B5" : "#B3261E";
        String onError = darkMode ? "#601410" : "#FFFFFF";
        String errorContainer = darkMode ? "#8C1D18" : "#F9DEDC";
        String onErrorContainer = darkMode ? "#F9DEDC" : "#410E0B";

        // Surface & Background
        String background = darkMode ? "#1C1B1F" : "#FFFBFE";
        String surface = darkMode ? "#1C1B1F" : "#FFFBFE";
        String surfaceVariant = darkMode ? "#49454F" : "#E7E0EC";
        String onSurface = darkMode ? "#E6E1E5" : "#1C1B1F";
        String onSurfaceVariant = darkMode ? "#CAC4D0" : "#49454F";
        String outline = darkMode ? "#938F99" : "#79747E";
        String outlineVariant = darkMode ? "#49454F" : "#CAC4D0";

        // Inverse
        String inverseSurface = darkMode ? "#E6E1E5" : "#313033";
        String inverseOnSurface = darkMode ? "#313033" : "#F4EFF4";
        String inversePrimary = darkMode ? "#6750A4" : "#D0BCFF";

        // Register all tokens
        registry.register("--md-sys-color-primary", primary);
        registry.register("--md-sys-color-on-primary", onPrimary);
        registry.register("--md-sys-color-primary-container", primaryContainer);
        registry.register("--md-sys-color-on-primary-container", onPrimaryContainer);

        registry.register("--md-sys-color-secondary", secondary);
        registry.register("--md-sys-color-on-secondary", onSecondary);
        registry.register("--md-sys-color-secondary-container", secondaryContainer);
        registry.register("--md-sys-color-on-secondary-container", onSecondaryContainer);

        registry.register("--md-sys-color-tertiary", tertiary);
        registry.register("--md-sys-color-on-tertiary", onTertiary);
        registry.register("--md-sys-color-tertiary-container", tertiaryContainer);
        registry.register("--md-sys-color-on-tertiary-container", onTertiaryContainer);

        registry.register("--md-sys-color-error", error);
        registry.register("--md-sys-color-on-error", onError);
        registry.register("--md-sys-color-error-container", errorContainer);
        registry.register("--md-sys-color-on-error-container", onErrorContainer);

        registry.register("--md-sys-color-background", background);
        registry.register("--md-sys-color-surface", surface);
        registry.register("--md-sys-color-surface-variant", surfaceVariant);
        registry.register("--md-sys-color-on-surface", onSurface);
        registry.register("--md-sys-color-on-surface-variant", onSurfaceVariant);
        registry.register("--md-sys-color-outline", outline);
        registry.register("--md-sys-color-outline-variant", outlineVariant);

        registry.register("--md-sys-color-inverse-surface", inverseSurface);
        registry.register("--md-sys-color-inverse-on-surface", inverseOnSurface);
        registry.register("--md-sys-color-inverse-primary", inversePrimary);

        // Surface containers
        registry.register("--md-sys-color-surface-container-lowest", darkMode ? "#161618" : "#FFFFFF");
        registry.register("--md-sys-color-surface-container-low", darkMode ? "#1F1E21" : "#F7F2FA");
        registry.register("--md-sys-color-surface-container", darkMode ? "#242326" : "#F3EDF7");
        registry.register("--md-sys-color-surface-container-high", darkMode ? "#2E2D30" : "#ECE6F0");
        registry.register("--md-sys-color-surface-container-highest", darkMode ? "#38373A" : "#E6E0E9");

        return registry;
    }

    /**
     * Gera CSS custom properties a partir de uma cor fonte.
     * Útil para injeção direta no <head> via JavaScript.
     *
     * @param sourceColorArgb Cor fonte em ARGB
     * @param darkMode        true para tema escuro
     * @return String CSS com :root { --md-sys-*: ... }
     */
    public static String generateCss(int sourceColorArgb, boolean darkMode) {
        Md3TokenRegistry registry = generateTokens(sourceColorArgb, darkMode);
        return registry.asCss();
    }

    /**
     * Cria um ThemeStrategy dinâmico baseado em cor fonte.
     *
     * @param sourceColor Cor fonte (ex: "#6750A4" ou "0xFF6750A4")
     * @param darkMode    true para tema escuro
     * @return ThemeStrategy que injeta CSS dinâmico
     */
    public static ThemeStrategy createDynamicStrategy(String sourceColor, boolean darkMode) {
        int argb = parseColor(sourceColor);
        String css = generateCss(argb, darkMode);

        return new ThemeStrategy() {
            @Override
            public void loadStylesheets(UI ui) {
                ThemeAssetLoader.upsertStyle(ui, DYNAMIC_STYLE_ID, css);
                // Carrega os estilos de componentes e utilitários estáticos
                ThemeAssetLoader.upsertStylesheet(ui, Md3ThemeStrategy.COMPONENTS_ID,
                    "themes/core/md3-components.css");
                ThemeAssetLoader.upsertStylesheet(ui, Md3ThemeStrategy.UTILITIES_ID,
                    "themes/core/md3-utilities.css");
            }

            @Override
            public void unloadStylesheets(UI ui) {
                ThemeAssetLoader.remove(ui, DYNAMIC_STYLE_ID);
            }

            @Override
            public String getName() {
                return "md3-dynamic-" + sourceColor.replace("#", "");
            }

            @Override
            public Map<String, String> getTokens() {
                return generateTokens(argb, darkMode).asMap();
            }
        };
    }

    /**
     * Parse color string to ARGB int.
     * Suporta: "#RRGGBB", "0xAARRGGBB", "0xRRGGBB"
     */
    private static int parseColor(String color) {
        if (color == null || color.isBlank()) {
            return 0xFF6750A4; // Default MD3 primary
        }

        String c = color.trim();
        if (c.startsWith("#")) {
            // #RRGGBB -> 0xFFRRGGBB
            int rgb = Integer.parseInt(c.substring(1), 16);
            return 0xFF000000 | rgb;
        } else if (c.startsWith("0x") || c.startsWith("0X")) {
            // 0xAARRGGBB or 0xRRGGBB
            long val = Long.parseLong(c.substring(2), 16);
            if (val <= 0xFFFFFF) {
                return 0xFF000000 | (int) val;
            }
            return (int) val;
        }

        // Try parsing as hex without prefix
        try {
            int rgb = Integer.parseInt(c, 16);
            if (rgb <= 0xFFFFFF) {
                return 0xFF000000 | rgb;
            }
            return rgb;
        } catch (NumberFormatException e) {
            return 0xFF6750A4; // Default
        }
    }

    /**
     * Converte inteiro ARGB para string hexadecimal #RRGGBB.
     */
    private static String toHex(int argb) {
        return String.format("#%06X", argb & 0xFFFFFF);
    }

    /**
     * Clareia uma cor hexadecimal.
     */
    private static String lighten(String hex, double factor) {
        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);
        
        r = (int) Math.min(255, r + (255 - r) * factor);
        g = (int) Math.min(255, g + (255 - g) * factor);
        b = (int) Math.min(255, b + (255 - b) * factor);
        
        return toHex(0xFF000000 | (r << 16) | (g << 8) | b);
    }

    /**
     * Escurece uma cor hexadecimal.
     */
    private static String darken(String hex, double factor) {
        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);
        
        r = (int) (r * (1 - factor));
        g = (int) (g * (1 - factor));
        b = (int) (b * (1 - factor));
        
        return toHex(0xFF000000 | (r << 16) | (g << 8) | b);
    }
}
