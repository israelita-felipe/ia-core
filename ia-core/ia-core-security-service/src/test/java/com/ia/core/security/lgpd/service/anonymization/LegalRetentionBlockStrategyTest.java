package com.ia.core.security.lgpd.service.anonymization;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.anonymization.LegalRetentionBlockStrategy;
import org.junit.jupiter.api.Test;

/**
 * Testes para LegalRetentionBlockStrategy.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LegalRetentionBlockStrategyTest {

  private final LegalRetentionBlockStrategy strategy = new LegalRetentionBlockStrategy();

  @Test
  void deveRetornarIdentificadorEstrategia() {
    assertEquals("LEGAL_RETENTION_BLOCK", strategy.getStrategyId());
  }

  @Test
  void deveSuportarQualquerTipoDado() {
    assertTrue(strategy.supports("STRING"));
    assertTrue(strategy.supports("NUMERIC"));
    assertTrue(strategy.supports("ANY"));
  }

  @Test
  void deveBloquearDados() {
    Object resultado = strategy.anonymize("dados confidenciais");
    assertNotNull(resultado);
    assertEquals("[BLOCKED_FOR_LEGAL_RETENTION]", resultado);
  }

  @Test
  void naoDeveTerRiscoReidentificacao() {
    assertFalse(strategy.hasReidentificationRisk("original", "bloqueado"));
  }

  @Test
  void deveSerReversivel() {
    assertTrue(strategy.isReversible());
  }

  @Test
  void deveRetornarNullParaValorNulo() {
    assertNull(strategy.anonymize(null));
  }
}
