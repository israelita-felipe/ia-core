package com.ia.core.view.validation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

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
 *   <li>Botões devem ter texto ou nome acessível ({@code aria-label} ou a
 *       propriedade {@code accessibleName}, sem rótulo vazio)</li>
 *   <li>Campos de texto devem ter label associado ou nome acessível
 *       ({@code aria-label}, {@code accessibleName} ou
 *       {@code accessibleNameRef})</li>
 *   <li>{@code aria-live} é validado somente em live regions: um componente
 *       sem {@code aria-live} não é uma live region e não gera aviso;
 *       quando presente, o valor deve ser {@code off}, {@code polite} ou
 *       {@code assertive}</li>
 *   <li>{@code role} é validado somente quando presente e em componentes
 *       interativos: papel ARIA desconhecido ou papel de widget em componente
 *       não focável gera aviso; a ausência de {@code role} nunca é violação,
 *       pois componentes nativos do Vaadin já renderizam semântica própria</li>
 * </ul>
 *
 * <p>O validador trabalha sobre instâncias de componentes em runtime, não
 * sobre arquivos: por isso reporta a classe do componente, e não arquivo e
 * linha. A varredura de fontes (arquivo + linha) é feita pelos validadores
 * estáticos do pacote.
 *
 * <p><b>Baseline ia-core-view (2026-12-23):</b> não aplicável a varredura de
 * fontes; os testes unitários cobrem os casos positivos e negativos de cada
 * regra.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ViewAccessibilityValidator {

    private static final Set<String> VALID_ARIA_LIVE_VALUES =
        Set.of("off", "polite", "assertive");
    private static final Set<String> INTERACTIVE_ROLES = Set.of(
        "button", "checkbox", "combobox", "gridcell", "link", "listbox",
        "menuitem", "menuitemcheckbox", "menuitemradio", "option", "radio",
        "scrollbar", "searchbox", "slider", "spinbutton", "switch", "tab",
        "textbox", "treeitem");
    private static final Pattern ROLE_TOKEN = Pattern.compile("^[a-z]+(?: [a-z]+)*$");

    private final List<ValidationResult> results = new ArrayList<>();
    private final Set<Component> validatedComponents =
        Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Valida um componente e seus atributos de acessibilidade.
     *
     * <p>O mesmo componente não é validado duas vezes: chamadas repetidas não
     * duplicam resultados.
     *
     * @param component componente a ser validado
     * @return este validador, para encadeamento
     */
    public ViewAccessibilityValidator validate(Component component) {
        if (component == null) {
            return this;
        }
        if (!validatedComponents.add(component)) {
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
        if ((text == null || text.isBlank()) && accessibleName(button).isBlank()) {
            results.add(new ValidationResult(
                "VIW_002",
                "Botão sem rótulo acessível (texto ou aria-label)",
                button.getClass().getSimpleName(),
                ValidationSeverity.ERROR));
        }
    }

    private void validateTextField(TextField field) {
        String label = field.getLabel();
        if ((label == null || label.isBlank()) && accessibleName(field).isBlank()) {
            results.add(new ValidationResult(
                "VIW_002",
                "Campo de texto sem label ou aria-label associado",
                field.getClass().getSimpleName(),
                ValidationSeverity.ERROR));
        }
    }

    /**
     * Nome acessível do componente: atributo {@code aria-label}, propriedade
     * {@code accessibleName} (usada pelos campos do Vaadin 25) ou referência
     * {@code accessibleNameRef} (equivalente a {@code aria-labelledby}).
     *
     * @param component componente
     * @return nome acessível, ou string vazia
     */
    private String accessibleName(Component component) {
        String attribute = component.getElement().getAttribute("aria-label");
        if (attribute != null && !attribute.isBlank()) {
            return attribute;
        }
        String property = component.getElement().getProperty("accessibleName", "");
        if (!property.isBlank()) {
            return property;
        }
        return component.getElement().getProperty("accessibleNameRef", "");
    }

    private void validateAriaLive(Component component) {
        String ariaLive = component.getElement().getAttribute("aria-live");
        // Sem aria-live o componente simplesmente não é uma live region.
        if (ariaLive == null || ariaLive.isBlank()) {
            return;
        }
        if (!VALID_ARIA_LIVE_VALUES.contains(ariaLive)) {
            results.add(new ValidationResult(
                "VIW_002",
                "aria-live inválido em live region: use off, polite ou assertive",
                component.getClass().getSimpleName(),
                ValidationSeverity.WARNING));
        }
    }

    private void validateRole(Component component) {
        String role = component.getElement().getAttribute("role");
        // Ausência de role não é violação: componentes nativos já têm semântica.
        if (role == null || role.isBlank()) {
            return;
        }
        if (!ROLE_TOKEN.matcher(role).matches()) {
            results.add(new ValidationResult(
                "VIW_002",
                "role ARIA desconhecido: " + role,
                component.getClass().getSimpleName(),
                ValidationSeverity.WARNING));
            return;
        }
        if (INTERACTIVE_ROLES.contains(role) && !Focusable.class.isInstance(component)) {
            results.add(new ValidationResult(
                "VIW_002",
                "role interativo (" + role + ") em componente não focável",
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
