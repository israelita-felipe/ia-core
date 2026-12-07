package com.ia.core.security.view.log.operation.form;

import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationTranslator;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.textfield.TextField;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * View para exibição e manipulação de log operation form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a LogOperationFormView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class LogOperationFormView
  extends FormView<LogOperationDTO> {

  /**
   * @param viewModel
   */
  public LogOperationFormView(IFormViewModel<LogOperationDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  /**
   * @return {@link LogOperationDetailsFormView}
   */
  protected LogOperationDetailsFormView createDetailsFormField() {
    LogOperationDetailsFormView field = new LogOperationDetailsFormView(getViewModel()
        .getLogOperationDetailsViewModel(), viewFactory);
    add(field, 6);
    return field;

  }

  @Override
  public void createLayout() {
    super.createLayout();
    bind("userName", createUserNameField());
    createDetailsFormField();
  }

  /**
   * @return
   */
  protected TextField createUserNameField() {
    TextField field = createTextField($(LogOperationTranslator.USER_NAME),
                                      $(LogOperationTranslator.HELP.USER_NAME));
    add(field, 6);
    return field;
  }

  @Override
  public LogOperationFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }
}
