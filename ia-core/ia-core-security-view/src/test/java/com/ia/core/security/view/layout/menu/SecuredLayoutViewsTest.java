package com.ia.core.security.view.layout.menu;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.ia.core.security.view.authorization.CoreSecurityViewAuthorizationManager;
import com.ia.core.security.view.components.login.LoginView;
import com.ia.core.security.view.components.login.LoginViewModel;
import com.ia.core.security.view.components.login.LoginViewModelConfig;
import com.ia.core.security.view.layout.SecuredLayoutView;
import com.ia.core.security.view.layout.SecuredLayoutViewModel;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.security.view.user.UserManager;
import com.ia.core.view.components.layout.MainLayoutViewModel;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutViewModel;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.QueryParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes do menu seguro, do layout seguro e da tela de login.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Layout, menu e login")
class SecuredLayoutViewsTest extends SecurityViewTestSupport {

  @Mock
  private CoreSecurityViewAuthorizationManager authorizationManager;

  @Mock
  private AuthenticationDetails authenticationDetails;

  @Mock
  private UserManager userManager;

  private SecuredMenuViewModel menuViewModel;

  @BeforeEach
  void setUpMenu() {
    lenient().when(authorizationManager.check(any(), anyBoolean())).thenReturn(true);
    lenient().when(authenticationDetails.isAuthenticated()).thenReturn(true);
    lenient().when(authenticationDetails.getAuthenticatedUser())
        .thenReturn(UserDTO.builder().userName("Usuario").userCode("u1").build());
    menuViewModel = new SecuredMenuViewModel(authorizationManager, authenticationDetails,
        userManager);
  }

  /**
   * Subclasse concreta do menu seguro para testes.
   */
  private static class TestSecuredMenuView extends SecuredMenuView {

    TestSecuredMenuView(AbstractMenuLayoutViewModel viewModel,
                        com.ia.core.view.components.dialog.factory.ViewFactory viewFactory) {
      super(viewModel, viewFactory);
    }

    @Override
    public Class<? extends Component> getLoginPage() {
      return LoginView.class;
    }
  }

  /**
   * Subclasse concreta do layout seguro para testes.
   */
  private class TestSecuredLayoutView extends SecuredLayoutView {

    TestSecuredLayoutView(MainLayoutViewModel viewModel,
                          com.ia.core.view.components.dialog.factory.ViewFactory viewFactory) {
      super(viewModel, viewFactory);
    }

    @Override
    public Class<? extends Component> getLoginPage() {
      return LoginView.class;
    }

    @Override
    public AuthenticationDetails getAuthenticationDetails() {
      return authenticationDetails;
    }
  }

  /**
   * Subclasse concreta da tela de login para acessar métodos protegidos.
   */
  private static class TestLoginView extends LoginView {

    TestLoginView(LoginViewModel viewModel) {
      super(viewModel,
          com.ia.core.security.view.support.SecurityViewTestSupport.createViewFactory());
    }

    com.vaadin.flow.component.html.H1 titulo(String texto) {
      return createTitulo(texto);
    }
  }

  @Test
  @DisplayName("SecuredMenuView monta usuário, ações e grupo de segurança")
  void securedMenuDeveMontar() {
    when(authorizationManager.check(any(), anyBoolean())).thenReturn(false);
    TestSecuredMenuView view = new TestSecuredMenuView(menuViewModel, viewFactory);
    addToUI(view);

    assertThat(view.getGrupoSeguranca()).isNotNull();
    assertThat(view.createUserInformationLayout()).isNotNull();
    assertThat(view.getPrivilegeTarget()).isEqualTo(
        com.ia.core.security.view.privilege.page.PrivilegePageView.class);
    assertThat(view.getRoleTarget()).isEqualTo(
        com.ia.core.security.view.role.page.RolePageView.class);
    assertThat(view.getUserTarget()).isEqualTo(
        com.ia.core.security.view.user.page.UserPageView.class);
    assertThat(view.createChangePasswordActions(UserDTO.builder().userCode("u1").build()))
        .isNotEmpty();
    assertThat(view.createChangePasswordButton(() -> {
    })).isNotNull();
    assertThat(view.createLogoutButton(() -> {
    })).isNotNull();
    assertThat(view.createUsernameField("Usuario")).isNotNull();
    assertThat(view.getViewModel()).isSameAs(menuViewModel);
    assertThat(menuViewModel.hasAccess(LoginView.class)).isFalse();
    when(authorizationManager.check(any(), anyBoolean())).thenReturn(true);
    assertThat(menuViewModel.hasAccess(LoginView.class)).isTrue();
    assertThat(menuViewModel.getAuthenticatedUser().getUserCode()).isEqualTo("u1");
  }

  @Test
  @DisplayName("abre o diálogo de troca de senha")
  void securedMenuDeveAbrirDialogoDeSenha() {
    when(authorizationManager.check(any(), anyBoolean())).thenReturn(false);
    TestSecuredMenuView view = new TestSecuredMenuView(menuViewModel, viewFactory);
    addToUI(view);

    view.showChangePasswordDialog(UserDTO.builder().userCode("u1").userName("Usuario").build());
  }

  @Test
  @DisplayName("SecuredMenuViewModel altera a senha via UserManager")
  void securedMenuViewModelDeveAlterarSenha() {
    UserDTO user = UserDTO.builder().userCode("u1").build();
    UserManager.UserPasswordChangeSuportDTO change = UserManager.UserPasswordChangeSuportDTO
        .builder().newPassword("a").confirmPassword("a").build();

    menuViewModel.changePassword(user, change);

    org.mockito.Mockito.verify(userManager).changePassword(user, change);
    assertThat(menuViewModel.createChangePasswordViewModel(user)).isNotNull();
  }

  @Test
  @DisplayName("SecuredLayoutView inicializa e faz logout")
  void securedLayoutDeveInicializar() {
    SecuredLayoutViewModel layoutViewModel = new SecuredLayoutViewModel(menuViewModel,
        authenticationDetails);
    TestSecuredLayoutView view = new TestSecuredLayoutView(layoutViewModel, viewFactory);
    addToUI(view);

    assertThat(view.getLoginPage()).isEqualTo(LoginView.class);
    assertThat(view.getLogoutPage()).isEqualTo(LoginView.class);
    assertThat(layoutViewModel.getAuthenticationDetails()).isSameAs(authenticationDetails);
  }

  @Test
  @DisplayName("LoginView renderiza e trata falha de autenticação")
  void loginViewDeveRenderizar() {
    LoginViewModel viewModel = new LoginViewModel(new LoginViewModelConfig(
        authenticationDetails)) {
    };
    TestLoginView view = new TestLoginView(viewModel);
    addToUI(view);

    view.titulo("titulo");
    view.onComponentEvent(new com.vaadin.flow.component.login.AbstractLogin.LoginEvent(
        new com.vaadin.flow.component.login.LoginForm(), false, "", ""));
    view.onComponentEvent(new com.vaadin.flow.component.login.AbstractLogin.LoginEvent(
        new com.vaadin.flow.component.login.LoginForm(), false, "usuario", "senha"));

    assertThat(view.getViewModel()).isSameAs(viewModel);
  }

  @Test
  @DisplayName("LoginViewModel executa login e primeiro usuário")
  void loginViewModelDeveExecutarFluxos() {
    when(authenticationDetails.initializeSecurity()).thenReturn(false);
    LoginViewModel viewModel = new LoginViewModel(new LoginViewModelConfig(
        authenticationDetails)) {
    };
    UserDTO user = UserDTO.builder().userCode("u1").build();
    when(authenticationDetails.getAuthenticatedUser()).thenReturn(user);

    boolean[] sucesso = {false};
    viewModel.login(u -> sucesso[0] = true, () -> {
    });

    assertThat(sucesso[0]).isTrue();
    assertThat(viewModel.isFirstLogin()).isFalse();
  }

  @Test
  @DisplayName("LoginViewModel executa criação do primeiro usuário")
  void loginViewModelDeveCriarPrimeiroUsuario() {
    when(authenticationDetails.initializeSecurity()).thenReturn(true);
    LoginViewModel viewModel = new LoginViewModel(new LoginViewModelConfig(
        authenticationDetails)) {
    };
    when(authenticationDetails.getAuthenticatedUser())
        .thenReturn(UserDTO.builder().userCode("u1").build());

    boolean[] sucesso = {false};
    viewModel.createFirstUser(u -> sucesso[0] = true, () -> {
    });

    assertThat(sucesso[0]).isTrue();
    assertThat(viewModel.isFirstLogin()).isTrue();
  }

  @Test
  @DisplayName("LoginView trata beforeEnter com parâmetro de erro")
  void loginViewDeveTratarErroNoBeforeEnter() {
    LoginViewModel viewModel = new LoginViewModel(new LoginViewModelConfig(
        authenticationDetails)) {
    };
    LoginView view = new LoginView(viewModel, viewFactory);
    BeforeEnterEvent event = mock(BeforeEnterEvent.class);
    Location location = mock(Location.class);
    when(event.getLocation()).thenReturn(location);
    when(location.getQueryParameters())
        .thenReturn(QueryParameters.fromString("error=true"));

    view.beforeEnter(event);

    assertThat(view).isNotNull();
  }

  @Test
  @DisplayName("Layout seguro bloqueia acesso quando o JWT expirou")
  void securedLayoutDeveBloquearJwtExpirado() {
    when(authenticationDetails.getAuthenticatedUser())
        .thenThrow(new io.jsonwebtoken.ExpiredJwtException(null, null, "expirado"));
    SecuredLayoutViewModel layoutViewModel = new SecuredLayoutViewModel(menuViewModel,
        authenticationDetails);

    assertThatThrownBy(() -> new TestSecuredLayoutView(layoutViewModel, viewFactory))
        .isInstanceOf(com.vaadin.flow.router.AccessDeniedException.class);
  }
}
