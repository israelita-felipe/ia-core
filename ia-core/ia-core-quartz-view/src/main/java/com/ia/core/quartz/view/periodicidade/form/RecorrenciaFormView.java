package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.model.periodicidade.Frequencia;
import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeTranslator;
import com.ia.core.quartz.service.model.recorrencia.dto.RecorrenciaDTO;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.textfield.TextField;

import java.time.DayOfWeek;
import java.time.Month;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de recorrencia form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a RecorrenciaFormView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class RecorrenciaFormView
  extends FormView<RecorrenciaDTO> {

  private FormLayout mainLayout;

  // Campos para visibilidade
  private ComboBox<Frequencia> frequencyField;
  private TextField intervalValueField;
  private CheckboxGroup<DayOfWeek> byDayField;
  private IntegerSetView byMonthDayField;
  private CheckboxGroup<Month> byMonthField;
  private IntegerSetView bySetPositionField;
  private ComboBox<DayOfWeek> weekStartDayField;
  private IntegerSetView byYearDayField;
  private IntegerSetView byWeekNoField;
  private IntegerSetView byHourField;
  private IntegerSetView byMinuteField;
  private IntegerSetView bySecondField;
  private DatePicker untilDateField;
  private TextField countLimitField;

  /**
   * @param viewModel
   */
  public RecorrenciaFormView(IFormViewModel<RecorrenciaDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  // ========================
  // Métodos de criação de campos - públicos para uso externo
  // ========================

  /**
   * Cria o campo frequência campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected ComboBox<Frequencia> createFrequencyField(String label,
                                                      String help) {
    ComboBox<Frequencia> field = createComboBox(label, help);
    field.setItems(Frequencia.values());
    field.setItemLabelGenerator(f -> f.name());
    return field;
  }

  /**
   * Cria o campo intervalo valor campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected TextField createIntervalValueField(String label, String help) {
    return createInteiroTextField(label, help);
  }

  /**
   * Cria o campo por dia campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected CheckboxGroup<DayOfWeek> createByDayField(String label,
                                                      String help) {
    return createEnumCheckBox(label, help, DayOfWeek.class,
                              dia -> $(dia.name()));
  }

  /**
   * Cria o campo por mês dia campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createByMonthDayField(String label,
                                                 String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(1, 31);
    return field;
  }

  /**
   * Cria o campo por mês campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected CheckboxGroup<Month> createByMonthField(String label,
                                                    String help) {
    return createEnumCheckBox(label, help, Month.class,
                              mes -> $(mes.name()));
  }

  /**
   * Cria o campo por conjunto posição campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createBySetPositionField(String label,
                                                    String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    return field;
  }

  /**
   * Cria o campo semana início dia campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected ComboBox<DayOfWeek> createWeekStartDayField(String label,
                                                        String help) {
    ComboBox<DayOfWeek> field = createComboBox(label, help);
    field.setItems(DayOfWeek.values());
    field.setItemLabelGenerator(dia -> $(dia.name()));
    field.setValue(DayOfWeek.MONDAY);
    return field;
  }

  /**
   * Cria o campo por ano dia campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createByYearDayField(String label, String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(1, 366);
    return field;
  }

  /**
   * Cria o campo por semana número campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createByWeekNoField(String label, String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(1, 53);
    return field;
  }

  /**
   * Cria o campo por hora campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createByHourField(String label, String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(0, 23);
    return field;
  }

  /**
   * Cria o campo por minuto campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createByMinuteField(String label, String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(0, 59);
    return field;
  }

  /**
   * Cria o campo por segundo campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected IntegerSetView createBySecondField(String label, String help) {
    IntegerSetView field = new IntegerSetView();
    field.setLabel(label);
    setHelp(field, help);
    field.setRange(0, 59);
    return field;
  }

  /**
   * Cria o campo até data campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected DatePicker createUntilDateField(String label, String help) {
    return createDateField(label, help);
  }

  /**
   * Cria o campo contagem limite campo.
   *
   * @param label rótulo
   * @param help texto de ajuda
   * @return campo criado
   */
  protected TextField createCountLimitField(String label, String help) {
    return createInteiroTextField(label, help);
  }

  // ========================
  // Métodos de criação de campos com layout
  // ========================

    private void createFrequencyField(FormLayout layout) {
     frequencyField = createFrequencyField($(PeriodicidadeTranslator.RECORRENCIA.FREQUENCY),
                                           $(PeriodicidadeTranslator.RECORRENCIA.HELP.FREQUENCY));
     layout.add(frequencyField, 2);
     bind(RecorrenciaDTO.CAMPOS.FREQUENCY, frequencyField);
   }

  private void createIntervalValueField(FormLayout layout) {
    intervalValueField = createIntervalValueField($(PeriodicidadeTranslator.RECORRENCIA.INTERVAL_VALUE),
                                                  $(PeriodicidadeTranslator.RECORRENCIA.HELP.INTERVAL_VALUE));
    layout.add(intervalValueField, 2);
    bindInteger(RecorrenciaDTO.CAMPOS.INTERVAL_VALUE, intervalValueField);
  }

  private void createByDayField(FormLayout layout) {
    byDayField = createByDayField($(PeriodicidadeTranslator.RECORRENCIA.BY_DAY),
                                  $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_DAY));
    layout.add(byDayField, 6);
    bind(RecorrenciaDTO.CAMPOS.BY_DAY, byDayField);
  }

  private void createByMonthDayField(FormLayout layout) {
    byMonthDayField = createByMonthDayField($(PeriodicidadeTranslator.RECORRENCIA.BY_MONTH_DAY),
                                            $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_MONTH_DAY));
    layout.add(byMonthDayField, 6);
    bind(RecorrenciaDTO.CAMPOS.BY_MONTH_DAY, byMonthDayField);
  }

  private void createByMonthField(FormLayout layout) {
    byMonthField = createByMonthField($(PeriodicidadeTranslator.RECORRENCIA.BY_MONTH),
                                      $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_MONTH));
    layout.add(byMonthField, 6);
    bind(RecorrenciaDTO.CAMPOS.BY_MONTH, byMonthField);
  }

  private void createBySetPositionField(FormLayout layout) {
    bySetPositionField = createBySetPositionField($(PeriodicidadeTranslator.RECORRENCIA.BY_SET_POSITION),
                                                  $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_SET_POSITION));
    layout.add(bySetPositionField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_SET_POSITION, bySetPositionField);
  }

  private void createWeekStartDayField(FormLayout layout) {
    weekStartDayField = createWeekStartDayField($(PeriodicidadeTranslator.RECORRENCIA.WEEK_START_DAY),
                                                $(PeriodicidadeTranslator.RECORRENCIA.HELP.WEEK_START_DAY));
    layout.add(weekStartDayField, 2);
    bind(RecorrenciaDTO.CAMPOS.WEEK_START_DAY, weekStartDayField);
  }

  private void createByYearDayField(FormLayout layout) {
    byYearDayField = createByYearDayField($(PeriodicidadeTranslator.RECORRENCIA.BY_YEAR_DAY),
                                          $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_YEAR_DAY));
    layout.add(byYearDayField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_YEAR_DAY, byYearDayField);
  }

  private void createByWeekNoField(FormLayout layout) {
    byWeekNoField = createByWeekNoField($(PeriodicidadeTranslator.RECORRENCIA.BY_WEEK_NO),
                                        $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_WEEK_NO));
    layout.add(byWeekNoField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_WEEK_NO, byWeekNoField);
  }

  private void createByHourField(FormLayout layout) {
    byHourField = createByHourField($(PeriodicidadeTranslator.RECORRENCIA.BY_HOUR),
                                    $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_HOUR));
    layout.add(byHourField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_HOUR, byHourField);
  }

  private void createByMinuteField(FormLayout layout) {
    byMinuteField = createByMinuteField($(PeriodicidadeTranslator.RECORRENCIA.BY_MINUTE),
                                        $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_MINUTE));
    layout.add(byMinuteField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_MINUTE, byMinuteField);
  }

  private void createBySecondField(FormLayout layout) {
    bySecondField = createBySecondField($(PeriodicidadeTranslator.RECORRENCIA.BY_SECOND),
                                        $(PeriodicidadeTranslator.RECORRENCIA.HELP.BY_SECOND));
    layout.add(bySecondField, 2);
    bind(RecorrenciaDTO.CAMPOS.BY_SECOND, bySecondField);
  }

  private void createUntilDateField(FormLayout layout) {
    untilDateField = createUntilDateField($(PeriodicidadeTranslator.RECORRENCIA.UNTIL_DATE),
                                          $(PeriodicidadeTranslator.RECORRENCIA.HELP.UNTIL_DATE));
    layout.add(untilDateField, 3);
    bind(RecorrenciaDTO.CAMPOS.UNTIL_DATE, untilDateField);
  }

  private void createCountLimitField(FormLayout layout) {
    countLimitField = createCountLimitField($(PeriodicidadeTranslator.RECORRENCIA.COUNT_LIMIT),
                                            $(PeriodicidadeTranslator.RECORRENCIA.HELP.COUNT_LIMIT));
    layout.add(countLimitField, 3);
    bindInteger(RecorrenciaDTO.CAMPOS.COUNT_LIMIT, countLimitField);
  }

  @Override
  public void createLayout() {
    super.createLayout();
    createMainLayout();
  }

  private void createMainLayout() {
    mainLayout = createFormLayout();
    mainLayout.setSizeFull();
    add(mainLayout, 6);

    // ========================
    // Criação dos campos em um único layout
    // ========================

    // Seção: Frequência
    createFrequencyField(mainLayout);
    /**
     * Cria o campo de valor do intervalo.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createIntervalValueField(mainLayout);
    /**
     * Cria o campo de posição no conjunto.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createBySetPositionField(mainLayout);

    // Seção: Diária
    /**
     * Cria o campo de dias da semana.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByDayField(mainLayout);

    // Seção: Mensal
    mainLayout
        .add(new NativeLabel($(PeriodicidadeTranslator.RECORRENCIA.TAB.MONTHLY)),
             6);
    /**
     * Cria o campo de dias do mês.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByMonthDayField(mainLayout);
    /**
     * Cria o campo de meses.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByMonthField(mainLayout);

    // Seção: Avançado
    mainLayout
        .add(new NativeLabel($(PeriodicidadeTranslator.RECORRENCIA.TAB.ADVANCED)),
             6);
    /**
     * Cria o campo de dia inicial da semana.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createWeekStartDayField(mainLayout);
    /**
     * Cria o campo de dias do ano.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByYearDayField(mainLayout);
    /**
     * Cria o campo de semanas do ano.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByWeekNoField(mainLayout);

    // Seção: Horário
    mainLayout
        .add(new NativeLabel($(PeriodicidadeTranslator.RECORRENCIA.TAB.TIME)),
             6);
    /**
     * Cria o campo de horas.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByHourField(mainLayout);
    /**
     * Cria o campo de minutos.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createByMinuteField(mainLayout);
    /**
     * Cria o campo de segundos.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createBySecondField(mainLayout);

    // Seção: Limites
    mainLayout
        .add(new NativeLabel($(PeriodicidadeTranslator.RECORRENCIA.TAB.LIMITS)),
             6);
    /**
     * Cria o campo de data limite.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createUntilDateField(mainLayout);
    /**
     * Cria o campo de limite de ocorrências.
     *
     * @param label rótulo
     * @param help  texto de ajuda
     * @return campo criado
     */
    createCountLimitField(mainLayout);

  }

}
