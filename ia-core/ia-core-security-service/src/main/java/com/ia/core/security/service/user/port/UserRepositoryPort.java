package com.ia.core.security.service.user.port;

import com.ia.core.security.model.user.User;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para User.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de User,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface UserRepositoryPort extends RepositoryPort<User, Long> {

    Optional<User> findByUserName(String userName);
    List<User> findAtivos();
    boolean existsByUserCode(String userCode);

  Optional<User> findByUserCode(String userCode);
}
