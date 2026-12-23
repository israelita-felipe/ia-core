package com.ia.core.quartz.model.periodicidade.adapter;

import com.ia.core.quartz.model.periodicidade.Periodicidade;
import com.ia.core.quartz.model.periodicidade.port.PeriodicidadeRepositoryPort;
import com.ia.core.quartz.model.periodicidade.repository.PeriodicidadeRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para {@link PeriodicidadeRepositoryPort}.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class PeriodicidadeJpaRepositoryAdapter implements PeriodicidadeRepositoryPort {

    private final PeriodicidadeRepository jpaRepository;

    public PeriodicidadeJpaRepositoryAdapter(PeriodicidadeRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Periodicidade> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Periodicidade> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Periodicidade save(Periodicidade entity) {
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

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return PeriodicidadeRepository JPA
     */
    public PeriodicidadeRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public List<Periodicidade> findAtivos() {
    return jpaRepository.findByAtivoTrue();
  }
}
