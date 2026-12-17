package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewI18nValidator {

    private static final Pattern STRING_LITERAL = Pattern.compile("\"([^\"]{3,})\"");
    private static final Pattern TRANSLATOR_CALL = Pattern.compile("\\$\\(\\s*[A-Za-z_][\\w.]*\\s*(\\([^)]*\\))?\\s*\\)");

    private final List<HardcodedString> hardcodedStrings = new ArrayList<>();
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
     * @return este validador, para encadeamento
     * @throws IOException se ocorrer erro de leitura
     */
    public ViewI18nValidator validate() throws IOException {
        if (viewsRoot == null || !Files.isDirectory(viewsRoot)) {
            return this;
        }
        Files.walk(viewsRoot)
            .filter(p -> p.toString().endsWith(".java"))
            .filter(p -> isViewFile(p))
            .forEach(this::validateFile);
        return this;
    }

    private boolean isViewFile(Path path) {
        String name = path.getFileName().toString();
        return name.endsWith("View.java") || name.endsWith("ViewFactory.java")
            || name.endsWith("PageView.java") || name.endsWith("FormView.java")
            || name.endsWith("ListView.java");
    }

    private void validateFile(Path file) {
        try {
            List<String> lines = Files.readAllLines(file);
            int lineNumber = 0;
            for (String line : lines) {
                lineNumber++;
                String trimmed = line.trim();
                // Pula linhas que são claramente não-UI (imports, package, annotations, comentários)
                if (isNonUiLine(trimmed)) {
                    continue;
                }
                Matcher matcher = STRING_LITERAL.matcher(trimmed);
                while (matcher.find()) {
                    String literal = matcher.group(1);
                    if (isPotentialUiText(literal) && !isTranslatorCall(trimmed)) {
                        hardcodedStrings.add(new HardcodedString(
                            file.toString(), lineNumber, literal));
                    }
                }
            }
        } catch (IOException ignored) {
            // ignora arquivos não legíveis
        }
    }

    private boolean isNonUiLine(String trimmed) {
        return trimmed.startsWith("import ")
            || trimmed.startsWith("package ")
            || trimmed.startsWith("//")
            || trimmed.startsWith("/*")
            || trimmed.startsWith("*")
            || trimmed.startsWith("@")
            || trimmed.isEmpty()
            || trimmed.equals("{")
            || trimmed.equals("}")
            || trimmed.startsWith("public class")
            || trimmed.startsWith("abstract class")
            || trimmed.startsWith("interface ");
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

    private boolean isTranslatorCall(String line) {
        return TRANSLATOR_CALL.matcher(line).find();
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
