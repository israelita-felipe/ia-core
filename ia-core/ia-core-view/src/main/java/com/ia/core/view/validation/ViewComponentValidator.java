package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Validador de padronização de componentes de view.
 *
 * <p>Verifica se as classes de view seguem o padrão de 5 camadas (ADR-101)
 * e a padronização de componentes (ADR-100):
 * <ul>
 *   <li>PageView estende PageView&lt;T&gt; com @Route em kebab-case</li>
 *   <li>FormView estende FormView&lt;T&gt; com binding via DTO.CAMPOS (ADR-040)</li>
 *   <li>ListView estende ListView&lt;T&gt; com colunas tipadas</li>
 * </ul>
 *
 * <p>As regras são aplicadas somente ao código: comentários e literais de
 * string são ignorados, interfaces/enums/records e as próprias classes base
 * não são validados como views, subclasses indiretas são aceitas e cada
 * problema reporta arquivo e linha, sem duplicatas.
 *
 * <p><b>Baseline ia-core-view (2026-12-23):</b> 2 problemas reais em
 * {@code src/main/java} - {@code ConfigurationPageView} (PageView que estende
 * FormView) e {@code DefaultHomePageView} (PageView que estende
 * VerticalLayout); antes das correções o mesmo validador reportava 24
 * problemas, em sua maioria falsos positivos (interfaces, classes base e
 * subclasses indiretas).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewComponentValidator {

    private static final Pattern ROUTE_ANNOTATION = Pattern.compile("@Route\\s*\\(");
    private static final Pattern CAMPOS_USAGE = Pattern.compile("\\bCAMPOS\\s*\\.");

    private final List<ComponentIssue> issues = new ArrayList<>();
    private final Set<String> reported = new HashSet<>();
    private final Path viewsRoot;

    /**
     * Cria um validador para um diretório raiz de views.
     *
     * @param viewsRoot diretório raiz contendo os fontes de view
     */
    public ViewComponentValidator(Path viewsRoot) {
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
    public ViewComponentValidator validate() throws IOException {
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

        checkExtendedBase(source, className, "PageView", line);
        checkExtendedBase(source, className, "FormView", line);
        checkExtendedBase(source, className, "ListView", line);

        // @Route só faz sentido em PageView concreta que realmente é uma PageView
        if (className.endsWith("PageView")
                && extendsBase(source, "PageView")
                && !source.isAbstract()
                && !source.contains(ROUTE_ANNOTATION)) {
            report(file, className,
                "PageView sem anotação @Route (ADR-101 / VIW_005)", line);
        }

        // Binding via DTO.CAMPOS é responsabilidade das FormViews concretas
        if (className.endsWith("FormView")
                && extendsBase(source, "FormView")
                && !source.isAbstract()
                && !source.contains(CAMPOS_USAGE)) {
            report(file, className,
                "FormView sem binding via DTO.CAMPOS (ADR-040 / VIW_005)", line);
        }
    }

    private void checkExtendedBase(JavaSource source, String className, String base, int line) {
        if (!className.endsWith(base) || source.isBaseClassType(base)) {
            return;
        }
        if (!extendsBase(source, base)) {
            report(source.file(), className,
                base + " não estende a classe base " + base + "<T> (ADR-101 / VIW_005)", line);
        }
    }

    private boolean extendsBase(JavaSource source, String base) {
        String superType = source.superType();
        return superType != null && (superType.equals(base) || superType.endsWith(base));
    }

    private void report(Path file, String className, String description, int line) {
        String key = file + "|" + description;
        if (reported.add(key)) {
            issues.add(new ComponentIssue(file.toString(), className, description, line));
        }
    }

    /**
     * Retorna os problemas encontrados.
     *
     * @return lista de problemas (não nula)
     */
    public List<ComponentIssue> getIssues() {
        return List.copyOf(issues);
    }

    /**
     * Retorna se há problemas de padronização.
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
     * Representa um problema de padronização de componente.
     */
    public static final class ComponentIssue {
        public final String file;
        public final String component;
        public final String description;
        public final int line;

        public ComponentIssue(String file, String component, String description) {
            this(file, component, description, 0);
        }

        public ComponentIssue(String file, String component, String description, int line) {
            this.file = file;
            this.component = component;
            this.description = description;
            this.line = line;
        }
    }
}
