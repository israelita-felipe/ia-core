package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.ia.core.quartz.view.quartz.QuartzManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.formlayout.FormLayout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da view de periodicidade.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PeriodicidadeFormView")
class PeriodicidadeFormViewTest extends QuartzVaadinViewTestBase {

  @Mock
  private QuartzManager quartzManager;

  private PeriodicidadeFormViewModel viewModel;
  private PeriodicidadeFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new PeriodicidadeFormViewModel(
        new PeriodicidadeFormViewModelConfig(false, quartzManager));
    viewModel.setModel(PeriodicidadeDTO.builder().build());
    view = new PeriodicidadeFormView(viewModel, null);
    UI.getCurrent().add(view);
  }

  @Test
  @DisplayName("cria os campos e os view models internos")
  void deveCriarCamposEViewModelsInternos() {
    assertThat(view.getChildren()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    assertThat(viewModel.getIntervaloTemporalFormViewModel()).isNotNull();
    assertThat(viewModel.getRecorrenciaFormViewModel()).isNotNull();
  }

  @Test
  @DisplayName("atualização do modelo propaga aos view models internos")
  void atualizarModelo_devePropagar() {
    PeriodicidadeDTO novo = PeriodicidadeDTO.builder().build();

    viewModel.setModel(novo);

    assertThat(viewModel.getIntervaloTemporalFormViewModel().getModel())
        .isSameAs(novo.getIntervaloBase());
    assertThat(viewModel.getRecorrenciaFormViewModel().getModel())
        .isSameAs(novo.getRegra());
  }

  @Test
  @DisplayName("somente leitura propaga aos view models internos")
  void readOnly_devePropagar() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getIntervaloTemporalFormViewModel().isReadOnly())
        .isTrue();
    assertThat(viewModel.getRecorrenciaFormViewModel().isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("campos individuais são adicionados ao layout")
  void criarCamposIndividualmente_deveAdicionar() {
    PeriodicidadeFormViewModel outroViewModel =
        new PeriodicidadeFormViewModel(
            new PeriodicidadeFormViewModelConfig(false, quartzManager));
    outroViewModel.setModel(PeriodicidadeDTO.builder().build());
    PeriodicidadeFormView outro = new PeriodicidadeFormView(outroViewModel,
        null);
    UI.getCurrent().add(outro);
    FormLayout layout = new FormLayout();

    assertThat(outro.createAtivoField("ativo", "ajuda", layout)).isNotNull();
    assertThat(outro.createZoneIdField("zona", "ajuda", layout)).isNotNull();
    assertThat(outro.createIncludeDatesField("inclusão", "ajuda", layout))
        .isNotNull();
    assertThat(outro.createExceptionDatesField("exceção", "ajuda", layout))
        .isNotNull();
    assertThat(layout.getComponentCount()).isEqualTo(4);
  }
}
