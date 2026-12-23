package com.ia.core.service.adapter;

import com.ia.core.model.specification.SearchSpecification;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.service.port.RepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

/**
 * Base para adaptadores JPA de {@link RepositoryPort}.
 * <p>
 * Implementa as operações CRUD da porta delegando ao repositório Spring Data,
 * evitando repetição em cada adapter concreto.
 *
 * @param <T> tipo da entidade
 * @param <R> tipo do repositório Spring Data
 * @author Israel Araújo
 * @since 1.0.0
 * @see RepositoryPort
 */
public abstract class AbstractJpaRepositoryAdapter<T, R extends JpaRepository<T, Long>
    & JpaSpecificationExecutor<T>>
    implements RepositoryPort<T, Long> {

  private final R jpaRepository;

  /**
   * @param jpaRepository repositório Spring Data subjacente
   */
  protected AbstractJpaRepositoryAdapter(R jpaRepository) {
    this.jpaRepository = jpaRepository;
  }

  /**
   * @return repositório Spring Data subjacente
   */
  protected R getJpaRepository() {
    return jpaRepository;
  }

  @Override
  public List<T> findAll() {
    return jpaRepository.findAll();
  }

  @Override
  public Optional<T> findById(Long id) {
    return jpaRepository.findById(id);
  }

  @Override
  public <S extends T> S save(S entity) {
    return jpaRepository.save(entity);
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
  public Page<T> findAll(SearchRequest request) {
    Specification<T> specification = new SearchSpecification<>(request);
    return jpaRepository.findAll(specification,
        SearchSpecification.getPageable(request.getPage(), request.getSize()));
  }

  @Override
  public int count(SearchRequest request) {
    return (int) jpaRepository.count(new SearchSpecification<>(request));
  }
}
