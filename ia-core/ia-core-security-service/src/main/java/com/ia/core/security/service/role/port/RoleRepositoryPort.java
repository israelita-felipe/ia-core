package com.ia.core.security.service.role.port;

import com.ia.core.security.model.role.Role;
import com.ia.core.service.port.RepositoryPort;
import java.util.Optional;

/**
 * Porta de persistência para Role.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Role,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface RoleRepositoryPort extends RepositoryPort<Role, Long> {

    Optional<Role> findByName(String name);
}
