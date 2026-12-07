package com.ia.core.quartz.view.quartz.triggers.page;

import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerDTO;
import com.ia.core.quartz.view.quartz.triggers.form.SchedulerConfigTriggerFormView;
import com.ia.core.quartz.view.quartz.triggers.list.SchedulerConfigTriggerListView;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.CollectionPageView;
import com.ia.core.view.components.page.viewModel.ICollectionPageViewModel;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import com.ia.core.view.components.dialog.factory.ViewFactory;


/**
 * View para exibição e manipulação de scheduler config trigger collection page.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SchedulerConfigTriggerCollectionPageView
 * dentro do sistema.
 *
 * @since 1.0
 */

public class SchedulerConfigTriggerCollectionPageView
  extends CollectionPageView<SchedulerConfigTriggerDTO> {

  /**
   * @param viewModel
   */
  public SchedulerConfigTriggerCollectionPageView(ICollectionPageViewModel<SchedulerConfigTriggerDTO> viewModel,
                                    ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public IFormView<SchedulerConfigTriggerDTO> createFormView(IFormViewModel<SchedulerConfigTriggerDTO> formViewModel) {
    return new SchedulerConfigTriggerFormView(formViewModel, viewFactory);
  }

  @Override
  public IListView<SchedulerConfigTriggerDTO> createListView(IListViewModel<SchedulerConfigTriggerDTO> listViewModel) {
    return new SchedulerConfigTriggerListView(listViewModel);
  }

}
