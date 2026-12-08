package com.ia.core.security.view.role.form;

import com.ia.core.security.service.model.privilege.PrivilegeTranslator;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleTranslator;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.security.view.role.privilege.page.RolePrivilegePageView;
import com.ia.core.security.view.role.privilege.page.RolePrivilegePageViewModel;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.DataProviderFactory;
import com.ia.core.view.utils.ReportUtils;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextField;

/**
 * Formulário para {@link RoleDTO}
 *
 * @author Israel Araújo
 */
public class RoleFormView
  extends FormView<RoleDTO> {
  /** Serial UID */
  private static final long serialVersionUID = -1605967534164418961L;
  /** Tab principal */
  private TabSheet tabSheet;

  /**
   * @param viewModel View Model do formulário
   */
  public RoleFormView(IFormViewModel<RoleDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public void createLayout() {
    super.createLayout();
    bind("name", createNameField($(RoleTranslator.ROLE),
                                 $(RoleTranslator.HELP.ROLE)));
    add(this.tabSheet = createTabSheet(), 6);
    createPrivilegesField($(PrivilegeTranslator.PRIVILEGE),
                          $(PrivilegeTranslator.HELP.PRIVILEGE),
                          getViewModel().getRolePrivilegePageViewModel());
    bind("users",
         createUsersField($(UserTranslator.USER), UserDTO::toString,
                          getViewModel().getConfig().getUserService()));
  }

  /**
   * @param label Título do campo
   * @param help  Ajuda do campo
   * @return {@link TextField}
   */
  public TextField createNameField(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * @param label          Título do campo
   * @param labelGenerator {@link ItemLabelGenerator}
   * @param data           {@link DefaultBaseManager}
   * @return {@link CheckboxGroup}
   */
  public RolePrivilegePageView createPrivilegesField(String label,
                                                     String help,
                                                     RolePrivilegePageViewModel pageViewModel) {
    var field = new RolePrivilegePageView(pageViewModel,
            new ViewFactory(
                new InformationDialogViewFactory(),
                new FrameDialogViewFactory(),
                new ExceptionDialogViewFactory(),
                new ConfirmDialogViewFactory(),
                new HelpDialogViewFactory(),
                new ReportUtils(new FrameDialogViewFactory())));
    field.setLabel(label);
    setHelp(field, help);
    createTab(tabSheet, VaadinIcon.KEY.create(), label, field);
    return field;
  }

  /**
   * @param label          Título do campo
   * @param labelGenerator Gerador de label dos itens
   * @param data           serviço de dados
   * @return {@link CheckboxGroup}
   */
  public CheckboxGroup<UserDTO> createUsersField(String label,
                                                 ItemLabelGenerator<UserDTO> labelGenerator,
                                                 DefaultBaseManager<UserDTO> data) {

    CheckboxGroup<UserDTO> field = new CheckboxGroup<>();
    field.setItems(DataProviderFactory
        .createBaseDataProviderFromManager(data, UserDTO.propertyFilters())
        .withConfigurableFilter());
    field.setItemLabelGenerator(labelGenerator);
    field.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
    createTab(tabSheet, VaadinIcon.USER.create(), label, field);
    return field;
  }

  @Override
  public RoleFormViewModel getViewModel() {
    return (RoleFormViewModel) super.getViewModel();
  }

}
