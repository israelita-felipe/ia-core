package com.ia.core.quartz.model.periodicidade.port;

import com.ia.core.quartz.model.periodicidade.Periodicidade;

import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para Periodicidade.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de
 * {@link Periodicidade}, sem expor detalhes de JPA/Hibernate.
 * </p>
 * <p>
 * Este módulo é de modelo e não depende de {@code ia-core-service}; por isso a
 * porta declara seu próprio contrato CRUD em vez de estender
 * {@code com.ia.core.service.port.RepositoryPort}.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface PeriodicidadeRepositoryPort {

    /**
     * Retorna todas as entidades.
     *
     * @return lista de todas as entidades
     */
    List<Periodicidade> findAll();

    /**
     * Busca entidade por ID.
     *
     * @param id identificador
     * @return entidade se encontrada
     */
    Optional<Periodicidade> findById(Long id);

    /**
     * Salva ou atualiza uma entidade.
     *
     * @param entity entidade a salvar
     * @return entidade salva
     */
    Periodicidade save(Periodicidade entity);

    /**
     * Remove entidade por ID.
     *
     * @param id identificador
     */
    void deleteById(Long id);

    /**
     * Verifica se entidade existe.
     *
     * @param id identificador
     * @return true se existe
     */
    boolean existsById(Long id);

    /**
     * Conta total de entidades.
     *
     * @return total
     */
    long count();

  List<Periodicidade> findAtivos();
}
