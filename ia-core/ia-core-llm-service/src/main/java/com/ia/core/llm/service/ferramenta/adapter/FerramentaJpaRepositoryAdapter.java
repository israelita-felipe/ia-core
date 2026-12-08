package com.ia.core.llm.service.ferramenta.adapter;

import com.ia.core.service.port.RepositoryPort;
import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.service.ferramenta.FerramentaRepository;
import com.ia.core.llm.service.ferramenta.port.FerramentaRepositoryPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para FerramentaRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class FerramentaJpaRepositoryAdapter implements FerramentaRepositoryPort {

    private final FerramentaRepository jpaRepository;

    public FerramentaJpaRepositoryAdapter(FerramentaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Ferramenta> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Ferramenta> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Ferramenta save(Ferramenta entity) {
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
    public FerramentaRepository getJpaRepository() {
        return jpaRepository;
    }
}
