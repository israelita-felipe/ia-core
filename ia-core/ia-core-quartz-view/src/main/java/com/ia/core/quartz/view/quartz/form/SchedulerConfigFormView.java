package com.ia.core.quartz.view.quartz.form;

import com.ia.core.quartz.service.model.job.dto.QuartzJobTranslator;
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
import com.vaadin.flow.component.html.H3;


/**
 * View para exibição e manipulação de scheduler config form.
 * <p>
 * Organizada em seções com título (identificação, triggers, periodicidade), sem
 * {@code TabSheet} próprio: a única aba de conteúdo é a de
 * {@link PeriodicidadeFormView}, que agrupa um eixo só (aspectos da
 * periodicidade). A coleção de triggers é uma {@code PageView} embutida com
 * barra de ações simples, sem segunda toolbar (VIW_020 / A-02, A-03).
 *
 * @since 1.0
 */

public class SchedulerConfigFormView
  extends FormView<SchedulerConfigDTO> {

  /**
   * @param viewModel
   */
  public SchedulerConfigFormView(IFormViewModel<SchedulerConfigDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public void createLayout() {
    super.createLayout();
    addSectionTitle($(QuartzJobTranslator.QUARTZ_JOB));
    bind(SchedulerConfigDTO.CAMPOS.JOB_CLASS_NAME,
         createJobClassNameField());
    addSectionTitle($(SchedulerConfigTriggerTranslator.TRIGGERS));
    createTriggersPageView();
    addSectionTitle($(SchedulerConfigTranslator.PERIODICIDADE));
    bind(SchedulerConfigDTO.CAMPOS.PERIODICIDADE,
         createPeriodicidadeField(getViewModel()
             .getPeriodicidadeFormViewModel()));
  }

  /**
   * Adiciona um título de seção ocupando a largura do formulário.
   *
   * @param title título já traduzido
   */
  private void addSectionTitle(String title) {
    add(new H3(title), 6);
  }

  /**
   * Cria a página de triggers do formulário.
   */
  public void createTriggersPageView() {
    add(new SchedulerConfigTriggerCollectionPageView(getViewModel()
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
    add(field, 6);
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
    add(field, 6);
    return field;
  }

  @Override
  public SchedulerConfigFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }
}
