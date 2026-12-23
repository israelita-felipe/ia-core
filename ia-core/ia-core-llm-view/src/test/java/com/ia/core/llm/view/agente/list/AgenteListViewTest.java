package com.ia.core.llm.view.agente.list;

import com.ia.core.llm.service.model.agente.AgenteDTO;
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
 * Testes da {@link AgenteListView}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AgenteListView")
class AgenteListViewTest extends LlmVaadinViewTestBase {

  @Mock
  private IListViewModel<AgenteDTO> viewModel;

  private AgenteListView view;

  @BeforeEach
  void setUp() {
    when(viewModel.getType()).thenReturn(AgenteDTO.class);
    view = new AgenteListView(viewModel);
    addToUI(view);
  }

  @Test
  @DisplayName("cria as colunas do agente")
  void createColumns_deveCriarColunas() {
    List<String> keys = view.getColumns().stream().map(Grid.Column::getKey).toList();

    assertThat(keys).containsExactly("identificador", "titulo", "descricao", "modelo", "ativo");
  }

  @Test
  @DisplayName("os cabeçalhos usam as chaves de tradução")
  void createColumns_deveUsarTraducao() {
    assertThat(view.getColumns()).allMatch(column -> column.getHeaderText() != null);
  }

  @Test
  @DisplayName("expõe o view model informado")
  void getViewModel_deveExporViewModel() {
    assertThat(view.getViewModel()).isSameAs(viewModel);
  }
}
