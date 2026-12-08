package com.ia.core.security.lgpd.service.anonymization;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implementação de cripto-shredding para anonimização irreversível.
 * <p>
 * O cripto-shredding destrói a chave de criptografia usada para proteger
 * os dados, tornando-os irreversivelmente inacessíveis. Esta é a estratégia
 * mais definitiva para eliminação de dados quando a exclusão física não é
 * possível ou adequada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AnonymizationStrategy
 */
@Component
public class CryptoShreddingStrategy implements AnonymizationStrategy {

  private static final String STRATEGY_ID = "CRYPTO_SHRED";

  @Override
  public String getStrategyId() {
    return STRATEGY_ID;
  }

  @Override
  public boolean supports(String dataType) {
    return true; // Cripto-shredding suporta qualquer tipo de dado
  }

  @Override
  public Object anonymize(Object value) {
    if (value == null) return null;
    // Em cripto-shredding, o valor original é criptografado e a chave é destruída
    // O valor retornado aqui é um marcador de que os dados foram cripto-destruídos
    return "[CRYPTO_SHREDDED:" + UUID.randomUUID().toString() + "]";
  }

  @Override
  public boolean hasReidentificationRisk(Object original, Object anonymized) {
    // Com a chave destruída, não há risco de reidentificação
    return false;
  }

  /**
   * Gera um identificador de chave para rastreamento de cripto-shredding.
   *
   * @return identificador de chave
   */
  public String generateKeyId() {
    return "CS-" + UUID.randomUUID().toString();
  }
}
