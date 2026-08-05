package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.CountBaseService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.repository.BaseEntityRepository;

import java.io.Serializable;
import java.util.Set;

/**
 * Interface que conta os elementos de um determinado
 * {@link BaseEntityRepository}
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public interface CountSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, CountBaseService<T, D> {

    /**
     * @param requestDTO {@link SearchRequestDTO}
     * @return se pode contar
     */
    @Override
    default boolean canCount(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        return getAuthorizationManager().canRead(this, requestDTO);
    }

    @Override
    default int count(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        return CountBaseService.super.count(requestDTO);
    }


    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
