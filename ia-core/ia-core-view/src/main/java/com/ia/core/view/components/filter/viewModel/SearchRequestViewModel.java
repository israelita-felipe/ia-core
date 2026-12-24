package com.ia.core.view.components.filter.viewModel;

import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.ArrayList;
import java.util.Collection;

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
public class SearchRequestViewModel
  implements ISearchRequestViewModel {
  /** Indicativo de somente leitura */
  private boolean readOnly = false;

  /** Coleção de filtros */
  private Collection<FilterRequestViewModel> filtersViewModel = new ArrayList<>();
  /** modelo */
  private SearchRequestDTO model;
  /** Tipo de objeto a ser filtrado */
  private final Class<?> objectType;

  public SearchRequestViewModel(Class<?> objectType) {
    this.objectType = objectType;
  }

  public boolean isReadOnly() {
    return readOnly;
  }

  public void setReadOnly(boolean readOnly) {
    this.readOnly = readOnly;
  }

  public Collection<FilterRequestViewModel> getFiltersViewModel() {
    return filtersViewModel;
  }

  public SearchRequestDTO getModel() {
    return model;
  }

  public void setModel(SearchRequestDTO model) {
    this.model = model;
  }

  public Class<?> getObjectType() {
    return objectType;
  }
}
