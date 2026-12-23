package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.model.periodicidade.Frequencia;
import com.ia.core.quartz.service.model.recorrencia.dto.RecorrenciaDTO;
import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da view de recorrência.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("RecorrenciaFormView")
class RecorrenciaFormViewTest extends QuartzVaadinViewTestBase {

  private RecorrenciaFormViewModel viewModel;
  private RecorrenciaFormView view;

  @BeforeEach
  void setUp() {
    viewModel = new RecorrenciaFormViewModel(
        new RecorrenciaFormViewModelConfig(false));
    viewModel.setModel(RecorrenciaDTO.builder()
        .frequency(Frequencia.DIARIAMENTE)
        .intervalValue(2)
        .byDay(Set.of(DayOfWeek.MONDAY))
        .byMonthDay(Set.of(1, 15))
        .byMonth(Set.of(Month.JANUARY))
        .bySetPosition(Set.of(1))
        .weekStartDay(DayOfWeek.MONDAY)
        .byYearDay(Set.of(32))
        .byWeekNo(Set.of(5))
        .byHour(Set.of(8))
        .byMinute(Set.of(30))
        .bySecond(Set.of(15))
        .untilDate(LocalDate.of(2026, 12, 31))
        .countLimit(5)
        .build());
    view = new RecorrenciaFormView(viewModel, null);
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
    RecorrenciaDTO novo = RecorrenciaDTO.builder()
        .frequency(Frequencia.SEMANALMENTE)
        .byDay(Set.of(DayOfWeek.FRIDAY))
        .build();

    viewModel.setModel(novo);

    assertThat(viewModel.getModel()).isSameAs(novo);
  }

  @Test
  @DisplayName("campos individuais são criados com os limites corretos")
  void criarCamposIndividualmente_deveConfigurarLimites() {
    assertThat(view.createByYearDayField("dia do ano", "ajuda")
        .getMaxValue()).isEqualTo(366);
    assertThat(view.createByWeekNoField("semana", "ajuda")
        .getMaxValue()).isEqualTo(53);
    assertThat(view.createByHourField("hora", "ajuda")
        .getMinValue()).isZero();
    assertThat(view.createByMinuteField("minuto", "ajuda")
        .getMaxValue()).isEqualTo(59);
    assertThat(view.createBySecondField("segundo", "ajuda")
        .getMaxValue()).isEqualTo(59);
    assertThat(view.createByMonthDayField("dia do mês", "ajuda")
        .getMinValue()).isEqualTo(1);
  }

  @Test
  @DisplayName("campos de enum oferecem os valores esperados")
  void criarCamposDeEnum_deveOferecerValores() {
    assertThat(view.createFrequencyField("frequência", "ajuda"))
        .isNotNull();
    assertThat(view.createByDayField("dias", "ajuda")).isNotNull();
    assertThat(view.createByMonthField("meses", "ajuda")).isNotNull();
    assertThat(view.createWeekStartDayField("início", "ajuda")
        .getValue()).isEqualTo(DayOfWeek.MONDAY);
  }
}
