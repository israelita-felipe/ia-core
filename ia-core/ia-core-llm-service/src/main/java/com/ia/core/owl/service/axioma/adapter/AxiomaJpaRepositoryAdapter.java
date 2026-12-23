package com.ia.core.owl.service.axioma.adapter;

import com.ia.core.owl.model.axiom.Axioma;
import com.ia.core.owl.service.axioma.AxiomaRepository;
import com.ia.core.owl.service.axioma.port.AxiomaRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para AxiomaRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class AxiomaJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Axioma, AxiomaRepository>
    implements AxiomaRepositoryPort {

    private final AxiomaRepository jpaRepository;

    public AxiomaJpaRepositoryAdapter(AxiomaRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Axioma> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Axioma> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Axioma save(Axioma entity) {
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
     * @return repositório JPA
     */
    public AxiomaRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public List<Axioma> findAtivos() {
        return jpaRepository.findByAtivoTrue();
    }
}
