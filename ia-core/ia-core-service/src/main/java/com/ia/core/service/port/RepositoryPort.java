package com.ia.core.service.port;

import java.io.Serializable;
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
public interface RepositoryPort<T, ID extends Serializable> {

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
     * @param entity entidade a salvar
     * @return entidade salva
     */
    T save(T entity);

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
}