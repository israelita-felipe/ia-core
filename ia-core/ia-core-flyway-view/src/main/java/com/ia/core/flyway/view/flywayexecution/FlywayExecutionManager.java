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
 * Consome o caso de uso para gerenciamento de execuções de migrations do
 * Flyway na camada de visualização. Atua como proxy para as operações do
 * serviço, delegando chamadas ao {@link FlywayExecutionUseCase}.
 *
 * @author Israel Araújo
 * @see FlywayExecutionUseCase
 * @since 1.0.0
 */
public class FlywayExecutionManager<TModel extends FlywayExecution, T extends FlywayExecutionDTO<TModel>>
    extends DefaultBaseManager<T>
    implements CountSecuredViewBaseManager<T>,
    FindSecuredViewBaseManager<T>,
    ListSecuredViewBaseManager<T> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FlywayExecutionManager.class);


    public FlywayExecutionManager(FlywayExecutionManagerConfig<TModel, T> config) {
        super(config);
    }


    @Override
    public FlywayExecutionManagerConfig<TModel, T> getConfig() {
        return (FlywayExecutionManagerConfig<TModel, T>) super.getConfig();
    }

    @Override
    @SuppressWarnings("unchecked")
    public FlywayExecutionUseCase<TModel, T> getUseCase() {
        return (FlywayExecutionUseCase<TModel, T>) super.getUseCase();
    }

    @Override
    public String getFunctionalityTypeName() {
        return FlywayExecutionTranslator.FLYWAY_EXECUTION;
    }

    @Override
    public CoreSecurityAuthorizationManager getAuthorizationManager() {
        return getConfig().getAuthorizationManager();
    }


    public Page<T> listSuccessful(SearchRequestDTO request) {
        return getUseCase().findAllSuccessful(request);
    }

    // =========================================================================
    // Operacoes de execucao do Flyway
    // =========================================================================

    public Page<T> listFailed(SearchRequestDTO request) {
        return getUseCase().findAllFailed(request);
    }

    public FlywayMigrationResultDTO migrate() {
        return getUseCase().migrate();
    }

    public FlywayMigrationResultDTO migrateToVersion(String targetVersion) {
        return getUseCase().migrateToVersion(targetVersion);
    }

    public FlywayMigrationResultDTO repair() {
        return getUseCase().repair();
    }

    public FlywayMigrationResultDTO baseline(String version, String description) {
        return getUseCase().baseline(version, description);
    }

    public FlywayMigrationResultDTO validate() {
        return getUseCase().validate();
    }

    public FlywayMigrationResultDTO clean() {
        return getUseCase().clean();
    }


  public org.springframework.data.domain.Page<T> findAllSuccessful(
      com.ia.core.service.dto.request.SearchRequestDTO request) {
    return getUseCase().findAllSuccessful(request);
  }

  public org.springframework.data.domain.Page<T> findAllFailed(
      com.ia.core.service.dto.request.SearchRequestDTO request) {
    return getUseCase().findAllFailed(request);
  }
}
