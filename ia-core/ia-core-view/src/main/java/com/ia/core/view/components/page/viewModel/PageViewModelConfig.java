package com.ia.core.view.components.page.viewModel;

import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.list.viewModel.ListViewModelConfig;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.properties.AutoCastable;

import java.io.Serializable;


/**
 * Classe de configuração para page view model.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PageViewModelConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public abstract class PageViewModelConfig<D extends Serializable>
  implements AutoCastable {
  private final DefaultBaseManager<D> service;
  private ListViewModelConfig<D> listViewModelConfig;
  private FormViewModelConfig<D> formViewModelConfig;


  public PageViewModelConfig(DefaultBaseManager<D> service) {
    this.service = service;
  }

  public DefaultBaseManager<D> getService() {
    return service;
  }

  public ListViewModelConfig<D> getListViewModelConfig() {
    return listViewModelConfig;
  }

  public FormViewModelConfig<D> getFormViewModelConfig() {
    return formViewModelConfig;
  }

  /**
   * @return
   */
  protected FormViewModelConfig<D> createFormViewModelConfig(boolean readOnly) {
    return this.formViewModelConfig = new FormViewModelConfig<D>(readOnly);
  }

  /**
   * @return
   */
  protected ListViewModelConfig<D> createListViewModelConfig(boolean readOnly) {
    return this.listViewModelConfig = new ListViewModelConfig<D>(readOnly);
  }
}
