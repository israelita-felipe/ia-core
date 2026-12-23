package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.view.QuartzVaadinViewTestBase;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.KeyDownEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do campo customizado {@link IntegerSetView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("IntegerSetView")
class IntegerSetViewTest extends QuartzVaadinViewTestBase {

  private IntegerSetView field;

  @BeforeEach
  void setUp() {
    field = new IntegerSetView();
    UI.getCurrent().add(field);
  }

  private TextField numberField() {
    return field.getChildren()
        .filter(TextField.class::isInstance)
        .map(TextField.class::cast)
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

  private void pressEnter() {
    TextField numberField = numberField();
    ComponentUtil.fireEvent(numberField,
        new KeyDownEvent(numberField, "Enter"));
  }

  @Test
  @DisplayName("construtor com valores iniciais cria os chips ordenados")
  void construtorComValoresIniciais_deveCriarChips() {
    IntegerSetView fieldWithValues = new IntegerSetView(Set.of(3, 1, 2));
    UI.getCurrent().add(fieldWithValues);

    assertThat(fieldWithValues.getValue()).containsExactly(1, 2, 3);
    assertThat(fieldWithValues.getChildren()
        .filter(FlexLayout.class::isInstance)
        .map(FlexLayout.class::cast)
        .findFirst()
        .orElseThrow()
        .getComponentCount()).isEqualTo(3);
  }

  @Test
  @DisplayName("construtor com valores nulos não cria chips")
  void construtorComValoresNulos_naoCriaChips() {
    IntegerSetView fieldWithNull = new IntegerSetView(null);
    UI.getCurrent().add(fieldWithNull);

    assertThat(fieldWithNull.getValue()).isNull();
  }

  @Test
  @DisplayName("Enter adiciona o número digitado")
  void enter_deveAdicionarNumero() {
    numberField().setValue("5");

    pressEnter();

    assertThat(field.getValue()).containsExactly(5);
    assertThat(numberField().getValue()).isEmpty();
  }

  @Test
  @DisplayName("Enter ignora número repetido")
  void enter_deveIgnorarNumeroRepetido() {
    numberField().setValue("5");
    pressEnter();
    numberField().setValue("5");

    pressEnter();

    assertThat(field.getValue()).containsExactly(5);
    assertThat(chips()).hasSize(1);
  }

  @Test
  @DisplayName("Enter ignora valor vazio")
  void enter_deveIgnorarValorVazio() {
    numberField().setValue("  ");

    pressEnter();

    assertThat(field.getValue()).isNull();
  }

  @Test
  @DisplayName("Enter ignora valor não numérico e limpa o campo")
  void enter_deveIgnorarValorNaoNumerico() {
    numberField().setValue("abc");

    pressEnter();

    assertThat(field.getValue()).isNull();
    assertThat(numberField().getValue()).isEmpty();
  }

  @Test
  @DisplayName("Enter abaixo do mínimo marca erro")
  void enter_abaixoDoMinimo_deveMarcarErro() {
    field.setMinValue(1);
    numberField().setValue("0");

    pressEnter();

    assertThat(numberField().isInvalid()).isTrue();
    assertThat(numberField().getErrorMessage()).isNotBlank();
    assertThat(field.getValue()).isNull();
  }

  @Test
  @DisplayName("Enter acima do máximo marca erro")
  void enter_acimaDoMaximo_deveMarcarErro() {
    field.setMaxValue(10);
    numberField().setValue("11");

    pressEnter();

    assertThat(numberField().isInvalid()).isTrue();
    assertThat(numberField().getErrorMessage()).isNotBlank();
    assertThat(field.getValue()).isNull();
  }

  @Test
  @DisplayName("Enter dentro da faixa limpa o erro")
  void enter_dentroDaFaixa_deveLimparErro() {
    field.setRange(1, 10);
    numberField().setValue("11");
    pressEnter();
    numberField().setValue("5");

    pressEnter();

    assertThat(numberField().isInvalid()).isFalse();
    assertThat(field.getValue()).containsExactly(5);
  }

  @Test
  @DisplayName("clicar no botão de remover retira o chip")
  void remover_deveRetirarNumero() {
    field.setValue(new TreeSet<>(Set.of(7)));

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
  @DisplayName("somente leitura não cria botão de remover")
  void readOnly_naoCriaBotaoRemover() {
    field.setValue(new TreeSet<>(Set.of(7)));

    field.setReadOnly(true);

    assertThat(chips()).hasSize(1);
    assertThat(chips().getFirst().getChildren()
        .filter(Button.class::isInstance)).isEmpty();
  }

  @Test
  @DisplayName("somente leitura ignora Enter")
  void readOnly_ignoraEnter() {
    field.setReadOnly(true);
    numberField().setValue("5");

    pressEnter();

    assertThat(field.getValue()).isNull();
  }

  @Test
  @DisplayName("rótulo é delegado ao campo de número")
  void label_deveSerDelegado() {
    field.setLabel("Dias");

    assertThat(field.getLabel()).isEqualTo("Dias");
    assertThat(numberField().getLabel()).isEqualTo("Dias");
  }

  @Test
  @DisplayName("getters de faixa refletem os valores definidos")
  void faixa_deveRefletirValores() {
    field.setRange(2, 8);

    assertThat(field.getMinValue()).isEqualTo(2);
    assertThat(field.getMaxValue()).isEqualTo(8);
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
