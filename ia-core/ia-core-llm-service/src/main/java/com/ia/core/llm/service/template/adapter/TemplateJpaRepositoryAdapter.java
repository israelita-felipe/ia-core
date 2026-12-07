package com.ia.core.llm.service.template.adapter;

import com.ia.core.service.port.RepositoryPort;
import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.service.template.TemplateRepository;
import com.ia.core.llm.service.template.port.TemplateRepositoryPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para TemplateRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class TemplateJpaRepositoryAdapter implements TemplateRepositoryPort {

    private final TemplateRepository jpaRepository;

    public TemplateJpaRepositoryAdapter(TemplateRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Template> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Template> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Template save(Template entity) {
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
    public TemplateRepository getJpaRepository() {
        return jpaRepository;
    }
}
