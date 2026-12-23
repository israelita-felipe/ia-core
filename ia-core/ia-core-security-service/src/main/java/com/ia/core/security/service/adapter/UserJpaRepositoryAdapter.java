package com.ia.core.security.service.user.adapter;

import com.ia.core.security.model.user.User;
import com.ia.core.security.service.user.UserRepository;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

/**
 * Adaptador JPA para UserRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class UserJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<User, UserRepository>
    implements UserRepositoryPort {

    private final UserRepository jpaRepository;

    public UserJpaRepositoryAdapter(UserRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public java.util.List<User> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public User save(User entity) {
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
     * @return UserRepository JPA
     */
    public UserRepository getJpaRepository() {
        return jpaRepository;
    }

    @Override
    public Optional<User> findByUserName(String userName) {
        return jpaRepository.findByUserName(userName);
    }

    @Override
    public List<User> findAtivos() {
        return jpaRepository.findByEnabledTrue();
    }

    @Override
    public boolean existsByUserCode(String userCode) {
        return jpaRepository.existsByUserCode(userCode);
    }

  @Override
  public Optional<User> findByUserCode(String userCode) {
    return jpaRepository.findByUserCode(userCode);
  }
}
