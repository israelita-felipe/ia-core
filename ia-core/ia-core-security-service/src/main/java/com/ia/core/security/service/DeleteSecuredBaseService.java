package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.specification.SearchSpecification;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.DeleteBaseService;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Set;

/**
 * Interface que deleta um {@link BaseEntity} por meio de um
 * {@link BaseEntityRepository}
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public interface DeleteSecuredBaseService<T extends BaseEntity, D extends DTO<?>>
    extends BaseSecuredService<T, D>, DeleteBaseService<T, D> {

    /**
     * @param id identificador do objeto
     * @return <code>true</code> se for possível deletar. Delega para
     * {@link CoreAuthorizationManager#canDelete(com.ia.core.security.service.model.functionality.HasFunctionality, Object)}
     */
    @Override
    default boolean canDelete(Long id) {
        return canDelete(createDeleteSearchRequest(id));
    }

    default boolean canDelete(SearchRequestDTO deleteSearchRequest) {
        return getAuthorizationManager().canDelete(this, deleteSearchRequest);
    }

    default SearchRequestDTO createDeleteSearchRequest(Long id) {
        FilterRequestDTO filter = FilterRequestDTO.builder()
            .key(AbstractBaseEntityDTO.CAMPOS.ID)
            .fieldType(FieldType.LONG)
            .operator(OperatorDTO.EQUAL)
            .value(id)
            .build();
        SearchRequestDTO request = SearchRequestDTO.builder()
            .filters(Collections.singletonList(filter))
            .page(0)
            .size(1)
            .build();
        getAuthorizationManager().createContext(getFunctionalityTypeName(), request);
        return request;
    }


    @TransactionalWrite
    @Override
    default void delete(Long id)
        throws ServiceException {
        delete(createDeleteSearchRequest(id));
    }

    default void delete(SearchRequestDTO deleteSearchRequest)
        throws ServiceException {
        if (canDelete(deleteSearchRequest)) {
            SearchRequest request = getSearchRequestMapper().toModel(deleteSearchRequest);
            SearchSpecification<T> specification = new SearchSpecification<>(request);
            Pageable pageable = SearchSpecification.getPageable(request.getPage(), request.getSize());

            Long id = getRepository().findAll(specification, pageable)
                .stream()
                .findFirst()
                .map(BaseEntity::getId)
                .orElse(null);

            if (id != null) {
                ServiceException ex = new ServiceException();
                try {
                    D dto = getLogOperationService().logBeforeDelete(id, getRepository(),
                        getMapper());
                    DeleteBaseService.super.delete(id);
                    getLogOperationService().logAfterDelete(dto, getRepository(),
                        getMapper());
                } catch (Exception e) {
                    ex.add(e);
                }
                throwIfHasErrors(ex);
            }
        }
    }

    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
