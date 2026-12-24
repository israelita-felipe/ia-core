package com.ia.core.security.view.user.form;

import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserRoleDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.security.view.user.privilege.page.UserPrivilegePageView;
import com.ia.core.security.view.user.privilege.page.UserPrivilegePageViewModel;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.properties.IaTabSheet;
import com.ia.core.view.utils.DataProviderFactory;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;

/**
 * View de formulário de usuário
 *
 * @author Israel Araújo
 */
public class UserFormView
  extends FormView<UserDTO> {
  /** Serial UUID */
  private static final long serialVersionUID = 650617024016045875L;
  /** Chave da aba de identificação */
  static final String IDENTIFICATION_TAB = "user";
  /** Chave da aba da coleção de papéis */
  static final String ROLES_TAB = "roles";
  /** Chave da aba da coleção de privilégios */
  static final String PRIVILEGES_TAB = "privileges";

  /**
   * Tab principal
   */
  private IaTabSheet tabSheet;

  /**
   * @param viewModel View Model
   */
  public UserFormView(IFormViewModel<UserDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link Checkbox}
   */
  public Checkbox createAccountNotExpiredField(FormLayout layout, String label, String help) {
    Checkbox field = createCheckBoxField(label, help);
    layout.add(field, 3);
    return field;
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link Checkbox}
   */
  public Checkbox createAccountNotLockedField(FormLayout layout, String label, String help) {
    Checkbox field = createCheckBoxField(label, help);
    layout.add(field, 3);
    return field;
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link Checkbox}
   */
  public Checkbox createCredentialsNotExpiredField(FormLayout layout,
                                                   String label,
                                                   String help) {
    Checkbox field = createCheckBoxField(label, help);
    layout.add(field, 3);
    return field;
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link Checkbox}
   */
  public Checkbox createEnabledField(FormLayout layout, String label, String help) {
    Checkbox field = createCheckBoxField(label, help);
    layout.add(field, 3);
    return field;
  }

  @Override
  public void createLayout() {
    super.createLayout();
    this.tabSheet = createTabSheet();

    FormLayout identification = createFormLayout();
    bind("userCode", createUserCodeField(identification, $(UserTranslator.CODIGO),
                                         $(UserTranslator.HELP.CODIGO)));
    bind("userName", createUserNameField(identification, $(UserTranslator.NOME),
                                         $(UserTranslator.HELP.NOME)));
    bind("enabled", createEnabledField(identification, $(UserTranslator.HABILITADO),
                                       $(UserTranslator.HELP.HABILITADO)));
    bind("accountNotExpired",
         createAccountNotExpiredField(identification, $(UserTranslator.CONTA_NAO_EXPIRADA),
                                      $(UserTranslator.HELP.CONTA_NAO_EXPIRADA)));
    bind("accountNotLocked",
         createAccountNotLockedField(identification, $(UserTranslator.CONTA_NAO_BLOQUEADA),
                                     $(UserTranslator.HELP.CONTA_NAO_BLOQUEADA)));
    bind("credentialsNotExpired",
         createCredentialsNotExpiredField(identification, $(UserTranslator.CREDENCIAIS_NAO_EXPIRADAS),
                                          $(UserTranslator.HELP.CREDENCIAIS_NAO_EXPIRADAS)));
    tabSheet.addTab(IDENTIFICATION_TAB,
                    createTab(VaadinIcon.USER.create(), $(UserTranslator.USER)),
                    identification);

    createLazyTab(tabSheet, ROLES_TAB, VaadinIcon.DIPLOMA_SCROLL.create(),
                  $(RoleTranslator.ROLE),
                  () -> {
                    CheckboxGroup<UserRoleDTO> field =
                      createRolesField($(RoleTranslator.ROLE), role -> $(role.getName()),
                                       getViewModel().getConfig().getUserRoleManager());
                    bind("roles", field);
                    if (getViewModel().isReadOnly()) {
                      field.setReadOnly(true);
                    }
                    return field;
                  });
    createLazyTab(tabSheet, PRIVILEGES_TAB, VaadinIcon.KEY.create(),
                  $(PrivilegeTranslator.PRIVILEGE),
                  () -> createPrivilegesField($(PrivilegeTranslator.PRIVILEGE),
                                              $(PrivilegeTranslator.HELP.PRIVILEGE),
                                              getViewModel().getUserPrivilegePageViewModel()));
    add(tabSheet, 6);
  }

  /**
   * @param label          Título do campo
   * @param labelGenerator {@link ItemLabelGenerator}
   * @param data           {@link DefaultBaseManager}
   * @return {@link CheckboxGroup}
   */
  public UserPrivilegePageView createPrivilegesField(String label,
                                                     String help,
                                                     UserPrivilegePageViewModel pageViewModel) {
    var field = new UserPrivilegePageView(pageViewModel,
            new ViewFactory(
                new InformationDialogViewFactory(),
                new FrameDialogViewFactory(),
                new ExceptionDialogViewFactory(),
                new ConfirmDialogViewFactory(),
                new HelpDialogViewFactory(),
                new ReportUtils(new FrameDialogViewFactory())));
    field.setLabel(label);
    setHelp(field, help);
    return field;
  }

  /**
   * @param label          Título do campo
   * @param labelGenerator {@link ItemLabelGenerator}
   * @param data           {@link DefaultBaseManager}
   * @return {@link CheckboxGroup}
   */
  public CheckboxGroup<UserRoleDTO> createRolesField(String label,
                                                     ItemLabelGenerator<UserRoleDTO> labelGenerator,
                                                     DefaultBaseManager<UserRoleDTO> data) {
    CheckboxGroup<UserRoleDTO> field = new CheckboxGroup<>();
    field
        .setItems(DataProviderFactory
            .createBaseDataProviderFromManager(data,
                                               UserRoleDTO
                                                   .propertyFilters())
            .withConfigurableFilter());
    field.setItemLabelGenerator(labelGenerator);
    field.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
    return field;
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link TextField}
   */
  public TextField createUserCodeField(FormLayout layout, String label, String help) {
    TextField field = createTextField(label, help);
    layout.add(field, 6);
    return field;
  }

  /**
   * @param layout layout da aba
   * @param label  Título do campo
   * @param help   Ajuda do campo
   * @return {@link TextField}
   */
  public TextField createUserNameField(FormLayout layout, String label, String help) {
    TextField field = createTextField(label, help);
    layout.add(field, 6);
    return field;
  }

  @Override
  public UserFormViewModel getViewModel() {
    return (UserFormViewModel) super.getViewModel();
  }
}
