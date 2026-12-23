package com.ia.core.quartz.view.quartz.form;

import com.ia.core.model.TSID;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerDTO;
import com.ia.core.quartz.view.periodicidade.form.PeriodicidadeFormViewModel;
import com.ia.core.quartz.view.periodicidade.form.PeriodicidadeFormViewModelConfig;
import com.ia.core.quartz.view.quartz.triggers.page.SchedulerConfigTriggerCollectionPageViewModel;
import com.ia.core.quartz.view.quartz.triggers.page.SchedulerConfigTriggerCollectionPageViewModelConfig;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.manager.collection.DefaultCollectionBaseManager;
import com.ia.core.view.utils.ManagerFactory;
import lombok.Getter;

import java.util.Collection;


/**
 * Model de dados para a view de scheduler config form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SchedulerConfigFormViewModel
 * dentro do sistema.
 *
 * @since 1.0
 */

public class SchedulerConfigFormViewModel
  extends FormViewModel<SchedulerConfigDTO> {
  @Getter
  private PeriodicidadeFormViewModel periodicidadeFormViewModel;
  @Getter
  private SchedulerConfigTriggerCollectionPageViewModel schedulerConfigTriggerCollectionPageViewModel;

  public SchedulerConfigFormViewModel(SchedulerConfigFormViewModelConfig config) {
    super(config);
    createPeriodicidadeFormViewModel(config);
    createSchedulerConfigTriggerCollectionPageViewModel(config);
  }

  /**
   * @param config
   */
  public void createSchedulerConfigTriggerCollectionPageViewModel(SchedulerConfigFormViewModelConfig config) {
    schedulerConfigTriggerCollectionPageViewModel = new SchedulerConfigTriggerCollectionPageViewModel(new SchedulerConfigTriggerCollectionPageViewModelConfig(createSchedulerConfigTriggerService(config)));
  }

  /**
   * @param config
   * @return
   */
  private DefaultCollectionBaseManager<SchedulerConfigTriggerDTO> createSchedulerConfigTriggerService(SchedulerConfigFormViewModelConfig config) {
    return ManagerFactory
        .createManagerFromCollection(this::getTriggers, trigger -> TSID
            .from(trigger.getTriggerName()).toLong());
  }

  private Collection<SchedulerConfigTriggerDTO> getTriggers() {
    return getModel().getTriggers();
  }

  @Override
  public void setModel(SchedulerConfigDTO model) {
    super.setModel(model);
    if (model != null) {
      if (this.periodicidadeFormViewModel != null) {
        this.periodicidadeFormViewModel.setModel(model.getPeriodicidade());
      }
    }
  }

  @Override
  public void setReadOnly(boolean value) {
    super.setReadOnly(value);
    if (periodicidadeFormViewModel != null) {
      this.periodicidadeFormViewModel.setReadOnly(value);
    }
    if (this.schedulerConfigTriggerCollectionPageViewModel != null) {
      this.schedulerConfigTriggerCollectionPageViewModel.setReadOnly(true);
    }
  }

  /**
   * @param readOnly
   */
  protected void createPeriodicidadeFormViewModel(SchedulerConfigFormViewModelConfig config) {
    this.periodicidadeFormViewModel = new PeriodicidadeFormViewModel(new PeriodicidadeFormViewModelConfig(config
        .isReadOnly(), config.getSchedulerService()));
  }

  /**
   * @return nomes das classes de job disponíveis
   */
  public Collection<String> getJobClassNames() {
    return getConfig().getSchedulerService().getAvaliableJobClasses()
        .keySet();
  }

  @Override
  public SchedulerConfigFormViewModelConfig getConfig() {
    return super.getConfig().cast();
  }
}
