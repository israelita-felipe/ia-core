package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Validador de internacionalização de elementos visuais.
 *
 * <p>Detecta strings hardcoded em arquivos de view que deveriam ser
 * internacionalizadas via Translator (ADR-003 / RN-VIEW-001 / VIW_004).
 *
 * <p>O validador varre arquivos .java de views procurando por literais de
 * string que pareçam texto de interface (rótulos, mensagens, botões) e que
 * não estejam envolvidos pelo padrão {@code $(...)} do Translator.
 *
 * <p>Ruído tratado: comentários (de linha, de bloco e Javadoc) e constantes
 * de classe são ignorados; mensagens de log, valores de CSS, fragmentos de
 * HTML/atributo e trechos de JavaScript não são texto de UI; cada literal é
 * avaliado individualmente (um Translator na mesma linha não esconde outro
 * literal) e violações repetidas são deduplicadas por arquivo, linha e valor.
 * Literais vazios são tokenizados por inteiro, sem transformar a aspa de
 * fechamento de um literal vazio na abertura do próximo. A varredura é
 * idempotente.
 *
 * <p><b>Baseline ia-core-view (2026-12-23):</b> 25 literais detectados em
 * {@code src/main/java} - 16 em {@code PageView}, 5 em {@code ViewFactory},
 * 2 em {@code ConfigurationPageView}, 1 em {@code ConfigurationTabView} e
 * 1 em {@code ExceptionDialogViewFactory}; antes das correções o mesmo
 * validador reportava 33, incluindo valores de CSS, fragmentos de
 * HTML/JavaScript, mensagens de log e texto de Javadoc.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewI18nValidator {

    private static final Pattern STRING_LITERAL =
        Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern LOG_CALL =
        Pattern.compile("\\blog\\.(?:trace|debug|info|warn|error)\\s*\\(");
    private static final Pattern CSS_NUMERIC_VALUE =
        Pattern.compile("^-?\\d+(?:\\.\\d+)?(?:px|rem|em|%|vh|vw|pt|ch|s|ms)?\\s.*");
    private static final Pattern CSS_COLOR = Pattern.compile("^#[0-9a-fA-F]{3,8}$");
    private static final Pattern ATTRIBUTE_FRAGMENT =
        Pattern.compile("^\\s+[\\w-]+\\s*=.*");

    private final List<HardcodedString> hardcodedStrings = new ArrayList<>();
    private final Set<String> reported = new HashSet<>();
    private final Path viewsRoot;

    /**
     * Cria um validador para um diretório raiz de views.
     *
     * @param viewsRoot diretório raiz contendo os fontes de view
     */
    public ViewI18nValidator(Path viewsRoot) {
        this.viewsRoot = viewsRoot;
    }

    /**
     * Valida todos os arquivos .java sob o diretório raiz.
     *
     * <p>A validação é idempotente: chamadas repetidas não duplicam violações.
     *
     * @return este validador, para encadeamento
     * @throws IOException se ocorrer erro de leitura
     */
    public ViewI18nValidator validate() throws IOException {
        if (viewsRoot == null || !Files.isDirectory(viewsRoot)) {
            return this;
        }
        hardcodedStrings.clear();
        reported.clear();
        try (Stream<Path> files = Files.walk(viewsRoot)) {
            files.filter(p -> p.toString().endsWith(".java"))
                .filter(this::isViewFile)
                .sorted()
                .forEach(this::validateFile);
        }
        return this;
    }

    private boolean isViewFile(Path path) {
        String name = path.getFileName().toString();
        return name.endsWith("View.java") || name.endsWith("ViewFactory.java");
    }

    private void validateFile(Path file) {
        JavaSource source;
        try {
            source = JavaSource.read(file);
        } catch (IOException ignored) {
            return;
        }
        List<String> code = source.code();
        for (int index = 0; index < code.size(); index++) {
            String line = code.get(index);
            // Constantes de classe costumam ser chaves técnicas; texto de UI
            // deve passar pelo Translator no ponto de uso.
            if (source.isConstantDeclaration(index) || LOG_CALL.matcher(line).find()) {
                continue;
            }
            List<int[]> translatorSpans = translatorSpans(line);
            Matcher matcher = STRING_LITERAL.matcher(line);
            while (matcher.find()) {
                if (isInside(matcher.start(), translatorSpans)) {
                    continue;
                }
                String literal = matcher.group(1);
                if (isPotentialUiText(literal) && !isNonUiFragment(literal)) {
                    add(new HardcodedString(file.toString(), index + 1, literal));
                }
            }
        }
    }

    /**
     * Localiza os trechos {@code $(...)} da linha, com parênteses balanceados.
     */
    private List<int[]> translatorSpans(String line) {
        List<int[]> spans = new ArrayList<>();
        for (int i = 0; i + 1 < line.length(); i++) {
            if (line.charAt(i) != '$' || line.charAt(i + 1) != '(') {
                continue;
            }
            int depth = 0;
            for (int j = i + 1; j < line.length(); j++) {
                char c = line.charAt(j);
                if (c == '(') {
                    depth++;
                } else if (c == ')') {
                    depth--;
                    if (depth == 0) {
                        spans.add(new int[] {i, j + 1});
                        i = j;
                        break;
                    }
                }
            }
        }
        return spans;
    }

    private boolean isInside(int position, List<int[]> spans) {
        for (int[] span : spans) {
            if (position >= span[0] && position < span[1]) {
                return true;
            }
        }
        return false;
    }

    private boolean isPotentialUiText(String literal) {
        // Filtra strings que claramente não são texto de UI
        if (literal.matches("^[0-9\\-:\\.]+$")) {
            return false; // números, versões, URLs parciais
        }
        if (literal.matches("^(GET|POST|PUT|DELETE|PATCH|HEAD|OPTIONS)$")) {
            return false; // métodos HTTP
        }
        if (literal.contains("http://") || literal.contains("https://")) {
            return false; // URLs
        }
        if (literal.matches("^[\\s\\p{Punct}]*$")) {
            return false; // apenas espaços/pontuação
        }
        if (literal.length() < 3) {
            return false;
        }
        // Strings de UI típicas: começam com letra maiúscula ou contêm espaços
        return Character.isUpperCase(literal.charAt(0)) || literal.contains(" ");
    }

    private boolean isNonUiFragment(String literal) {
        // Valores de estilo CSS (cor, sombra, borda, espaçamento)
        if (literal.contains("var(--") || CSS_NUMERIC_VALUE.matcher(literal).matches()
                || CSS_COLOR.matcher(literal).matches()) {
            return true;
        }
        // Fragmentos de HTML ou de atributos
        if ((literal.contains("<") && literal.contains(">"))
                || literal.contains("=\\\"") || ATTRIBUTE_FRAGMENT.matcher(literal).matches()) {
            return true;
        }
        // Trechos de JavaScript
        return literal.contains("document.") || literal.contains("querySelector")
            || literal.contains("?.set") || literal.contains("=>");
    }

    private void add(HardcodedString hardcoded) {
        String key = hardcoded.file + "|" + hardcoded.line + "|" + hardcoded.value;
        if (reported.add(key)) {
            hardcodedStrings.add(hardcoded);
        }
    }

    /**
     * Retorna as strings hardcoded detectadas.
     *
     * @return lista de strings hardcoded (não nula)
     */
    public List<HardcodedString> getHardcodedStrings() {
        return List.copyOf(hardcodedStrings);
    }

    /**
     * Retorna se há strings hardcoded que violam a regra de i18n.
     *
     * @return true se há violações
     */
    public boolean hasViolations() {
        return !hardcodedStrings.isEmpty();
    }

    /**
     * Retorna o número de violações.
     *
     * @return contagem de violações
     */
    public int violationCount() {
        return hardcodedStrings.size();
    }

    /**
     * Representa uma string hardcoded detectada.
     */
    public static final class HardcodedString {
        public final String file;
        public final int line;
        public final String value;

        public HardcodedString(String file, int line, String value) {
            this.file = file;
            this.line = line;
            this.value = value;
        }
    }
}
