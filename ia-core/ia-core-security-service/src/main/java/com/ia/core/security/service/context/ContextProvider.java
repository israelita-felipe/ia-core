package com.ia.core.security.service.context;

import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ContextProvider<T> {
    public String getContextName();

    public List<ContextDefinition<T>> getContextFilters();

    public Page<?> getContextValues(SearchRequestDTO request);
  
}
