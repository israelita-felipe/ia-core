package com.ia.core.security.service.user;

import com.ia.core.security.model.user.User;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

/**
 * Classe que representa o acesso a dados de user.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserRepository
 * dentro do sistema.
 *
 * @since 1.0
 */

public interface UserRepository
  extends BaseEntityRepository<User> {

  @Query("select u from User u where u.userCode = :userCode")
  Optional<User> findByUserCode(@Param("userCode") String userCode);
    Optional<User> findByUserName(String userName);
    List<User> findByEnabledTrue();
    boolean existsByUserCode(String userCode);
}
