package com.ia.core.llm.service.agente.adapter;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.service.agente.AgenteRepository;
import com.ia.core.llm.service.agente.port.AgenteRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para AgenteRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class AgenteJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Agente, AgenteRepository>
    implements AgenteRepositoryPort {

    private final AgenteRepository jpaRepository;

    public AgenteJpaRepositoryAdapter(AgenteRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Agente> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Agente> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Agente save(Agente entity) {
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
    public AgenteRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public Optional<Agente> findByIdentificador(String identificador) {
        return jpaRepository.findByIdentificador(identificador);
    }

    @Override
    public List<Agente> findAtivos() {
        return jpaRepository.findByAtivoTrue();
    }
}
