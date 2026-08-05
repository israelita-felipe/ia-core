package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.SaveBaseService;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.repository.BaseEntityRepository;

import java.util.Collections;
import java.util.Set;

/**
 * Interface que salva um {@link BaseEntity} por meio de um
 * {@link BaseEntityRepository}
 *
 * @author Israel Araújo
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 */
public interface SaveSecuredBaseService<T extends BaseEntity, D extends DTO<?>>
  extends BaseSecuredService<T, D>, SaveBaseService<T, D> {
  /**
   * @param toSave
   * @return
   */
  @Override
  default boolean canCreate(D toSave) {
      return canCreate(createSaveSearchRequest(toSave));
  }

    default boolean canCreate(SearchRequestDTO saveSearchRequest) {
        return getAuthorizationManager().canCreate(this, saveSearchRequest);
  }

  /**
   * @param toSave
   * @return
   */
  @Override
  default boolean canUpdate(D toSave) {
      return canUpdate(createSaveSearchRequest(toSave));
  }

    default boolean canUpdate(SearchRequestDTO saveSearchRequest) {
        return getAuthorizationManager().canUpdate(this, saveSearchRequest);
    }

    default SearchRequestDTO createSaveSearchRequest(D toSave) {
        SearchRequestDTO request;
        Long id = toModel(toSave).getId();
        if (id == null) {
            // Para create, não precisa de filtro específico
            request = SearchRequestDTO.builder()
                .filters(Collections.emptyList())
                .page(0)
                .size(1)
                .build();
        } else {
            // Para update, usa filtro por ID para verificar acesso ao registro específico
            FilterRequestDTO filter = FilterRequestDTO.builder()
                .key(AbstractBaseEntityDTO.CAMPOS.ID)
                .fieldType(FieldType.LONG)
                .operator(OperatorDTO.EQUAL)
                .value(id)
                .build();
            request = SearchRequestDTO.builder()
                .filters(Collections.singletonList(filter))
                .page(0)
                .size(1)
                .build();
        }
        getAuthorizationManager().createContext(getFunctionalityTypeName(), request);
        return request;
  }

  @Override
  default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
    return Set.of(functionalityManager.addFunctionality(this));
  }

  @TransactionalWrite
  @Override
  default D save(D toSave)
    throws ServiceException {
      SearchRequestDTO saveSearchRequest = createSaveSearchRequest(toSave);
      Long id = toModel(toSave).getId();
      if (id == null) {
          if (canCreate(saveSearchRequest)) {
              return performSave(toSave);
          }
      } else {
          if (canUpdate(saveSearchRequest)) {
              return performSave(toSave);
          }
      }
      return null;
  }

    private D performSave(D toSave) throws ServiceException {
    ServiceException ex = new ServiceException();
    D saved = null;
    try {
      getLogOperationService().logBeforeSave(toSave, getRepository(),
                                             getMapper());
      saved = SaveBaseService.super.save(toSave);
      getLogOperationService().logAfterSave(toSave, saved, getRepository(),
                                            getMapper());
    } catch (Exception e) {
      ex.add(e);
    }
    throwIfHasErrors(ex);
    return saved;
  }
}
