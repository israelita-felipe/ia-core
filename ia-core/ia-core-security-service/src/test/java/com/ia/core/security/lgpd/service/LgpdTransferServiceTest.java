package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.LgpdTransferService;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdTransferService.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdTransferServiceTest {

  private final LgpdTransferService service = new LgpdTransferService();

  @Test
  void deveAprovarTransferenciaPaisComAdequacao() {
    var resultado = service.validateTransfer("Alemanha", LgpdTransferService.TransferHypothesis.ADEQUACY, false);

    assertTrue(resultado);
  }

  @Test
  void deveAprovarTransferenciaComGarantias() {
    var resultado = service.validateTransfer("EUA", LgpdTransferService.TransferHypothesis.CONTRACTUAL_CLAUSES, true);

    assertTrue(resultado);
  }

  @Test
  void deveAprovarTransferenciaComConsentimentoEspecifico() {
    var resultado = service.validateTransfer("EUA", LgpdTransferService.TransferHypothesis.EXPLICIT_CONSENT, false);

    assertTrue(resultado);
  }

  @Test
  void deveRejeitarTransferenciaSemHipotese() {
    var resultado = service.validateTransfer("EUA", LgpdTransferService.TransferHypothesis.CONTRACTUAL_CLAUSES, false);

    assertFalse(resultado);
  }

  @Test
  void deveRegistrarTransferencia() {
    var record = service.recordTransfer("Alemanha", LgpdTransferService.TransferHypothesis.ADEQUACY, "subj-001");

    assertNotNull(record);
    assertEquals("Alemanha", record.getDestinationCountry());
    assertEquals(LgpdTransferService.TransferHypothesis.ADEQUACY, record.getHypothesis());
    assertEquals("subj-001", record.getDataSubjectId());
    assertNotNull(record.getTransferDate());
  }
}
