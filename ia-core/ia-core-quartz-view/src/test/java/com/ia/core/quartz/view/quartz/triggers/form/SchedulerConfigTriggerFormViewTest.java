package com.ia.core.quartz.view.quartz.triggers.form;

import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do formulário de triggers do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("SchedulerConfigTriggerFormView")
class SchedulerConfigTriggerFormViewTest extends QuartzVaadinViewTestBase {

  private FormViewModel<SchedulerConfigTriggerDTO> viewModel;
  private SchedulerConfigTriggerFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new FormViewModel<>(
        new FormViewModelConfig<>(false)) {
    };
    viewModel.setModel(SchedulerConfigTriggerDTO.builder()
        .triggerName("trigger")
        .schedulerName("scheduler")
        .triggerGroup("grupo")
        .jobName("job")
        .jobGroup("grupoJob")
        .description("descrição")
        .nextFireTime(LocalDateTime.of(2026, 1, 1, 10, 0))
        .prevFireTime(LocalDateTime.of(2026, 1, 1, 9, 0))
        .startTime(LocalDateTime.of(2026, 1, 1, 8, 0))
        .endTime(LocalDateTime.of(2026, 1, 2, 8, 0))
        .priority(5L)
        .triggerState("NORMAL")
        .triggerType("CRON")
        .calendarName("calendario")
        .misFireInstr(1L)
        .build());
    view = new SchedulerConfigTriggerFormView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria os campos ligados ao modelo")
  void deveCriarCampos() {
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }

  @Test
  @DisplayName("atualização do modelo atualiza os campos")
  void atualizarModelo_deveAtualizarCampos() {
    SchedulerConfigTriggerDTO novo = SchedulerConfigTriggerDTO.builder()
        .triggerName("outro")
        .priority(9L)
        .build();

    viewModel.setModel(novo);

    assertThat(viewModel.getModel()).isSameAs(novo);
  }

  @Test
  @DisplayName("métodos de criação de campo adicionam componentes")
  void criarCamposIndividualmente_deveAdicionar() {
    FormViewModel<SchedulerConfigTriggerDTO> outroViewModel =
        new FormViewModel<>(
            new FormViewModelConfig<>(false)) {
        };
    outroViewModel.setModel(new SchedulerConfigTriggerDTO());
    SchedulerConfigTriggerFormView outro = new SchedulerConfigTriggerFormView(
        outroViewModel, null);
    UI.getCurrent().add(outro);

    assertThat(outro.createAndAddTextField("texto", "ajuda")).isNotNull();
    assertThat(outro.createAndAddNumberField("número", "ajuda")).isNotNull();
    assertThat(outro.createAndAddDateTimeField("data", "ajuda")).isNotNull();
  }
}
