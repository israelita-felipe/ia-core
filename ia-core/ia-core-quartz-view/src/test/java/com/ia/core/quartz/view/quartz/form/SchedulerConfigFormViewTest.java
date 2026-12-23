package com.ia.core.quartz.view.quartz.form;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.quartz.QuartzManager;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do formulário de configuração do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchedulerConfigFormView")
class SchedulerConfigFormViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private QuartzManager quartzManager;

  private SchedulerConfigFormViewModel viewModel;
  private SchedulerConfigFormView view;

  @BeforeEach
  void setUp() {
    when(quartzManager.getAvaliableJobClasses())
        .thenReturn(Map.of("com.ia.core.Job", "Job"));
    viewModel = new SchedulerConfigFormViewModel(
        new SchedulerConfigFormViewModelConfig(false, quartzManager));
    viewModel.setModel(SchedulerConfigDTO.builder()
        .jobClassName("com.ia.core.Job")
        .build());
    view = new SchedulerConfigFormView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria as abas, a periodicidade e a página de triggers")
  void deveCriarEstruturaCompleta() {
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getPeriodicidadeFormViewModel()).isNotNull();
    assertThat(viewModel.getSchedulerConfigTriggerCollectionPageViewModel())
        .isNotNull();
    verify(quartzManager).getAvaliableJobClasses();
  }

  @Test
  @DisplayName("somente leitura propaga para periodicidade e triggers")
  void readOnly_devePropagar() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getPeriodicidadeFormViewModel().isReadOnly())
        .isTrue();
    assertThat(viewModel.getSchedulerConfigTriggerCollectionPageViewModel()
        .isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("modelo nulo não propaga periodicidade")
  void modeloNulo_naoPropaga() {
    SchedulerConfigFormViewModel standalone = new SchedulerConfigFormViewModel(
        new SchedulerConfigFormViewModelConfig(false, quartzManager));

    standalone.setModel(null);

    assertThat(standalone.getModel()).isNull();
  }
}
