package com.ia.core.flyway.service.flywayexecution.port;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para FlywayExecution.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de FlywayExecution,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface FlywayExecutionRepositoryPort extends RepositoryPort<FlywayExecution, Long> {


  Optional<FlywayExecution> findByMigrationVersion(String versao);
  List<FlywayExecution> findBySuccessTrue();
}
