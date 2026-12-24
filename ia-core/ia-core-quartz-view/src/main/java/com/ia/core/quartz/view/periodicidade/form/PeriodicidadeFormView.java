package com.ia.core.quartz.view.periodicidade.form;

import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeTranslator;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.properties.IaTabSheet;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.time.ZoneId;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de periodicidade form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PeriodicidadeFormView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class PeriodicidadeFormView
  extends FormView<PeriodicidadeDTO> {

  /** Chave da aba Básico */
  static final String BASIC_TAB = "basic";
  /** Chave da aba Recorrência */
  static final String RECURRENCE_TAB = "recurrence";
  /** Chave da aba Exceções */
  static final String EXCEPTIONS_TAB = "exceptions";

  private IaTabSheet mainTabSheet;

  /**
   * @param viewModel
   */
  public PeriodicidadeFormView(IFormViewModel<PeriodicidadeDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public Checkbox createAtivoField(String label, String help,
                                   FormLayout layout) {
    Checkbox ativoField = createCheckBoxField(label, help);
    layout.add(ativoField, 6);
    bind(PeriodicidadeDTO.CAMPOS.ATIVO, ativoField);
    return ativoField;
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public ComboBox<String> createZoneIdField(String label, String help,
                                            FormLayout layout) {
    ComboBox<String> zoneIdField = createComboBox(label, help);
    zoneIdField.setItems(ZoneId.getAvailableZoneIds());
    layout.add(zoneIdField, 6);
    bind(PeriodicidadeDTO.CAMPOS.ZONE_ID, zoneIdField);
    return zoneIdField;
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public IntervaloTemporalFormView createIntervaloTemporalField(String label,
                                                                String help,
                                                                IntervaloTemporalFormViewModel intervaloTemporalFormViewModel,
                                                                FormLayout layout) {
    IntervaloTemporalFormView field = new IntervaloTemporalFormView(intervaloTemporalFormViewModel, viewFactory);
    setHelp(field, help);
    layout.add(field, 6);
    bind("intervaloBase", field);
    return field;
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public RecorrenciaFormView createRecorrenciaField(String label,
                                                    String help,
                                                    RecorrenciaFormViewModel recorrenciaFormViewModel,
                                                    FormLayout layout) {
    RecorrenciaFormView field = new RecorrenciaFormView(recorrenciaFormViewModel, viewFactory);
    setHelp(field, help);
    layout.add(field, 6);
    bind("regra", field);
    return field;
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public DateSetView createIncludeDatesField(String label, String help,
                                             FormLayout layout) {
    DateSetView includeDatesField = new DateSetView();
    includeDatesField.setLabel(label);
    setHelp(includeDatesField, help);
    layout.add(includeDatesField, 6);
    bind(PeriodicidadeDTO.CAMPOS.INCLUDE_DATES, includeDatesField);
    return includeDatesField;
  }

  /**
   * @param label
   * @param help
   * @param layout
   * @return
   */
  public DateSetView createExceptionDatesField(String label, String help,
                                               FormLayout layout) {
    DateSetView exceptionDatesField = new DateSetView();
    exceptionDatesField.setLabel(label);
    setHelp(exceptionDatesField, help);
    layout.add(exceptionDatesField, 6);
    bind(PeriodicidadeDTO.CAMPOS.EXCEPTION_DATES, exceptionDatesField);
    return exceptionDatesField;
  }

  @Override
  public void createLayout() {
    super.createLayout();
    createMainTabSheet();
  }

  /**
   * Cria as abas com uma chave estável e conteúdo sob demanda: só a aba
   * selecionada é construída na abertura e as demais na primeira seleção
   * (A-11). A seleção é preservada por chave quando as abas são recriadas.
   */
  private void createMainTabSheet() {
    mainTabSheet = createTabSheet();

    createLazyTab(mainTabSheet, BASIC_TAB, VaadinIcon.COG.create(),
                  $(PeriodicidadeTranslator.TAB_BASIC), this::createBasicTab);
    createLazyTab(mainTabSheet, RECURRENCE_TAB, VaadinIcon.REFRESH.create(),
                  $(PeriodicidadeTranslator.TAB_RECURRENCE),
                  this::createRecurrenceTab);
    createLazyTab(mainTabSheet, EXCEPTIONS_TAB, VaadinIcon.WRENCH.create(),
                  $(PeriodicidadeTranslator.TAB_EXCEPTIONS),
                  this::createExceptionsTab);

    add(mainTabSheet, 6);
  }

  /**
   * Aba Básico: ativo, fuso e intervalo base.
   *
   * @return layout da aba
   */
  private FormLayout createBasicTab() {
    FormLayout layout = createFormLayout();
    createAtivoField($(PeriodicidadeTranslator.ATIVO),
                     $(PeriodicidadeTranslator.HELP.ATIVO), layout);
    createZoneIdField($(PeriodicidadeTranslator.ZONE_ID),
                      $(PeriodicidadeTranslator.HELP.ZONE_ID), layout);
    createIntervaloTemporalField($(PeriodicidadeTranslator.INTERVALO_BASE),
                                 $(PeriodicidadeTranslator.HELP.INTERVALO_BASE),
                                 getViewModel()
                                     .getIntervaloTemporalFormViewModel(),
                                 layout);
    return applyReadOnly(layout);
  }

  /**
   * Aba Recorrência: regra de recorrência.
   *
   * @return layout da aba
   */
  private FormLayout createRecurrenceTab() {
    FormLayout layout = createFormLayout();
    createRecorrenciaField($(PeriodicidadeTranslator.REGRA),
                           $(PeriodicidadeTranslator.HELP.REGRA),
                           getViewModel().getRecorrenciaFormViewModel(),
                           layout);
    return applyReadOnly(layout);
  }

  /**
   * Aba Exceções: datas incluídas e excluídas.
   *
   * @return layout da aba
   */
  private FormLayout createExceptionsTab() {
    FormLayout layout = createFormLayout();
    createIncludeDatesField($(PeriodicidadeTranslator.INCLUDE_DATES),
                            $(PeriodicidadeTranslator.HELP.INCLUDE_DATES),
                            layout);
    createExceptionDatesField($(PeriodicidadeTranslator.EXCEPTION_DATES),
                              $(PeriodicidadeTranslator.HELP.EXCEPTION_DATES),
                              layout);
    return applyReadOnly(layout);
  }

  /**
   * Propaga o somente leitura aos campos criados depois do {@code Binder} ter
   * sido marcado como somente leitura (o bind tardio não herda o estado).
   *
   * @param layout layout recém-construído
   * @return o próprio layout
   */
  private FormLayout applyReadOnly(FormLayout layout) {
    if (getViewModel().isReadOnly()) {
      getBinder().setReadOnly(true);
    }
    return layout;
  }

  @Override
  public PeriodicidadeFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }

}
