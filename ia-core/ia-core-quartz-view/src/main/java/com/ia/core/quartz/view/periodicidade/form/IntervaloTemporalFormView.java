package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.service.model.periodicidade.dto.IntervaloTemporalDTO;
import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeTranslator;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de intervalo temporal form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a IntervaloTemporalFormView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class IntervaloTemporalFormView
  extends FormView<IntervaloTemporalDTO> {

  private DatePicker startDateField;
  private TimePicker startTimeField;
  private DatePicker endDateField;
  private TimePicker endTimeField;

  /**
   * @param viewModel
   */
  public IntervaloTemporalFormView(IFormViewModel<IntervaloTemporalDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  /**
   * Cria o campo de data inicial.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public DatePicker createStartDateField(String label, String help) {
    startDateField = createDateField(label, help);
    add(startDateField, 3);
    return startDateField;
  }

  /**
   * Cria o campo de hora inicial.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TimePicker createStartTimeField(String label, String help) {
    startTimeField = createTimeField(label, help);
    add(startTimeField, 3);
    return startTimeField;
  }

  /**
   * Cria o campo de data final.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public DatePicker createEndDateField(String label, String help) {
    endDateField = createDateField(label, help);
    add(endDateField, 3);
    return endDateField;
  }

  /**
   * Cria o campo de hora final.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TimePicker createEndTimeField(String label, String help) {
    endTimeField = createTimeField(label, help);
    add(endTimeField, 3);
    return endTimeField;
  }

  @Override
    public void createLayout() {
     super.createLayout();
     bind("startDate",
          createStartDateField($(PeriodicidadeTranslator.DATA_INICIO),
                               $(PeriodicidadeTranslator.HELP.START_DATE)));
     bind("startTime",
          createStartTimeField($(PeriodicidadeTranslator.HORA_INICIO),
                               $(PeriodicidadeTranslator.HELP.START_TIME)));
     bind("endDate",
          createEndDateField($(PeriodicidadeTranslator.DATA_FIM),
                             $(PeriodicidadeTranslator.HELP.END_DATE)));
     bind("endTime",
          createEndTimeField($(PeriodicidadeTranslator.HORA_FIM),
                             $(PeriodicidadeTranslator.HELP.END_TIME)));
   }
}
