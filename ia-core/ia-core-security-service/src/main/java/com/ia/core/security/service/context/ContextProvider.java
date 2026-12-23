package com.ia.core.security.service.context;

import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Provedor de contexto de autorização.
 * <p>
 * Define o nome do contexto e os filtros que podem ser aplicados a ele.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ContextProvider<T> {
    public String getContextName();

    public List<ContextDefinition<T>> getContextFilters();

    public Page<?> getContextValues(SearchRequestDTO request);
  
}
