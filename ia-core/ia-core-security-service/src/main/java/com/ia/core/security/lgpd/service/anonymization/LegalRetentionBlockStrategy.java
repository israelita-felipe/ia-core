package com.ia.core.security.lgpd.service.anonymization;

import org.springframework.stereotype.Component;

/**
 * Implementação de bloqueio reversível para retenção legal.
 * <p>
 * Quando dados pessoais não podem ser eliminados devido a obrigação legal
 * de retenção (ex: notas fiscais), eles são bloqueados em vez de excluídos,
 * tornando-os inacessíveis para uso normal mas preservando-os para
 * cumprimento de obrigações legais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AnonymizationStrategy
 */
@Component
public class LegalRetentionBlockStrategy implements AnonymizationStrategy {

  private static final String STRATEGY_ID = "LEGAL_RETENTION_BLOCK";

  @Override
  public String getStrategyId() {
    return STRATEGY_ID;
  }

  @Override
  public boolean supports(String dataType) {
    return true;
  }

  @Override
  public Object anonymize(Object value) {
    if (value == null) return null;
    return "[BLOCKED_FOR_LEGAL_RETENTION]";
  }

  @Override
  public boolean hasReidentificationRisk(Object original, Object anonymized) {
    // Dados bloqueados não estão acessíveis, então não há risco imediato
    return false;
  }

  /**
   * Verifica se o bloqueio pode ser revertido quando a obrigação legal termina.
   *
   * @return true se o bloqueio é reversível
   */
  public boolean isReversible() {
    return true;
  }
}
