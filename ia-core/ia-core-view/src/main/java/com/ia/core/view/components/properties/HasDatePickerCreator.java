package com.ia.core.view.components.properties;

import com.vaadin.flow.component.datepicker.DatePicker;

/**
 * Criador de {@link DatePicker}.
 *
 * <p>Reutiliza a criação e a internacionalização de data de
 * {@link HasDateTimeCreator} (mesmo {@link DatePicker.DatePickerI18n}) e
 * acrescenta o default de largura total usado nos formulários, evitando
 * duplicar a lógica de i18n já existente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see HasDateTimeCreator#getDatePickerI18n()
 */
public interface HasDatePickerCreator
  extends HasDateTimeCreator {

  /**
   * Cria um campo de data com i18n e largura total.
   *
   * @param label título do campo
   * @param help  texto de ajuda do campo
   * @return o {@link DatePicker} criado
   */
  default DatePicker createDatePicker(String label, String help) {
    DatePicker field = createDateField(label, help);
    field.setWidthFull();
    return field;
  }
}
