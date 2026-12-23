package com.ia.core.security.service.log.port;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Porta de persistência para LogOperation.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de LogOperation,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface LogOperationRepositoryPort extends RepositoryPort<LogOperation, Long> {

    List<LogOperation> findByUserCode(String userCode);
    List<LogOperation> findByPeriodo(LocalDateTime inicio, LocalDateTime fim);
}
