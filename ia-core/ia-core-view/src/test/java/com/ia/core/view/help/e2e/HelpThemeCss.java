package com.ia.core.view.help.e2e;

import com.vaadin.browserless.ExecutedJavaScript;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Leitura dos arquivos CSS do tema e captura de JavaScript para os testes
 * Browserless.
 *
 * <p>O Browserless Testing não calcula estilo (não há motor de renderização),
 * então as verificações de high contrast, reduced motion e outline de foco são
 * feitas sobre as declarações CSS que o navegador aplicaria às classes usadas
 * pelos componentes.</p>
 *
 * @author ia-core-apps
 * @since 2026-12-23
 */
final class HelpThemeCss {

    private static final String THEME_PATH = "/META-INF/resources/themes/core/";

    private HelpThemeCss() {
    }

    /**
     * Lê um arquivo do tema que está no classpath de testes.
     *
     * @param name nome do arquivo (ex.: {@code component-styles.css})
     * @return conteúdo do arquivo
     * @throws IOException se o recurso não puder ser lido
     */
    static String themeCss(String name) throws IOException {
        try (InputStream in = HelpThemeCss.class.getResourceAsStream(THEME_PATH + name)) {
            assertNotNull(in, "CSS do tema não encontrado no classpath: " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Retorna as declarações de um seletor dentro de uma media query.
     *
     * @param css        conteúdo do arquivo CSS
     * @param mediaQuery condição da media query (ex.: {@code prefers-contrast: high})
     * @param selector   seletor procurado (pode ser parte de uma lista de seletores)
     * @return bloco de declarações do seletor
     */
    static String mediaBlock(String css, String mediaQuery, String selector) {
        Pattern media = Pattern.compile(
                "@media\\s*\\(\\s*" + Pattern.quote(mediaQuery) + "\\s*\\)");
        Matcher matcher = media.matcher(css);
        while (matcher.find()) {
            String block = mediaQueryBlock(css, matcher.end());
            Matcher declaration = Pattern.compile(
                    Pattern.quote(selector) + "[^{}]*\\{([^}]*)\\}").matcher(block);
            if (declaration.find()) {
                return declaration.group(1);
            }
        }
        fail("seletor ausente na media query (" + mediaQuery + "): " + selector);
        return null;
    }

    /**
     * Retorna o conteúdo do bloco {@code @media} que começa após o fim da
     * condição, por balanceamento de chaves.
     */
    private static String mediaQueryBlock(String css, int afterQuery) {
        int open = css.indexOf('{', afterQuery);
        int depth = 0;
        for (int i = open; i < css.length(); i++) {
            char c = css.charAt(i);
            if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return css.substring(open, i + 1);
                }
            }
        }
        return css.substring(open);
    }

    /**
     * Retorna o valor de uma propriedade dentro de um bloco de declarações.
     *
     * @param block    bloco de declarações
     * @param property nome da propriedade
     * @return valor declarado
     */
    static String declaration(String block, String property) {
        Matcher matcher = Pattern.compile(
                "(?:^|;)\\s*" + Pattern.quote(property) + "\\s*:\\s*([^;]+)")
                .matcher(block);
        if (!matcher.find()) {
            fail("declaração ausente: " + property);
        }
        return matcher.group(1).trim();
    }

    /**
     * Executa uma ação capturando o JavaScript enviado ao navegador.
     *
     * @param action ação a executar
     * @return expressões JavaScript enviadas durante a ação
     */
    static List<String> captureExpressions(Runnable action) {
        ExecutedJavaScript capture = ExecutedJavaScript.capture();
        action.run();
        return capture.getExecutions().stream()
                .map(ExecutedJavaScript.Execution::getExpression)
                .toList();
    }

    /**
     * Executa uma ação capturando o JavaScript enviado ao navegador e falha se
     * nenhuma expressão contiver todos os trechos esperados.
     *
     * @param action   ação a executar
     * @param expected trechos que a expressão deve conter
     */
    static void assertJavascriptSent(Runnable action, String... expected) {
        List<String> expressions = captureExpressions(action);
        for (String expression : expressions) {
            boolean matches = true;
            for (String fragment : expected) {
                matches &= expression.contains(fragment);
            }
            if (matches) {
                return;
            }
        }
        fail("JavaScript esperado não foi enviado: " + String.join(" + ", expected)
                + " em " + expressions);
    }
}
