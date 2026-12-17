package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Validador de responsividade mobile-first para views Vaadin.
 *
 * <p>Verifica se os {@link com.vaadin.flow.component.formlayout.FormLayout}
 * das views utilizam {@code responsiveSteps} adequados para diferentes
 * breakpoints (RN-VIEW-001 / VIW_003).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewResponsivenessValidator {

    private final List<ResponsivenessIssue> issues = new ArrayList<>();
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
     * @return este validador, para encadeamento
     * @throws IOException se ocorrer erro de leitura
     */
    public ViewResponsivenessValidator validate() throws IOException {
        if (viewsRoot == null || !Files.isDirectory(viewsRoot)) {
            return this;
        }
        Files.walk(viewsRoot)
            .filter(p -> p.toString().endsWith(".java"))
            .forEach(this::validateFile);
        return this;
    }

    private void validateFile(Path file) {
        try {
            String content = Files.readString(file);
            String className = file.getFileName().toString().replace(".java", "");

            // FormView deve usar responsive steps no FormLayout
            if (className.endsWith("FormView")) {
                boolean hasResponsiveSteps = content.contains("setResponsiveSteps")
                    || content.contains("ResponsiveSteps");
                if (!hasResponsiveSteps) {
                    issues.add(new ResponsivenessIssue(
                        file.toString(), className,
                        "FormView sem responsive steps no FormLayout (VIW_003 - Responsividade Mobile-First)"));
                }
            }

            // PageView deve usar layout responsivo
            if (className.endsWith("PageView")) {
                boolean hasResponsiveLayout = content.contains("setSizeFull")
                    || content.contains("setWidthFull")
                    || content.contains("FlexLayout")
                    || content.contains("HorizontalLayout")
                    || content.contains("VerticalLayout");
                if (!hasResponsiveLayout) {
                    issues.add(new ResponsivenessIssue(
                        file.toString(), className,
                        "PageView sem layout responsivo (VIW_003 - Responsividade Mobile-First)"));
                }
            }
        } catch (IOException ignored) {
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
     * Representa um problema de responsividade.
     */
    public static final class ResponsivenessIssue {
        public final String file;
        public final String component;
        public final String description;

        public ResponsivenessIssue(String file, String component, String description) {
            this.file = file;
            this.component = component;
            this.description = description;
        }
    }
}
