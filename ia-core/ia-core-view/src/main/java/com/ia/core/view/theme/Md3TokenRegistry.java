package com.ia.core.view.theme;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry para tokens MD3 - Composite Pattern.
 * Trata tokens individuais e sistemas compostos de forma uniforme.
 *
 * <p>A paleta padrão tem uma única fonte de verdade: o recurso
 * {@value #MD3_TOKENS_RESOURCE}, o mesmo CSS carregado pelo tema MD3. Nenhum
 * valor de token é repetido em Java.</p>
 */
public class Md3TokenRegistry {

    /** Recurso de classpath com os tokens MD3 (fonte única de verdade). */
    public static final String MD3_TOKENS_RESOURCE =
        "/META-INF/resources/themes/core/md3-tokens.css";

    private static Map<String, String> cssTokens;
    private static Map<String, String> cssDarkTokens;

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
     * Carrega os tokens padrão (tema claro) definidos em {@value #MD3_TOKENS_RESOURCE}.
     */
    public void loadDefaults() {
        loadDefaults(false);
    }

    /**
     * Carrega os tokens padrão definidos em {@value #MD3_TOKENS_RESOURCE}.
     *
     * @param darkMode quando {@code true}, sobrepõe o bloco escuro do CSS ao tema claro
     */
    public void loadDefaults(boolean darkMode) {
        tokens.putAll(defaultTokens(darkMode));
    }

    /**
     * Retorna os tokens padrão declarados no CSS de tokens MD3.
     *
     * @param darkMode quando {@code true}, sobrepõe o bloco escuro do CSS ao tema claro
     * @return mapa imutável de tokens na ordem de declaração do CSS
     */
    public static Map<String, String> defaultTokens(boolean darkMode) {
        loadCssSource();
        if (!darkMode) {
            return cssTokens;
        }
        Map<String, String> merged = new LinkedHashMap<>(cssTokens);
        merged.putAll(cssDarkTokens);
        return Collections.unmodifiableMap(merged);
    }

    private static synchronized void loadCssSource() {
        if (cssTokens != null) {
            return;
        }
        Map<String, String> light = new LinkedHashMap<>();
        Map<String, String> dark = new LinkedHashMap<>();
        parseBlocks(readCss(), light, dark);
        cssTokens = Collections.unmodifiableMap(light);
        cssDarkTokens = Collections.unmodifiableMap(dark);
    }

    private static String readCss() {
        try (InputStream input = Md3TokenRegistry.class.getResourceAsStream(MD3_TOKENS_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException(
                    "MD3 token source not found on classpath: " + MD3_TOKENS_RESOURCE);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to read MD3 token source: " + MD3_TOKENS_RESOURCE, e);
        }
    }

    private static void parseBlocks(String css, Map<String, String> light, Map<String, String> dark) {
        String source = css.replaceAll("(?s)/\\*.*?\\*/", "");
        int index = 0;
        while (index < source.length()) {
            int open = source.indexOf('{', index);
            int close = open < 0 ? -1 : source.indexOf('}', open);
            if (close < 0) {
                return;
            }
            Map<String, String> target = targetFor(source.substring(index, open).trim(), light, dark);
            if (target != null) {
                parseDeclarations(source.substring(open + 1, close), target);
            }
            index = close + 1;
        }
    }

    private static Map<String, String> targetFor(String selector,
                                                 Map<String, String> light,
                                                 Map<String, String> dark) {
        if (selector.contains("dark")) {
            return dark;
        }
        if (selector.contains(":root")) {
            return light;
        }
        return null;
    }

    private static void parseDeclarations(String block, Map<String, String> target) {
        for (String declaration : block.split(";")) {
            int colon = declaration.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String name = declaration.substring(0, colon).trim();
            String value = declaration.substring(colon + 1).trim();
            if (name.startsWith("--") && !value.isEmpty()) {
                target.put(name, value);
            }
        }
    }
}
