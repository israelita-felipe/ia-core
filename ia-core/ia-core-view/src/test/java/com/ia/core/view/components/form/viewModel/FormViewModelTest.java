package com.ia.core.view.components.form.viewModel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link FormViewModel}: o estado é atualizado antes do evento de
 * propriedade, para que listeners releiam o valor novo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("FormViewModel")
class FormViewModelTest {

  @Test
  @DisplayName("setModel atualiza o modelo antes de disparar o evento")
  void setModelUpdatesBeforeEvent() {
    TestFormViewModel viewModel = new TestFormViewModel();
    viewModel.setModel("antigo");
    List<String> modelosNoEvento = new ArrayList<>();
    viewModel.addPropertyChangeListener(FormViewModel.CAMPO_MODEL,
      event -> modelosNoEvento.add(viewModel.getModel()));

    viewModel.setModel("novo");

    assertThat(viewModel.getModel()).isEqualTo("novo");
    assertThat(modelosNoEvento).containsExactly("novo");
  }

  @Test
  @DisplayName("setReadOnly atualiza o estado antes de disparar o evento")
  void setReadOnlyUpdatesBeforeEvent() {
    TestFormViewModel viewModel = new TestFormViewModel();
    List<Boolean> estadosNoEvento = new ArrayList<>();
    viewModel.addPropertyChangeListener(FormViewModel.CAMPO_READ_ONLY,
      event -> estadosNoEvento.add(viewModel.isReadOnly()));

    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(estadosNoEvento).containsExactly(true);
  }

  /**
   * View model mínimo de {@link FormViewModel}.
   */
  private static class TestFormViewModel extends FormViewModel<String> {
    private static final long serialVersionUID = 1L;

    TestFormViewModel() {
      super(FormViewModelConfig.of(false));
    }
  }
}
