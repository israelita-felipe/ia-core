package com.ia.core.security.service.context;

import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ContextRegistry {
    private final Map<String, ContextProvider<?>> providers;

    public ContextRegistry(List<ContextProvider<?>> providers) {
        this.providers = providers.stream()
            .collect(Collectors.toMap(ContextProvider::getContextName, Function.identity()));
    }

    public Page<?> getContextValues(String contextName, SearchRequestDTO request) {
        return providers.get(contextName).getContextValues(request);
    }

    public Collection<FilterRequestDTO> getContextFilters(String contextName) {
        return providers.get(contextName).getContextFilters().stream().map(ContextDefinition::getFilter).toList();
    }

    public ContextProvider<?> getContextProvider(String contextName) {
        return providers.get(contextName);
    }
}
