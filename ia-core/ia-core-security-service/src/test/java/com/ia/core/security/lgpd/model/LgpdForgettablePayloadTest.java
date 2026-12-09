package com.ia.core.security.model.lgpd;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes para a entidade LgpdForgettablePayload.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdForgettablePayloadTest {

  @Test
  void deveCriarPayloadComBuilder() {
    var payload = LgpdForgettablePayload.builder()
        .dataSubjectId("subj-001")
        .sourceEntity("tabela_vendas")
        .sourceEntityId(123L)
        .personalDataJson("{\"nome\":\"João\",\"email\":\"joao@test.com\"}")
        .erasureStrategy(LgpdForgettablePayload.ErasureStrategy.ANONYMIZE)
        .processingStatus(LgpdForgettablePayload.ProcessingStatus.PENDING)
        .requestTimestamp(java.time.LocalDateTime.now())
        .legalReason("Término do tratamento")
        .build();

    assertEquals("subj-001", payload.getDataSubjectId());
    assertEquals("tabela_vendas", payload.getSourceEntity());
    assertEquals(123L, payload.getSourceEntityId());
    assertEquals(LgpdForgettablePayload.ErasureStrategy.ANONYMIZE, payload.getErasureStrategy());
    assertEquals(LgpdForgettablePayload.ProcessingStatus.PENDING, payload.getProcessingStatus());
  }

  @Test
  void deveCompletarEliminacao() {
    var payload = LgpdForgettablePayload.builder()
        .dataSubjectId("subj-001")
        .sourceEntity("tabela_vendas")
        .sourceEntityId(123L)
        .personalDataJson("{\"nome\":\"João\"}")
        .erasureStrategy(LgpdForgettablePayload.ErasureStrategy.DELETE)
        .processingStatus(LgpdForgettablePayload.ProcessingStatus.IN_PROGRESS)
        .requestTimestamp(java.time.LocalDateTime.now())
        .legalReason("Término do tratamento")
        .build();

    payload.complete();

    assertEquals(LgpdForgettablePayload.ProcessingStatus.COMPLETED, payload.getProcessingStatus());
    assertNotNull(payload.getCompletionTimestamp());
  }

  @Test
  void deveFalharEliminacao() {
    var payload = LgpdForgettablePayload.builder()
        .dataSubjectId("subj-001")
        .sourceEntity("tabela_vendas")
        .sourceEntityId(123L)
        .personalDataJson("{\"nome\":\"João\"}")
        .erasureStrategy(LgpdForgettablePayload.ErasureStrategy.DELETE)
        .processingStatus(LgpdForgettablePayload.ProcessingStatus.IN_PROGRESS)
        .requestTimestamp(java.time.LocalDateTime.now())
        .legalReason("Término do tratamento")
        .build();

    payload.fail();

    assertEquals(LgpdForgettablePayload.ProcessingStatus.FAILED, payload.getProcessingStatus());
  }
}
