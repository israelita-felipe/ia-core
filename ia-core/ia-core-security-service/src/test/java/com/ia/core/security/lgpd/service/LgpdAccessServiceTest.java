package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.LgpdAccessService;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdAccessService.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdAccessServiceTest {

  private final LgpdAccessService service = new LgpdAccessService(java.util.List.of(), null);

  @Test
  void deveRetornarDossierVazioSemProvedores() {
    var dossier = service.requestAccess("subj-001");

    assertNotNull(dossier);
    assertEquals("subj-001", dossier.getDataSubjectId());
    assertTrue(dossier.getEntityData().isEmpty());
  }

  @Test
  void deveGerarJsonDePortabilidade() {
    var json = service.requestPortability("subj-001");

    assertNotNull(json);
    assertTrue(json.contains("subj-001"));
    assertTrue(json.contains("generatedAt"));
  }
}
