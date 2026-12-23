package com.ia.core.llm.view.ontologia.list;

import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.view.LlmVaadinViewTestBase;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.vaadin.flow.component.grid.Grid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes da {@link OntologiaListView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OntologiaListView")
class OntologiaListViewTest extends LlmVaadinViewTestBase {

  @Mock
  private IListViewModel<OntologiaDTO> viewModel;

  private OntologiaListView view;

  @BeforeEach
  void setUp() {
    when(viewModel.getType()).thenReturn(OntologiaDTO.class);
    view = new OntologiaListView(viewModel);
    addToUI(view);
  }

  @Test
  @DisplayName("cria as colunas da ontologia")
  void createColumns_deveCriarColunas() {
    List<String> keys = view.getColumns().stream().map(Grid.Column::getKey).toList();

    assertThat(keys).containsExactly("iri", "nome", "versao", "consistente");
  }

  @Test
  @DisplayName("expõe o view model informado")
  void getViewModel_deveExporViewModel() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }
}
