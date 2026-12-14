package com.ia.core.security.lgpd.service.anonymization;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.anonymization.KAnonymityAnonymizationStrategy;
import org.junit.jupiter.api.Test;

/**
 * Testes para KAnonymityAnonymizationStrategy.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class KAnonymityAnonymizationStrategyTest {

  private final KAnonymityAnonymizationStrategy strategy = new KAnonymityAnonymizationStrategy(5);

  @Test
  void deveRetornarIdentificadorEstrategia() {
    assertEquals("K_ANONYMITY", strategy.getStrategyId());
  }

  @Test
  void deveSuportarQualquerTipoDado() {
    assertTrue(strategy.supports("STRING"));
    assertTrue(strategy.supports("NUMERIC"));
    assertTrue(strategy.supports(""));
  }

  @Test
  void deveGeneralizarStringLonga() {
    Object resultado = strategy.anonymize("123.456.789-00");
    assertEquals("12***0", resultado);
  }

  @Test
  void deveGeneralizarStringCurta() {
    Object resultado = strategy.anonymize("AB");
    assertEquals("***", resultado);
  }

  @Test
  void deveGeneralizarNumeroInteiro() {
    Object resultado = strategy.anonymize(12345);
    assertEquals(12340, resultado);
  }

  @Test
  void naoDeveTerRiscoReidentificacao() {
    assertFalse(strategy.hasReidentificationRisk("original", "anonimizado"));
  }
}
