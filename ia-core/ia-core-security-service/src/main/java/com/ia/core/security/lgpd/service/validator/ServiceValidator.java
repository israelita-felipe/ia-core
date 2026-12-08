package com.ia.core.security.lgpd.service.validator;

/**
 * Interface para validadores de serviço dinâmicos.
 * <p>
 * Implementa o padrão Service Validator (ADR-019) para permitir
 * registro dinâmico de validadores em tempo de execução.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@FunctionalInterface
public interface ServiceValidator<T> {

  /**
   * Valida um objeto e retorna o resultado.
   *
   * @param target objeto a ser validado
   * @return resultado da validação
   */
  ValidationResult validate(T target);

  /**
   * Resultado de uma validação de serviço.
   */
  class ValidationResult {
    private final boolean valid;
    private final java.util.List<String> violations;

    public ValidationResult(boolean valid, java.util.List<String> violations) {
      this.valid = valid;
      this.violations = violations;
    }

    public boolean isValid() {
      return valid;
    }

    public java.util.List<String> getViolations() {
      return violations;
    }

    public static ValidationResult valid() {
      return new ValidationResult(true, java.util.Collections.emptyList());
    }

    public static ValidationResult invalid(String violation) {
      java.util.List<String> violations = new java.util.ArrayList<>();
      violations.add(violation);
      return new ValidationResult(false, violations);
    }
  }
}
