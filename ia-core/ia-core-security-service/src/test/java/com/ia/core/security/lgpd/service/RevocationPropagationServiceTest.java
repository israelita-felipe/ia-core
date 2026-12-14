package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.RevocationPropagationService;
import org.junit.jupiter.api.Test;

/**
 * Testes para RevocationPropagationService.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class RevocationPropagationServiceTest {

  private final RevocationPropagationService service =
      new RevocationPropagationService(null);

  @Test
  void deveInstanciarServicoSemErro() {
    assertNotNull(service);
  }

  @Test
  void deveCriarInstanciaThirdPartyInfo() {
    var info = new RevocationPropagationService.ThirdPartyInfo("Terceiro A", "PROCESSADOR");
    assertNotNull(info);
    assertEquals("Terceiro A", info.name());
    assertEquals("PROCESSADOR", info.type());
  }
}
