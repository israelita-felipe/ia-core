package com.ia.core.security.service.lgpd.rules;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado acumulado da validação de uma regra de negócio LGPD.
 * <p>
 * Substitui as cópias aninhadas idênticas antes declaradas em cada regra
 * {@code Lgpd*Rule}, evitando duplicação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class LgpdRuleValidationResult {

  private final List<String> violations = new ArrayList<>();

  /**
   * Acrescenta uma violação encontrada.
   *
   * @param message descrição da violação
   */
  public void addViolation(String message) {
    violations.add(message);
  }

  /**
   * @return violações encontradas, em ordem de inserção
   */
  public List<String> getViolations() {
    return violations;
  }

  /**
   * @return {@code true} se não há violações
   */
  public boolean isValid() {
    return violations.isEmpty();
  }
}
