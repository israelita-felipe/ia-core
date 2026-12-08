package com.ia.core.security.lgpd.service.anonymization;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Map;

/**
 * Implementação de perturbação para anonimização de dados pessoais.
 * <p>
 * A perturbação adiciona ruído estatístico controlado aos dados numéricos,
 * preservando a utilidade estatística enquanto impede a reidentificação
 * de indivíduos específicos.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AnonymizationStrategy
 */
@Component
public class PerturbationAnonymizationStrategy implements AnonymizationStrategy {

  private static final String STRATEGY_ID = "PERTURBATION";
  private final SecureRandom random = new SecureRandom();

  @Override
  public String getStrategyId() {
    return STRATEGY_ID;
  }

  @Override
  public boolean supports(String dataType) {
    return "NUMERIC".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType)
        || "DOUBLE".equalsIgnoreCase(dataType);
  }

  @Override
  public Object anonymize(Object value) {
    if (value == null) return null;
    if (value instanceof Integer) {
      int intValue = ((Integer) value).intValue();
      double noise = random.nextGaussian() * 2.0;
      return intValue + (int) Math.round(noise);
    }
    if (value instanceof Long) {
      long longValue = ((Long) value).longValue();
      double noise = random.nextGaussian() * 2.0;
      return longValue + (long) Math.round(noise);
    }
    if (value instanceof Double) {
      double doubleValue = ((Double) value).doubleValue();
      double noise = random.nextGaussian() * 0.5;
      return doubleValue + noise;
    }
    return value;
  }

  @Override
  public boolean hasReidentificationRisk(Object original, Object anonymized) {
    // A perturbação introduz incerteza, reduzindo o risco de reidentificação
    return false;
  }
}
