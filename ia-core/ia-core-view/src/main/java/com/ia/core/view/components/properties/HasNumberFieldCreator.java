package com.ia.core.view.components.properties;

import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;

/**
 * Criador de campos numéricos ({@link NumberField} e {@link IntegerField}).
 *
 * <p>Todos os campos são criados com label sempre visível, largura total e
 * ajuda contextual. Limites ({@code min}/{@code max}) e passo
 * ({@code step}) são opcionais e não substituem a validação de regra de
 * negócio no servidor.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasNumberFieldCreator
  extends HasHelp {

  /**
   * Cria um campo decimal.
   *
   * @param label título do campo
   * @param help  texto de ajuda do campo
   * @return o {@link NumberField} criado
   */
  default NumberField createNumberField(String label, String help) {
    NumberField field = new NumberField(label);
    field.setWidthFull();
    setHelp(field, help);
    return field;
  }

  /**
   * Cria um campo decimal com limites e passo.
   *
   * @param label título do campo
   * @param help  texto de ajuda do campo
   * @param min   valor mínimo aceito
   * @param max   valor máximo aceito
   * @param step  incremento entre valores
   * @return o {@link NumberField} criado
   */
  default NumberField createNumberField(String label, String help, double min,
                                        double max, double step) {
    NumberField field = createNumberField(label, help);
    field.setMin(min);
    field.setMax(max);
    field.setStep(step);
    return field;
  }

  /**
   * Cria um campo inteiro.
   *
   * @param label título do campo
   * @param help  texto de ajuda do campo
   * @return o {@link IntegerField} criado
   */
  default IntegerField createIntegerField(String label, String help) {
    IntegerField field = new IntegerField(label);
    field.setWidthFull();
    setHelp(field, help);
    return field;
  }

  /**
   * Cria um campo inteiro com limites e passo.
   *
   * @param label título do campo
   * @param help  texto de ajuda do campo
   * @param min   valor mínimo aceito
   * @param max   valor máximo aceito
   * @param step  incremento entre valores
   * @return o {@link IntegerField} criado
   */
  default IntegerField createIntegerField(String label, String help, int min,
                                          int max, int step) {
    IntegerField field = createIntegerField(label, help);
    field.setMin(min);
    field.setMax(max);
    field.setStep(step);
    return field;
  }
}
