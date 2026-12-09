package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.lgpd.repository.LgpdForgettablePayloadRepository;

/**
 * Testes para LgpdRetentionScheduler.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class LgpdRetentionSchedulerTest {

  @Test
  void deveInstanciarSchedulerComServicos() {
    var erasureService = new LgpdErasureService(
        java.util.List.of(), null, null);
    var scheduler = new LgpdRetentionScheduler(erasureService, null);

    assertNotNull(scheduler);
  }
}
