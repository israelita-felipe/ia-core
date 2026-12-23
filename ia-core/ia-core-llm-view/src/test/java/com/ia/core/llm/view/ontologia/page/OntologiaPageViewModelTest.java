package com.ia.core.llm.view.ontologia.page;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import com.ia.core.llm.view.ontologia.form.OntologiaFormViewModel;
import com.ia.core.llm.view.ontologia.form.OntologiaFormViewModelConfig;
import com.ia.core.security.view.log.operation.LogOperationManager;
import com.ia.core.view.CoreVaadinManagerBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes do {@link OntologiaPageViewModel} e de sua configuração.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("OntologiaPageViewModel")
class OntologiaPageViewModelTest extends CoreVaadinManagerBase {

  @Mock
  private OntologiaManager manager;

  @Mock
  private LogOperationManager logOperationManager;

  private OntologiaPageViewModel viewModel;

  @BeforeEach
  void setUp() {
    viewModel = new OntologiaPageViewModel(
        new OntologiaPageViewModelConfig(manager, logOperationManager));
  }

  @Test
  @DisplayName("expõe a configuração")
  void getConfig_deveExporConfiguracao() {
    assertThat(viewModel.getConfig()).isNotNull();
    assertThat(viewModel.getConfig().getService()).isSameAs(manager);
  }

  @Test
  @DisplayName("cria uma ontologia vazia")
  void createNewObject_deveCriarVazio() {
    assertThat(viewModel.createNewObject()).isNotNull();
  }

  @Test
  @DisplayName("clona a ontologia sem compartilhar instância")
  void cloneObject_deveClonar() {
    OntologiaDTO original = OntologiaDTO.builder().nome("onto").build();

    OntologiaDTO clone = viewModel.cloneObject(original);

    assertThat(clone).isNotSameAs(original);
    assertThat(clone.getNome()).isEqualTo("onto");
  }

  @Test
  @DisplayName("cria uma requisição de busca vazia")
  void createSearchRequest_deveCriar() {
    assertThat(viewModel.getSearchRequestViewModel().getModel()).isNotNull();
    assertThat(viewModel.getSearchRequestViewModel().getModel().getFilters()).isEmpty();
  }

  @Test
  @DisplayName("id e tipo da ontologia")
  void getIdEType() {
    OntologiaDTO dto = OntologiaDTO.builder().id(7L).build();

    assertThat(viewModel.getId(dto)).isEqualTo(7L);
    assertThat(viewModel.getType()).isEqualTo(OntologiaDTO.class);
  }

  @Test
  @DisplayName("cria o form view model a partir da configuração específica")
  void createFormViewModel_deveCriar() {
    OntologiaFormViewModel formViewModel = (OntologiaFormViewModel)
        viewModel.createFormViewModel(new OntologiaFormViewModelConfig(false, manager));

    assertThat(formViewModel).isNotNull();
  }

  @Test
  @DisplayName("o editor é criado com o form view model específico")
  void create_deveCriarEditorComFormViewModel() {
    var editor = viewModel.create();

    assertThat(editor).isNotNull();
    assertThat(editor.getContentViewModel()).isInstanceOf(OntologiaFormViewModel.class);
  }

  @Test
  @DisplayName("editar e visualizar usam o form view model específico")
  void editEView_devemCriarFormViewModel() {
    OntologiaDTO dto = OntologiaDTO.builder().id(1L).build();

    assertThat(viewModel.edit(dto).getContentViewModel())
        .isInstanceOf(OntologiaFormViewModel.class);
    assertThat(viewModel.view(dto).getContentViewModel())
        .isInstanceOf(OntologiaFormViewModel.class);
  }

  @Test
  @DisplayName("salva delegando ao manager")
  void save_deveDelegar() {
    OntologiaDTO dto = OntologiaDTO.builder().id(3L).build();
    when(manager.save(dto)).thenReturn(dto);

    assertThat(viewModel.save(dto)).isSameAs(dto);
  }

  @Test
  @DisplayName("readOnly propaga aos view models internos")
  void setReadOnly_devePropagar() {
    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
    assertThat(viewModel.getListViewModel().isReadOnly()).isTrue();
  }
}
