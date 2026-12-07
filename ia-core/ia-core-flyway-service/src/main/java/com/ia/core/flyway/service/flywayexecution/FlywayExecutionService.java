package com.ia.core.flyway.service.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import org.springframework.stereotype.Service;

/**
 * Implementacao concreta do servico de execucao do Flyway.
 * <p>
 * Fornece todas as operacoes do uso do caso FlywayExecutionUseCase,
 * incluindo consultas ao historico e operacoes de execucao de migrations
 * (migrate, repair, baseline, validate, clean).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
public class FlywayExecutionService
    extends AbstractFlywayExecutionService<FlywayExecution, FlywayExecutionDTO<FlywayExecution>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FlywayExecutionService.class);


    /**
     * @param config configuracao do servico (nao pode ser nula)
     */
    public FlywayExecutionService(
        FlywayExecutionServiceConfig<FlywayExecution, FlywayExecutionDTO<FlywayExecution>> config) {
        super(config);
    }

    @Override
    public String getFunctionalityTypeName() {
        return FlywayExecutionTranslator.FLYWAY_EXECUTION;
    }
}
