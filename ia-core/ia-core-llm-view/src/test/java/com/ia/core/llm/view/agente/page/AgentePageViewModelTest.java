package com.ia.core.llm.view.agente.page;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.view.agente.AgenteManager;
import com.ia.core.llm.view.agente.form.AgenteFormViewModel;
import com.ia.core.llm.view.agente.form.AgenteFormViewModelConfig;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.view.CoreVaadinManagerBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do {@link AgentePageViewModel} e de sua configuração.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("AgentePageViewModel")
class AgentePageViewModelTest extends CoreVaadinManagerBase {

  @Mock
  private AgenteManager manager;

  @Mock
  private LogOperationManager logOperationManager;

  private AgentePageViewModel viewModel;

  @BeforeEach
  void setUp() {
    viewModel = new AgentePageViewModel(new AgentePageViewModelConfig(manager, logOperationManager));
  }

  @Test
  @DisplayName("expõe a configuração")
  void getConfig_deveExporConfiguracao() {
    assertThat(viewModel.getConfig()).isNotNull();
    assertThat(viewModel.getConfig().getService()).isSameAs(manager);
  }

  @Test
  @DisplayName("cria um novo agente vazio")
  void createNewObject_deveCriarVazio() {
    assertThat(viewModel.createNewObject()).isNotNull();
  }

  @Test
  @DisplayName("clona o agente sem compartilhar instância")
  void cloneObject_deveClonar() {
    AgenteDTO original = AgenteDTO.builder().identificador("a").build();

    AgenteDTO clone = viewModel.cloneObject(original);

    assertThat(clone).isNotSameAs(original);
    assertThat(clone.getIdentificador()).isEqualTo("a");
  }

  @Test
  @DisplayName("cria a requisição de busca do agente")
  void createSearchRequest_deveCriar() {
    assertThat(viewModel.getSearchRequestViewModel().getModel())
        .isNotNull()
        .extracting(model -> model.getClass().getSimpleName())
        .isEqualTo("AgenteSearchRequest");
  }

  @Test
  @DisplayName("id e tipo do agente")
  void getIdEType() {
    AgenteDTO dto = AgenteDTO.builder().id(9L).build();

    assertThat(viewModel.getId(dto)).isEqualTo(9L);
    assertThat(viewModel.getType()).isEqualTo(AgenteDTO.class);
  }

  @Test
  @DisplayName("cria o form view model a partir da configuração específica")
  void createFormViewModel_deveCriar() {
    AgenteFormViewModel formViewModel =
        (AgenteFormViewModel) viewModel.createFormViewModel(new AgenteFormViewModelConfig(false));

    assertThat(formViewModel).isNotNull();
  }

  @Test
  @DisplayName("o editor é criado com o form view model específico")
  void create_deveCriarEditorComFormViewModel() {
    var editor = viewModel.create();

    assertThat(editor).isNotNull();
    assertThat(editor.getContentViewModel()).isInstanceOf(AgenteFormViewModel.class);
  }

  @Test
  @DisplayName("editar e visualizar usam o form view model específico")
  void editEView_devemCriarFormViewModel() {
    AgenteDTO dto = AgenteDTO.builder().id(1L).build();

    assertThat(viewModel.edit(dto).getContentViewModel())
        .isInstanceOf(AgenteFormViewModel.class);
    assertThat(viewModel.view(dto).getContentViewModel())
        .isInstanceOf(AgenteFormViewModel.class);
  }

  @Test
  @DisplayName("salva e exclui delegando ao manager")
  void saveEDelete_devemDelegar() {
    AgenteDTO dto = AgenteDTO.builder().id(3L).build();
    when(manager.save(dto)).thenReturn(dto);

    assertThat(viewModel.save(dto)).isSameAs(dto);
    viewModel.delete(dto);

    verify(manager).save(dto);
    verify(manager).delete(3L);
  }

  @Test
  @DisplayName("copyObject delega ao DTO")
  void copyObject_deveDelegar() {
    AgenteDTO dto = AgenteDTO.builder().id(3L).build();

    assertThat(viewModel.copyObject(dto).getId()).isNull();
  }

  @Test
  @DisplayName("readOnly propaga aos view models internos")
  void setReadOnly_devePropagar() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getListViewModel().isReadOnly()).isTrue();
  }
}
