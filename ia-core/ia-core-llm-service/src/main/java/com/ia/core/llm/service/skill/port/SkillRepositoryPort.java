package com.ia.core.llm.service.skill.port;

import com.ia.core.llm.model.skill.Skill;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import com.ia.core.llm.model.skill.SkillTipo;

/**
 * Porta de persistência para Skill.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Skill,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface SkillRepositoryPort extends RepositoryPort<Skill, Long> {

    List<Skill> findByTipo(SkillTipo tipo);
    List<Skill> findAtivos();
}
