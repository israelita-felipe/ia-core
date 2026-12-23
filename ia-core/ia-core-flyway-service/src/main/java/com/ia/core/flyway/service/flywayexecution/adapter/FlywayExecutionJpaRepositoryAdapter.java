package com.ia.core.flyway.service.flywayexecution.adapter;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.flywayexecution.FlywayExecutionRepository;
import com.ia.core.flyway.service.flywayexecution.port.FlywayExecutionRepositoryPort;
import com.ia.core.model.filter.SearchRequest;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para FlywayExecutionRepositoryPort.
 * <p>
 * <strong>Não é um componente do container.</strong> Assim como
 * {@link FlywayExecutionRepository}, esta classe é parametrizada pelo tipo concreto da entidade e
 * deve ser <strong>estendida pela aplicação hospedeira</strong>, que declara o componente (ou
 * repositório) com a sua entidade concreta — por exemplo:
 * </p>
 * <pre>{@code
 * @Component
 * public class MinhaFlywayExecutionJpaRepositoryAdapter
 *     extends FlywayExecutionJpaRepositoryAdapter<MinhaFlywayExecution> {
 *
 *     public MinhaFlywayExecutionJpaRepositoryAdapter(MinhaFlywayExecutionRepository repository) {
 *         super(repository);
 *     }
 * }
 * }</pre>
 *
 * @param <T> tipo concreto da entidade de execução de migração
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FlywayExecutionJpaRepositoryAdapter<T extends FlywayExecution>
    implements FlywayExecutionRepositoryPort {

    /**
     * Repositório JPA da entidade de execução de migração.
     */
    private final FlywayExecutionRepository<T> jpaRepository;

    /**
     * Cria o adaptador associando o repositório JPA que atende a porta de persistência.
     *
     * @param jpaRepository repositório JPA da entidade
     */
    public FlywayExecutionJpaRepositoryAdapter(FlywayExecutionRepository<T> jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<FlywayExecution> findAll() {
        return List.copyOf(jpaRepository.findAll());
    }

    @Override
    public Optional<FlywayExecution> findById(Long id) {
        return jpaRepository.findById(id).map(FlywayExecution.class::cast);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public FlywayExecution save(FlywayExecution entity) {
        return (FlywayExecution) ((FlywayExecutionRepository) jpaRepository).save(entity);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public Page<FlywayExecution> findAll(SearchRequest request) {
        return jpaRepository.findAll(request).map(FlywayExecution.class::cast);
    }

    @Override
    public int count(SearchRequest request) {
        return jpaRepository.count(request);
    }

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return repositório JPA
     */
    public FlywayExecutionRepository<T> getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public Optional<FlywayExecution> findByMigrationVersion(String versao) {
    return jpaRepository.findByMigrationVersion(versao).map(FlywayExecution.class::cast);
  }

  @Override
  public List<FlywayExecution> findBySuccessTrue() {
    return jpaRepository.findBySuccessTrue().stream().map(FlywayExecution.class::cast).toList();
  }
}
