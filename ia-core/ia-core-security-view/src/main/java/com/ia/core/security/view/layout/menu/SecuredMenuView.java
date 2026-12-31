package com.ia.core.security.view.layout.menu;

import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.security.view.privilege.page.PrivilegePageView;
import com.ia.core.security.view.role.page.RolePageView;
import com.ia.core.security.view.user.UserManager.UserPasswordChangeSuportDTO;
import com.ia.core.security.view.user.form.UserPasswordChangeFormView;
import com.ia.core.security.view.user.page.UserPageView;
import com.ia.core.security.view.util.SecurityUtils;
import com.ia.core.view.components.IViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.editor.formEditor.FormEditorView;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutView;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutViewModel;
import com.ia.core.view.components.properties.HasButtonCreator;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * @author Israel Araújo
 */
@Slf4j
public abstract class SecuredMenuView
  extends AbstractMenuLayoutView
  implements HasButtonCreator {

  private VerticalLayout userInformationLayout;
  private VerticalLayout userDetailsLayout;
  private FlexLayout userActionsLayout;
  @Getter
  private SideNav grupoSeguranca;

  /**
   * @param viewModel
   */
  public SecuredMenuView(AbstractMenuLayoutViewModel viewModel, ViewFactory viewFactory) {
      super(viewModel, viewFactory);
  }

  @Override
  protected SideNavItem addItem(SideNav parent, VaadinIcon viewIcon,
                                String viewName,
                                Class<? extends Component> viewClass) {
    if (getViewModel().hasAccess(viewClass)) {
      return super.addItem(parent, viewIcon, viewName, viewClass);
    }
    return null;
  }

  /**
   * Executa add menu item privilege.
   *
   * @param title parâmetro title
   * @return add menu item privilege
   */
  protected SideNavItem addMenuItemPrivilege(String title) {
    return addItem(grupoSeguranca, VaadinIcon.KEY, title,
                   getPrivilegeTarget());
  }

  /**
   * @param grupoSeguranca
   * @return
   */
  protected SideNavItem addMenuItemRole(String title) {
    return addItem(grupoSeguranca, VaadinIcon.DIPLOMA_SCROLL, title,
                   getRoleTarget());
  }

  /**
   * @param grupoSeguranca
   * @return
   */
  protected SideNavItem addMenuItemUser(String title) {
    return addItem(grupoSeguranca, VaadinIcon.USER, title, getUserTarget());
  }

  /**
   * Aplica as regras de segurança aos itens de menu.
   */
  protected void bindMenuSecurity() {
    criarGrupoSeguranca($(UserTranslator.MENU.SECURITY));
    addMenuItemUser($(UserTranslator.USER));
    addMenuItemRole($(RoleTranslator.ROLE));
    addMenuItemPrivilege($(PrivilegeTranslator.PRIVILEGE));
  }

  /**
   * Vincula os dados do usuário autenticado ao menu.
   */
  protected void bindUser() {
    UserDTO user = getViewModel().getAuthenticatedUser();
    if (user == null) {
      // Sessão expirada sem usuário autenticado: redirecionar para login
      UI ui = UI.getCurrent();
      if (ui != null) {
        ui.navigate(getLoginPage());
      }
      return;
    }
    createUserInformationLayout();
    crateUserPicture(user);
    createUsernameField(user.toString());
    createChangePasswordButton(() -> showChangePasswordDialog(user));
    createLogoutButton(() -> SecurityUtils.logout(UI.getCurrent()));
  }

  /**
   * @param user
   */
  private void crateUserPicture(UserDTO user) {
    Avatar avatar = new Avatar(user.getUserName());
    FlexLayout layout = new FlexLayout(avatar);
    layout.setWidthFull();
    layout.setJustifyContentMode(JustifyContentMode.CENTER);
    layout.setAlignItems(Alignment.CENTER);
    avatar.addThemeVariants(AvatarVariant.LUMO_XLARGE);
    this.userDetailsLayout.add(layout);
  }

  /**
   * @return
   */
  protected Collection<IEditorViewModel.EditorAction<UserPasswordChangeSuportDTO>> createChangePasswordActions(UserDTO authenticatedUser) {
    return Arrays
        .asList(createConfirmChangePasswordAction(authenticatedUser));
  }

  /**
   * @return
   */
  protected Component createChangePasswordButton(Runnable action) {
    Button button = createButton($(UserTranslator.ACTION.CHANGE_PASSWORD), null,
                                 VaadinIcon.PASSWORD.create());
    button.addClickListener(onClick -> action.run());
    userActionsLayout.add(button);
    return button;
  }

  /**
   * @return
   */
  private IEditorViewModel.EditorAction<UserPasswordChangeSuportDTO> createConfirmChangePasswordAction(UserDTO authenticatedUser) {
      return IEditorViewModel.EditorAction.<UserPasswordChangeSuportDTO>builder()
        .label($(UserTranslator.ACTION.CONFIRM)).icon(VaadinIcon.PASSWORD)
        .action(userPasswordChange -> {
          confirm(() -> {
            try {
              getViewModel().changePassword(authenticatedUser,
                                            userPasswordChange.copy());
              showSucessMessage($(UserTranslator.MESSAGE.PASSWORD_CHANGED_SUCCESS));
            } catch (Exception e) {
              handleError(e);
            }
          }, $(UserTranslator.ACTION.CHANGE_PASSWORD), $(UserTranslator.MESSAGE.CONFIRM_CHANGE_PASSWORD));
        }).build();
  }

  @Override
  public void createLayout() {
    super.createLayout();
    bindUser();
    bindMenuSecurity();
  }

  /**
   * Cria logout botão.
   *
   * @param action parâmetro action
   * @return logout botão criado
   */
  protected Component createLogoutButton(Runnable action) {
    Button button = createButton($(UserTranslator.ACTION.LOGOUT), null,
                                 VaadinIcon.SIGN_OUT.create());
    button.addClickListener(onClick -> action.run());
    this.userActionsLayout.add(button);
    return button;
  }

  /**
   * @param layout
   */
  protected void createUserActionsLayout(VerticalLayout layout) {
    userActionsLayout = new FlexLayout();
      userActionsLayout.setFlexDirection(FlexLayout.FlexDirection.COLUMN);
    userActionsLayout.setWidthFull();
    layout.add(userActionsLayout);
  }

  /**
   * @param layout
   */
  protected void createUserDetails(VerticalLayout layout) {
    userDetailsLayout = new VerticalLayout();
    layout.add(userDetailsLayout);
  }

  /**
   * @param authenticatedUser
   * @return
   */
  public VerticalLayout createUserInformationLayout() {
    userInformationLayout = new VerticalLayout();
    add(userInformationLayout);
    createUserDetails(userInformationLayout);
    createUserActionsLayout(userInformationLayout);
    return userInformationLayout;
  }

  /**
   * @param authenticatedUser
   * @return
   */
  protected Component createUsernameField(String userName) {
    Span span = new Span(userName);
    span.addClassName("menu-username");
    span.setWidthFull();
    this.userDetailsLayout.add(span);
    return span;
  }

  /**
   * Cria o menu de administração
   *
   * @param seguranca {@link SegurancaServico}
   * @return
   */
  SideNav criarGrupoSeguranca(String titulo) {
    return grupoSeguranca = addGroup(titulo);
  }

  /**
   * @return
   */
  public Class<? extends Component> getPrivilegeTarget() {
    return PrivilegePageView.class;
  }

  /**
   * @return
   */
  public Class<? extends Component> getRoleTarget() {
    return RolePageView.class;
  }

  /**
   * @return
   */
  public Class<? extends Component> getUserTarget() {
    return UserPageView.class;
  }

  @Override
  public SecuredMenuViewModel getViewModel() {
    return (SecuredMenuViewModel) super.getViewModel();
  }

  /**
   * Executa show change password dialog.
   *
   * @param user usuário
   */
  public void showChangePasswordDialog(UserDTO user) {
    FormEditorView<UserPasswordChangeSuportDTO> editorView = new FormEditorView<>(getViewModel()
        .createChangePasswordViewModel(user), getViewFactory()) {

      @Override
      public IFormView<UserPasswordChangeSuportDTO> createContentView(IViewModel<UserPasswordChangeSuportDTO> viewModel) {
          return new UserPasswordChangeFormView(viewModel.cast(), getViewFactory());
      }

      @Override
      public Collection<IEditorViewModel.EditorAction<UserPasswordChangeSuportDTO>> createDefaultEditorActions() {
          Collection<IEditorViewModel.EditorAction<UserPasswordChangeSuportDTO>> actions = new ArrayList<>(SecuredMenuView.this
            .createChangePasswordActions(user));
        actions.addAll(super.createDefaultEditorActions());
        return actions;
      }
    };
    editorView.show();
  }

  public abstract Class<? extends Component> getLoginPage();
}
