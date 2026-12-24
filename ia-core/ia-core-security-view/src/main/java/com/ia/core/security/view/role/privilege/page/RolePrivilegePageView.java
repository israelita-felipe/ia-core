package com.ia.core.security.view.role.privilege.page;

import com.ia.core.security.service.model.role.RolePrivilegeDTO;
import com.ia.core.security.view.role.privilege.form.RolePrivilegeFormView;
import com.ia.core.security.view.role.privilege.list.RolePrivilegeListView;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.CollectionPageView;
import com.ia.core.view.components.page.viewModel.ICollectionPageViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de role privilege page.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a RolePrivilegePageView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class RolePrivilegePageView
  extends CollectionPageView<RolePrivilegeDTO> {

  /**
   * @param viewModel
   */
  public RolePrivilegePageView(ICollectionPageViewModel<RolePrivilegeDTO> viewModel,
                                    ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public IFormView<RolePrivilegeDTO> createFormView(IFormViewModel<RolePrivilegeDTO> formViewModel) {
    return new RolePrivilegeFormView(formViewModel, viewFactory);
  }

  @Override
  public IListView<RolePrivilegeDTO> createListView(IListViewModel<RolePrivilegeDTO> listViewModel) {
    return new RolePrivilegeListView(listViewModel);
  }

  /**
   * Desativa a toolbar de abas: esta página é embutida na aba "Privilégios" de
   * {@link com.ia.core.security.view.role.form.RoleFormView} e a jornada já tem
   * a toolbar da página de papéis. As ações ficam na barra simples (A-03).
   *
   * @return {@code false}
   */
  @Override
  protected boolean isTabToolBarEnabled() {
    return false;
  }
}
