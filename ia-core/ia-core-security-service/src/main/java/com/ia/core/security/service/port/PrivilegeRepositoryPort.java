package com.ia.core.security.service.privilege.port;

import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para Privilege.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Privilege,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface PrivilegeRepositoryPort extends RepositoryPort<Privilege, Long> {

}
