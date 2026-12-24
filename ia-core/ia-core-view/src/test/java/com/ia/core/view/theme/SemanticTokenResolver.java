package com.ia.core.view.theme;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolve os tokens semânticos {@code --ia-*} para cores concretas em cada
 * tema ({@link Theme#LUMO} ou {@link Theme#MD3}) e aparência (clara ou escura).
 *
 * <p>Nenhum valor é repetido aqui: a camada semântica é lida de
 * {@value #IA_TOKENS_RESOURCE}; os valores do Lumo vêm do próprio tema Vaadin
 * ({@value #LUMO_STYLES_RESOURCE} no classpath) e os do MD3 de
 * {@code md3-tokens.css} via {@link Md3TokenRegistry}.</p>
 */
final class SemanticTokenResolver {

    /** Tema em que a camada semântica é resolvida. */
    enum Theme {
        /** Tema padrão do ia-core. */
        LUMO,
        /** Material Design 3, ativo com {@code data-md3-theme="active"}. */
        MD3
    }

    /** Cor RGBA com canais em 0-255 e alfa em 0-1. */
    record Rgba(double red, double green, double blue, double alpha) {

        private static final Pattern HEX = Pattern.compile("#([0-9a-fA-F]{3,8})");
        private static final Pattern RGB = Pattern.compile("rgba?\\(([^)]*)\\)");
        private static final Pattern HSL = Pattern.compile("hsla?\\(([^)]*)\\)");

        /** Interpreta hex, rgb()/rgba() ou hsl()/hsla(). */
        static Rgba parse(String value) {
            String color = value.trim();
            Matcher hex = HEX.matcher(color);
            if (hex.matches()) {
                return fromHex(hex.group(1));
            }
            Matcher rgb = RGB.matcher(color);
            if (rgb.matches()) {
                return fromRgb(rgb.group(1));
            }
            Matcher hsl = HSL.matcher(color);
            if (hsl.matches()) {
                return fromHsl(hsl.group(1));
            }
            throw new IllegalArgumentException("cor não suportada: " + value);
        }

        private static Rgba fromHex(String digits) {
            String expanded = digits.length() <= 4
                ? digits.chars()
                    .mapToObj(c -> String.valueOf((char) c).repeat(2))
                    .reduce("", String::concat)
                : digits;
            int red = Integer.parseInt(expanded.substring(0, 2), 16);
            int green = Integer.parseInt(expanded.substring(2, 4), 16);
            int blue = Integer.parseInt(expanded.substring(4, 6), 16);
            double alpha = expanded.length() == 8
                ? Integer.parseInt(expanded.substring(6, 8), 16) / 255.0
                : 1.0;
            return new Rgba(red, green, blue, alpha);
        }

        private static Rgba fromRgb(String components) {
            String[] parts = components.split(",");
            double red = channel(parts[0]);
            double green = channel(parts[1]);
            double blue = channel(parts[2]);
            double alpha = parts.length > 3 ? alpha(parts[3]) : 1.0;
            return new Rgba(red, green, blue, alpha);
        }

        private static Rgba fromHsl(String components) {
            String[] parts = components.split(",");
            double hue = Double.parseDouble(parts[0].trim().replace("deg", ""));
            double saturation = percentage(parts[1]);
            double lightness = percentage(parts[2]);
            double alpha = parts.length > 3 ? alpha(parts[3]) : 1.0;
            double chroma = (1 - Math.abs(2 * lightness - 1)) * saturation;
            double sector = (hue % 360 + 360) % 360 / 60;
            double second = chroma * (1 - Math.abs(sector % 2 - 1));
            double red = 0;
            double green = 0;
            double blue = 0;
            if (sector < 1) {
                red = chroma;
                green = second;
            } else if (sector < 2) {
                red = second;
                green = chroma;
            } else if (sector < 3) {
                green = chroma;
                blue = second;
            } else if (sector < 4) {
                green = second;
                blue = chroma;
            } else if (sector < 5) {
                red = second;
                blue = chroma;
            } else {
                red = chroma;
                blue = second;
            }
            double offset = lightness - chroma / 2;
            return new Rgba((red + offset) * 255, (green + offset) * 255,
                (blue + offset) * 255, alpha);
        }

        private static double channel(String text) {
            String value = text.trim();
            if (value.endsWith("%")) {
                return Double.parseDouble(value.substring(0, value.length() - 1)) * 255 / 100;
            }
            return Double.parseDouble(value);
        }

        private static double percentage(String text) {
            String value = text.trim();
            double parsed = value.endsWith("%")
                ? Double.parseDouble(value.substring(0, value.length() - 1)) / 100
                : Double.parseDouble(value);
            return parsed;
        }

        private static double alpha(String text) {
            String value = text.trim();
            if (value.endsWith("%")) {
                return Double.parseDouble(value.substring(0, value.length() - 1)) / 100;
            }
            return Double.parseDouble(value);
        }

        /** Compõe esta cor (translúcida) sobre um fundo. */
        Rgba over(Rgba background) {
            if (alpha >= 1.0) {
                return this;
            }
            double outAlpha = alpha + background.alpha() * (1 - alpha);
            if (outAlpha == 0) {
                return new Rgba(0, 0, 0, 0);
            }
            double red = (this.red * alpha + background.red * background.alpha * (1 - alpha)) / outAlpha;
            double green = (this.green * alpha + background.green * background.alpha * (1 - alpha)) / outAlpha;
            double blue = (this.blue * alpha + background.blue * background.alpha * (1 - alpha)) / outAlpha;
            return new Rgba(red, green, blue, outAlpha);
        }
    }

    /** Recurso da camada semântica. */
    static final String IA_TOKENS_RESOURCE =
        "/META-INF/resources/themes/core/ia-tokens.css";
    /** Recurso do tema Lumo do Vaadin. */
    static final String LUMO_STYLES_RESOURCE = "/META-INF/resources/lumo/lumo.css";

    private static final Pattern DECLARATION =
        Pattern.compile("(--[a-z0-9-]+)\\s*:\\s*([^;]+);");
    private static final Pattern IA_ROOT_BLOCK =
        Pattern.compile("(?m)^\\s*:root\\s*\\{");
    private static final Pattern IA_MD3_BLOCK =
        Pattern.compile("(?m)^\\s*:root\\[data-md3-theme=\"active\"\\]\\s*\\{");
    private static final int MAX_DEPTH = 64;

    private static Map<String, String> iaLumoBlock;
    private static Map<String, String> iaMd3Block;
    private static Map<String, String> lumoBaseDeclarations;
    private static Map<String, String> lumoDarkDeclarations;

    private SemanticTokenResolver() {
        // Utility class
    }

    /**
     * Resolve um token --ia-* para a cor final no tema e aparência pedidos.
     *
     * @param token token semântico, como {@code --ia-color-primary}
     * @param theme tema ativo
     * @param dark  aparência escura quando {@code true}
     * @return cor resolvida (pode ser translúcida)
     */
    static Rgba resolve(String token, Theme theme, boolean dark) {
        Map<String, String> layer = theme == Theme.MD3 ? iaMd3Block() : iaLumoBlock();
        String value = layer.get(token);
        if (value == null) {
            throw new IllegalArgumentException("token --ia-* não declarado: " + token);
        }
        Map<String, String> environment =
            theme == Theme.MD3 ? md3Environment(dark) : lumoEnvironment(dark);
        return Rgba.parse(resolveValue(value, environment, dark));
    }

    private static Map<String, String> iaLumoBlock() {
        if (iaLumoBlock == null) {
            iaLumoBlock = declarations(block(readResource(IA_TOKENS_RESOURCE), IA_ROOT_BLOCK));
        }
        return iaLumoBlock;
    }

    private static Map<String, String> iaMd3Block() {
        if (iaMd3Block == null) {
            iaMd3Block = declarations(block(readResource(IA_TOKENS_RESOURCE), IA_MD3_BLOCK));
        }
        return iaMd3Block;
    }

    private static Map<String, String> lumoEnvironment(boolean dark) {
        loadLumoDeclarations();
        if (!dark) {
            return lumoBaseDeclarations;
        }
        Map<String, String> merged = new LinkedHashMap<>(lumoBaseDeclarations);
        merged.putAll(lumoDarkDeclarations);
        return merged;
    }

    private static Map<String, String> md3Environment(boolean dark) {
        Map<String, String> merged = new LinkedHashMap<>(lumoEnvironment(dark));
        merged.putAll(Md3TokenRegistry.defaultTokens(dark));
        return merged;
    }

    private static synchronized void loadLumoDeclarations() {
        if (lumoBaseDeclarations != null) {
            return;
        }
        Map<String, String> base = new LinkedHashMap<>();
        Map<String, String> dark = new LinkedHashMap<>();
        for (Rule rule : topLevelRules(readResource(LUMO_STYLES_RESOURCE))) {
            if (rule.selector().contains("[theme~=dark]")
                && !rule.selector().contains("light-dark")) {
                dark.putAll(declarations(rule.body()));
            } else if (rule.selector().contains(":where(:root)")) {
                base.putAll(declarations(rule.body()));
            }
        }
        lumoBaseDeclarations = base;
        lumoDarkDeclarations = dark;
    }

    private static String resolveValue(String value, Map<String, String> environment,
                                       boolean dark) {
        String current = value;
        for (int depth = 0; depth < MAX_DEPTH; depth++) {
            int var = current.indexOf("var(");
            int lightDark = current.indexOf("light-dark(");
            if (var < 0 && lightDark < 0) {
                return current.trim();
            }
            if (var >= 0 && (lightDark < 0 || var < lightDark)) {
                int open = var + 3;
                int close = matchingParen(current, open);
                String inside = current.substring(open + 1, close);
                int comma = topLevelComma(inside);
                String name = (comma < 0 ? inside : inside.substring(0, comma)).trim();
                String fallback = comma < 0 ? null : inside.substring(comma + 1).trim();
                String replacement = environment.containsKey(name)
                    ? environment.get(name) : fallback;
                if (replacement == null) {
                    throw new IllegalStateException("token sem valor: " + name);
                }
                current = current.substring(0, var) + replacement + current.substring(close + 1);
            } else {
                int open = lightDark + "light-dark".length();
                int close = matchingParen(current, open);
                String inside = current.substring(open + 1, close);
                int comma = topLevelComma(inside);
                if (comma < 0) {
                    throw new IllegalStateException("light-dark sem dois valores: " + inside);
                }
                String chosen = dark ? inside.substring(comma + 1) : inside.substring(0, comma);
                current = current.substring(0, lightDark) + chosen.trim()
                    + current.substring(close + 1);
            }
        }
        throw new IllegalStateException("cadeia de tokens longa demais: " + value);
    }

    private static int matchingParen(String text, int open) {
        int depth = 0;
        for (int index = open; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character == '(') {
                depth++;
            } else if (character == ')' && --depth == 0) {
                return index;
            }
        }
        throw new IllegalArgumentException("parêntese sem fechamento: " + text);
    }

    private static int topLevelComma(String text) {
        int depth = 0;
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character == '(') {
                depth++;
            } else if (character == ')') {
                depth--;
            } else if (character == ',' && depth == 0) {
                return index;
            }
        }
        return -1;
    }

    private static Map<String, String> declarations(String body) {
        String withoutComments = body.replaceAll("(?s)/\\*.*?\\*/", "");
        Map<String, String> result = new LinkedHashMap<>();
        Matcher matcher = DECLARATION.matcher(withoutComments);
        while (matcher.find()) {
            result.put(matcher.group(1), matcher.group(2).trim());
        }
        return result;
    }

    private static String block(String css, Pattern selector) {
        Matcher matcher = selector.matcher(css);
        if (!matcher.find()) {
            throw new IllegalStateException("bloco não encontrado: " + selector);
        }
        int open = matcher.end() - 1;
        int depth = 0;
        for (int index = open; index < css.length(); index++) {
            if (css.startsWith("/*", index)) {
                int end = css.indexOf("*/", index + 2);
                index = end < 0 ? css.length() : end + 1;
                continue;
            }
            char character = css.charAt(index);
            if (character == '{') {
                depth++;
            } else if (character == '}' && --depth == 0) {
                return css.substring(open + 1, index);
            }
        }
        throw new IllegalStateException("bloco sem fechamento: " + selector);
    }

    private static List<Rule> topLevelRules(String css) {
        List<Rule> rules = new ArrayList<>();
        int depth = 0;
        int selectorStart = 0;
        int bodyStart = -1;
        String selector = "";
        for (int index = 0; index < css.length(); index++) {
            if (css.startsWith("/*", index)) {
                int end = css.indexOf("*/", index + 2);
                index = end < 0 ? css.length() : end + 1;
                continue;
            }
            char character = css.charAt(index);
            if (character == '{') {
                depth++;
                if (depth == 1) {
                    selector = css.substring(selectorStart, index).trim();
                    bodyStart = index + 1;
                }
            } else if (character == '}') {
                if (depth == 1) {
                    rules.add(new Rule(selector, css.substring(bodyStart, index)));
                    selectorStart = index + 1;
                }
                depth--;
            }
        }
        return rules;
    }

    private static String readResource(String name) {
        try (InputStream input = SemanticTokenResolver.class.getResourceAsStream(name)) {
            if (input == null) {
                throw new IllegalStateException("recurso não encontrado no classpath: " + name);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("falha ao ler o recurso: " + name, exception);
        }
    }

    /** Regra CSS de primeiro nível: seletor e corpo. */
    private record Rule(String selector, String body) {
    }
}
