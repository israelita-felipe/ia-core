package com.ia.core.quartz.view.quartz.page;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.quartz.QuartzManager;
import com.ia.core.quartz.view.quartz.form.SchedulerConfigFormViewModel;
import com.ia.core.quartz.view.quartz.form.SchedulerConfigFormViewModelConfig;
import com.ia.core.quartz.view.quartz.list.SchedulerConfigListView;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.view.manager.DefaultBaseManager;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da página de configuração do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchedulerConfigPageView")
class SchedulerConfigPageViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private DefaultBaseManager<SchedulerConfigDTO> service;

  @Mock
  private QuartzManager quartzManager;

  @Mock
  private LogOperationManager logOperationManager;

  private SchedulerConfigPageViewModel viewModel;
  private SchedulerConfigPageView view;

  @BeforeEach
  void setUp() {
    viewModel = new SchedulerConfigPageViewModel(
        new SchedulerConfigPageViewModelConfig(service, quartzManager,
            logOperationManager));
    view = new SchedulerConfigPageView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("constrói a página com lista e filtro")
  void deveConstruirPagina() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(view.getListView()).isNotNull();
    assertThat(view.getSearch()).isNotNull();
  }

  @Test
  @DisplayName("cria objeto, tipo e formulário")
  void viewModel_deveCriarObjetoETipo() {
    assertThat(viewModel.createNewObject()).isNotNull();
    assertThat(viewModel.getType()).isEqualTo(SchedulerConfigDTO.class);
    assertThat(viewModel.createFormViewModel(
        new SchedulerConfigFormViewModelConfig(false, quartzManager)))
        .isInstanceOf(SchedulerConfigFormViewModel.class);
  }

  @Test
  @DisplayName("a view cria a lista e o formulário")
  void view_deveCriarListaEFormulario() {
    assertThat(view.createListView(viewModel.getListViewModel()))
        .isInstanceOf(SchedulerConfigListView.class);
    SchedulerConfigFormViewModel formViewModel =
        (SchedulerConfigFormViewModel) viewModel.createFormViewModel(
            new SchedulerConfigFormViewModelConfig(false, quartzManager));
    formViewModel.setModel(SchedulerConfigDTO.builder().build());
    assertThat(view.createFormView(formViewModel)).isNotNull();
  }
}
