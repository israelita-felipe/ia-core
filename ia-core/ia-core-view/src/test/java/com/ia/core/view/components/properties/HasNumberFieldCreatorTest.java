package com.ia.core.view.components.properties;

import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasNumberFieldCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasNumberFieldCreator")
class HasNumberFieldCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("cria NumberField com label, ajuda e largura total")
  void deveCriarNumberField() {
    NumberField field = creator.createNumberField("Valor", "Valor unitário");

    assertThat(field.getLabel()).isEqualTo("Valor");
    assertThat(field.getWidth()).isEqualTo("100%");
    assertThat(CreatorTestSupport.helperText(field)).isEqualTo("Valor unitário");
  }

  @Test
  @DisplayName("cria NumberField com limites e passo")
  void deveCriarNumberFieldComLimitesEPasso() {
    NumberField field = creator.createNumberField("Valor", null, 1.5, 9.5,
                                                  0.5);

    assertThat(field.getMin()).isEqualTo(1.5);
    assertThat(field.getMax()).isEqualTo(9.5);
    assertThat(field.getStep()).isEqualTo(0.5);
  }

  @Test
  @DisplayName("cria IntegerField com label, ajuda e largura total")
  void deveCriarIntegerField() {
    IntegerField field = creator.createIntegerField("Qtd", "Quantidade");

    assertThat(field.getLabel()).isEqualTo("Qtd");
    assertThat(field.getWidth()).isEqualTo("100%");
    assertThat(CreatorTestSupport.helperText(field)).isEqualTo("Quantidade");
  }

  @Test
  @DisplayName("cria IntegerField com limites e passo")
  void deveCriarIntegerFieldComLimitesEPasso() {
    IntegerField field = creator.createIntegerField("Qtd", null, 1, 10, 2);

    assertThat(field.getMin()).isEqualTo(1);
    assertThat(field.getMax()).isEqualTo(10);
    assertThat(field.getStep()).isEqualTo(2);
  }
}
