package com.ia.core.service.validators;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Empty implementation of {@link ValidationResult}.
 * <p>
 * Represents a validation result with no errors. This implementation is
 * immutable and returns empty collections for all query methods.
 * </p>
 * <p>
 * The instance is a singleton accessed via {@link #INSTANCE}.
 * </p>
 *
 * @see ValidationResult#empty()
 */
public final class EmptyValidationResult implements ValidationResult {

    /**
     * Singleton instance of the empty validation result.
     */
    public static final EmptyValidationResult INSTANCE = new EmptyValidationResult();

    private EmptyValidationResult() {
    }

    @Override
    public boolean hasErrors() {
        return false;
    }

    @Override
    public boolean hasErrorLevelErrors() {
        return false;
    }

    @Override
    public List<ValidationError> getErrors() {
        return Collections.emptyList();
    }

    @Override
    public Map<String, List<ValidationError>> getErrorsByField() {
        return Collections.emptyMap();
    }

    @Override
    public List<ValidationError> getErrorsByField(String field) {
        return Collections.emptyList();
    }

    @Override
    public List<ValidationError> getErrorsBySeverity(Severity severity) {
        return Collections.emptyList();
    }

    @Override
    public void addError(ValidationError error) {
        throw new UnsupportedOperationException(
            "EmptyValidationResult is immutable. Use ValidationResult.create() for a mutable result."
        );
    }
}