package com.ia.core.quartz.view.quartz.triggers.page;

import com.ia.core.model.TSID;
import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import com.ia.core.view.utils.ManagerFactory;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da página de coleção de triggers do scheduler.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("SchedulerConfigTriggerCollectionPageView")
class SchedulerConfigTriggerCollectionPageViewTest
    extends QuartzVaadinViewTestBase {

  private List<SchedulerConfigTriggerDTO> data;
  private SchedulerConfigTriggerCollectionPageViewModel viewModel;
  private SchedulerConfigTriggerCollectionPageView view;

  private SchedulerConfigTriggerDTO trigger(String name) {
    return SchedulerConfigTriggerDTO.builder()
        .triggerName(name)
        .triggerGroup("grupo")
        .schedulerName("scheduler")
        .triggerState("NORMAL")
        .build();
  }

  @BeforeEach
  void setUp() {
    data = new ArrayList<>(
        List.of(trigger(TSID.fast().toString()),
            trigger(TSID.fast().toString())));
    DefaultCollectionBaseManager<SchedulerConfigTriggerDTO> manager =
        ManagerFactory.createManagerFromCollection(() -> data,
            item -> TSID.from(item.getTriggerName()).toLong());
    viewModel = new SchedulerConfigTriggerCollectionPageViewModel(
        new SchedulerConfigTriggerCollectionPageViewModelConfig(manager));
    view = new SchedulerConfigTriggerCollectionPageView(viewModel, null);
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
  @DisplayName("cria o objeto, o tipo e o formulário")
  void viewModel_deveCriarObjetoETipo() {
    assertThat(viewModel.createNewObject()).isNotNull();
    assertThat(viewModel.getType()).isEqualTo(SchedulerConfigTriggerDTO.class);
    assertThat(viewModel.createFormViewModel(
        new FormViewModelConfig<>(false))).isInstanceOf(FormViewModel.class);
  }

  @Test
  @DisplayName("getId converte o nome do trigger em TSID")
  void getId_deveConverterTriggerName() {
    SchedulerConfigTriggerDTO trigger = data.getFirst();

    assertThat(viewModel.getId(trigger)).isEqualTo(
        TSID.from(trigger.getTriggerName()).toLong());
  }

  @Test
  @DisplayName("clone e copy criam novas instâncias")
  void cloneECopy_devemCriarNovasInstancias() {
    SchedulerConfigTriggerDTO trigger = data.getFirst();

    assertThat(viewModel.cloneObject(trigger)).isNotSameAs(trigger);
    assertThat(viewModel.copyObject(trigger)).isNotSameAs(trigger);
  }

  @Test
  @DisplayName("subir troca a ordem dos elementos da coleção")
  void upAction_deveTrocarOrdem() {
    SchedulerConfigTriggerDTO segundo = data.get(1);

    view.upAction(segundo);

    assertThat(data.get(0)).isSameAs(segundo);
  }

  @Test
  @DisplayName("descer troca a ordem dos elementos da coleção")
  void downAction_deveTrocarOrdem() {
    SchedulerConfigTriggerDTO primeiro = data.get(0);

    view.downAction(primeiro);

    assertThat(data.get(1)).isSameAs(primeiro);
  }

  @Test
  @DisplayName("subir e descer são habilitados somente com item e permissão")
  void canUpEDown_devemConsiderarItemEPermissao() {
    assertThat(viewModel.canUp(null)).isFalse();
    assertThat(viewModel.canUp(data.getFirst())).isTrue();

    viewModel.setReadOnly(true);

    assertThat(viewModel.canUp(data.getFirst())).isFalse();
    assertThat(viewModel.canDown(data.getFirst())).isFalse();
  }

  @Test
  @DisplayName("a view cria a lista e o formulário")
  void view_deveCriarListaEFormulario() {
    assertThat(view.createListView(viewModel.getListViewModel())).isNotNull();
    FormViewModel<SchedulerConfigTriggerDTO> formViewModel =
        (FormViewModel<SchedulerConfigTriggerDTO>) viewModel
            .createFormViewModel(new FormViewModelConfig<>(false));
    formViewModel.setModel(new SchedulerConfigTriggerDTO());
    assertThat(view.createFormView(formViewModel)).isNotNull();
  }
}
