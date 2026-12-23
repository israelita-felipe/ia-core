package com.ia.core.view.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica contraste WCAG 2.2 AA dos pares de tokens usados pelo tema MD3.
 */
class WcagContrastTest {

    private static final double AA_NORMAL_TEXT = 4.5;

    @Test
    void shouldMeetAaForLightPalette() {
        assertAtLeast(AA_NORMAL_TEXT, "#6750A4", "#FFFFFF"); // primary / on-primary
        assertAtLeast(AA_NORMAL_TEXT, "#FFFBFE", "#1C1B1F"); // surface / on-surface
        assertAtLeast(AA_NORMAL_TEXT, "#B3261E", "#FFFFFF"); // error / on-error
    }

    @Test
    void shouldMeetAaForDarkPalette() {
        assertAtLeast(AA_NORMAL_TEXT, "#D0BCFF", "#381E72"); // primary / on-primary
        assertAtLeast(AA_NORMAL_TEXT, "#1C1B1F", "#E6E1E5"); // surface / on-surface
        assertAtLeast(AA_NORMAL_TEXT, "#F2B8B5", "#601410"); // error / on-error
    }

    private static void assertAtLeast(double minimum, String foreground, String background) {
        double ratio = contrastRatio(foreground, background);
        assertTrue(ratio >= minimum,
            "contraste " + foreground + " x " + background + " = " + ratio + " < " + minimum);
    }

    static double contrastRatio(String hexA, String hexB) {
        double a = relativeLuminance(hexA);
        double b = relativeLuminance(hexB);
        double lighter = Math.max(a, b);
        double darker = Math.min(a, b);
        return (lighter + 0.05) / (darker + 0.05);
    }

    static double relativeLuminance(String hex) {
        int rgb = Integer.parseInt(hex.substring(1), 16);
        double r = linear((rgb >> 16) & 0xFF);
        double g = linear((rgb >> 8) & 0xFF);
        double b = linear(rgb & 0xFF);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
