package com.ia.core.security.service.privilege.adapter;

import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.service.privilege.PrivilegeRepository;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;
import com.ia.core.security.model.privilege.PrivilegeType;

/**
 * Adaptador JPA para PrivilegeRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class PrivilegeJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Privilege, PrivilegeRepository>
    implements PrivilegeRepositoryPort {

    private final PrivilegeRepository jpaRepository;

    public PrivilegeJpaRepositoryAdapter(PrivilegeRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public java.util.List<Privilege> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Privilege> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Privilege save(Privilege entity) {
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
     * @return PrivilegeRepository JPA
     */
    public PrivilegeRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public List<Privilege> findByType(PrivilegeType type) {
        return jpaRepository.findByType(type);
    }

  @Override
  public boolean existsByName(String name) {
    return jpaRepository.existsByName(name);
  }
}
