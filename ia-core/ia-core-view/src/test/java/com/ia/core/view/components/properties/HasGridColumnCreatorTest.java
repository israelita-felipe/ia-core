package com.ia.core.view.components.properties;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.TextRenderer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de defaults de {@link HasGridColumnCreator}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("HasGridColumnCreator")
class HasGridColumnCreatorTest {

  private final CreatorTestSupport creator = new CreatorTestSupport();

  @Test
  @DisplayName("adiciona coluna de propriedade com header traduzido e largura auto")
  void deveAdicionarColunaDePropriedade() {
    Grid<Pessoa> grid = new Grid<>(Pessoa.class, false);

    Grid.Column<Pessoa> column = creator.addColumn(grid, "nome",
                                                  CreatorTestSupport.HEADER_KEY);

    assertThat(column.getKey()).isEqualTo("nome");
    assertThat(column.getHeaderText())
      .isEqualTo(CreatorTestSupport.HEADER_TRANSLATION);
    assertThat(column.isAutoWidth()).isTrue();
    assertThat(grid.getColumns()).containsExactly(column);
  }

  @Test
  @DisplayName("adiciona coluna tipada por ValueProvider")
  void deveAdicionarColunaPorValueProvider() {
    Grid<Pessoa> grid = new Grid<>(Pessoa.class, false);

    Grid.Column<Pessoa> column = creator.addColumn(grid, Pessoa::getIdade,
                                                  CreatorTestSupport.HEADER_KEY);

    assertThat(column.getHeaderText())
      .isEqualTo(CreatorTestSupport.HEADER_TRANSLATION);
    assertThat(column.isAutoWidth()).isTrue();
  }

  @Test
  @DisplayName("adiciona coluna por renderer")
  void deveAdicionarColunaPorRenderer() {
    Grid<Pessoa> grid = new Grid<>(Pessoa.class, false);

    Grid.Column<Pessoa> column = creator.addColumn(
      grid, new TextRenderer<>(Pessoa::getNome), CreatorTestSupport.HEADER_KEY);

    assertThat(column.getHeaderText())
      .isEqualTo(CreatorTestSupport.HEADER_TRANSLATION);
    assertThat(column.isAutoWidth()).isTrue();
  }

  /**
   * Bean simples usado nas colunas do grid.
   */
  static class Pessoa {

    private final String nome;
    private final int idade;

    Pessoa(String nome, int idade) {
      this.nome = nome;
      this.idade = idade;
    }

    public String getNome() {
      return nome;
    }

    public int getIdade() {
      return idade;
    }
  }
}
