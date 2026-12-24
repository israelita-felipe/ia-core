package com.ia.core.security.view.user;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordChangeDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.role.RoleManager;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.security.view.user.form.UserFormView;
import com.ia.core.security.view.user.form.UserFormViewModel;
import com.ia.core.security.view.user.form.UserFormViewModelConfig;
import com.ia.core.security.view.user.form.UserPasswordChangeFormView;
import com.ia.core.security.view.user.page.UserPageView;
import com.ia.core.security.view.user.page.UserPageViewModel;
import com.ia.core.security.view.user.page.UserPageViewModelConfig;
import com.ia.core.security.view.user.privilege.page.UserPrivilegePageView;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.properties.IaTabSheet;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes da página de usuários e dos formulários de usuário.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserPageView")
class UserPageViewTest extends SecurityViewTestSupport {

  @Mock
  private AuthenticationDetails authenticationDetails;

  @Mock
  private UserManager userManager;

  @Mock
  private PrivilegeManager privilegeManager;

  @Mock
  private RoleManager roleManager;

  @Mock
  private LogOperationManager logOperationManager;

  @BeforeEach
  void setUpMocks() {
    lenient().when(userManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(userManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    lenient().when(roleManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(roleManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    lenient().when(roleManager.findAllUserRoles(any())).thenReturn(Page.empty());
    lenient().when(privilegeManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(privilegeManager.count(any(SearchRequestDTO.class))).thenReturn(0);
  }

  @Test
  @DisplayName("constrói a página e o editor de usuário")
  void deveConstruirPaginaECriarUsuario() {
    UserPageViewModel viewModel = new UserPageViewModel(
        new UserPageViewModelConfig(authenticationDetails, userManager, privilegeManager,
            roleManager, logOperationManager));
    UserPageView view = new UserPageView(viewModel, viewFactory);
    addToUI(view);

    Object novo = view.createAction();

    assertThat(novo).isInstanceOf(UserDTO.class);
    assertThat(viewModel.getType()).isEqualTo(UserDTO.class);
    assertThat(view.isAuditonVisible()).isTrue();
  }

  @Test
  @DisplayName("constrói o formulário de usuário com as abas de privilégios e papéis")
  void deveConstruirFormulario() {
    UserFormViewModel formViewModel = new UserFormViewModel(
        new UserFormViewModelConfig(false, privilegeManager, roleManager));
    formViewModel.setModel(UserDTO.builder().userName("usuario").build());

    UserFormView formView = new UserFormView(formViewModel, viewFactory);
    addToUI(formView);

    assertThat(formViewModel.getUserPrivileges()).isNotNull();
    UserPrivilegePageView privilegePage = formView.createPrivilegesField("privilégios",
        "ajuda", formViewModel.getUserPrivilegePageViewModel());
    assertThat(privilegePage).isNotNull();
    assertThat(formView.createRolesField("papéis", role -> role.toString(),
        formViewModel.getConfig().getUserRoleManager())).isNotNull();
  }

  @Test
  @DisplayName("formulário de usuário tem uma única TabSheet, com identificação primeiro")
  void formularioDeveTerAbasConformes() {
    UserFormView formView = novoFormulario();

    var sheets = descendantsOf(formView, TabSheet.class);

    assertThat(sheets).hasSize(1);
    IaTabSheet sheet = (IaTabSheet) sheets.get(0);
    assertThat(sheet.getTabCount()).isEqualTo(3);
    assertThat(sheet.getSelectedKey()).contains("user");
    // coleções em ordem alfabética: papéis antes de privilégios
    sheet.setSelectedTab(sheet.getTabAt(1));
    assertThat(sheet.getSelectedKey()).contains("roles");
    sheet.setSelectedTab(sheet.getTabAt(2));
    assertThat(sheet.getSelectedKey()).contains("privileges");
  }

  @Test
  @DisplayName("aba de privilégios carrega sob demanda e sem toolbar aninhada")
  void abaDePrivilegiosDeveSerLazyESemToolbar() {
    UserFormView formView = novoFormulario();
    IaTabSheet sheet = (IaTabSheet) descendantsOf(formView, TabSheet.class).get(0);
    assertThat(descendantsOf(formView, UserPrivilegePageView.class)).isEmpty();

    sheet.setSelectedTab(sheet.getTabAt(2));
    Component privilegesTab = sheet.getComponent(sheet.getTabAt(2));

    assertThat(descendantsOf(privilegesTab, UserPrivilegePageView.class))
        .hasSize(1);
    assertThat(descendantsOf(privilegesTab, TabSheet.class)).isEmpty();
    assertThat(descendantsOf(privilegesTab, HorizontalLayout.class))
        .anyMatch(bar -> bar.getClassNames()
            .contains(PageView.INLINE_ACTION_BAR_CSS_CLASS));
  }

  /**
   * Cria o formulário de usuário com o modelo mínimo.
   *
   * @return formulário adicionado à UI
   */
  private UserFormView novoFormulario() {
    UserFormViewModel formViewModel = new UserFormViewModel(
        new UserFormViewModelConfig(false, privilegeManager, roleManager));
    formViewModel.setModel(UserDTO.builder().userName("usuario").build());
    UserFormView formView = new UserFormView(formViewModel, viewFactory);
    addToUI(formView);
    return formView;
  }

  @Test
  @DisplayName("edita, audita e reseta a senha do usuário")
  void deveExecutarAcoesDaPagina() {
    when(authenticationDetails.getAuthenticatedUser())
        .thenReturn(UserDTO.builder().userCode("admin").build());
    UserPageViewModel viewModel = new UserPageViewModel(
        new UserPageViewModelConfig(authenticationDetails, userManager, privilegeManager,
            roleManager, logOperationManager));
    UserPageView view = new UserPageView(viewModel, viewFactory);
    addToUI(view);
    UserDTO usuario = UserDTO.builder().userCode("u1").userName("Usuario").build();

    view.editAction(usuario);
    assertThat(viewModel.getSelected()).isNotNull();

    view.viewAudit(usuario);
    view.getListView().select(usuario);
    view.createResetPasswordAction().getAction().run();
    org.mockito.ArgumentCaptor<Runnable> captor =
        org.mockito.ArgumentCaptor.forClass(Runnable.class);
    verify(viewFactory.confirm()).show(captor.capture(), any(), any());
    captor.getValue().run();

    assertThat(view.createDefaultPageActions()).isNotEmpty();
    assertThat(view.getViewModel()).isSameAs(viewModel);
    view.afterViewAudit(usuario);
    view.beforeViewAudit(usuario);
    verify(userManager).resetPassword(any(), any());
  }

  @Test
  @DisplayName("constrói o formulário de troca de senha")
  void deveConstruirTrocaDeSenha() {
    UserFormViewModel formViewModel = new UserFormViewModel(
        new UserFormViewModelConfig(false, privilegeManager, roleManager));
    UserManager.UserPasswordChangeSuportDTO senha = UserManager.UserPasswordChangeSuportDTO
        .builder().oldPassword("a").newPassword("b").confirmPassword("b").build();
    com.ia.core.view.components.form.viewModel.FormViewModel<UserManager.UserPasswordChangeSuportDTO> vm =
        new com.ia.core.view.components.form.viewModel.FormViewModel<>(
            new com.ia.core.view.components.form.viewModel.FormViewModelConfig<>(false)) {
        };
    vm.setModel(senha);

    UserPasswordChangeFormView view = new UserPasswordChangeFormView(vm, viewFactory);
    addToUI(view);

    assertThat(view.createNewPasswordField("nova", "ajuda")).isNotNull();
    assertThat(view.createConfirmPasswordField("confirma", "ajuda")).isNotNull();
    assertThat(view.createCurrentPasswordField("atual", "ajuda")).isNotNull();
  }

  @Test
  @DisplayName("UserManager altera e reseta senhas")
  void userManagerDeveAlterarSenha() {
    com.ia.core.security.service.model.user.UserUseCase useCase =
        org.mockito.Mockito.mock(com.ia.core.security.service.model.user.UserUseCase.class);
    com.ia.core.security.service.model.user.UserPasswordEncoder passwordEncoder =
        org.mockito.Mockito.mock(com.ia.core.security.service.model.user.UserPasswordEncoder.class);
    when(passwordEncoder.encode(any())).thenReturn("senha-codificada");
    UserManagerConfig config = new UserManagerConfig(useCase,
        org.mockito.Mockito.mock(CoreSecurityAuthorizationManager.class),
        passwordEncoder);
    UserManager manager = new UserManager(config);
    UserDTO user = UserDTO.builder().userCode("u1").build();
    UserManager.UserPasswordChangeSuportDTO change = UserManager.UserPasswordChangeSuportDTO
        .builder().oldPassword("velha").newPassword("nova").confirmPassword("nova").build();

    manager.changePassword(user, change);

    assertThat(change.getUserCode()).isEqualTo("u1");
    verify(useCase).changePassword(change);

    UserDTO requester = UserDTO.builder().userCode("u2").build();
    manager.resetPassword(user, requester);
    verify(useCase).resetPassword(any());
    assertThat(manager.getFunctionalityTypeName()).isEqualTo(UserTranslator.USER);
    assertThat(manager.getUseCase()).isSameAs(useCase);
  }

  @Test
  @DisplayName("UserManager rejeita senha nova diferente da confirmação")
  void userManagerDeveRejeitarSenhaDiferente() {
    com.ia.core.security.service.model.user.UserUseCase useCase =
        org.mockito.Mockito.mock(com.ia.core.security.service.model.user.UserUseCase.class);
    UserManagerConfig config = new UserManagerConfig(useCase,
        org.mockito.Mockito.mock(CoreSecurityAuthorizationManager.class),
        org.mockito.Mockito.mock(com.ia.core.security.service.model.user.UserPasswordEncoder.class));
    UserManager manager = new UserManager(config);
    UserDTO user = UserDTO.builder().userCode("u1").build();
    UserManager.UserPasswordChangeSuportDTO change = UserManager.UserPasswordChangeSuportDTO
        .builder().oldPassword("velha").newPassword("nova").confirmPassword("outra").build();

    assertThatThrownBy(() -> manager.changePassword(user, change))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("UserUseCaseFeignAdapter delega ao cliente")
  void userAdapterDeveDelegar() {
    UserClient client = org.mockito.Mockito.mock(UserClient.class);
    UserUseCaseFeignAdapter adapter = new UserUseCaseFeignAdapter(client);
    UserDTO dto = UserDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(client.save(dto)).thenReturn(dto);
    when(client.find(1L)).thenReturn(dto);
    when(client.count(request)).thenReturn(4);
    when(client.findAll(request)).thenReturn(Page.empty());

    assertThat(adapter.save(dto)).isSameAs(dto);
    assertThat(adapter.find(1L)).isSameAs(dto);
    assertThat(adapter.count(request)).isEqualTo(4);
    assertThat(adapter.findAll(request)).isEmpty();
    adapter.delete(1L);
    verify(client).delete(1L);
  }

  @Test
  @DisplayName("UserRoleManager usa o cliente de coleção")
  void userRoleManagerDeveUsarCliente() {
    when(roleManager.findAllUserRoles(any())).thenReturn(Page.empty());
    UserRoleManager manager = new UserRoleManager(new UserRoleManagerConfig(roleManager));

    assertThat(manager.findAll(SearchRequestDTO.builder().build())).isEmpty();
    assertThat(manager.count(SearchRequestDTO.builder().build())).isZero();
    assertThat(manager.getConfig()).isNotNull();
  }

  @Test
  @DisplayName("UserPasswordChangeSuportDTO copia a si mesmo")
  void suportDtoDeveCopiar() {
    UserManager.UserPasswordChangeSuportDTO dto = UserManager.UserPasswordChangeSuportDTO
        .builder().newPassword("x").confirmPassword("x").build();

    UserManager.UserPasswordChangeSuportDTO copia = dto.copy();

    assertThat(copia.getNewPassword()).isEqualTo("x");
    assertThat(copia).isNotSameAs(dto);
  }
}
