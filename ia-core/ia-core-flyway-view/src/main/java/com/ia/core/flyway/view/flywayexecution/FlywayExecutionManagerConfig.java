package com.ia.core.flyway.view.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import lombok.Getter;

/**
 * Configuração de injeção de dependência para FlywayExecutionManager.
 * <p>
 * Fornece as dependências necessárias para o manager, incluindo o cliente
 * Feign e o gerenciador de autorizações.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
public class FlywayExecutionManagerConfig<TModel extends FlywayExecution, T extends FlywayExecutionDTO<TModel>>
    extends DefaultSecuredViewBaseMangerConfig<T> {

    /**
     * @param useCase              {@link FlywayExecutionUseCase} de comunicação
     * @param authorizationManager {@link CoreSecurityAuthorizationManager}
     */
    public FlywayExecutionManagerConfig(FlywayExecutionUseCase<TModel, T> useCase,
                                        CoreSecurityAuthorizationManager authorizationManager) {
        super(useCase, authorizationManager);
    }
}
