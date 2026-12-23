package com.ia.core.quartz.view.quartz.form;

import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerTranslator;
import com.ia.core.quartz.view.periodicidade.form.PeriodicidadeFormView;
import com.ia.core.quartz.view.quartz.triggers.page.SchedulerConfigTriggerCollectionPageView;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.tabs.TabSheet;


/**
 * View para exibição e manipulação de scheduler config form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SchedulerConfigFormView
 * dentro do sistema.
 *
 * @since 1.0
 */

public class SchedulerConfigFormView
  extends FormView<SchedulerConfigDTO> {

  private TabSheet mainTabSheet;
  private FormLayout mainTabLayout;
  private FormLayout periodicidadeTabLayout;
  private FormLayout tarefasTabLayout;

  /**
   * @param viewModel
   */
  public SchedulerConfigFormView(IFormViewModel<SchedulerConfigDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public void createLayout() {
    super.createLayout();
    createMainTabSheet();
    bind(SchedulerConfigDTO.CAMPOS.JOB_CLASS_NAME,
         createJobClassNameField());
    bind(SchedulerConfigDTO.CAMPOS.PERIODICIDADE,
         createPeriodicidadeField(getViewModel()
             .getPeriodicidadeFormViewModel()));
    createTriggersPageView();
  }


  /**
   * Cria main tab sheet.
   */
  public void createMainTabSheet() {
    mainTabSheet = createTabSheet();
    createTab(mainTabSheet, VaadinIcon.PENCIL.create(),
              $(SchedulerConfigTranslator.JOB_CLASS_NAME),
              mainTabLayout = createFormLayout());
    createTab(mainTabSheet, VaadinIcon.TIMER.create(),
              $(SchedulerConfigTranslator.PERIODICIDADE),
              periodicidadeTabLayout = createFormLayout());
    createTab(mainTabSheet, VaadinIcon.TASKS.create(),
              $(SchedulerConfigTriggerTranslator.SCHEDULER_CONFIG_CLASS),
              tarefasTabLayout = createFormLayout());
    add(mainTabSheet, 6);
  }


  /**
   * Cria a página de triggers do formulário.
   */
  public void createTriggersPageView() {
    tarefasTabLayout
        .add(new SchedulerConfigTriggerCollectionPageView(getViewModel()
            .getSchedulerConfigTriggerCollectionPageViewModel(),
            new ViewFactory(
                new InformationDialogViewFactory(),
                new FrameDialogViewFactory(),
                new ExceptionDialogViewFactory(),
                new ConfirmDialogViewFactory(),
                new HelpDialogViewFactory(),
                new ReportUtils(new FrameDialogViewFactory()))), 6);
  }

  /**
   * Cria o campo de periodicidade.
   *
   * @param viewModel view model do formulário
   * @return view do campo
   */
  public PeriodicidadeFormView createPeriodicidadeField(IFormViewModel<PeriodicidadeDTO> viewModel) {
    PeriodicidadeFormView field = new PeriodicidadeFormView(viewModel, viewFactory);
    periodicidadeTabLayout.add(field, 6);
    return field;
  }

  /**
   * @return
   */
  protected ComboBox<String> createJobClassNameField() {
    ComboBox<String> field = createComboBox($(SchedulerConfigTranslator.JOB_CLASS_NAME),
                                            $(SchedulerConfigTranslator.HELP.JOB_CLASS_NAME),
                                            getViewModel()
                                                .getJobClassNames(),
                                            this::$);
    mainTabLayout.add(field, 6);
    return field;
  }

  @Override
  public SchedulerConfigFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }
}
