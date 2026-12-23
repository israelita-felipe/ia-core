package com.ia.core.quartz.adapter;

import com.ia.core.quartz.model.scheduler.SchedulerConfig;
import com.ia.core.quartz.port.SchedulerConfigRepositoryPort;
import com.ia.core.quartz.service.SchedulerConfigRepository;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

/**
 * Adaptador JPA para SchedulerConfigRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class SchedulerConfigJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<SchedulerConfig, SchedulerConfigRepository>
    implements SchedulerConfigRepositoryPort {

    private final SchedulerConfigRepository jpaRepository;

    public SchedulerConfigJpaRepositoryAdapter(SchedulerConfigRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public java.util.List<SchedulerConfig> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<SchedulerConfig> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public SchedulerConfig save(SchedulerConfig entity) {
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
     * @return SchedulerConfigRepository JPA
     */
    public SchedulerConfigRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public Optional<SchedulerConfig> findByJobClassName(String jobClassName) {
    return jpaRepository.findByJobClassName(jobClassName);
  }

  @Override
  public List<SchedulerConfig> findAllActiveWithPeriodicidade(boolean ativo) {
    return jpaRepository.findAllActiveWithPeriodicidade(ativo);
  }
}
