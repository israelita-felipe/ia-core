package com.ia.core.flyway.view.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.CountSecuredViewBaseManager;
import com.ia.core.security.view.manager.FindSecuredViewBaseManager;
import com.ia.core.security.view.manager.ListSecuredViewBaseManager;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import org.springframework.data.domain.Page;

/**
 * Manager para operações de FlywayExecution.
 * <p>
 * Implementa o caso de uso para gerenciamento de execuções de migrations do
 * Flyway na camada de visualização. Atua como proxy para as operações do
 * serviço, delegando chamadas ao cliente Feign.
 *
 * @author Israel Araújo
 * @see FlywayExecutionUseCase
 * @since 1.0.0
 */
public class FlywayExecutionManager<TModel extends FlywayExecution, T extends FlywayExecutionDTO<TModel>>
    extends DefaultBaseManager<T>
    implements CountSecuredViewBaseManager<T>,
    FindSecuredViewBaseManager<T>,
    ListSecuredViewBaseManager<T>, FlywayExecutionUseCase<TModel, T> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FlywayExecutionManager.class);


    public FlywayExecutionManager(FlywayExecutionManagerConfig<TModel, T> config) {
        super(config);
    }


    @Override
    public FlywayExecutionManagerConfig<TModel, T> getConfig() {
        return (FlywayExecutionManagerConfig<TModel, T>) super.getConfig();
    }

    @Override
    public FlywayExecutionClient<T> getClient() {
        return getConfig().getClient();
    }

    @Override
    public String getFunctionalityTypeName() {
        return FlywayExecutionTranslator.FLYWAY_EXECUTION;
    }

    @Override
    public CoreSecurityAuthorizationManager getAuthorizationManager() {
        return getConfig().getAuthorizationManager();
    }


    @Override
    public Page<T> listSuccessful(SearchRequestDTO request) {
        return getClient().findAllSuccessful(request);
    }

    // =========================================================================
    // Operacoes de execucao do Flyway
    // =========================================================================

    @Override
    public Page<T> listFailed(SearchRequestDTO request) {
        return getClient().findAllFailed(request);
    }

    @Override
    public FlywayMigrationResultDTO migrate() {
        return getClient().migrate();
    }

    @Override
    public FlywayMigrationResultDTO migrateToVersion(String targetVersion) {
        return getClient().migrateToVersion(targetVersion);
    }

    @Override
    public FlywayMigrationResultDTO repair() {
        return getClient().repair();
    }

    @Override
    public FlywayMigrationResultDTO baseline(String version, String description) {
        return getClient().baseline(version, description);
    }

    @Override
    public FlywayMigrationResultDTO validate() {
        return getClient().validate();
    }

    @Override
    public FlywayMigrationResultDTO clean() {
        return getClient().clean();
    }

}
