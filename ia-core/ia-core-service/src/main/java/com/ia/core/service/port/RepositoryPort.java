package com.ia.core.service.port;

import com.ia.core.model.filter.SearchRequest;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

/**
 * Porta base para repositórios de domínio.
 * <p>
 * Define operações CRUD básicas que toda porta de repositório deve implementar.
 * Não expõe detalhes de JPA, paginação, Specification, EntityGraph, etc.
 * </p>
 *
 * @param <T> tipo de entidade
 * @param <ID> tipo de identificador
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface RepositoryPort<T, ID> {

    /**
     * Retorna todas as entidades.
     *
     * @return lista de todas as entidades
     */
    List<T> findAll();

    /**
     * Busca entidade por ID.
     *
     * @param id identificador
     * @return entidade se encontrada
     */
    Optional<T> findById(ID id);

    /**
     * Salva ou atualiza uma entidade.
     *
     * @param <S>    tipo da entidade
     * @param entity entidade a salvar
     * @return entidade salva
     */
    <S extends T> S save(S entity);

    /**
     * Remove entidade por ID.
     *
     * @param id identificador
     */
    void deleteById(ID id);

    /**
     * Verifica se entidade existe.
     *
     * @param id identificador
     * @return true se existe
     */
    boolean existsById(ID id);

    /**
     * Conta total de entidades.
     *
     * @return total
     */
    long count();

    /**
     * Registra uma ação para execução após o commit da transação corrente.
     * <p>
     * Implementação genérica independente de JPA, permitindo que adaptadores
     * de qualquer tecnologia a reutilizem.
     *
     * @param afterCommit ação a executar após o commit
     */
    default void registerTransactionSynchronization(Runnable afterCommit) {
        if (!org.springframework.transaction.support.TransactionSynchronizationManager
                .isSynchronizationActive()) {
            afterCommit.run();
            return;
        }
        org.springframework.transaction.support.TransactionSynchronizationManager
            .registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        afterCommit.run();
                    }
                });
    }

    /**
     * Executa a busca paginada segundo a requisição.
     * <p>
     * Operação neutra de tecnologia: adaptadores traduzem a requisição para
     * o mecanismo de persistência. A implementação padrão não é suportada.
     *
     * @param request filtros, paginação e ordenação
     * @return página com os registros encontrados
     */
    default Page<T> findAll(SearchRequest request) {
        throw new UnsupportedOperationException("findAll(SearchRequest) nao implementado");
    }

    /**
     * Conta os registros segundo a requisição.
     *
     * @param request filtros da busca
     * @return total de registros
     */
    default int count(SearchRequest request) {
        throw new UnsupportedOperationException("count(SearchRequest) nao implementado");
    }
}