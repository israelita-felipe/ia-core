package com.ia.core.service.validators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Default mutable implementation of {@link ValidationResult}.
 * <p>
 * Supports adding errors dynamically during validation through {@link #addError(ValidationError)}.
 * Errors are automatically sorted by severity when retrieved (ERROR > WARNING > INFO).
 * </p>
 * <p>
 * Uses lazy computation for the field-grouped map to avoid unnecessary allocations.
 * </p>
 *
 * @see ValidationResult#create()
 * @see ValidationResult#of(List)
 */
public final class DefaultValidationResult implements ValidationResult {

    private final List<ValidationError> errors;
    private Map<String, List<ValidationError>> errorsByField;

    private static final Comparator<ValidationError> SEVERITY_COMPARATOR =
        Comparator.comparingInt(e -> e.getSeverity().getOrder());

    /**
     * Creates a DefaultValidationResult with a mutable list.
     *
     * @param errors The list of errors (can be mutable)
     */
    public DefaultValidationResult(List<ValidationError> errors) {
        this.errors = errors;
    }

    private void updateErrorsByField() {
        if (errorsByField == null) {
            errorsByField = errors.stream()
                .collect(Collectors.collectingAndThen(
                    Collectors.groupingBy(ValidationError::getField),
                    map -> Collections.unmodifiableMap(map)
                ));
        }
    }

    @Override
    public void addError(ValidationError error) {
        errors.add(error);
        errorsByField = null; // Force recalculation on next access
    }

    @Override
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    @Override
    public boolean hasErrorLevelErrors() {
        return errors.stream().anyMatch(e -> e.getSeverity() == Severity.ERROR);
    }

    @Override
    public List<ValidationError> getErrors() {
        return errors.stream()
            .sorted(SEVERITY_COMPARATOR)
            .toList();
    }

    @Override
    public Map<String, List<ValidationError>> getErrorsByField() {
        updateErrorsByField();
        return errorsByField;
    }

    @Override
    public List<ValidationError> getErrorsByField(String field) {
        updateErrorsByField();
        return errorsByField.getOrDefault(field, Collections.emptyList());
    }

    @Override
    public List<ValidationError> getErrorsBySeverity(Severity severity) {
        return errors.stream()
            .filter(e -> e.getSeverity() == severity)
            .sorted(SEVERITY_COMPARATOR)
            .toList();
    }

    /**
     * Creates a new DefaultValidationResult with a new ArrayList.
     *
     * @return A new mutable validation result
     */
    public static DefaultValidationResult createNew() {
        return new DefaultValidationResult(new ArrayList<>());
    }
}