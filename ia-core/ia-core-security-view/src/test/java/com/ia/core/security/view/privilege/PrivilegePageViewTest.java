package com.ia.core.security.view.privilege;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.security.view.privilege.page.PrivilegePageView;
import com.ia.core.security.view.privilege.page.PrivilegePageViewModel;
import com.ia.core.security.view.privilege.page.PrivilegePageViewModelConfig;
import com.ia.core.security.view.support.SecurityViewTestSupport;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Testes da página de privilégios.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PrivilegePageView")
class PrivilegePageViewTest extends SecurityViewTestSupport {

  @Mock
  private PrivilegeManager privilegeManager;

  @Mock
  private LogOperationManager logOperationManager;

  @Test
  @DisplayName("constrói a página com lista, filtro e ações")
  void deveConstruirPagina() {
    lenient().when(privilegeManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(privilegeManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    lenient().when(logOperationManager.findAll(any(SearchRequestDTO.class))).thenReturn(Page.empty());
    lenient().when(logOperationManager.count(any(SearchRequestDTO.class))).thenReturn(0);
    PrivilegePageViewModel viewModel = new PrivilegePageViewModel(
        new PrivilegePageViewModelConfig(privilegeManager, logOperationManager));

    PrivilegePageView view = new PrivilegePageView(viewModel, viewFactory);
    addToUI(view);

    assertThat(view.getListView()).isNotNull();
    assertThat(view.getSearch()).isNotNull();
    assertThat(view.isHistoryVisible()).isTrue();
    assertThat(view.getViewModel()).isSameAs(viewModel);

    Object novo = viewModel.create();
    assertThat(novo).isNotNull();
    Object created = view.createEditorView((com.ia.core.view.components.editor.formEditor.viewModel.IFormEditorViewModel<PrivilegeDTO>) novo);
    assertThat(created).isNotNull();

    PrivilegeDTO privilegio = PrivilegeDTO.builder().id(1L).name("Usuario").build();
    view.viewHistory(privilegio);
    assertThat(viewModel.viewHistory(privilegio)).isNotNull();
  }

  @Test
  @DisplayName("PrivilegeManager consulta o cliente por nome, filtros e valores")
  void privilegeManagerDeveConsultarCliente() {
    com.ia.core.security.service.model.privilege.PrivilegeUseCase useCase =
        org.mockito.Mockito.mock(
            com.ia.core.security.service.model.privilege.PrivilegeUseCase.class);
    com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager auth =
        org.mockito.Mockito.mock(
            com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager.class);
    PrivilegeManagerConfig config = new PrivilegeManagerConfig(useCase, auth);
    PrivilegeManager manager = new PrivilegeManager(config);
    when(auth.canRead(any(), any())).thenReturn(true);
    when(useCase.count(any(SearchRequestDTO.class))).thenReturn(1);
    when(useCase.getContextFilters("ctx")).thenReturn(java.util.List.of());
    when(useCase.getContextValues(any(), any())).thenReturn(Page.empty());

    assertThat(manager.existsByName("Usuario")).isTrue();
    assertThat(manager.getContextFilters("ctx")).isEmpty();
    assertThat(manager.getContextValues("ctx", SearchRequestDTO.builder().build())).isEmpty();
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getFunctionalityTypeName()).isNotNull();
    assertThat(config.getUseCase()).isSameAs(useCase);
    assertThat(config.getAuthorizationManager()).isSameAs(auth);
  }

  @Test
  @DisplayName("PrivilegeUseCaseFeignAdapter delega ao cliente")
  void privilegeAdapterDeveDelegar() {
    PrivilegeClient client = org.mockito.Mockito.mock(PrivilegeClient.class);
    PrivilegeUseCaseFeignAdapter adapter = new PrivilegeUseCaseFeignAdapter(client);
    PrivilegeDTO dto = PrivilegeDTO.builder().build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(client.save(dto)).thenReturn(dto);
    when(client.find(1L)).thenReturn(dto);
    when(client.count(request)).thenReturn(3);
    when(client.findAll(request)).thenReturn(Page.empty());

    assertThat(adapter.save(dto)).isSameAs(dto);
    assertThat(adapter.find(1L)).isSameAs(dto);
    assertThat(adapter.count(request)).isEqualTo(3);
    assertThat(adapter.findAll(request)).isEmpty();
    adapter.delete(1L);
    org.mockito.Mockito.verify(client).delete(1L);
  }

  @Test
  @DisplayName("FilterRequestDTOJsonConverter converte entre DTO e JSON")
  void converterDeveConverter() {
    com.ia.core.security.view.privilege.converter.FilterRequestDTOJsonConverter converter =
        new com.ia.core.security.view.privilege.converter.FilterRequestDTOJsonConverter();
    com.ia.core.service.dto.filter.FilterRequestDTO filter =
        com.ia.core.service.dto.filter.FilterRequestDTO.builder().key("nome")
            .fieldType(com.ia.core.model.filter.FieldType.STRING).build();

    String json = converter.convertToModel(filter, null).getOrThrow(error -> {
      throw new IllegalStateException(error);
    });
    assertThat(converter.convertToPresentation(json, null).getKey()).isEqualTo("nome");
    assertThat(converter.convertToModel(null, null).getOrThrow(error -> {
      throw new IllegalStateException(error);
    })).isNull();
    assertThat(converter.convertToPresentation(null, null)).isNull();
  }

  @Test
  @DisplayName("cria objeto novo e identifica privilégio de sistema")
  void deveCriarObjetoEValidarAcoes() {
    PrivilegePageViewModel viewModel = new PrivilegePageViewModel(
        new PrivilegePageViewModelConfig(privilegeManager, logOperationManager));

    PrivilegeDTO novo = viewModel.createNewObject();
    assertThat(novo.getType()).isNotNull();
    assertThat(viewModel.getType()).isEqualTo(PrivilegeDTO.class);
    assertThat(viewModel.getId(novo)).isNull();

    PrivilegeDTO sistema = PrivilegeDTO.builder().name("sys").type(
        com.ia.core.security.model.privilege.PrivilegeType.SYSTEM).build();
    assertThat(viewModel.canDelete(sistema)).isFalse();
    assertThat(viewModel.canCopy(sistema)).isFalse();
  }
}
