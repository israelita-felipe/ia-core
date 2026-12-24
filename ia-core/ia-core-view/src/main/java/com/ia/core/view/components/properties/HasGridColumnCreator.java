package com.ia.core.view.components.properties;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.function.ValueProvider;

/**
 * Criador de colunas tipadas de {@link Grid}.
 *
 * <p>Toda coluna recebe um header internacionalizado pelo {@link HasTranslator}
 * (ADR-003) e largura automática, de modo que o texto do header funcione como
 * nome acessível da coluna para leitores de tela. Diferente dos criadores de
 * campos, não estende {@link HasHelp}: a coluna não é um componente com slot de
 * ajuda, o contexto vem do próprio header.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface HasGridColumnCreator
  extends HasTranslator {

  /**
   * Adiciona uma coluna a partir de uma propriedade do bean.
   *
   * @param <T>      tipo do bean exibido no grid
   * @param grid     grid que recebe a coluna
   * @param property caminho da propriedade no bean
   * @param headerKey chave de tradução do header da coluna
   * @return a {@link Grid.Column} criada
   */
  default <T> Grid.Column<T> addColumn(Grid<T> grid, String property,
                                      String headerKey) {
    return configureColumn(grid.addColumn(property), headerKey);
  }

  /**
   * Adiciona uma coluna a partir de um provedor de valor tipado.
   *
   * @param <T>           tipo do bean exibido no grid
   * @param <V>           tipo do valor da coluna
   * @param grid          grid que recebe a coluna
   * @param valueProvider provedor do valor exibido na coluna
   * @param headerKey     chave de tradução do header da coluna
   * @return a {@link Grid.Column} criada
   */
  default <T, V> Grid.Column<T> addColumn(Grid<T> grid,
                                         ValueProvider<T, V> valueProvider,
                                         String headerKey) {
    return configureColumn(grid.addColumn(valueProvider), headerKey);
  }

  /**
   * Adiciona uma coluna a partir de um renderer.
   *
   * @param <T>       tipo do bean exibido no grid
   * @param grid      grid que recebe a coluna
   * @param renderer  renderer que desenha o conteúdo da coluna
   * @param headerKey chave de tradução do header da coluna
   * @return a {@link Grid.Column} criada
   */
  default <T> Grid.Column<T> addColumn(Grid<T> grid, Renderer<T> renderer,
                                      String headerKey) {
    return configureColumn(grid.addColumn(renderer), headerKey);
  }

  /**
   * Aplica o header traduzido e a largura automática à coluna.
   *
   * @param <T>       tipo do bean exibido no grid
   * @param column    coluna a configurar
   * @param headerKey chave de tradução do header da coluna
   * @return a mesma coluna, configurada
   */
  private <T> Grid.Column<T> configureColumn(Grid.Column<T> column,
                                            String headerKey) {
    column.setHeader($(headerKey));
    column.setAutoWidth(true);
    return column;
  }
}
