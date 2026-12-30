package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.CrudService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import org.springframework.data.domain.Page;

import java.util.HashSet;
import java.util.Set;

/**
 * Interface base para serviços CRUD com controle de segurança.
 * <p>
 * Combina as operações de CRUD com verificação de funcionalidades
 * e permissões de acesso. Todos os métodos são implementados
 * como métodos default que delegam para as interfaces especializadas.
 * </p>
 *
 * @param <T> Tipo da entidade JPA
 * @param <D> Tipo do DTO de transferência
 * @see com.ia.core.security.service.CountSecuredBaseService
 * @see com.ia.core.security.service.DeleteSecuredBaseService
 * @see com.ia.core.security.service.FindSecuredBaseService
 * @see com.ia.core.security.service.ListSecuredBaseService
 * @see com.ia.core.security.service.SaveSecuredBaseService
 */
public interface CrudSecuredService<T extends BaseEntity, D extends DTO<?>> extends CountSecuredBaseService<T, D>, DeleteSecuredBaseService<T, D>, FindSecuredBaseService<T, D>, ListSecuredBaseService<T, D>, SaveSecuredBaseService<T, D>, CrudService<T, D> {

    /**
     * Registra as funcionalidades de todas as interfaces especializadas de
     * CRUD no gerenciador de funcionalidades.
     * <p>
     * Agrega as funcionalidades de contagem, exclusão, busca, listagem e
     * salvamento, permitindo o controle de acesso baseado em funcionalidades
     * para todas as operações do serviço.
     *
     * @param functionalityManager o gerenciador de funcionalidades responsável
     *                             pelo registro (não pode ser null)
     * @return conjunto contendo todas as funcionalidades registradas, nunca null
     */
    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        Set<Functionality> result = new HashSet<>();
        result.addAll(CountSecuredBaseService.super.registryFunctionalities(functionalityManager));
        result.addAll(DeleteSecuredBaseService.super.registryFunctionalities(functionalityManager));
        result.addAll(FindSecuredBaseService.super.registryFunctionalities(functionalityManager));
        result.addAll(ListSecuredBaseService.super.registryFunctionalities(functionalityManager));
        result.addAll(SaveSecuredBaseService.super.registryFunctionalities(functionalityManager));
        return result;
    }

    /**
     * Deleta a entidade identificada pelo ID informado, após verificação de
     * autorização.
     * <p>
     * Operação transacional de escrita delegada para
     * {@link DeleteSecuredBaseService#delete(Long)}.
     *
     * @param id identificador único da entidade a ser deletada
     * @throws ServiceException se ocorrer erro durante a exclusão
     */
    @TransactionalWrite
    @Override
    default void delete(Long id)
        throws ServiceException {
        DeleteSecuredBaseService.super.delete(id);
    }

    /**
     * Salva (cria ou atualiza) o DTO informado, após verificação de autorização.
     * <p>
     * Operação transacional de escrita delegada para
     * {@link SaveSecuredBaseService#save(Object)}.
     *
     * @param toSave DTO a ser persistido
     * @return o DTO salvo, contendo os dados persistidos
     * @throws ServiceException se ocorrer erro durante o salvamento
     */
    @TransactionalWrite
    @Override
    default D save(D toSave)
        throws ServiceException {
        return SaveSecuredBaseService.super.save(toSave);
    }

    /**
     * Conta o número de entidades que atendem ao critério de busca informado,
     * após verificação de autorização de leitura.
     * <p>
     * Operação transacional somente leitura delegada para
     * {@link CountSecuredBaseService#count(SearchRequestDTO)}.
     *
     * @param requestDTO critério de busca e paginação
     * @return número de entidades encontradas
     */
    @TransactionalReadOnly
    @Override
    default int count(SearchRequestDTO requestDTO) {
        return CountSecuredBaseService.super.count(requestDTO);
    }

    /**
     * Busca a entidade identificada pelo ID informado, após verificação de
     * autorização de leitura.
     * <p>
     * Operação transacional somente leitura delegada para
     * {@link FindSecuredBaseService#find(Long)}.
     *
     * @param id identificador único da entidade a ser buscada
     * @return o DTO da entidade encontrada, ou null se não existir
     */
    @TransactionalReadOnly
    @Override
    default D find(Long id) {
        return FindSecuredBaseService.super.find(id);
    }

    /**
     * Lista as entidades que atendem ao critério de busca informado, após
     * verificação de autorização de leitura.
     * <p>
     * Operação transacional somente leitura delegada para
     * {@link ListSecuredBaseService#findAll(SearchRequestDTO)}.
     *
     * @param requestDTO critério de busca e paginação
     * @return página contendo os DTOs das entidades encontradas
     */
    @TransactionalReadOnly
    @Override
    default Page<D> findAll(SearchRequestDTO requestDTO) {
        return ListSecuredBaseService.super.findAll(requestDTO);
    }

}
