package com.ia.core.security.lgpd.service;

import static org.junit.jupiter.api.Assertions.*;

import com.ia.core.security.service.lgpd.LgpdErasureService;
import com.ia.core.security.service.lgpd.LgpdRetentionScheduler;
import org.junit.jupiter.api.Test;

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
