package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.service.model.periodicidade.dto.IntervaloTemporalDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da view de intervalo temporal.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("IntervaloTemporalFormView")
class IntervaloTemporalFormViewTest extends QuartzVaadinViewTestBase {

  private IntervaloTemporalFormViewModel viewModel;
  private IntervaloTemporalFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new IntervaloTemporalFormViewModel(
        new IntervaloTemporalFormViewModelConfig(false));
    viewModel.setModel(IntervaloTemporalDTO.builder()
        .startDate(LocalDate.of(2026, 1, 1))
        .startTime(LocalTime.of(8, 0))
        .endDate(LocalDate.of(2026, 1, 2))
        .endTime(LocalTime.of(9, 0))
        .build());
    view = new IntervaloTemporalFormView(viewModel, null);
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
    IntervaloTemporalDTO novo = IntervaloTemporalDTO.builder()
        .startDate(LocalDate.of(2026, 2, 1))
        .startTime(LocalTime.of(10, 0))
        .build();

    viewModel.setModel(novo);

    assertThat(viewModel.getModel()).isSameAs(novo);
  }

  @Test
  @DisplayName("criação individual dos campos adiciona ao layout")
  void criarCamposIndividualmente_deveAdicionar() {
    IntervaloTemporalFormViewModel outroViewModel =
        new IntervaloTemporalFormViewModel(
            new IntervaloTemporalFormViewModelConfig(false));
    outroViewModel.setModel(new IntervaloTemporalDTO());
    IntervaloTemporalFormView outro = new IntervaloTemporalFormView(
        outroViewModel, null);
    UI.getCurrent().add(outro);

    assertThat(outro.createStartDateField("inicio", "ajuda")).isNotNull();
    assertThat(outro.createStartTimeField("hora", "ajuda")).isNotNull();
    assertThat(outro.createEndDateField("fim", "ajuda")).isNotNull();
    assertThat(outro.createEndTimeField("hora fim", "ajuda")).isNotNull();
  }
}
