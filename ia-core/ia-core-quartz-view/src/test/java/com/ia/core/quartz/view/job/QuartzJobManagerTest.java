package com.ia.core.quartz.view.job;

import com.ia.core.quartz.service.model.job.QuartzJobUseCase;
import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobInstanceDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobTriggerDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do manager de Jobs do Quartz.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("QuartzJobManager")
class QuartzJobManagerTest {

  @Mock
  private QuartzJobUseCase useCase;

  @Mock
  private CoreSecurityAuthorizationManager authorizationManager;

  private QuartzJobManager manager;

  /**
   * Cria o manager sobre a configuração real.
   */
  @BeforeEach
  void setUp() {
    manager = new QuartzJobManager(
        new QuartzJobManagerConfig(useCase, authorizationManager));
  }

  @Test
  @DisplayName("expõe o caso de uso configurado")
  void getUseCase_deveExporUseCase() {
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getConfig().getAuthorizationManager())
        .isSameAs(authorizationManager);
  }

  @Test
  @DisplayName("devolve o nome do tipo de funcionalidade")
  void getFunctionalityTypeName_deveDevolverNome() {
    assertThat(manager.getFunctionalityTypeName())
        .isEqualTo(SchedulerConfigTranslator.SCHEDULER_CONFIG);
  }

  @Test
  @DisplayName("busca um job pelo nome e grupo")
  void findJob_deveDelegar() {
    QuartzJobDTO job = QuartzJobDTO.builder().jobName("j").build();
    when(useCase.findJob("j", "g")).thenReturn(job);

    assertThat(manager.findJob("j", "g")).isSameAs(job);
  }

  @Test
  @DisplayName("resume, exclui e dispara jobs")
  void operacoesDeJob_devemDelegar() throws Exception {
    when(useCase.resumeJob("j", "g")).thenReturn(Boolean.TRUE);
    when(useCase.deleteJob("j", "g")).thenReturn(Boolean.TRUE);
    when(useCase.triggerJob("j", "g")).thenReturn(Boolean.TRUE);

    assertThat(manager.resumeJob("j", "g")).isTrue();
    assertThat(manager.deleteJob("j", "g")).isTrue();
    assertThat(manager.triggerJob("j", "g")).isTrue();

    verify(useCase).resumeJob("j", "g");
    verify(useCase).deleteJob("j", "g");
    verify(useCase).triggerJob("j", "g");
  }

  @Test
  @DisplayName("lista triggers e execuções em andamento")
  void consultas_deTrigersEInstancias_devemDelegar() {
    List<QuartzJobTriggerDTO> triggers = List.of(new QuartzJobTriggerDTO());
    List<QuartzJobInstanceDTO> instances = List.of(new QuartzJobInstanceDTO());
    when(useCase.findTriggersOfJob("j", "g")).thenReturn(triggers);
    when(useCase.findCurrentlyExecutingJobs()).thenReturn(instances);

    assertThat(manager.findTriggersOfJob("j", "g")).isSameAs(triggers);
    assertThat(manager.findCurrentlyExecutingJobs()).isSameAs(instances);
  }

  @Test
  @DisplayName("resume um trigger")
  void resumeTrigger_deveDelegar() throws Exception {
    when(useCase.resumeTrigger("t", "g")).thenReturn(Boolean.TRUE);

    assertThat(manager.resumeTrigger("t", "g")).isTrue();
  }
}
