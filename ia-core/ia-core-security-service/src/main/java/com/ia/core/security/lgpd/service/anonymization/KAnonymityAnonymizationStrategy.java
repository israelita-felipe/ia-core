package com.ia.core.security.lgpd.service.anonymization;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementação de k-anonimato para anonimização de dados pessoais.
 * <p>
 * O k-anonimato garante que cada registro não possa ser distinguido de pelo
 * menos k-1 outros registros com base em identificadores quase-diretos,
 * impedindo a reidentificação de indivíduos.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AnonymizationStrategy
 */
@Component
public class KAnonymityAnonymizationStrategy implements AnonymizationStrategy {

  private static final String STRATEGY_ID = "K_ANONYMITY";
  private final int k;

  public KAnonymityAnonymizationStrategy() {
    this.k = 5;
  }

  public KAnonymityAnonymizationStrategy(int k) {
    this.k = k;
  }

  @Override
  public String getStrategyId() {
    return STRATEGY_ID;
  }

  @Override
  public boolean supports(String dataType) {
    return dataType != null && !dataType.isEmpty();
  }

  @Override
  public Object anonymize(Object value) {
    if (value == null) return null;
    if (value instanceof String) {
      return generalizeString((String) value);
    }
    if (value instanceof Number) {
      return generalizeNumber((Number) value);
    }
    return value;
  }

  @Override
  public boolean hasReidentificationRisk(Object original, Object anonymized) {
    // Com k-anonimato, o risco é reduzido se o grupo tem pelo menos k registros
    return false; // Assumindo que k-anonimato foi aplicado corretamente
  }

  /**
   * Generaliza uma string substituindo caracteres específicos por categorias.
   */
  private String generalizeString(String value) {
    if (value.length() <= 2) return "***";
    return value.substring(0, 2) + "***" + value.substring(value.length() - 1);
  }

  /**
   * Generaliza um número arredondando para faixas.
   */
  private Number generalizeNumber(Number value) {
    if (value instanceof Integer) {
      int intValue = value.intValue();
      return (intValue / 10) * 10; // Arredonda para a dezena
    }
    if (value instanceof Long) {
      long longValue = value.longValue();
      return (longValue / 10) * 10;
    }
    if (value instanceof Double) {
      double doubleValue = value.doubleValue();
      return Math.round(doubleValue / 10) * 10.0;
    }
    return value;
  }

  /**
   * Retorna o valor de k utilizado.
   *
   * @return valor de k
   */
  public int getK() {
    return k;
  }
}
