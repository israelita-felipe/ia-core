package com.ia.core.quartz.port;

import com.ia.core.quartz.model.scheduler.SchedulerConfig;
import com.ia.core.service.port.RepositoryPort;
import java.util.Optional;
import java.util.List;

/**
 * Porta de persistência para SchedulerConfig.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de SchedulerConfig,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface SchedulerConfigRepositoryPort extends RepositoryPort<SchedulerConfig, Long> {


  Optional<SchedulerConfig> findByJobClassName(String jobClassName);

  List<SchedulerConfig> findAllActiveWithPeriodicidade(boolean ativo);
}
