package com.ia.core.view.components.filter.viewModel;

import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.ArrayList;
import java.util.Collection;
import lombok.Getter;
import lombok.Setter;
import lombok.RequiredArgsConstructor;

/**
 * Implementação padrão de uma requisição de busca
 *
 * @author Israel Araújo
 */
/**
 * Classe que representa o modelo de dados para a view de search request.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a SearchRequestViewModel
 * dentro do sistema.
 *
 * @since 1.0
 */
@Getter
@RequiredArgsConstructor
public class SearchRequestViewModel
  implements ISearchRequestViewModel {
  /** Indicativo de somente leitura */
  @Setter
  private boolean readOnly = false;

  /** Coleção de filtros */
  private Collection<FilterRequestViewModel> filtersViewModel = new ArrayList<>();
  /** modelo */
  @Setter
  private SearchRequestDTO model;
  /** Tipo de objeto a ser filtrado */
  private final Class<?> objectType;
}
