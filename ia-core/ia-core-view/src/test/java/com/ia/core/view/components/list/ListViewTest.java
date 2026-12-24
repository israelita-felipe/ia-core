package com.ia.core.view.components.list;

import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.usecase.UseCase;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.Span;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link ListView}: variantes de Grid agnósticas de tema, colunas
 * fluidas e modo Card abaixo de 640px.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("ListView")
class ListViewTest {

  @Test
  @UseCase(id = "UC-085", scenario = "Variantes agnósticas de tema",
    businessRules = {"VIW_017"})
  @DisplayName("usa a variante agnóstica wrap-cell-content, sem constante de tema")
  @SuppressWarnings("unchecked")
  void shouldUseAgnosticWrapCellContentVariant() {
    IListViewModel<String> viewModel = mock(IListViewModel.class);
    when(viewModel.getType()).thenReturn(String.class);

    ListView<String> list = new ListView<>(viewModel) {
    };

    assertThat(list.hasThemeName("wrap-cell-content")).isTrue();
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Grid em tela pequena",
    businessRules = {"VIW_003", "VIW_021"})
  @DisplayName("colunas usam largura automática e flexGrow em vez de 30vw")
  void colunasFluidas() {
    ListView<Item> list = createList();

    assertThat(list.isColumnAutoWidth()).isTrue();
    assertThat(list.getColumns())
      .allMatch(column -> column.getWidth() == null || !column.getWidth().contains("vw"));
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Grid em tela pequena",
    businessRules = {"VIW_003", "VIW_021"})
  @DisplayName("abaixo de 640px oculta as colunas de dados e exibe o card")
  void modoCardAbaixoDe640() {
    ListView<Item> list = createList();
    List<com.vaadin.flow.component.grid.Grid.Column<Item>> dataColumns =
      List.copyOf(list.getColumns());

    list.applyResponsiveMode(320);

    assertThat(dataColumns).noneMatch(
      com.vaadin.flow.component.grid.Grid.Column::isVisible);
    assertThat(list.getColumns().get(dataColumns.size()).isVisible()).isTrue();
    assertThat(list.getClassNames()).contains("list-view--card-mode");

    list.applyResponsiveMode(1024);

    assertThat(dataColumns).allMatch(
      com.vaadin.flow.component.grid.Grid.Column::isVisible);
    assertThat(list.getColumns().get(dataColumns.size()).isVisible()).isFalse();
    assertThat(list.getClassNames()).doesNotContain("list-view--card-mode");
  }

  @Test
  @UseCase(id = "UC-085", scenario = "Grid em tela pequena",
    businessRules = {"VIW_003", "VIW_021"})
  @DisplayName("card mostra o rótulo do cabeçalho e o valor de cada propriedade")
  void cardMostraRotuloEValor() {
    ListView<Item> list = createList();
    list.applyResponsiveMode(320);

    Card card = list.createCard(new Item("Ana", 3));

    List<Span> rows = card.getChildren().map(Span.class::cast).toList();
    assertThat(rows).hasSize(2);
    assertThat(rows.get(0).getElement().getChild(0).getText()).isEqualTo("Nome");
    assertThat(rows.get(0).getElement().getChild(1).getText()).isEqualTo("Ana");
    assertThat(rows.get(1).getElement().getChild(0).getText()).isEqualTo("Qtd");
    assertThat(rows.get(1).getElement().getChild(1).getText()).isEqualTo("3");
  }

  @SuppressWarnings("unchecked")
  private static ListView<Item> createList() {
    IListViewModel<Item> viewModel = mock(IListViewModel.class);
    when(viewModel.getType()).thenReturn(Item.class);
    return new ListView<>(viewModel) {
      @Override
      protected void createColumns() {
        addColumn(Item::getName).setHeader("Nome").setKey("name");
        addColumn(Item::getQuantity).setHeader("Qtd").setKey("quantity");
      }
    };
  }

  /** Bean mínimo para as colunas do teste. */
  public static class Item implements Serializable {
    private final String name;
    private final int quantity;

    Item(String name, int quantity) {
      this.name = name;
      this.quantity = quantity;
    }

    public String getName() {
      return name;
    }

    public int getQuantity() {
      return quantity;
    }
  }
}
