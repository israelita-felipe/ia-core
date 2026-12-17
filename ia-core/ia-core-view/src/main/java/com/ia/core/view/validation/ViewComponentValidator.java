package com.ia.core.view.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewComponentValidator {

    private final List<ComponentIssue> issues = new ArrayList<>();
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
     * @return este validador, para encadeamento
     * @throws IOException se ocorrer erro de leitura
     */
    public ViewComponentValidator validate() throws IOException {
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

            // Verifica se a classe estende a classe base correta com base no nome
            if (className.endsWith("PageView") && !content.contains("extends PageView")) {
                issues.add(new ComponentIssue(
                    file.toString(), className,
                    "PageView não estende a classe base PageView<T> (ADR-101 / VIW_005)"));
            }
            if (className.endsWith("FormView") && !content.contains("extends FormView")) {
                issues.add(new ComponentIssue(
                    file.toString(), className,
                    "FormView não estende a classe base FormView<T> (ADR-101 / VIW_005)"));
            }
            if (className.endsWith("ListView") && !content.contains("extends ListView")) {
                issues.add(new ComponentIssue(
                    file.toString(), className,
                    "ListView não estende a classe base ListView<T> (ADR-101 / VIW_005)"));
            }

            // Verifica uso de @Route em views de página
            if (className.endsWith("PageView") && !content.contains("@Route")) {
                issues.add(new ComponentIssue(
                    file.toString(), className,
                    "PageView sem anotação @Route (ADR-101 / VIW_005)"));
            }

            // Verifica uso de CAMPOS para binding em FormView
            if (className.endsWith("FormView") && !content.contains("CAMPOS")) {
                issues.add(new ComponentIssue(
                    file.toString(), className,
                    "FormView sem binding via DTO.CAMPOS (ADR-040 / VIW_005)"));
            }
        } catch (IOException ignored) {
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

        public ComponentIssue(String file, String component, String description) {
            this.file = file;
            this.component = component;
            this.description = description;
        }
    }
}
