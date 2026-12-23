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

/**
 * Registro dos {@link ContextProvider} disponíveis.
 * <p>
 * Indexa os providers pelo nome do contexto e resolve valores/filtros de contexto.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ContextRegistry {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ContextRegistry.class);
    private final Map<String, ContextProvider<?>> providers;

    public ContextRegistry(List<ContextProvider<?>> providers) {
        this.providers = providers.stream()
            .collect(Collectors.toMap(ContextProvider::getContextName, Function.identity()));
    }

    /**
     * @return context values
     */
    public Page<?> getContextValues(String contextName, SearchRequestDTO request) {
        ContextProvider<?> provider = providers.get(contextName);
        if (provider == null) {
            log.warn("ContextProvider not found for contextName: {}", contextName);
            return org.springframework.data.domain.Page.empty();
        }
        return provider.getContextValues(request);
    }

    /**
     * @param contextName nome do contexto
     * @return filtros disponíveis do contexto, vazio se o provider não existir
     */
    public Collection<FilterRequestDTO> getContextFilters(String contextName) {
        ContextProvider<?> provider = providers.get(contextName);
        if (provider == null) {
            log.warn("ContextProvider not found for contextName: {}", contextName);
            return java.util.Collections.emptyList();
        }
        return provider.getContextFilters().stream().map(ContextDefinition::getFilter).toList();
    }

    /**
     * @param contextName nome do contexto
     * @return provider registrado, ou {@code null}
     */
    public ContextProvider<?> getContextProvider(String contextName) {
        return providers.get(contextName);
    }
}
