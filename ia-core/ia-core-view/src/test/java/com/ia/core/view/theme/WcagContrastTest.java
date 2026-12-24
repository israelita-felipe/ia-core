package com.ia.core.view.theme;

import com.ia.core.view.theme.SemanticTokenResolver.Rgba;
import com.ia.core.view.theme.SemanticTokenResolver.Theme;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica contraste WCAG 2.2 AA dos pares de tokens usados pelo tema.
 *
 * <p>Os valores são lidos da fonte única ({@code md3-tokens.css} via
 * {@link Md3TokenRegistry} e {@code ia-tokens.css} via
 * {@link SemanticTokenResolver}), não repetidos no teste. A camada semântica
 * é conferida em todos os pares texto/fundo nas quatro combinações de tema e
 * aparência: Lumo claro, Lumo escuro, MD3 claro e MD3 escuro.</p>
 */
class WcagContrastTest {

    private static final double AA_NORMAL_TEXT = 4.5;

    private static final Md3TokenRegistry LIGHT = defaults(false);
    private static final Md3TokenRegistry DARK = defaults(true);

    /**
     * Pares semânticos de texto sobre fundo (12 pares x 4 combinações de
     * tema/aparência = 48 verificações). Todos são texto normal, por isso o
     * mínimo é o de AA para texto normal.
     */
    private static final List<SemanticPair> SEMANTIC_PAIRS = List.of(
        new SemanticPair("--ia-color-text", "--ia-color-surface",
            "texto principal sobre a superfície (on-surface)"),
        new SemanticPair("--ia-color-text-header", "--ia-color-surface",
            "cabeçalho sobre a superfície"),
        new SemanticPair("--ia-color-text-secondary", "--ia-color-surface",
            "texto secundário sobre a superfície"),
        new SemanticPair("--ia-color-text", "--ia-color-surface-variant",
            "texto principal sobre a superfície variante"),
        new SemanticPair("--ia-color-primary", "--ia-color-on-primary",
            "texto sobre a cor primária"),
        new SemanticPair("--ia-color-error", "--ia-color-on-error",
            "texto sobre a cor de erro"),
        new SemanticPair("--ia-color-success", "--ia-color-on-success",
            "texto sobre a cor de sucesso"),
        new SemanticPair("--ia-color-warning", "--ia-color-on-warning",
            "texto sobre a cor de aviso"),
        new SemanticPair("--ia-color-info", "--ia-color-on-info",
            "texto sobre a cor de informação"),
        new SemanticPair("--ia-color-error-text", "--ia-color-surface",
            "texto de erro sobre a superfície"),
        new SemanticPair("--ia-color-success-text", "--ia-color-surface",
            "texto de sucesso sobre a superfície"),
        new SemanticPair("--ia-color-warning-text", "--ia-color-surface",
            "texto de aviso sobre a superfície")
    );

    @Test
    void shouldMeetAaForLightPalette() {
        assertPair(AA_NORMAL_TEXT, LIGHT, "--md-sys-color-primary", "--md-sys-color-on-primary");
        assertPair(AA_NORMAL_TEXT, LIGHT, "--md-sys-color-surface", "--md-sys-color-on-surface");
        assertPair(AA_NORMAL_TEXT, LIGHT, "--md-sys-color-error", "--md-sys-color-on-error");
    }

    @Test
    void shouldMeetAaForDarkPalette() {
        assertPair(AA_NORMAL_TEXT, DARK, "--md-sys-color-primary", "--md-sys-color-on-primary");
        assertPair(AA_NORMAL_TEXT, DARK, "--md-sys-color-surface", "--md-sys-color-on-surface");
        assertPair(AA_NORMAL_TEXT, DARK, "--md-sys-color-error", "--md-sys-color-on-error");
    }

    @Test
    void shouldMeetAaForEverySemanticPairInLumoLight() {
        assertSemanticPairs(Theme.LUMO, false);
    }

    @Test
    void shouldMeetAaForEverySemanticPairInLumoDark() {
        assertSemanticPairs(Theme.LUMO, true);
    }

    @Test
    void shouldMeetAaForEverySemanticPairInMd3Light() {
        assertSemanticPairs(Theme.MD3, false);
    }

    @Test
    void shouldMeetAaForEverySemanticPairInMd3Dark() {
        assertSemanticPairs(Theme.MD3, true);
    }

    /**
     * Um par semântico de contraste: cor do texto, cor de fundo, mínimo
     * exigido e o uso documentado.
     */
    private record SemanticPair(String foreground, String background, String usage) {

        double minimum() {
            return AA_NORMAL_TEXT;
        }
    }

    private static void assertSemanticPairs(Theme theme, boolean dark) {
        Rgba canvas = SemanticTokenResolver.resolve("--ia-color-surface", theme, dark);
        for (SemanticPair pair : SEMANTIC_PAIRS) {
            Rgba background = SemanticTokenResolver
                .resolve(pair.background(), theme, dark)
                .over(canvas);
            Rgba foreground = SemanticTokenResolver
                .resolve(pair.foreground(), theme, dark)
                .over(background);
            double ratio = contrastRatio(foreground, background);
            assertTrue(ratio >= pair.minimum(), () -> "%s %s - %s: contraste %.2f < %.1f"
                .formatted(theme, dark ? "escuro" : "claro", pair.usage(), ratio, pair.minimum()));
        }
    }

    private static Md3TokenRegistry defaults(boolean darkMode) {
        Md3TokenRegistry registry = new Md3TokenRegistry();
        registry.loadDefaults(darkMode);
        return registry;
    }

    private static void assertPair(double minimum, Md3TokenRegistry registry,
                                   String foregroundToken, String backgroundToken) {
        String foreground = registry.get(foregroundToken);
        String background = registry.get(backgroundToken);
        assertNotNull(foreground, foregroundToken);
        assertNotNull(background, backgroundToken);
        assertAtLeast(minimum, foreground, background);
    }

    private static void assertAtLeast(double minimum, String foreground, String background) {
        double ratio = contrastRatio(foreground, background);
        assertTrue(ratio >= minimum,
            "contraste " + foreground + " x " + background + " = " + ratio + " < " + minimum);
    }

    static double contrastRatio(String hexA, String hexB) {
        return contrastRatio(Rgba.parse(hexA), Rgba.parse(hexB));
    }

    static double contrastRatio(Rgba foreground, Rgba background) {
        double a = relativeLuminance(foreground.over(background));
        double b = relativeLuminance(background);
        double lighter = Math.max(a, b);
        double darker = Math.min(a, b);
        return (lighter + 0.05) / (darker + 0.05);
    }

    static double relativeLuminance(String hex) {
        return relativeLuminance(Rgba.parse(hex));
    }

    static double relativeLuminance(Rgba color) {
        double r = linear(color.red());
        double g = linear(color.green());
        double b = linear(color.blue());
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linear(double channel) {
        double c = channel / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
