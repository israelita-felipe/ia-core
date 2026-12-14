package com.ia.core.security.lgpd.service.anonymization;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.anonymization.PerturbationAnonymizationStrategy;
import org.junit.jupiter.api.Test;

/**
 * Testes para PerturbationAnonymizationStrategy.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class PerturbationAnonymizationStrategyTest {

  private final PerturbationAnonymizationStrategy strategy = new PerturbationAnonymizationStrategy();

  @Test
  void deveRetornarIdentificadorEstrategia() {
    assertEquals("PERTURBATION", strategy.getStrategyId());
  }

  @Test
  void deveSuportarDadosNumericos() {
    assertTrue(strategy.supports("NUMERIC"));
    assertTrue(strategy.supports("INTEGER"));
    assertTrue(strategy.supports("DOUBLE"));
  }

  @Test
  void naoDeveSuportarDadosNaoNumericos() {
    assertFalse(strategy.supports("STRING"));
  }

  @Test
  void deveAdicionarRuidoAoInteiro() {
    Object original = 100;
    Object resultado = strategy.anonymize(original);
    assertNotNull(resultado);
    assertTrue(resultado instanceof Integer);
  }

  @Test
  void deveAdicionarRuidoAoLong() {
    Object original = 100000L;
    Object resultado = strategy.anonymize(original);
    assertNotNull(resultado);
    assertTrue(resultado instanceof Long);
  }

  @Test
  void deveAdicionarRuidoAoDouble() {
    Object original = 100.5;
    Object resultado = strategy.anonymize(original);
    assertNotNull(resultado);
    assertTrue(resultado instanceof Double);
  }

  @Test
  void naoDeveTerRiscoReidentificacao() {
    assertFalse(strategy.hasReidentificationRisk(100, 103));
  }

  @Test
  void deveRetornarNullParaValorNulo() {
    assertNull(strategy.anonymize(null));
  }
}
