package com.ia.core.view.validation;

import com.ia.core.view.utils.ViewSizeTokens;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Validador de responsividade mobile-first para views Vaadin.
 *
 * <p>Implementa as regras B-01 a B-04 de
 * {@code docs/design-system/responsividade.md} sobre os fontes Java:
 * <ul>
 *   <li><b>B-04 - tamanho fixo sem limite de viewport:</b> uma largura ou
 *       altura em pixels em {@code setWidth}/{@code setHeight} (e variantes
 *       {@code Min}/{@code Max}) ou em {@code Size.builder()} sem
 *       {@code min()}, {@code max()} ou {@code clamp()} - nem unidade
 *       relativa ({@code %}, {@code em}, {@code vw}/{@code vh}) - causa
 *       overflow em 320px. Referências {@code var(--ia-size-*)} são
 *       resolvidas no token CSS declarado em
 *       {@code themes/core/ia-tokens.css}: um token fluido
 *       ({@code min(980px, 95vw)}) é aceito, um token base em px
 *       ({@code 800px}) exige o limite no uso.</li>
 *   <li><b>B-03 - {@code ResponsiveSteps} progressivos:</b> uma lista
 *       literal de {@code ResponsiveStep} deve começar em 0px, ter mais de
 *       uma etapa, colunas não decrescentes e no máximo 1/2/4/6/6 colunas
 *       em 320/640/768/1024/1440px - sem salto de 1 para 6 colunas. Uma
 *       classe concreta que cria {@code FormLayout} sem configurar passos
 *       fica sempre em uma coluna.</li>
 *   <li><b>B-01 - breakpoints canônicos:</b> toda etapa literal usa
 *       0/640/768/1024/1440px (os valores de {@code IFormView.ScreenSize}),
 *       nunca um breakpoint próprio como 480/560/720/1080px.</li>
 * </ul>
 *
 * <p>As regras são aplicadas somente ao código de classes: comentários não
 * contam como evidência (o {@link JavaSource} os remove antes da análise) e
 * interfaces/enums/records não são validados. Passos declarados por
 * {@code ScreenSize} (ex.: {@code step(ScreenSize.MD, md())}) são canônicos e
 * progressivos por construção do enum; o formato final das colunas é coberto
 * por {@code FormViewResponsiveStepsTest} e pela matriz browserless
 * {@code ViewResponsivenessMatrixTest}. Cada problema reporta arquivo e
 * linha, sem duplicatas.
 *
 * <p><b>Baseline ia-core-view (2026-12-23):</b> nenhum problema em
 * {@code src/main/java}. A entrada anterior em {@code AttachmentFormView} era
 * um falso positivo (herda os passos de {@code FormView}, DIV-RSP-14) e foi
 * removida do baseline item a item.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewResponsivenessValidator {

    /** Breakpoints canônicos do Lumo/Vaadin em pixels (B-01). */
    static final int[] CANONICAL_BREAKPOINTS = {0, 640, 768, 1024, 1440};

    /** Máximo de colunas por breakpoint canônico (B-03). */
    static final int[] MAX_COLUMNS = {1, 2, 4, 6, 6};

    /** Largura/altura atribuída por literal em um setter de tamanho. */
    private static final Pattern SIZE_SETTER = Pattern.compile(
        "\\b(setWidth|setHeight|setMinWidth|setMinHeight|setMaxWidth|setMaxHeight)"
            + "\\s*\\(\\s*\"([^\"]*)\"");

    /** Tamanho em pixels atribuído por {@code Size.builder()}. */
    private static final Pattern SIZE_BUILDER = Pattern.compile(
        "Size\\.builder\\(\\)\\s*\\.size\\(\\s*(\\d+(?:\\.\\d+)?)\\s*\\)"
            + "\\s*\\.unit\\(\\s*Unit\\.PIXELS");

    /** Etapa responsiva declarada com largura e colunas literais. */
    private static final Pattern RESPONSIVE_STEP = Pattern.compile(
        "ResponsiveStep\\s*\\(\\s*\"([^\"]+)\"\\s*,\\s*(\\d+)\\s*\\)");

    /** Criação direta de {@code FormLayout}. */
    private static final Pattern FORM_LAYOUT = Pattern.compile("new\\s+FormLayout\\s*\\(");

    /** Configuração de passos responsivos em qualquer forma. */
    private static final Pattern RESPONSIVE_DECLARATION = Pattern.compile(
        "setResponsiveSteps\\s*\\(|\\bResponsiveStep\\b");

    /** Uso de layout de página responsivo (regra estrutural histórica). */
    private static final Pattern RESPONSIVE_LAYOUT = Pattern.compile(
        "setSizeFull\\s*\\(|setWidthFull\\s*\\(|\\bFlexLayout\\b"
            + "|\\bHorizontalLayout\\b|\\bVerticalLayout\\b");

    /** Referência a um token CSS. */
    private static final Pattern CSS_VAR = Pattern.compile("var\\(\\s*(--[a-z0-9-]+)[^)]*\\)");

    /** Comprimento em pixels. */
    private static final Pattern PIXELS = Pattern.compile("(\\d+(?:\\.\\d+)?)px");

    /** Declaração de token CSS. */
    private static final Pattern TOKEN_DECLARATION = Pattern.compile(
        "(--[a-z0-9-]+)\\s*:\\s*([^;]+);");

    /** Tokens de tamanho lidos de {@code ia-tokens.css} (fonte única). */
    private static Map<String, String> sizeTokens;

    private final List<ResponsivenessIssue> issues = new ArrayList<>();
    private final Set<String> reported = new HashSet<>();
    private final Path viewsRoot;

    /**
     * Cria um validador para um diretório raiz de views.
     *
     * @param viewsRoot diretório raiz contendo os fontes de view
     */
    public ViewResponsivenessValidator(Path viewsRoot) {
        this.viewsRoot = viewsRoot;
    }

    /**
     * Valida todos os arquivos .java sob o diretório raiz.
     *
     * <p>A validação é idempotente: chamadas repetidas não duplicam problemas.
     *
     * @return este validador, para encadeamento
     * @throws IOException se ocorrer erro de leitura
     */
    public ViewResponsivenessValidator validate() throws IOException {
        if (viewsRoot == null || !Files.isDirectory(viewsRoot)) {
            return this;
        }
        issues.clear();
        reported.clear();
        try (Stream<Path> files = Files.walk(viewsRoot)) {
            files.filter(p -> p.toString().endsWith(".java"))
                .sorted()
                .forEach(this::validateFile);
        }
        return this;
    }

    private void validateFile(Path file) {
        JavaSource source;
        try {
            source = JavaSource.read(file);
        } catch (IOException ignored) {
            return;
        }
        if (!source.isClassDeclaration()) {
            return;
        }
        String className = source.typeName();
        int line = source.typeDeclarationLine();

        checkFixedSizes(file, className, source);
        checkResponsiveSteps(file, className, source);

        if (source.isAbstract()) {
            return;
        }

        // Classe concreta que cria FormLayout sem configurar passos: fica
        // sempre em uma coluna (B-03).
        if (source.contains(FORM_LAYOUT) && !source.contains(RESPONSIVE_DECLARATION)) {
            report(file, className,
                "FormLayout sem responsive steps (B-03 - Responsividade Mobile-First)",
                source.lineOf(FORM_LAYOUT));
        }

        // PageView concreta deve compor com um layout responsivo (regra
        // estrutural mantida desde a versão anterior).
        if (className.endsWith("PageView") && !source.contains(RESPONSIVE_LAYOUT)) {
            report(file, className,
                "PageView sem layout responsivo (B-02 - Responsividade Mobile-First)",
                line);
        }
    }

    /**
     * B-04: largura/altura fixa em pixels sem limite de viewport.
     *
     * @param file       arquivo validado
     * @param className  nome do tipo
     * @param source     fonte analisada
     */
    private void checkFixedSizes(Path file, String className, JavaSource source) {
        List<String> code = source.code();
        for (int i = 0; i < code.size(); i++) {
            Matcher setter = SIZE_SETTER.matcher(code.get(i));
            while (setter.find()) {
                String value = setter.group(2);
                if (isFixedPixelSize(value)) {
                    report(file, className,
                        "Tamanho fixo sem limite de viewport: "
                            + setter.group(1) + "(\"" + value
                            + "\") (B-04 - Responsividade Mobile-First)",
                        i + 1);
                }
            }
            Matcher builder = SIZE_BUILDER.matcher(code.get(i));
            while (builder.find()) {
                report(file, className,
                    "Tamanho fixo sem limite de viewport: Size.builder().size("
                        + builder.group(1)
                        + ").unit(PIXELS) (B-04 - Responsividade Mobile-First)",
                    i + 1);
            }
        }
    }

    /**
     * B-03/B-01: passos responsivos literais progressivos e canônicos.
     *
     * @param file      arquivo validado
     * @param className nome do tipo
     * @param source    fonte analisada
     */
    private void checkResponsiveSteps(Path file, String className, JavaSource source) {
        List<Step> steps = new ArrayList<>();
        List<String> code = source.code();
        for (int i = 0; i < code.size(); i++) {
            Matcher matcher = RESPONSIVE_STEP.matcher(code.get(i));
            while (matcher.find()) {
                steps.add(new Step(i + 1, matcher.group(1), Integer.parseInt(matcher.group(2))));
            }
        }
        if (steps.isEmpty()) {
            return;
        }

        for (Step step : steps) {
            if (!isCanonicalBreakpoint(step.width)) {
                report(file, className,
                    "Breakpoint não canônico: " + step.width
                        + " (B-01 - use 0/640/768/1024/1440px)",
                    step.line);
            }
        }

        Step first = steps.get(0);
        if (first.pixels() > 0) {
            report(file, className,
                "ResponsiveSteps sem passo base em 0px: começa em " + first.width
                    + " (B-03 - Responsividade Mobile-First)",
                first.line);
        }
        if (steps.size() < 2) {
            report(file, className,
                "ResponsiveSteps com etapa única: não é progressivo (B-03 - Responsividade Mobile-First)",
                first.line);
        }
        int previous = 0;
        for (Step step : steps) {
            if (step.columns < previous) {
                report(file, className,
                    "ResponsiveSteps com colunas decrescentes: " + step.columns
                        + " após " + previous + " em " + step.width
                        + " (B-03 - Responsividade Mobile-First)",
                    step.line);
            }
            previous = step.columns;
        }
        for (int i = 0; i < CANONICAL_BREAKPOINTS.length; i++) {
            int viewport = CANONICAL_BREAKPOINTS[i];
            int effective = effectiveColumns(steps, viewport);
            if (effective > MAX_COLUMNS[i]) {
                report(file, className,
                    "ResponsiveSteps não progressivos: " + effective
                        + " colunas em " + viewport + "px excede "
                        + MAX_COLUMNS[i] + " (B-03 - Responsividade Mobile-First)",
                    lineOfStep(steps, viewport));
            }
        }
    }

    /**
     * @param steps    etapas declaradas
     * @param viewport largura da viewport
     * @return colunas efetivas na viewport (última etapa que se aplica; 1 é o
     *     padrão abaixo da primeira)
     */
    static int effectiveColumns(List<Step> steps, int viewport) {
        int columns = 1;
        for (Step step : steps) {
            if (step.pixels() <= viewport) {
                columns = step.columns;
            }
        }
        return columns;
    }

    private static int lineOfStep(List<Step> steps, int viewport) {
        Step line = steps.get(0);
        for (Step step : steps) {
            if (step.pixels() <= viewport) {
                line = step;
            }
        }
        return line.line;
    }

    private static boolean isCanonicalBreakpoint(String width) {
        int pixels = pixels(width);
        if (pixels < 0) {
            return false;
        }
        for (int breakpoint : CANONICAL_BREAKPOINTS) {
            if (breakpoint == pixels) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param width largura declarada, como {@code 640px} ou {@code 0}
     * @return valor em pixels, ou -1 quando não numérico
     */
    static int pixels(String width) {
        if (width == null) {
            return -1;
        }
        Matcher matcher = Pattern.compile("(\\d+)").matcher(width);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;
    }

    /**
     * Indica se um valor de tamanho é fixo em pixels sem limite de viewport.
     *
     * <p>Um valor é fixo quando contém pixels positivos e não contém
     * {@code min()}/{@code max()}/{@code clamp()} nem unidade relativa
     * ({@code %}, {@code em}/{@code rem}, {@code vw}/{@code vh}). Referências
     * {@code var(--ia-*)} são resolvidas no token CSS; token desconhecido não
     * prova a violação e é aceito.
     *
     * @param raw valor declarado
     * @return true quando é tamanho fixo em px
     */
    boolean isFixedPixelSize(String raw) {
        String value = resolveTokens(raw).toLowerCase(Locale.ROOT).trim();
        if (value.isEmpty() || value.equals("auto") || value.endsWith("content")) {
            return false;
        }
        Matcher pixels = PIXELS.matcher(value);
        boolean positivePixels = false;
        while (pixels.find()) {
            if (Double.parseDouble(pixels.group(1)) > 0) {
                positivePixels = true;
                break;
            }
        }
        if (!positivePixels) {
            return false;
        }
        if (value.contains("min(") || value.contains("max(") || value.contains("clamp(")) {
            return false;
        }
        return !value.contains("%") && !value.contains("em")
            && !value.contains("vw") && !value.contains("vh");
    }

    /**
     * Substitui {@code var(--token)} pelo valor declarado em
     * {@code ia-tokens.css} (até quatro níveis). Token desconhecido mantém a
     * referência: sem prova, o valor não é acusado.
     *
     * @param value valor declarado
     * @return valor com os tokens conhecidos resolvidos
     */
    private static String resolveTokens(String value) {
        String resolved = value;
        Matcher matcher = CSS_VAR.matcher(resolved);
        int depth = 0;
        while (matcher.find() && depth++ < 4) {
            String token = sizeTokens().get(matcher.group(1));
            if (token == null) {
                return resolved;
            }
            resolved = resolved.substring(0, matcher.start()) + token
                + resolved.substring(matcher.end());
            matcher = CSS_VAR.matcher(resolved);
        }
        return resolved;
    }

    /**
     * Tokens de tamanho do tema, lidos uma única vez de
     * {@link ViewSizeTokens#IA_TOKENS_RESOURCE}.
     *
     * @return mapa token -&gt; valor
     */
    private static synchronized Map<String, String> sizeTokens() {
        if (sizeTokens == null) {
            Map<String, String> parsed = new TreeMap<>();
            try (InputStream input = ViewResponsivenessValidator.class
                .getResourceAsStream(ViewSizeTokens.IA_TOKENS_RESOURCE)) {
                if (input != null) {
                    String css = new String(input.readAllBytes(), StandardCharsets.UTF_8)
                        .replaceAll("(?s)/\\*.*?\\*/", "");
                    Matcher matcher = TOKEN_DECLARATION.matcher(css);
                    while (matcher.find()) {
                        parsed.putIfAbsent(matcher.group(1), matcher.group(2).trim());
                    }
                }
            } catch (IOException ignored) {
                // Sem o CSS: tokens ficam desconhecidos e não são acusados.
            }
            sizeTokens = parsed;
        }
        return sizeTokens;
    }

    private void report(Path file, String className, String description, int line) {
        String key = file + "|" + description;
        if (reported.add(key)) {
            issues.add(new ResponsivenessIssue(file.toString(), className, description, line));
        }
    }

    /**
     * Retorna os problemas encontrados.
     *
     * @return lista de problemas (não nula)
     */
    public List<ResponsivenessIssue> getIssues() {
        return List.copyOf(issues);
    }

    /**
     * Retorna se há problemas de responsividade.
     *
     * @return true se há problemas
     */
    public boolean hasIssues() {
        return !issues.isEmpty();
    }

    /**
     * Retorna o número de problemas.
     *
     * @return contagem de problemas
     */
    public int issueCount() {
        return issues.size();
    }

    /**
     * Etapa responsiva declarada com largura literal.
     *
     * @param line    linha da declaração
     * @param width   largura declarada
     * @param columns quantidade de colunas
     */
    record Step(int line, String width, int columns) {

        /**
         * @return largura em pixels (primeiro número da largura)
         */
        int pixels() {
            return ViewResponsivenessValidator.pixels(width);
        }
    }

    /**
     * Representa um problema de responsividade.
     */
    public static final class ResponsivenessIssue {
        public final String file;
        public final String component;
        public final String description;
        public final int line;

        public ResponsivenessIssue(String file, String component, String description) {
            this(file, component, description, 0);
        }

        public ResponsivenessIssue(String file, String component, String description, int line) {
            this.file = file;
            this.component = component;
            this.description = description;
            this.line = line;
        }
    }
}
