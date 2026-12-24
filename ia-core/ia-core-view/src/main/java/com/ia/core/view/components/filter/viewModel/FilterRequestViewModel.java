package com.ia.core.view.components.filter.viewModel;

import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import lombok.Getter;
import lombok.Setter;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementação padrão de um view model para requisição de filtro
 *
 * @author Israel Araújo
 */
public class FilterRequestViewModel
  implements IFilterRequestViewModel {
  /** Filtros */
  private Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();
  /** Modelo */
  private FilterRequestDTO model;
  /** Indicativo somente leitura */
  private boolean readOnly = false;

  public Map<FilterProperty, Collection<FilterRequestDTO>> getFilterMap() {
    return filterMap;
  }

  public FilterRequestDTO getModel() {
    return model;
  }

  public void setModel(FilterRequestDTO model) {
    this.model = model;
  }

  public boolean isReadOnly() {
    return readOnly;
  }

  public void setReadOnly(boolean readOnly) {
    this.readOnly = readOnly;
  }
  /**
   * Tipo do objeto
   */
  private Class<?> objectType;

  /**
   * Construtor padrão
   */
  public FilterRequestViewModel() {
  }

  /**
   * @param objectType Tipo do objeto a ser filtrado
   * @param filterMap  {@link Map} de filtros
   */
  public FilterRequestViewModel(Class<?> objectType,
                                Map<FilterProperty, Collection<FilterRequestDTO>> filterMap) {
    this.filterMap = filterMap;
    this.objectType = objectType;
  }

  @Override
  public Class<?> getType() {
    if (objectType == null || getModel() == null) {
      return null;
    }
    try {
      Field field = null;
      for (String property : getModel().getKey().split("\\.")) {
        if (field == null) {
          field = objectType.getDeclaredField(property);
        } else {
          field = field.getDeclaringClass().getDeclaredField(property);
        }
      }
      return field.getType();
    } catch (Exception e) {
      throw new RuntimeException("Propriedade não localizada", e);
    }
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<? extends Enum<?>> getEnumType() {
    return (Class<? extends Enum<?>>) getType();
  }
}
