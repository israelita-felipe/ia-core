package com.ia.core.security.view.role;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.security.view.role.form.RoleFormView;
import com.ia.core.security.view.role.form.RoleFormViewModel;
import com.ia.core.security.view.role.form.RoleFormViewModelConfig;
import com.ia.core.security.view.role.page.RolePageView;
import com.ia.core.security.view.role.page.RolePageViewModel;
import com.ia.core.security.view.role.page.RolePageViewModelConfig;
import com.ia.core.security.view.role.privilege.page.RolePrivilegePageView;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.security.view.user.UserManager;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.properties.IaTabSheet;
import com.ia.core.view.properties.TabSheetLevel;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes da página de papéis e de seus formulários aninhados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RolePageView")
class RolePageViewTest extends SecurityViewTestSupport {

  @Mock
  private RoleManager roleManager;

  @Mock
  private UserManager userManager;

  @Mock
  private PrivilegeManager privilegeManager;

  @Mock
  private CoreSecurityAuthorizationManager authorizationManager;

  @Mock
  private LogOperationManager logOperationManager;

  private RolePageViewModel viewModel;
  private RolePageView view;

  @BeforeEach
  void setUp() {
    lenient().when(roleManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(roleManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    lenient().when(userManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(userManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    lenient().when(privilegeManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(privilegeManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    viewModel = new RolePageViewModel(new RolePageViewModelConfig(roleManager, userManager,
        privilegeManager, logOperationManager));
    view = new RolePageView(viewModel, viewFactory);
    addToUI(view);
  }

  @Test
  @DisplayName("constrói a página e abre o editor de um novo papel")
  void deveConstruirPaginaECriarNovo() {
    assertThat(view.getListView()).isNotNull();
    assertThat(view.getSearch()).isNotNull();

    RoleDTO novo = (RoleDTO) view.createAction();

    assertThat(novo).isNotNull();
    assertThat(viewModel.getType()).isEqualTo(RoleDTO.class);
  }

  @Test
  @DisplayName("constrói o formulário de papel com a página de privilégios")
  void deveConstruirFormulario() {
    RoleFormViewModel formViewModel = new RoleFormViewModel(
        new RoleFormViewModelConfig(false, userManager, privilegeManager));
    formViewModel.setModel(RoleDTO.builder().name("papel").build());

    RoleFormView formView = new RoleFormView(formViewModel, viewFactory);
    addToUI(formView);

    assertThat(formView.getViewModel()).isSameAs(formViewModel);
    assertThat(formViewModel.getRolePrivileges()).isNotNull();

    RolePrivilegePageView privilegePage = formView.createPrivilegesField("privilégios", "ajuda",
        formViewModel.getRolePrivilegePageViewModel());
    assertThat(privilegePage).isNotNull();
  }

  @Test
  @DisplayName("formulário de papel tem uma única TabSheet, com identificação primeiro")
  void formularioDeveTerAbasConformes() {
    RoleFormView formView = novoFormulario();

    var sheets = descendantsOf(formView, TabSheet.class);

    assertThat(sheets).hasSize(1);
    IaTabSheet sheet = (IaTabSheet) sheets.get(0);
    assertThat(sheet.getLevel()).isEqualTo(TabSheetLevel.CONTAINER);
    assertThat(sheet.getTabCount()).isEqualTo(3);
    assertThat(sheet.getSelectedKey()).contains("role");
  }

  @Test
  @DisplayName("aba de privilégios carrega sob demanda e sem toolbar aninhada")
  void abaDePrivilegiosDeveSerLazyESemToolbar() {
    RoleFormView formView = novoFormulario();
    IaTabSheet sheet = (IaTabSheet) descendantsOf(formView, TabSheet.class).get(0);
    assertThat(descendantsOf(formView, RolePrivilegePageView.class)).isEmpty();

    sheet.setSelectedTab(sheet.getTabAt(1));
    Component privilegesTab = sheet.getComponent(sheet.getTabAt(1));

    assertThat(descendantsOf(privilegesTab, RolePrivilegePageView.class))
        .hasSize(1);
    assertThat(descendantsOf(privilegesTab, TabSheet.class)).isEmpty();
    assertThat(descendantsOf(privilegesTab, HorizontalLayout.class))
        .anyMatch(bar -> bar.getClassNames()
            .contains(PageView.INLINE_ACTION_BAR_CSS_CLASS));
  }

  /**
   * Cria o formulário de papel com o modelo mínimo.
   *
   * @return formulário adicionado à UI
   */
  private RoleFormView novoFormulario() {
    RoleFormViewModel formViewModel = new RoleFormViewModel(
        new RoleFormViewModelConfig(false, userManager, privilegeManager));
    formViewModel.setModel(RoleDTO.builder().name("papel").build());
    RoleFormView formView = new RoleFormView(formViewModel, viewFactory);
    addToUI(formView);
    return formView;
  }

  @Test
  @DisplayName("edita um papel selecionado")
  void deveEditarPapel() {
    RoleDTO papel = RoleDTO.builder().name("papel").build();

    view.editAction(papel);

    assertThat(view.getViewModel().getType()).isEqualTo(RoleDTO.class);
    assertThat(view.getViewModel().getSelected()).isNotNull();
  }

  @Test
  @DisplayName("RoleManager delega a busca de papéis do usuário")
  void roleManagerDeveBuscarPapeisDoUsuario() {
    com.ia.core.security.service.model.role.RoleUseCase useCase =
        org.mockito.Mockito.mock(com.ia.core.security.service.model.role.RoleUseCase.class);
    RoleManager manager = new RoleManager(new RoleManagerConfig(useCase, authorizationManager));
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(useCase.findAllUserRoles(request)).thenReturn(Page.empty());

    assertThat(manager.findAllUserRoles(request)).isEmpty();
    assertThat(manager.findAllUserRoles(null)).isEmpty();
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getFunctionalityTypeName()).isNotNull();
  }

  @Test
  @DisplayName("RoleUseCaseFeignAdapter delega ao cliente")
  void roleAdapterDeveDelegarAoCliente() {
    RoleClient client = org.mockito.Mockito.mock(RoleClient.class);
    RoleUseCaseFeignAdapter adapter = new RoleUseCaseFeignAdapter(client);
    RoleDTO dto = RoleDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(client.save(dto)).thenReturn(dto);
    when(client.find(1L)).thenReturn(dto);
    when(client.count(request)).thenReturn(2);
    when(client.findAll(request)).thenReturn(Page.empty());

    assertThat(adapter.save(dto)).isSameAs(dto);
    assertThat(adapter.find(1L)).isSameAs(dto);
    assertThat(adapter.count(request)).isEqualTo(2);
    assertThat(adapter.findAll(request)).isEmpty();
    adapter.delete(1L);
    verify(client).delete(1L);
  }
}
