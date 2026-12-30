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
 * Interface base para serviços seguros de contagem de entidades com controle
 * de autorização de leitura.
 * <p>
 * Estende {@link BaseSecuredService} adicionando a operação de contagem
 * ({@link #count(SearchRequestDTO)}) com verificação de permissão de leitura
 * antes de executar a contagem no repositório.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Verificação de autorização para operações de contagem</li>
 *   <li>Contagem de entidades com controle de acesso</li>
 *   <li>Registro de funcionalidades do serviço</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO}
 * @author Israel Araújo
 */
public interface CountSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, CountBaseService<T, D> {

    /**
     * Verifica se o usuário atual possui autorização para contar as entidades
     * conforme o critério de busca informado.
     * <p>
     * Cria o contexto de autorização e delega ao gerenciador de autorizações
     * a verificação de permissão de leitura.
     *
     * @param requestDTO critério de busca e paginação
     * @return true se o usuário possuir autorização para contar, false caso contrário
     */
    @Override
    default boolean canCount(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        return getAuthorizationManager().canRead(this, requestDTO);
    }

    /**
     * Conta o número de entidades que atendem ao critério de busca informado,
     * após verificação de autorização de leitura.
     * <p>
     * Cria o contexto de autorização e delega a contagem ao serviço base.
     *
     * @param requestDTO critério de busca e paginação
     * @return número de entidades encontradas
     */
    @Override
    default int count(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        return CountBaseService.super.count(requestDTO);
    }


    /**
     * Registra a funcionalidade do serviço de contagem no gerenciador de
     * funcionalidades.
     * <p>
     * Adiciona a funcionalidade principal deste serviço ao gerenciador,
     * permitindo o controle de acesso baseado em funcionalidades para a
     * operação de contagem.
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
