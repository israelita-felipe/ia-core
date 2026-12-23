package com.ia.core.security.service.role.adapter;

import com.ia.core.security.model.role.Role;
import com.ia.core.security.service.role.RoleRepository;
import com.ia.core.security.service.role.port.RoleRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador JPA para RoleRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class RoleJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Role, RoleRepository>
    implements RoleRepositoryPort {

    private final RoleRepository jpaRepository;

    public RoleJpaRepositoryAdapter(RoleRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public java.util.List<Role> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Role> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Role save(Role entity) {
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
     * @return RoleRepository JPA
     */
    public RoleRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public Optional<Role> findByName(String name) {
        return jpaRepository.findByName(name);
    }
}
