package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Leitor de código-fonte Java que preserva a numeração de linha ao remover
 * comentários e, opcionalmente, o conteúdo de literais.
 *
 * <p>Os validadores estáticos usam esta classe para que uma regra não case
 * texto dentro de comentários, Javadoc ou literais de string. {@link #code()}
 * mantém os literais (necessário ao validador de i18n), enquanto
 * {@link #codeWithoutStrings()} substitui comentários e literais por espaços
 * (necessário às regras estruturais). O número da linha é sempre o mesmo do
 * arquivo original.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
final class JavaSource {

    private static final Pattern TYPE_DECLARATION =
        Pattern.compile("\\b(class|interface|enum|record)\\s+(\\w+)");
    private static final Pattern ABSTRACT_CLASS =
        Pattern.compile("\\babstract\\s+class\\b");
    private static final Pattern EXTENDS =
        Pattern.compile("\\bextends\\s+([\\w.$]+)");
    private static final Pattern STATIC_FINAL = Pattern.compile(
        "^\\s*(?:@[\\w.]+(?:\\([^)]*\\))?\\s*)*"
            + "(?:(?:public|protected|private|static|final|transient|volatile)\\s+)*"
            + "static\\s+final\\b");
    private static final Pattern UPPER_CASE_FIELD = Pattern.compile(
        "^\\s*(?:(?:public|protected|private|static|final)\\s+)*"
            + "[\\w.$<>\\[\\],? ]+\\s+[A-Z][A-Z0-9_]*\\s*=");

    private final Path file;
    private final List<String> lines;
    private final List<String> code;
    private final List<String> codeWithoutStrings;
    private final String bareText;

    private JavaSource(Path file, List<String> lines, List<String> code,
                       List<String> codeWithoutStrings) {
        this.file = file;
        this.lines = lines;
        this.code = code;
        this.codeWithoutStrings = codeWithoutStrings;
        this.bareText = String.join("\n", codeWithoutStrings);
    }

    /**
     * Lê e lexa um arquivo Java.
     *
     * @param file arquivo de origem
     * @return a fonte pronta para consulta
     * @throws IOException se o arquivo não puder ser lido
     */
    static JavaSource read(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        StringBuilder code = new StringBuilder(content.length());
        StringBuilder bare = new StringBuilder(content.length());
        lex(content, code, bare);
        return new JavaSource(file, splitLines(content),
            splitLines(code.toString()), splitLines(bare.toString()));
    }

    private enum State {
        CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, CHAR, TEXT_BLOCK
    }

    private static void lex(String content, StringBuilder code, StringBuilder bare) {
        State state = State.CODE;
        int i = 0;
        int n = content.length();
        while (i < n) {
            char c = content.charAt(i);
            char next = i + 1 < n ? content.charAt(i + 1) : '\0';
            switch (state) {
                case CODE -> {
                    if (c == '/' && next == '/') {
                        state = State.LINE_COMMENT;
                        code.append("  ");
                        bare.append("  ");
                        i += 2;
                    } else if (c == '/' && next == '*') {
                        state = State.BLOCK_COMMENT;
                        code.append("  ");
                        bare.append("  ");
                        i += 2;
                    } else if (c == '"' && i + 2 < n
                            && content.charAt(i + 1) == '"' && content.charAt(i + 2) == '"') {
                        state = State.TEXT_BLOCK;
                        code.append("\"\"\"");
                        bare.append("   ");
                        i += 3;
                    } else if (c == '"') {
                        state = State.STRING;
                        code.append(c);
                        bare.append(' ');
                        i++;
                    } else if (c == '\'') {
                        state = State.CHAR;
                        code.append(c);
                        bare.append(' ');
                        i++;
                    } else {
                        code.append(c);
                        bare.append(c);
                        i++;
                    }
                }
                case LINE_COMMENT -> {
                    if (c == '\n') {
                        state = State.CODE;
                        code.append('\n');
                        bare.append('\n');
                    } else {
                        code.append(' ');
                        bare.append(' ');
                    }
                    i++;
                }
                case BLOCK_COMMENT -> {
                    if (c == '*' && next == '/') {
                        state = State.CODE;
                        code.append("  ");
                        bare.append("  ");
                        i += 2;
                    } else if (c == '\n') {
                        code.append('\n');
                        bare.append('\n');
                        i++;
                    } else {
                        code.append(' ');
                        bare.append(' ');
                        i++;
                    }
                }
                case STRING -> {
                    if (c == '\\' && next != '\0' && next != '\n') {
                        code.append(c).append(next);
                        bare.append("  ");
                        i += 2;
                    } else if (c == '"') {
                        state = State.CODE;
                        code.append(c);
                        bare.append(' ');
                        i++;
                    } else if (c == '\n') {
                        state = State.CODE;
                        code.append('\n');
                        bare.append('\n');
                        i++;
                    } else {
                        code.append(c);
                        bare.append(' ');
                        i++;
                    }
                }
                case CHAR -> {
                    if (c == '\\' && next != '\0' && next != '\n') {
                        code.append(c).append(next);
                        bare.append("  ");
                        i += 2;
                    } else if (c == '\'') {
                        state = State.CODE;
                        code.append(c);
                        bare.append(' ');
                        i++;
                    } else if (c == '\n') {
                        state = State.CODE;
                        code.append('\n');
                        bare.append('\n');
                        i++;
                    } else {
                        code.append(c);
                        bare.append(' ');
                        i++;
                    }
                }
                case TEXT_BLOCK -> {
                    if (c == '"' && i + 2 < n
                            && content.charAt(i + 1) == '"' && content.charAt(i + 2) == '"') {
                        state = State.CODE;
                        code.append("\"\"\"");
                        bare.append("   ");
                        i += 3;
                    } else if (c == '\n') {
                        code.append('\n');
                        bare.append('\n');
                        i++;
                    } else {
                        code.append(c);
                        bare.append(' ');
                        i++;
                    }
                }
                default -> throw new IllegalStateException("Estado inesperado: " + state);
            }
        }
    }

    private static List<String> splitLines(String text) {
        String[] raw = text.split("\n", -1);
        int length = raw.length;
        if (length > 0 && raw[length - 1].isEmpty()) {
            length--;
        }
        List<String> result = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            String line = raw[i];
            if (line.endsWith("\r")) {
                line = line.substring(0, line.length() - 1);
            }
            result.add(line);
        }
        return result;
    }

    /** @return arquivo de origem */
    Path file() {
        return file;
    }

    /** @return linhas originais, sem comentários removidos */
    List<String> lines() {
        return lines;
    }

    /** @return linhas com comentários substituídos por espaço e literais mantidos */
    List<String> code() {
        return code;
    }

    /** @return linhas com comentários e literais substituídos por espaço */
    List<String> codeWithoutStrings() {
        return codeWithoutStrings;
    }

    /**
     * @return nome do tipo declarado no arquivo ou, na ausência de declaração,
     *     o nome do arquivo sem a extensão
     */
    String typeName() {
        Matcher matcher = TYPE_DECLARATION.matcher(bareText);
        if (matcher.find()) {
            return matcher.group(2);
        }
        String name = file.getFileName().toString();
        return name.endsWith(".java") ? name.substring(0, name.length() - 5) : name;
    }

    /** @return true se o arquivo declara uma classe (não interface, enum, record ou anotação) */
    boolean isClassDeclaration() {
        Matcher matcher = TYPE_DECLARATION.matcher(bareText);
        return matcher.find() && "class".equals(matcher.group(1));
    }

    /** @return true se o tipo declarado é uma interface (inclui {@code @interface}) */
    boolean isInterface() {
        Matcher matcher = TYPE_DECLARATION.matcher(bareText);
        return matcher.find() && "interface".equals(matcher.group(1));
    }

    /** @return true se o tipo é abstrato (classe abstrata ou interface) */
    boolean isAbstract() {
        return isInterface() || ABSTRACT_CLASS.matcher(bareText).find();
    }

    /**
     * @param base nome simples de uma classe base
     * @return true se o próprio arquivo declara a classe base
     */
    boolean isBaseClassType(String base) {
        return typeName().equals(base);
    }

    /**
     * @return nome simples do supertipo da classe (último {@code extends} do
     *     cabeçalho, ignorando limites de tipos genéricos) ou {@code null}
     */
    String superType() {
        Matcher declaration = TYPE_DECLARATION.matcher(bareText);
        if (!declaration.find()) {
            return null;
        }
        int headerStart = declaration.end();
        int brace = bareText.indexOf('{', headerStart);
        String header = brace > headerStart
            ? bareText.substring(headerStart, brace)
            : bareText.substring(headerStart);
        Matcher matcher = EXTENDS.matcher(header);
        String type = null;
        while (matcher.find()) {
            type = matcher.group(1);
        }
        if (type == null) {
            return null;
        }
        int dot = type.lastIndexOf('.');
        return dot >= 0 ? type.substring(dot + 1) : type;
    }

    /**
     * @return número da linha (1-based) da declaração do tipo, ou 1 se não houver
     */
    int typeDeclarationLine() {
        for (int i = 0; i < codeWithoutStrings.size(); i++) {
            if (TYPE_DECLARATION.matcher(codeWithoutStrings.get(i)).find()) {
                return i + 1;
            }
        }
        return 1;
    }

    /**
     * @param pattern padrão procurado no código sem literais
     * @return número da primeira linha (1-based) que casa, ou 0 se nenhuma
     */
    int lineOf(Pattern pattern) {
        for (int i = 0; i < codeWithoutStrings.size(); i++) {
            if (pattern.matcher(codeWithoutStrings.get(i)).find()) {
                return i + 1;
            }
        }
        return 0;
    }

    /**
     * @param pattern padrão procurado no código sem literais
     * @return true se alguma linha casa
     */
    boolean contains(Pattern pattern) {
        return lineOf(pattern) > 0;
    }

    /**
     * @param index índice da linha (0-based)
     * @return true se a linha declara uma constante (campo {@code static final}
     *     ou campo com nome em caixa alta)
     */
    boolean isConstantDeclaration(int index) {
        if (index < 0 || index >= lines.size()) {
            return false;
        }
        String line = lines.get(index);
        return STATIC_FINAL.matcher(line).find() || UPPER_CASE_FIELD.matcher(line).find();
    }
}
