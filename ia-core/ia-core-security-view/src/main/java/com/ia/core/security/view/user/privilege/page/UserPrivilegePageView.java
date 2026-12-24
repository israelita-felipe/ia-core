package com.ia.core.security.view.user.privilege.page;

import com.ia.core.security.service.model.user.UserPrivilegeDTO;
import com.ia.core.security.view.user.privilege.form.UserPrivilegeFormView;
import com.ia.core.security.view.user.privilege.list.UserPrivilegeListView;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.CollectionPageView;
import com.ia.core.view.components.page.viewModel.ICollectionPageViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de user privilege page.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserPrivilegePageView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class UserPrivilegePageView
  extends CollectionPageView<UserPrivilegeDTO> {

  /**
   * @param viewModel
   */
  public UserPrivilegePageView(ICollectionPageViewModel<UserPrivilegeDTO> viewModel,
                                    ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public IFormView<UserPrivilegeDTO> createFormView(IFormViewModel<UserPrivilegeDTO> formViewModel) {
    return new UserPrivilegeFormView(formViewModel, viewFactory);
  }

  @Override
  public IListView<UserPrivilegeDTO> createListView(IListViewModel<UserPrivilegeDTO> listViewModel) {
    return new UserPrivilegeListView(listViewModel);
  }

  /**
   * Desativa a toolbar de abas: esta página é embutida na aba "Privilégios" de
   * {@link com.ia.core.security.view.user.form.UserFormView} e a jornada já tem
   * a toolbar da página de usuários. As ações ficam na barra simples (A-03).
   *
   * @return {@code false}
   */
  @Override
  protected boolean isTabToolBarEnabled() {
    return false;
  }
}
