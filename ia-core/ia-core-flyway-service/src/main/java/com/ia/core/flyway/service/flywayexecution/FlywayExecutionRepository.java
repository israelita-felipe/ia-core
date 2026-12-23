package com.ia.core.flyway.service.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;
import java.util.Optional;

/**
 * Repository para entidade FlywayExecution.
 * <p>
 * Fornece métodos específicos para buscar execuções de migrations do Flyway. Os
 * dados são somente leitura pois são gerenciados automaticamente pelo Flyway.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@NoRepositoryBean
public interface FlywayExecutionRepository<T extends FlywayExecution>
    extends BaseEntityRepository<T> {


  Optional<T> findByMigrationVersion(String migrationVersion);
  List<T> findBySuccessTrue();
}
