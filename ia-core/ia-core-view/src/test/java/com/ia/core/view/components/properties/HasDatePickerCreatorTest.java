package com.ia.core.view.components.properties;

import com.ia.core.model.util.FormatUtils;
import com.vaadin.flow.component.datepicker.DatePicker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Month;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasDatePickerCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasDatePickerCreator")
class HasDatePickerCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("cria DatePicker com label, ajuda, largura total e i18n")
  void deveCriarDatePickerCompleto() {
    DatePicker field = creator.createDatePicker("Data", "Data do evento");

    assertThat(field.getLabel()).isEqualTo("Data");
    assertThat(field.getWidth()).isEqualTo("100%");
    assertThat(CreatorTestSupport.helperText(field)).isEqualTo("Data do evento");

    DatePicker.DatePickerI18n i18n = field.getI18n();
    assertThat(i18n).isNotNull();
    assertThat(i18n.getDateFormats()).containsExactly(FormatUtils.DATE);
    assertThat(i18n.getMonthNames()).hasSize(Month.values().length);
    assertThat(i18n.getWeekdays()).hasSize(DayOfWeek.values().length);
  }
}
