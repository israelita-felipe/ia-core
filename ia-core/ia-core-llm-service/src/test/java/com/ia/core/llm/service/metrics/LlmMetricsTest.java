package com.ia.core.llm.service.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class LlmMetricsTest {

  private SimpleMeterRegistry registry;
  private LlmMetrics metrics;

  @BeforeEach
  void setUp() {
    registry = new SimpleMeterRegistry();
    metrics = new LlmMetrics(registry);
  }

  @Test
  @DisplayName("registra os medidores no MeterRegistry")
  void registraMedidores() {
    Counter counter = registry.find("llm_requests_total").tag("type", "agent").counter();
    Timer timer = registry.find("llm_response_time").timer();

    assertThat(counter).isNotNull();
    assertThat(timer).isNotNull();
  }

  @Test
  @DisplayName("recordRequest incrementa o contador de requisições")
  void recordRequestIncrementaContador() {
    metrics.recordRequest("agent");
    metrics.recordRequest("chat");

    Counter counter = registry.find("llm_requests_total").tag("type", "agent").counter();
    assertThat(counter).isNotNull();
    assertThat(counter.count()).isEqualTo(2.0);
  }

  @Test
  @DisplayName("recordResponseTime registra a duração no timer")
  void recordResponseTimeRegistraDuracao() {
    metrics.recordResponseTime(150);

    Timer timer = registry.find("llm_response_time").timer();
    assertThat(timer).isNotNull();
    assertThat(timer.count()).isEqualTo(1);
    assertThat(timer.totalTime(TimeUnit.MILLISECONDS)).isEqualTo(150.0);
  }
}
