package com.ia.core.security.service.log.adapter;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationRepository;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Adaptador JPA para LogOperationRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class LogOperationJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<LogOperation, LogOperationRepository>
    implements LogOperationRepositoryPort {

    private final LogOperationRepository jpaRepository;

    public LogOperationJpaRepositoryAdapter(LogOperationRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public java.util.List<LogOperation> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<LogOperation> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public LogOperation save(LogOperation entity) {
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
     * @return LogOperationRepository JPA
     */
    public LogOperationRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public List<LogOperation> findByUserCode(String userCode) {
        return jpaRepository.findByUserCode(userCode);
    }

    @Override
    public List<LogOperation> findByPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return jpaRepository.findByDateTimeOperationBetween(inicio, fim);
    }
}
