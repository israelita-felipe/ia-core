package com.ia.core.llm.service.skill.adapter;

import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.service.skill.SkillRepository;
import com.ia.core.llm.service.skill.port.SkillRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import com.ia.core.llm.model.skill.SkillTipo;

/**
 * Adaptador JPA para SkillRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class SkillJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Skill, SkillRepository>
    implements SkillRepositoryPort {

    private final SkillRepository jpaRepository;

    public SkillJpaRepositoryAdapter(SkillRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Skill> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Skill> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Skill save(Skill entity) {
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
    public SkillRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public List<Skill> findByTipo(SkillTipo tipo) {
        return jpaRepository.findByTipo(tipo);
    }

    @Override
    public List<Skill> findAtivos() {
        return jpaRepository.findByAtivoTrue();
    }
}
