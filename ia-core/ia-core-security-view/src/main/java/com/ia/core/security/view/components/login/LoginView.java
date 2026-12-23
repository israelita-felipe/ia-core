package com.ia.core.security.view.components.login;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.login.LoginTranslator;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.IFormView;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.AbstractLogin;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.login.LoginI18n.ErrorMessage;
import com.vaadin.flow.component.login.LoginI18n.Form;
import com.vaadin.flow.component.login.LoginI18n.Header;
import com.vaadin.flow.dom.Style.AlignItems;
import com.vaadin.flow.dom.Style.Display;
import com.vaadin.flow.dom.Style.JustifyContent;
import com.vaadin.flow.dom.Style.TextAlign;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.vaadin.flow.component.notification.Notification;
/**
 * View para exibição e manipulação de login.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a LoginView
 * dentro do sistema.
 *
 * @since 1.0
 */

public class LoginView
  extends FormView<AuthenticationRequest>
  implements IFormView<AuthenticationRequest>, BeforeEnterObserver,
  ComponentEventListener<AbstractLogin.LoginEvent> {

  public static final String ROUTE = "login";

  private LoginForm login;

  public LoginView(LoginViewModel viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
    addClassName("login-view");
    setSizeFull();
    getStyle().setAlignItems(AlignItems.CENTER);
    getStyle().setJustifyContent(JustifyContent.CENTER);
    getStyle().setDisplay(Display.FLEX);
    getViewModel().setModel(AuthenticationRequest.builder().build());
    bindForm();
  }

  @Override
  public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
    if (beforeEnterEvent.getLocation().getQueryParameters().getParameters()
        .containsKey("error")) {
      onFail();
    }
  }

  /**
   * @param cast
   */
  private void bindForm() {
    createLoginForm(getLoginI18n());
  }

  @Override
  protected FormLayout createFormLayout() {
    FormLayout formLayout = super.createFormLayout();
    formLayout.getStyle().setDisplay(Display.FLEX);
    formLayout.getStyle().setAlignItems(AlignItems.CENTER);
    formLayout.getStyle().setJustifyContent(JustifyContent.CENTER);
    return formLayout;
  }

  /**
   * Cria login formulário.
   *
   * @param loginI18n parâmetro loginI18n
   * @return login formulário criado
   */
  protected LoginForm createLoginForm(LoginI18n loginI18n) {
    this.login = new LoginForm();
    this.login.setI18n(loginI18n);
    this.login.getStyle().setDisplay(Display.FLEX);
    this.login.getStyle().setAlignItems(AlignItems.CENTER);
    this.login.getStyle().setJustifyContent(JustifyContent.CENTER);
    this.login.addLoginListener(this);
    this.login.setForgotPasswordButtonVisible(false);
    add(this.login, 6);
    return this.login;
  }

  /**
   * Cria o título da tela de login.
   *
   * @param titulo texto do título
   * @return título criado
   */
  protected H1 createTitulo(String titulo) {
    H1 component = new H1(titulo);
    component.getStyle().setTextAlign(TextAlign.CENTER);
    add(component, 1);
    return component;
  }

    private LoginI18n getLoginI18n() {
      LoginI18n loginI18n = LoginI18n.createDefault();
      if (getViewModel().isFirstLogin()) {
        loginI18n
            .setAdditionalInformation($(LoginTranslator.FIRST_LOGIN_ADDITIONAL_INFORMATION));
      } else {
        loginI18n
            .setAdditionalInformation($(LoginTranslator.ADDITIONAL_INFORMATION));
      }
    ErrorMessage errorMessage = new ErrorMessage();
    errorMessage.setMessage($(LoginTranslator.ERROR_MESSAGE));
    errorMessage.setPassword($(LoginTranslator.ERROR_WRONG_PASSWORD));
    errorMessage.setUsername($(LoginTranslator.ERROR_WRONG_USERNAME));
    errorMessage.setTitle($(LoginTranslator.ERROR_TITLE));
    loginI18n.setErrorMessage(errorMessage);
    Header header = new Header();
    header.setTitle($(LoginTranslator.HEADER_TITLE));
    header.setDescription($(LoginTranslator.HEADER_DESCRIPTION));
    loginI18n.setHeader(header);
    Form form = new Form();
    form.setTitle($(LoginTranslator.FORM_TITLE));
    form.setForgotPassword($(LoginTranslator.FORM_FORGOT_PASSWORD));
    form.setSubmit($(LoginTranslator.FORM_SUBMIT));
    form.setPassword($(LoginTranslator.FORM_PASSWORD));
    form.setUsername($(LoginTranslator.FORM_USERNAME));
    loginI18n.setForm(form);
    return loginI18n;
  }

  @Override
  public LoginViewModel getViewModel() {
    return (LoginViewModel) super.getViewModel();
  }

  @Override
  public void onComponentEvent(AbstractLogin.LoginEvent loginEvent) {
    LoginViewModel viewModel = getViewModel();
    AuthenticationRequest model = viewModel.getModel();
    model.setCodUsuario(loginEvent.getUsername());
    model.setSenha(loginEvent.getPassword());

    // Validação local de campos obrigatórios antes de enviar ao servidor
    if (!validateFields(model)) {
      return;
    }

    if (viewModel.isFirstLogin()) {
      viewModel.createFirstUser(this::onSuccess, this::onFail);
    } else {
      viewModel.login(this::onSuccess, this::onFail);
    }
  }

  /**
   * Valida os campos obrigatórios do formulário de login.
   *
   * @param model modelo de autenticação
   * @return {@code true} se os campos são válidos, {@code false} caso contrário
   */
  private boolean validateFields(AuthenticationRequest model) {
    boolean valid = true;
    StringBuilder errorMessage = new StringBuilder();

    if (model.getCodUsuario() == null || model.getCodUsuario().trim().isEmpty()) {
      errorMessage.append($(LoginTranslator.VALIDATION.USERNAME_REQUIRED_SHORT)).append(" ");
      valid = false;
    }
    if (model.getSenha() == null || model.getSenha().trim().isEmpty()) {
      errorMessage.append($(LoginTranslator.VALIDATION.PASSWORD_REQUIRED_SHORT)).append(" ");
      valid = false;
    }

    if (!valid) {
      setError(true);
      Notification.show(
          errorMessage.toString().trim(),
          5000,
          Notification.Position.MIDDLE
      );
    }

    return valid;
  }


  /**
   * Trata a falha de autenticação exibindo erro no formulário.
   */
  protected void onFail() {
    setError(true);
  }


  /**
   * Trata o sucesso da autenticação.
   *
   * @param user usuário autenticado
   */
  protected void onSuccess(UserDTO user) {
    UI.getCurrent().navigate("/");
  }

  /**
   * Define o estado de erro do formulário.
   *
   * @param value {@code true} para exibir erro
   */
  protected void setError(boolean value) {
    this.login.setError(value);
  }
}
