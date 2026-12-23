package com.ia.core.quartz.view.job.page;

import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.job.QuartzJobManager;
import com.ia.core.quartz.view.job.form.QuartzJobFormViewModel;
import com.ia.core.quartz.view.job.form.QuartzJobFormViewModelConfig;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.manager.DefaultBaseManager;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Testes da página de Jobs do Quartz.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("QuartzJobPageView")
class QuartzJobPageViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private DefaultBaseManager<QuartzJobDTO> service;

  @Mock
  private QuartzJobManager quartzJobManager;

  private QuartzJobPageViewModel viewModel;
  private QuartzJobPageView view;

  @BeforeEach
  void setUp() {
    viewModel = new QuartzJobPageViewModel(
        new QuartzJobPageViewModelConfig(service, quartzJobManager));
    view = new QuartzJobPageView(viewModel, null);
    UI.getCurrent().add(view);
  }

  private QuartzJobDTO job(String state) {
    return QuartzJobDTO.builder()
        .jobName("job")
        .jobGroup("grupo")
        .jobState(state)
        .build();
  }

  @Test
  @DisplayName("constrói a lista e o filtro da página")
  void deveConstruirPagina() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getListView()).isNotNull();
    assertThat(view.getSearch()).isNotNull();
    assertThat(view.getEditorView()).isNull();
    assertThat(view.getViewModel().getConfig().getQuartzJobManager())
        .isSameAs(quartzJobManager);
  }

  @Test
  @DisplayName("cria o objeto e o tipo do view model")
  void viewModel_deveCriarObjetoETipo() {
    assertThat(viewModel.createNewObject()).isNotNull();
    assertThat(viewModel.getType()).isEqualTo(QuartzJobDTO.class);
  }

  @Test
  @DisplayName("getId usa nome e grupo e aceita nulo")
  void getId_deveUsarNomeEGrupo() {
    QuartzJobDTO job = job("NORMAL");

    assertThat(viewModel.getId(null)).isNull();
    assertThat(viewModel.getId(job))
        .isEqualTo((long) ("job" + "grupo").hashCode());
  }

  @Test
  @DisplayName("clone e copy tratam nulo e objeto")
  void cloneECopy_devemTratarNulo() {
    assertThat(viewModel.cloneObject(null)).isNull();
    assertThat(viewModel.copyObject(null)).isNull();

    QuartzJobDTO job = job("NORMAL");
    assertThat(viewModel.cloneObject(job)).isNotSameAs(job);
    assertThat(viewModel.copyObject(job)).isNotSameAs(job);
  }

  @Test
  @DisplayName("createFormViewModel cria o formulário do job")
  void createFormViewModel_deveCriarFormulario() {
    QuartzJobFormViewModel formViewModel = (QuartzJobFormViewModel) viewModel
        .createFormViewModel(
            new QuartzJobFormViewModelConfig(false, quartzJobManager));

    assertThat(formViewModel).isNotNull();
    assertThat(formViewModel.getConfig().getQuartzJobManager())
        .isSameAs(quartzJobManager);
  }

  @Test
  @DisplayName("pausar só é habilitado para job não pausado")
  void canPauseJob_deveConsiderarEstado() {
    assertThat(view.canPauseJob(null)).isFalse();
    assertThat(view.canPauseJob(job("PAUSED"))).isFalse();
    assertThat(view.canPauseJob(job("NORMAL"))).isTrue();
  }

  @Test
  @DisplayName("pausar delega ao manager e atualiza a página")
  void pauseJob_deveDelegar() {
    QuartzJobDTO job = job("NORMAL");

    view.pauseJob(job);

    verify(quartzJobManager).pauseJob("job", "grupo");
  }

  @Test
  @DisplayName("pausar ignora job nulo ou incompleto")
  void pauseJob_deveIgnorarJobInvalido() {
    view.pauseJob(null);
    view.pauseJob(QuartzJobDTO.builder().jobName("job").build());

    verify(quartzJobManager, never()).pauseJob(
        org.mockito.ArgumentMatchers.anyString(),
        org.mockito.ArgumentMatchers.anyString());
  }

  @Test
  @DisplayName("resumir só é habilitado para job pausado")
  void canResumeJob_deveConsiderarEstado() {
    assertThat(view.canResumeJob(null)).isFalse();
    assertThat(view.canResumeJob(job("NORMAL"))).isFalse();
    assertThat(view.canResumeJob(job("PAUSED"))).isTrue();
  }

  @Test
  @DisplayName("resumir delega ao manager")
  void resumeJob_deveDelegar() {
    view.resumeJob(job("PAUSED"));

    verify(quartzJobManager).resumeJob("job", "grupo");
  }

  @Test
  @DisplayName("disparar é habilitado para qualquer job não nulo")
  void canTriggerJob_deveConsiderarNulo() {
    assertThat(view.canTriggerJob(null)).isFalse();
    assertThat(view.canTriggerJob(job("NORMAL"))).isTrue();
  }

  @Test
  @DisplayName("disparar delega ao manager")
  void triggerJob_deveDelegar() {
    view.triggerJob(job("NORMAL"));

    verify(quartzJobManager).triggerJob("job", "grupo");
  }

  @Test
  @DisplayName("excluir é habilitado para qualquer job não nulo")
  void canDeleteJob_deveConsiderarNulo() {
    assertThat(view.canDeleteJob(null)).isFalse();
    assertThat(view.canDeleteJob(job("NORMAL"))).isTrue();
  }

  @Test
  @DisplayName("excluir delega ao manager")
  void deleteJob_deveDelegar() {
    view.deleteJob(job("NORMAL"));

    verify(quartzJobManager).deleteJob("job", "grupo");
  }

  @Test
  @DisplayName("ações da página usam o job selecionado")
  void acoesDaPagina_devemUsarSelecionado() {
    QuartzJobDTO job = job("NORMAL");
    viewModel.setSelected(job);

    PageAction<QuartzJobDTO> pause = view.createPauseJobAction();
    assertThat(pause.getEnableFunction().apply(job)).isTrue();
    pause.getAction().run();

    PageAction<QuartzJobDTO> resume = view.createResumeJobAction();
    assertThat(resume.getEnableFunction().apply(job)).isFalse();

    PageAction<QuartzJobDTO> trigger = view.createTriggerJobAction();
    trigger.getAction().run();

    PageAction<QuartzJobDTO> delete = view.createDeleteJobAction();
    delete.getAction().run();

    verify(quartzJobManager).pauseJob("job", "grupo");
    verify(quartzJobManager).triggerJob("job", "grupo");
    verify(quartzJobManager).deleteJob("job", "grupo");
  }
}
