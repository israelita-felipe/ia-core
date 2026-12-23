package com.ia.core.security.view.config;

import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.authentication.AuthenticationUseCase;
import com.ia.core.security.view.authentication.AuthenticationManager;
import com.ia.core.security.view.authorization.CoreSecurityViewAuthorizationManager;
import com.ia.core.security.view.components.login.LoginView;
import com.ia.core.security.view.login.CustomAccessDeniedError;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteAccessDeniedError;
import com.vaadin.flow.server.auth.AccessCheckDecision;
import com.vaadin.flow.server.auth.AccessCheckResult;
import com.vaadin.flow.server.auth.NavigationContext;
import com.vaadin.flow.spring.security.NavigationAccessControlConfigurer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.Principal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes da configuração de segurança das views.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CoreSecurityViewConfiguration")
class CoreSecurityViewConfigurationTest {

  @Mock
  private CoreSecurityViewAuthorizationManager authorizationManager;

  @Mock
  private NavigationAccessControlConfigurer navigationAccessControlConfigurer;

  @Mock
  private FunctionalityManager functionalityManager;

  @Mock
  private AuthenticationManager authenticationManager;

  @Mock
  private RouteAccessDeniedError accessDeniedError;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private Environment environment;

  /**
   * Configuração concreta usada nos testes.
   */
  private class TestConfiguration extends CoreSecurityViewConfiguration {

    TestConfiguration() {
      super(authorizationManager, navigationAccessControlConfigurer, functionalityManager,
          authenticationManager, accessDeniedError, passwordEncoder, environment);
    }

    String path() {
      return loginPath();
    }

    Class<? extends Component> loginClass() {
      return getLoginClass();
    }

    void jwtProviders() {
      configureJwtSecretProviders();
    }
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("expõe o caminho e a classe de login")
  void deveExporLogin() {
    TestConfiguration configuration = new TestConfiguration();

    assertThat(configuration.path()).isEqualTo("/login**");
    assertThat(configuration.loginClass()).isEqualTo(LoginView.class);
  }

  @Test
  @DisplayName("configura a navegação com o resolvedor de acesso")
  void deveConfigurarNavegacao() {
    when(navigationAccessControlConfigurer.withAnnotatedViewAccessChecker())
        .thenReturn(navigationAccessControlConfigurer);
    when(navigationAccessControlConfigurer.withDecisionResolver(any()))
        .thenReturn(navigationAccessControlConfigurer);
    when(navigationAccessControlConfigurer.withLoginView(any(Class.class)))
        .thenReturn(navigationAccessControlConfigurer);
    TestConfiguration configuration = new TestConfiguration();

    configuration.configure(navigationAccessControlConfigurer);

    verify(navigationAccessControlConfigurer).withLoginView(LoginView.class);
  }

  @Test
  @DisplayName("cria os beans estáticos de autenticação, funcionalidade e senha")
  void deveCriarBeans() {
    AuthenticationUseCase useCase = mock(AuthenticationUseCase.class);
    assertThat(CoreSecurityViewConfiguration.authenticationService(useCase)).isNotNull();
    assertThat(CoreSecurityViewConfiguration.accessDeniedError())
        .isInstanceOf(CustomAccessDeniedError.class);
    assertThat(CoreSecurityViewConfiguration.passwordEncoder()).isNotNull();

    PrivilegeManager privilegeManager = mock(PrivilegeManager.class);
    FunctionalityMapper mapper = mock(FunctionalityMapper.class);
    assertThat(CoreSecurityViewConfiguration.functionalityManager(privilegeManager,
        List.<HasFunctionality>of(), mapper)).isNotNull();
  }

  @Test
  @DisplayName("o gerenciador de autorização de view resolve os papéis correntes")
  void deveResolverPapeisCorrentes() {
    CoreSecurityViewAuthorizationManager manager =
        CoreSecurityViewConfiguration.viewAuthorizationManager();

    assertThat(manager.getCurrentRoles().roles()).isEmpty();

    SecurityContextHolder.getContext().setAuthentication(
        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            "outro", null, List.of()));
    assertThat(manager.getCurrentRoles().roles()).isEmpty();

    UserDTO user = UserDTO.builder().userName("Usuario").build();
    SecurityContextHolder.getContext().setAuthentication(
        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            user, null, List.of()));
    assertThat(manager.getCurrentRoles().roles()).isEmpty();
  }

  @Test
  @DisplayName("adiciona o provedor de segredo JWT do ambiente Spring")
  void deveAdicionarProvedorDeSegredo() throws Exception {
    when(environment.getProperty(anyString())).thenReturn("segredo");
    TestConfiguration configuration = new TestConfiguration();

    configuration.jwtProviders();

    var chainField = com.ia.core.security.service.model.authentication.JwtUtil.class
        .getDeclaredField("secretProviderChain");
    chainField.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<com.ia.core.security.service.model.authentication.JwtUtil.SecretProvider> chain =
        (List<com.ia.core.security.service.model.authentication.JwtUtil.SecretProvider>) chainField
            .get(null);
    assertThat(chain.get(chain.size() - 1).getSecret()).isEqualTo("segredo");
    verify(environment).getProperty(anyString());
  }

  @Test
  @DisplayName("ViewAcessDecisionResolver permite tratamento de erro e nega acesso")
  void resolverDeveDecidir() {
    ViewAcessDecisionResolver resolver = new ViewAcessDecisionResolver(authorizationManager);
    NavigationContext context = mock(NavigationContext.class);
    when(context.isErrorHandling()).thenReturn(true);

    AccessCheckResult resultadoErro = resolver.resolve(List.of(), context);
    assertThat(resultadoErro.decision()).isEqualTo(AccessCheckDecision.ALLOW);

    when(context.isErrorHandling()).thenReturn(false);
    when(context.getNavigationTarget()).thenReturn((Class) LoginView.class);
    when(context.getPrincipal()).thenReturn(mock(Principal.class));
    when(authorizationManager.check(any(), anyBoolean())).thenReturn(true);
    assertThat(resolver.resolve(List.of(), context).decision())
        .isEqualTo(AccessCheckDecision.ALLOW);

    when(authorizationManager.check(any(), anyBoolean())).thenReturn(false);
    assertThat(resolver.resolve(List.of(), context).decision())
        .isEqualTo(AccessCheckDecision.DENY);
  }

  @Test
  @DisplayName("ViewPasswordEncoder codifica e valida senhas")
  void passwordEncoderDeveCodificar() {
    ViewPasswordEncoder encoder = new ViewPasswordEncoder();

    String hash = encoder.encode("senha");

    assertThat(encoder.matches("senha", hash)).isTrue();
    assertThat(encoder.matches("outra", hash)).isFalse();
  }
}
