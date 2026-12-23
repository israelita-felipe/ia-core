package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do campo customizado {@link DateSetView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("DateSetView")
class DateSetViewTest extends QuartzVaadinViewTestBase {

  private DateSetView field;

  @BeforeEach
  void setUp() {
    field = new DateSetView();
    UI.getCurrent().add(field);
  }

  private DatePicker datePicker() {
    return field.getChildren()
        .filter(DatePicker.class::isInstance)
        .map(DatePicker.class::cast)
        .findFirst()
        .orElseThrow();
  }

  private FlexLayout container() {
    return field.getChildren()
        .filter(FlexLayout.class::isInstance)
        .map(FlexLayout.class::cast)
        .findFirst()
        .orElseThrow();
  }

  private List<Span> chips() {
    return container().getChildren()
        .filter(Span.class::isInstance)
        .map(Span.class::cast)
        .toList();
  }

  @Test
  @DisplayName("selecionar uma data adiciona o chip e notifica o campo")
  void selecionarData_deveAdicionarChip() {
    field.setValue(new HashSet<>());

    datePicker().setValue(LocalDate.of(2026, 1, 2));

    assertThat(field.getValue()).containsExactly(LocalDate.of(2026, 1, 2));
    assertThat(chips()).hasSize(1);
    assertThat(datePicker().getValue()).isNull();
  }

  @Test
  @DisplayName("selecionar duas datas mantém os chips ordenados")
  void selecionarDuasDatas_deveOrdenarChips() {
    field.setValue(new HashSet<>());

    datePicker().setValue(LocalDate.of(2026, 5, 1));
    datePicker().setValue(LocalDate.of(2026, 1, 1));

    assertThat(field.getValue()).containsExactlyInAnyOrder(
        LocalDate.of(2026, 5, 1), LocalDate.of(2026, 1, 1));
    assertThat(chips()).hasSize(2);
    assertThat(chips().getFirst().getChildren()
        .filter(Span.class::isInstance)
        .map(Span.class::cast)
        .findFirst()
        .orElseThrow()
        .getText()).isEqualTo("01/01/2026");
  }

  @Test
  @DisplayName("selecionar data sem valor inicial é ignorado")
  void selecionarDataSemValorInicial_deveIgnorar() {
    datePicker().setValue(LocalDate.of(2026, 1, 2));

    assertThat(field.getValue()).isNull();
    assertThat(chips()).isEmpty();
  }

  @Test
  @DisplayName("somente leitura ignora a seleção de data")
  void readOnly_ignoraSelecao() {
    field.setValue(new HashSet<>());
    field.setReadOnly(true);

    datePicker().setValue(LocalDate.of(2026, 1, 2));

    assertThat(field.getValue()).isEmpty();
    assertThat(datePicker().isReadOnly()).isTrue();
  }

  @Test
  @DisplayName("somente leitura não cria botão de remover")
  void readOnly_naoCriaBotaoRemover() {
    field.setValue(new HashSet<>(Set.of(LocalDate.of(2026, 1, 2))));

    field.setReadOnly(true);

    assertThat(chips()).hasSize(1);
    assertThat(chips().getFirst().getChildren()
        .filter(Button.class::isInstance)).isEmpty();
  }

  @Test
  @DisplayName("clicar no botão de remover retira a data")
  void remover_deveRetirarData() {
    field.setValue(new HashSet<>(Set.of(LocalDate.of(2026, 1, 2))));

    Button remove = chips().getFirst().getChildren()
        .filter(Button.class::isInstance)
        .map(Button.class::cast)
        .findFirst()
        .orElseThrow();
    remove.click();

    assertThat(field.getValue()).isEmpty();
    assertThat(chips()).isEmpty();
  }

  @Test
  @DisplayName("rótulo é delegado ao seletor de data")
  void label_deveSerDelegado() {
    field.setLabel("Datas");

    assertThat(field.getLabel()).isEqualTo("Datas");
    assertThat(datePicker().getLabel()).isEqualTo("Datas");
  }

  @Test
  @DisplayName("valor nulo não cria chips")
  void valorNulo_naoCriaChips() {
    field.setValue(null);

    assertThat(field.getValue()).isNull();
    assertThat(chips()).isEmpty();
  }

  @Test
  @DisplayName("add e remove manipulam os componentes do container")
  void addRemove_devemManipularComponentes() {
    Span extra = new Span("extra");

    field.add((com.vaadin.flow.component.Component) extra);
    assertThat(container().getChildren()).contains(extra);

    field.remove(extra);
    assertThat(container().getChildren()).doesNotContain(extra);
  }

  @Test
  @DisplayName("getLocale devolve o locale corrente")
  void getLocale_deveDevolverLocale() {
    assertThat(field.getLocale()).isNotNull();
  }
}
