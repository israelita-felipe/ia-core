package com.ia.core.flyway.view.flywayexecution;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link FlywayExecutionUseCase}.
 *
 * @param <T> tipo da entidade de execução
 * @param <D> tipo do DTO de execução
 * @author Israel Araújo
 * @since 1.0.0
 * @see FlywayExecutionUseCase
 * @see FlywayExecutionClient
 */
@Component
public class FlywayExecutionUseCaseFeignAdapter<
    T extends FlywayExecution, D extends FlywayExecutionDTO<T>>
    implements FlywayExecutionUseCase<T, D>, ValidationUseCase<D> {

  private final FlywayExecutionClient<D> client;

  /**
   * @param client cliente Feign de execução do Flyway
   */
  public FlywayExecutionUseCaseFeignAdapter(FlywayExecutionClient<D> client) {
    this.client = client;
  }

  @Override
  public int count(SearchRequestDTO requestDTO) {
    return client.count(requestDTO);
  }

  @Override
  public D find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<D> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Page<D> findAllSuccessful(SearchRequestDTO request) {
    return client.findAllSuccessful(request);
  }

  @Override
  public Page<D> findAllFailed(SearchRequestDTO request) {
    return client.findAllFailed(request);
  }

  @Override
  public Page<D> listSuccessful(SearchRequestDTO request) {
    return client.findAllSuccessful(request);
  }

  @Override
  public Page<D> listFailed(SearchRequestDTO request) {
    return client.findAllFailed(request);
  }

  @Override
  public FlywayMigrationResultDTO migrate() {
    return client.migrate();
  }

  @Override
  public FlywayMigrationResultDTO migrateToVersion(String targetVersion) {
    return client.migrateToVersion(targetVersion);
  }

  @Override
  public FlywayMigrationResultDTO repair() {
    return client.repair();
  }

  @Override
  public FlywayMigrationResultDTO baseline(String version, String description) {
    return client.baseline(version, description);
  }

  @Override
  public FlywayMigrationResultDTO validate() {
    return client.validate();
  }

  @Override
  public FlywayMigrationResultDTO clean() {
    return client.clean();
  }

  @Override
  public Collection<String> validate(D dto) {
    return client.validate(dto);
  }
}
