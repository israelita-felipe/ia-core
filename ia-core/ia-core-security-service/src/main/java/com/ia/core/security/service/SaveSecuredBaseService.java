package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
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

import java.io.Serializable;
import java.util.Collections;
import java.util.Set;;

/**
 * Interface base para serviços seguros de salvamento de entidades com controle
 * de autorização, auditoria de escrita e restauração de valores mascarados.
 * <p>
 * Estende {@link BaseSecuredService} adicionando as operações de criação e
 * atualização ({@link #save(Object)}) com verificação de permissão,
 * restauração de valores mascarados recebidos do cliente e registro de
 * auditoria para operações de create e update.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Verificação de autorização para operações de criação e atualização</li>
 *   <li>Restauração de valores mascarados para integridade de escrita</li>
 *   <li>Registro de auditoria de create e update</li>
 *   <li>Registro de funcionalidades do serviço</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO} ou tipo serializável
 * @author Israel Araújo
 */
public interface SaveSecuredBaseService<T extends BaseEntity, D extends DTO<?>>
  extends BaseSecuredService<T, D>, SaveBaseService<T, D> {
  /**
   * Verifica se o usuário atual possui autorização para criar uma nova entidade
   * com base nos dados do DTO informado.
   *
   * @param toSave DTO com os dados da entidade a ser criada
   * @return true se o usuário possuir autorização para criar, false caso contrário
   */
  @Override
  default boolean canCreate(D toSave) {
      return canCreate(createSaveSearchRequest(toSave));
  }

  /**
   * Verifica se o usuário atual possui autorização para criar com base no
   * critério de busca informado.
   *
   * @param saveSearchRequest critério de busca para verificação de criação
   * @return true se autorizado para criar, false caso contrário
   */
  default boolean canCreate(SearchRequestDTO saveSearchRequest) {
      return getAuthorizationManager().canCreate(this, saveSearchRequest);
  }

  /**
   * Verifica se o usuário atual possui autorização para atualizar a entidade
   * representada pelo DTO informado.
   *
   * @param toSave DTO com os dados da entidade a ser atualizada
   * @return true se o usuário possuir autorização para atualizar, false caso contrário
   */
  @Override
  default boolean canUpdate(D toSave) {
      return canUpdate(createSaveSearchRequest(toSave));
  }

  /**
   * Verifica se o usuário atual possui autorização para atualizar com base no
   * critério de busca informado.
   *
   * @param saveSearchRequest critério de busca para verificação de atualização
   * @return true se autorizado para atualizar, false caso contrário
   */
  default boolean canUpdate(SearchRequestDTO saveSearchRequest) {
      return getAuthorizationManager().canUpdate(this, saveSearchRequest);
  }

  /**
   * Constrói o critério de busca para operações de salvamento (create ou
   * update) com base no DTO informado.
   * <p>
     Para create (ID null), usa critério vazio. Para update (ID não null),
   * usa filtro por ID para verificar acesso ao registro específico.
   *
   * @param toSave DTO da entidade a ser salva
   * @return critério de busca montado com base no DTO
   */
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

  /**
   * Registra a funcionalidade do serviço de salvamento no gerenciador de
   * funcionalidades.
   * <p>
   * Adiciona a funcionalidade principal deste serviço ao gerenciador,
   * permitindo o controle de acesso baseado em funcionalidades para as
   * operações de criação e atualização.
   *
   * @param functionalityManager o gerenciador de funcionalidades responsável
   *                             pelo registro (não pode ser null)
   * @return conjunto contendo a funcionalidade registrada, nunca null
   */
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
            D saved = performSave(toSave, OperationEnum.CREATE);
            auditSave(toModel(saved).getId(), saved);
            return saved;
        }
    } else {
        if (canUpdate(saveSearchRequest)) {
            // UC-085 VIW_012: integridade de escrita (REQ-MASK-007) - valor
            // mascarado recebido de volta do cliente nunca sobrescreve o real.
            D saved = performSave(restoreMaskedValues(toSave), OperationEnum.UPDATE);
            auditUpdate(id, toDTO(getRepository().findById(id).orElse(null)), saved);
            return saved;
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

  /**
   * Executa a operação de persistência (create ou update) delegando ao
   * serviço base, capturando e agregando exceções para lançamento consolidado.
   *
   * @param toSave    DTO a ser persistido
   * @param operation tipo de operação (CREATE ou UPDATE)
   * @return o DTO persistido
   * @throws ServiceException se ocorrer erro durante a persistência
   */
  private D performSave(D toSave, OperationType operation) throws ServiceException {
    ServiceException ex = new ServiceException();
    D saved = null;
    try {
      saved = SaveBaseService.super.save(toSave);
    } catch (Exception e) {
      ex.add(e);
    }
    throwIfHasErrors(ex);
    return saved;
  }

  /**
   * Constrói o contexto de auditoria de criação e executa a cadeia de handlers.
   *
   * @param id  identificador da entidade criada
   * @param dto DTO da entidade criada
   */
  default void auditSave(Long id,D dto) {
      if(dto==null){
          return;
      }
      AuditContext<Serializable> auditContext = newContextBuilder()
          .oldValue(null)
          .newValue((Serializable) dto)
          .entityId(id)
          .entityType(dto.getClass().getCanonicalName())
          .executionContext(getFunctionalityTypeName())
          .operation(OperationEnum.CREATE)
          .build();
      audit(auditContext);
  }

  /**
   * Constrói o contexto de auditoria de atualização e executa a cadeia de
   * handlers, informando os valores antigo e novo.
   *
   * @param id     identificador da entidade atualizada
   * @param dtoOld DTO da entidade antes da atualização
   * @param dtoNew DTO da entidade após a atualização
   */
  default void auditUpdate(Long id,D dtoOld, D dtoNew){
    if(dtoOld==null||dtoNew==null){
        return;
    }
      AuditContext<Serializable> auditContext = newContextBuilder()
          .oldValue((Serializable) dtoOld)
          .newValue((Serializable) dtoNew)
          .entityId(id)
          .entityType(dtoNew.getClass().getCanonicalName())
          .executionContext(getFunctionalityTypeName())
          .operation(OperationEnum.UPDATE)
          .build();
      audit(auditContext);
  }
}
