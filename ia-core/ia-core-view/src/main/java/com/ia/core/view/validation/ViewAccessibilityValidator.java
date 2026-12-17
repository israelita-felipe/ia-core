package com.ia.core.view.validation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import java.util.ArrayList;
import java.util.List;

/**
 * Validador de acessibilidade WCAG 2.2 Nível AA para componentes Vaadin.
 *
 * <p>Este validador inspeciona componentes de view e reporta violações de
 * regras de acessibilidade, permitindo integração com o pipeline de build
 * (axe-core/Pa11y equivalente estático) e falha do build em caso de
 * violações críticas (T-050, T-051, T-052).
 *
 * <p>Regras validadas (RN-VIEW-001 / VIW_002):
 * <ul>
 *   <li>Botões devem ter texto ou aria-label (sem rótulo vazio)</li>
 *   <li>Campos de texto devem ter label associado</li>
 *   <li>Componentes interativos devem ter atributo aria-live quando relevantes</li>
 *   <li>Elementos devem ter role semântica apropriada</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewAccessibilityValidator {

    private final List<ValidationResult> results = new ArrayList<>();

    /**
     * Valida um componente e seus atributos de acessibilidade.
     *
     * @param component componente a ser validado
     * @return este validador, para encadeamento
     */
    public ViewAccessibilityValidator validate(Component component) {
        if (component == null) {
            return this;
        }

        if (component instanceof Button button) {
            validateButton(button);
        }
        if (component instanceof TextField field) {
            validateTextField(field);
        }
        validateAriaLive(component);
        validateRole(component);

        return this;
    }

    private void validateButton(Button button) {
        String text = button.getText();
        String ariaLabel = button.getElement().getAttribute("aria-label");
        if ((text == null || text.isBlank()) && (ariaLabel == null || ariaLabel.isBlank())) {
            results.add(new ValidationResult(
                "VIW_002",
                "Botão sem rótulo acessível (texto ou aria-label)",
                button.getClass().getSimpleName(),
                ValidationSeverity.ERROR));
        }
    }

    private void validateTextField(TextField field) {
        String label = field.getLabel();
        String ariaLabel = field.getElement().getAttribute("aria-label");
        if ((label == null || label.isBlank()) && (ariaLabel == null || ariaLabel.isBlank())) {
            results.add(new ValidationResult(
                "VIW_002",
                "Campo de texto sem label ou aria-label associado",
                field.getClass().getSimpleName(),
                ValidationSeverity.ERROR));
        }
    }

    private void validateAriaLive(Component component) {
        // aria-live é esperado em componentes de ajuda/diálogo (HelpOnlineComponent, ExceptionDialogViewFactory)
        String ariaLive = component.getElement().getAttribute("aria-live");
        if (ariaLive == null || ariaLive.isBlank()) {
            results.add(new ValidationResult(
                "VIW_002",
                "Componente sem atributo aria-live para screen readers",
                component.getClass().getSimpleName(),
                ValidationSeverity.WARNING));
        }
    }

    private void validateRole(Component component) {
        String role = component.getElement().getAttribute("role");
        if (role == null || role.isBlank()) {
            results.add(new ValidationResult(
                "VIW_002",
                "Componente sem atributo role semântico",
                component.getClass().getSimpleName(),
                ValidationSeverity.WARNING));
        }
    }

    /**
     * Retorna todos os resultados de validação.
     *
     * @return lista de resultados (não nula)
     */
    public List<ValidationResult> getResults() {
        return List.copyOf(results);
    }

    /**
     * Retorna se há alguma violação crítica (erro) que deve falhar o build.
     *
     * @return true se houver erro crítico
     */
    public boolean hasCriticalViolations() {
        return results.stream()
            .anyMatch(r -> r.severity == ValidationSeverity.ERROR);
    }

    /**
     * Retorna o número de violações críticas.
     *
     * @return contagem de erros
     */
    public int criticalViolationCount() {
        return (int) results.stream()
            .filter(r -> r.severity == ValidationSeverity.ERROR)
            .count();
    }

    /**
     * Resultado de uma validação de acessibilidade.
     */
    public static final class ValidationResult {
        public final String ruleCode;
        public final String message;
        public final String component;
        public final ValidationSeverity severity;

        public ValidationResult(String ruleCode, String message, String component, ValidationSeverity severity) {
            this.ruleCode = ruleCode;
            this.message = message;
            this.component = component;
            this.severity = severity;
        }
    }

    public enum ValidationSeverity {
        ERROR, WARNING, INFO
    }
}
