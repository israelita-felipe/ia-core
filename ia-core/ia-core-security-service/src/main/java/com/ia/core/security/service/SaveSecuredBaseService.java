package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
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
import java.util.Set;;

/**
 * Interface que salva um {@link BaseEntity} por meio de um
 * {@link BaseEntityRepository}
 *
 * @author Israel Araújo
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO} ou tipo serializável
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
              return performSave(toSave, OperationEnum.CREATE);
          }
      } else {
          if (canUpdate(saveSearchRequest)) {
              // UC-085 VIW_012: integridade de escrita (REQ-MASK-007) - valor
              // mascarado recebido de volta do cliente nunca sobrescreve o real.
              return performSave(restoreMaskedValues(toSave), OperationEnum.UPDATE);
          }
      }
      return null;
  }

  /**
   * Restaura os valores mascarados de um DTO de atualização.
   * <p>
   * Para cada campo anotado com {@code mask != NONE}, se o valor recebido for
   * exatamente a representação mascarada do valor persistido, mantém o valor
   * real existente. Assim, um cliente que reenvie a listagem mascarada não
   * apaga o dado original. Sem campos mascarados na classe, o DTO é devolvido
   * intacto e nenhuma consulta extra é feita.
   *
   * @param toSave DTO recebido para atualização
   * @return o mesmo DTO, com os valores mascarados restaurados
   */
  default D restoreMaskedValues(D toSave) {
    if (toSave == null || !LgpdMaskingIntrospector.hasMaskedFields(toSave.getClass())) {
      return toSave;
    }
    Long id = toModel(toSave).getId();
    if (id == null) {
      return toSave;
    }
    return getRepository().findById(id)
        .map(this::toDTO)
        .map(current -> LgpdMaskingIntrospector.restoreMaskedValues(toSave, current))
        .orElse(toSave);
  }

    private D performSave(D toSave, OperationType operation) throws ServiceException {
    ServiceException ex = new ServiceException();
    D saved = null;
    try {
      var auditChain = getAuditHandlerChain();
      boolean willAudit = auditChain != null && getContextBuilder() != null;

      // Captura do DTO anterior (mesma captura do antigo logBeforeSave do
      // LogOperationService) ANTES da modificação, somente em update e somente
      // quando a cadeia de auditoria será executada.
      D oldDto = null;
      if (operation == OperationEnum.UPDATE && willAudit) {
        Long id = toModel(toSave).getId();
        T oldModel = getRepository().findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Entity not found with id: " + id));
        oldDto = getMapper().toDTO(oldModel);
      }

      saved = SaveBaseService.super.save(toSave);

      // Executa cadeia de handlers de auditoria (LogOperation + LGPD) na mesma
      // transação/sessão do save (@TransactionalWrite REQUIRED em save()): se qualquer
      // handler falhar, a exceção é coletada abaixo e relançada como ServiceException
      // (RuntimeException), desfazendo entidade + logs conjuntamente. O
      // LogOperationHandler grava old/newValue a partir do contexto — substitui
      // as chamadas legadas logBeforeSave/logAfterSave, sem trilha duplicada.
      if (auditChain != null && saved != null && getContextBuilder() != null) {
        T model = toModel(saved);
        Long entityId = model != null ? model.getId() : null;

        AuditContext<D> context = getContextBuilder().newContext(
            oldDto,  // oldValue = entidade antiga (null em INSERT)
            saved,   // newValue = entidade salva/atualizada
            // O histórico da view (LogOperationListViewModel) filtra pelo tipo do
            // DTO; mantém o mesmo valor usado pela trilha legada de logInsert.
            saved.getClass().getCanonicalName(),
            entityId,
            operation
        );
        context.setOldValue(oldDto);
        context.setNewValue(saved);
        context.setDataAffected(null);
        context.setLegalBasis(null);
        context.setExecutionContext(getClass().getCanonicalName());
        context.setSourceIp(null);
        auditChain.execute(context);
      }
    } catch (Exception e) {
      ex.add(e);
    }
    throwIfHasErrors(ex);
    return saved;
  }
}
