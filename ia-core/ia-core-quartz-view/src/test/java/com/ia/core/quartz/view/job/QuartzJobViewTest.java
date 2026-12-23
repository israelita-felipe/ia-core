package com.ia.core.quartz.view.job;

import com.ia.core.quartz.service.model.job.QuartzJobUseCase;
import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobInstanceDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobTriggerDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do adapter Feign e do manager de jobs do Quartz na view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Jobs do Quartz na view")
class QuartzJobViewTest {

  @Mock
  private QuartzJobClient client;

  @Mock
  private QuartzJobManagerConfig managerConfig;

  @Mock
  private QuartzJobUseCase useCase;

  private QuartzJobUseCaseFeignAdapter adapter;

  @BeforeEach
  void setUp() {
    adapter = new QuartzJobUseCaseFeignAdapter(client);
  }

  @Test
  @DisplayName("o adapter delega todas as operações ao cliente")
  void adapter_deveDelegar() throws Exception {
    QuartzJobDTO job = QuartzJobDTO.builder().jobName("j").build();
    List<QuartzJobTriggerDTO> triggers = List.of(mock(QuartzJobTriggerDTO.class));
    List<QuartzJobInstanceDTO> instances = List.of(mock(QuartzJobInstanceDTO.class));
    when(client.findAllJobs()).thenReturn(List.of(job));
    when(client.findJob("j", "g")).thenReturn(job);
    when(client.pauseJob("j", "g")).thenReturn(Boolean.TRUE);
    when(client.resumeJob("j", "g")).thenReturn(Boolean.TRUE);
    when(client.deleteJob("j", "g")).thenReturn(Boolean.TRUE);
    when(client.triggerJob("j", "g")).thenReturn(Boolean.TRUE);
    when(client.findTriggersOfJob("j", "g")).thenReturn(triggers);
    when(client.findCurrentlyExecutingJobs()).thenReturn(instances);
    when(client.pauseTrigger("t", "g")).thenReturn(Boolean.TRUE);
    when(client.resumeTrigger("t", "g")).thenReturn(Boolean.TRUE);

    assertThat(adapter.findAllJobs()).containsExactly(job);
    assertThat(adapter.findJob("j", "g")).isSameAs(job);
    assertThat(adapter.pauseJob("j", "g")).isTrue();
    assertThat(adapter.resumeJob("j", "g")).isTrue();
    assertThat(adapter.deleteJob("j", "g")).isTrue();
    assertThat(adapter.triggerJob("j", "g")).isTrue();
    assertThat(adapter.findTriggersOfJob("j", "g")).isSameAs(triggers);
    assertThat(adapter.findCurrentlyExecutingJobs()).isSameAs(instances);
    assertThat(adapter.pauseTrigger("t", "g")).isTrue();
    assertThat(adapter.resumeTrigger("t", "g")).isTrue();
  }

  @Test
  @DisplayName("o manager delega ao cliente")
  void manager_deveDelegar() throws Exception {
    doReturn(useCase).when(managerConfig).getUseCase();
    QuartzJobManager manager = new QuartzJobManager(managerConfig);
    QuartzJobDTO job = QuartzJobDTO.builder().jobName("j").build();
    when(useCase.findAllJobs()).thenReturn(List.of(job));
    when(useCase.pauseJob("j", "g")).thenReturn(Boolean.TRUE);
    when(useCase.pauseTrigger("t", "g")).thenReturn(Boolean.TRUE);

    assertThat(manager.findAllJobs()).containsExactly(job);
    assertThat(manager.pauseJob("j", "g")).isTrue();
    assertThat(manager.pauseTrigger("t", "g")).isTrue();

    verify(useCase).findAllJobs();
  }
}
