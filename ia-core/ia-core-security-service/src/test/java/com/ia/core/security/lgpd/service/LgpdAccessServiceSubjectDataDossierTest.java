package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.LgpdAccessService;
import org.junit.jupiter.api.Test;

/**
 * Testes para LgpdAccessService.SubjectDataDossier.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdAccessServiceSubjectDataDossierTest {

  @Test
  void deveCriarDossierComDadosDoTitular() {
    var dossier = new LgpdAccessService.SubjectDataDossier("subj-001");

    assertEquals("subj-001", dossier.getDataSubjectId());
    assertNotNull(dossier.getGeneratedAt());
    assertTrue(dossier.getEntityData().isEmpty());
  }

  @Test
  void deveAdicionarDadosDeEntidade() {
    var dossier = new LgpdAccessService.SubjectDataDossier("subj-001");
    dossier.addEntityData("vendas", "{\"valor\":100}");

    assertEquals(1, dossier.getEntityData().size());
    assertEquals("{\"valor\":100}", dossier.getEntityData().get("vendas"));
  }

  @Test
  void deveGerarJsonValido() {
    var dossier = new LgpdAccessService.SubjectDataDossier("subj-001");
    dossier.addEntityData("vendas", "{\"valor\":100}");

    var json = dossier.toJson();
    assertNotNull(json);
    assertTrue(json.contains("subj-001"));
    assertTrue(json.contains("vendas"));
    assertTrue(json.contains("{\"valor\":100}"));
  }
}
