package com.ia.core.llm.service.prompt.adapter;

import com.ia.core.service.port.RepositoryPort;
import com.ia.core.llm.model.prompt.Prompt;
import com.ia.core.llm.service.prompt.PromptRepository;
import com.ia.core.llm.service.prompt.port.PromptRepositoryPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para PromptRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class PromptJpaRepositoryAdapter implements PromptRepositoryPort {

    private final PromptRepository jpaRepository;

    public PromptJpaRepositoryAdapter(PromptRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Prompt> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Prompt> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Prompt save(Prompt entity) {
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
    public PromptRepository getJpaRepository() {
        return jpaRepository;
    }
}
