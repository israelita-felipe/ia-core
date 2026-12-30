package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.service.DeleteBaseService;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;

import java.io.Serializable;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

/**
 * Interface base para serviços seguros de exclusão de entidades com controle
 * de autorização e auditoria de escrita.
 * <p>
 * Estende {@link BaseSecuredService} adicionando a operação de exclusão
 * ({@link #delete(Long)}) com verificação de permissão, captura do DTO a ser
 * excluído para registro de oldValue na auditoria e registro de funcionalidades.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Verificação de autorização para operações de exclusão</li>
 *   <li>Exclusão de entidade por ID com controle de acesso</li>
 *   <li>Registro de auditoria de delete com oldValue</li>
 *   <li>Registro de funcionalidades do serviço</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO} ou tipo serializável
 * @author Israel Araújo
 */
public interface DeleteSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, DeleteBaseService<T, D> {

    /**
     * Verifica se o usuário atual possui autorização para deletar a entidade
     * identificada pelo ID informado.
     * <p>
     * Monta o critério de busca por ID e delega ao gerenciador de autorizações
     * a verificação de permissão de exclusão.
     *
     * @param id identificador único da entidade a ser deletada
     * @return true se o usuário possuir autorização para deletar, false caso contrário
     */
    @Override
    default boolean canDelete(Long id) {
        return canDelete(createDeleteSearchRequest(id));
    }

    /**
     * Verifica se o usuário atual possui autorização para deletar com base no
     * critério de busca informado.
     *
     * @param deleteSearchRequest critério de busca para verificação de exclusão
     * @return true se autorizado para deletar, false caso contrário
     */
    default boolean canDelete(SearchRequestDTO deleteSearchRequest) {
        return getAuthorizationManager().canDelete(this, deleteSearchRequest);
    }

    /**
     * Constrói o critério de busca para operações de exclusão com base no ID.
     *
     * @param id identificador único da entidade
     * @return critério de busca montado com filtro por ID
     */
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
        delete( id,createDeleteSearchRequest(id));
    }

    /**
     * Executa a exclusão da entidade identificada pelo ID, após verificação de
     * autorização, capturando o DTO a ser excluído para registro de oldValue
     * na auditoria.
     * <p>
     * Busca a entidade no repositório, converte para DTO, executa a exclusão
     * e dispara a auditoria com o oldValue capturado. Os handlers de
     * LogOperation gravam o contexto após a exclusão, sem trilha duplicada.
     *
     * @param id                 identificador único da entidade a ser deletada
     * @param deleteSearchRequest critério de busca montado com filtro por ID
     * @throws ServiceException se ocorrer erro durante a exclusão
     */
    default void delete(Long id,SearchRequestDTO deleteSearchRequest)
        throws ServiceException {
        if (canDelete(deleteSearchRequest)) {
            SearchRequest request = getSearchRequestMapper().toModel(deleteSearchRequest);

                if (id != null) {
                ServiceException ex = new ServiceException();
                try {
                    // Captura do DTO a excluir para o oldValue; os handlers de
                    // LogOperation gravam o contexto após a exclusão, sem trilha duplicada.
                    Optional<T> deletedOptional = getRepository().findById(id);
                    if (deletedOptional.isEmpty()) {
                        // Entidade não encontrada: nada a excluir, não há oldValue
                        return;
                    }
                    T deletedModel = deletedOptional.get();
                    D dto = getMapper().toDTO(deletedModel);

                    DeleteBaseService.super.delete(id);
                    auditDelete(id,dto);
                } catch (Exception e) {
                    ex.add(e);
                }
                throwIfHasErrors(ex);
            }
        }
    }
    /**
     * Constrói o contexto de auditoria de exclusão e executa a cadeia de
     * handlers, informando o oldValue da entidade excluída.
     *
     * @param id  identificador da entidade excluída
     * @param dto DTO da entidade excluída (oldValue)
     */
    default void auditDelete(Long id, D dto){
    if (dto == null) {
        return;
    }
    AuditContext<Serializable> auditContext = newContextBuilder()
            .oldValue((Serializable) dto)
            .newValue(null)
            .entityId(id)
            .entityType(dto.getClass().getCanonicalName())
            .executionContext(getFunctionalityTypeName())
            .operation(OperationEnum.DELETE)
            .build();
    audit(auditContext);
}
    /**
     * Registra a funcionalidade do serviço de exclusão no gerenciador de
     * funcionalidades.
     * <p>
     * Adiciona a funcionalidade principal deste serviço ao gerenciador,
     * permitindo o controle de acesso baseado em funcionalidades para a
     * operação de exclusão.
     *
     * @param functionalityManager o gerenciador de funcionalidades responsável
     *                             pelo registro (não pode ser null)
     * @return conjunto contendo a funcionalidade registrada, nunca null
     */
    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
