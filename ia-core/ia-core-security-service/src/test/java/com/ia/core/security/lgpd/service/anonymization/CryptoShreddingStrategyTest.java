package com.ia.core.security.lgpd.service.anonymization;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.anonymization.CryptoShreddingStrategy;
import org.junit.jupiter.api.Test;

/**
 * Testes para CryptoShreddingStrategy.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class CryptoShreddingStrategyTest {

  private final CryptoShreddingStrategy strategy = new CryptoShreddingStrategy();

  @Test
  void deveRetornarIdentificadorEstrategia() {
    assertEquals("CRYPTO_SHRED", strategy.getStrategyId());
  }

  @Test
  void deveSuportarQualquerTipoDado() {
    assertTrue(strategy.supports("STRING"));
    assertTrue(strategy.supports("NUMERIC"));
    assertTrue(strategy.supports("ANY"));
  }

  @Test
  void deveMarcarComoCriptoShredded() {
    Object resultado = strategy.anonymize("dados sensíveis");
    assertNotNull(resultado);
    assertTrue(resultado.toString().startsWith("[CRYPTO_SHREDDED:"));
  }

  @Test
  void naoDeveTerRiscoReidentificacao() {
    assertFalse(strategy.hasReidentificationRisk("original", "anonimizado"));
  }

  @Test
  void deveGerarIdChaveUnico() {
    String chave1 = strategy.generateKeyId();
    String chave2 = strategy.generateKeyId();
    assertNotEquals(chave1, chave2);
    assertTrue(chave1.startsWith("CS-"));
  }
}
