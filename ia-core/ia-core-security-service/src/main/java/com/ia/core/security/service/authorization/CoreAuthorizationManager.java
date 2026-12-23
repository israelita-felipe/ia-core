package com.ia.core.security.service.authorization;

import com.ia.core.security.service.context.ContextProvider;
import com.ia.core.security.service.context.ContextRegistry;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Classe que representa o gerenciamento de core authorization.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a CoreAuthorizationManager
 * dentro do sistema.
 *
 * @since 1.0
 */

@RequiredArgsConstructor
public abstract class CoreAuthorizationManager
    implements CoreSecurityAuthorizationManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreAuthorizationManager.class);


    private InheritableThreadLocal<Boolean> updateEnabled = new InheritableThreadLocal<>();
    private InheritableThreadLocal<Boolean> deleteEnabled = new InheritableThreadLocal<>();
    private InheritableThreadLocal<Boolean> createEnabled = new InheritableThreadLocal<>();
    private InheritableThreadLocal<Boolean> readEnabled = new InheritableThreadLocal<>();

    {
        updateEnabled.set(false);
        deleteEnabled.set(false);
        createEnabled.set(false);
        readEnabled.set(false);
    }

    private final ContextRegistry contextRegistry;

    @Override
    public void createContext(String contextName, SearchRequestDTO request) {
        ContextProvider<?> contextProvider = contextRegistry.getContextProvider(contextName);
        List<FilterRequestDTO> filterContext = getCurrentContexts().contexts(contextName).stream().map(context -> JsonUtil.<FilterRequestDTO>fromJson(context, FilterRequestDTO.class)).toList();
        filterContext.forEach(filter -> {
            if (contextProvider != null) {
                Page<?> contextValues = contextProvider.getContextValues(SearchRequestDTO.builder()
                    .context(Collections.singletonList(filter))
                    .page(0)
                    .size(Integer.MAX_VALUE)
                    .build());
                for (Object contextValue : contextValues) {
                    filter.setValue(contextValue);
                }
            } else {
                log.warn("ContextProvider not found for contextName: {}", contextName);
            }
        });
        CoreSecurityAuthorizationManager.super.createContext(contextName, request);
    }

    /**
     * @return {@link #updateEnabled}
     */
    @Override
    public boolean isUpdateEnabled() {
        Boolean value = updateEnabled.get();
        return value != null && value;
    }

    /**
     * @param updateEnabled atualiza {@link #updateEnabled}.
     */
    @Override
    public void setUpdateEnabled(boolean updateEnabled) {
        this.updateEnabled.set(updateEnabled);
    }

    /**
     * @return {@link #deleteEnabled}
     */
    @Override
    public boolean isDeleteEnabled() {
        Boolean value = deleteEnabled.get();
        return value != null && value;
    }

    /**
     * @param deleteEnabled atualiza {@link #deleteEnabled}.
     */
    @Override
    public void setDeleteEnabled(boolean deleteEnabled) {
        this.deleteEnabled.set(deleteEnabled);
    }

    /**
     * @return {@link #createEnabled}
     */
    @Override
    public boolean isCreateEnabled() {
        Boolean value = createEnabled.get();
        return value != null && value;
    }

    /**
     * @param createEnabled atualiza {@link #createEnabled}.
     */
    @Override
    public void setCreateEnabled(boolean createEnabled) {
        this.createEnabled.set(createEnabled);
    }

    /**
     * @return {@link #readEnabled}
     */
    @Override
    public boolean isReadEnabled() {
        Boolean value = readEnabled.get();
        return value != null && value;
    }

    /**
     * @param readEnabled atualiza {@link #readEnabled}.
     */
    @Override
    public void setReadEnabled(boolean readEnabled) {
        this.readEnabled.set(readEnabled);
    }

    /**
     * @return current contexts
     */
    public HasContext getCurrentContexts() {
        return contextName -> Collections.emptyList();
    }

    /**
     * Interface de contexto
     */
    public interface HasContext {
        Collection<String> contexts(String contextName);
    }
}
