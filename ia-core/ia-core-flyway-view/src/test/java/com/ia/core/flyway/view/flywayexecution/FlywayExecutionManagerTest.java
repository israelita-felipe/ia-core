package com.ia.core.flyway.view.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.FlywayExecutionUseCase;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do manager de execuções do Flyway, que consome o caso de uso.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FlywayExecutionManager")
class FlywayExecutionManagerTest {

  @Mock
  private FlywayExecutionUseCase<FlywayExecution, FlywayExecutionDTO<FlywayExecution>> useCase;

  @Mock
  private CoreSecurityAuthorizationManager authorizationManager;

  private FlywayExecutionManager<FlywayExecution, FlywayExecutionDTO<FlywayExecution>> manager;

  /**
   * Cria o manager sobre a configuração real.
   */
  @BeforeEach
  void setUp() {
    manager = new FlywayExecutionManager<>(
        new FlywayExecutionManagerConfig<>(useCase, authorizationManager));
  }

  @Test
  @DisplayName("expõe o caso de uso e o gerenciador de autorização configurados")
  void getUseCase_deveExporUseCase() {
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getConfig().getAuthorizationManager())
        .isSameAs(authorizationManager);
  }

  @Test
  @DisplayName("devolve o nome do tipo de funcionalidade")
  void getFunctionalityTypeName_deveDevolverNome() {
    assertThat(manager.getFunctionalityTypeName())
        .isEqualTo(FlywayExecutionTranslator.FLYWAY_EXECUTION);
  }

  @Test
  @DisplayName("delega as consultas de execuções bem-sucedidas e falhadas")
  void consultas_devemDelegar() {
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    Page<FlywayExecutionDTO<FlywayExecution>> page = Page.empty();
    when(useCase.findAllSuccessful(request)).thenReturn(page);
    when(useCase.findAllFailed(request)).thenReturn(page);

    assertThat(manager.listSuccessful(request)).isSameAs(page);
    assertThat(manager.findAllSuccessful(request)).isSameAs(page);
    assertThat(manager.listFailed(request)).isSameAs(page);
    assertThat(manager.findAllFailed(request)).isSameAs(page);

    verify(useCase, org.mockito.Mockito.times(2)).findAllSuccessful(request);
    verify(useCase, org.mockito.Mockito.times(2)).findAllFailed(request);
  }

  @Test
  @DisplayName("delega as operações de execução do Flyway")
  void operacoesDeExecucao_devemDelegar() {
    FlywayMigrationResultDTO result = mock(FlywayMigrationResultDTO.class);
    when(useCase.migrate()).thenReturn(result);
    when(useCase.migrateToVersion("1.5.0")).thenReturn(result);
    when(useCase.repair()).thenReturn(result);
    when(useCase.baseline("1", "baseline")).thenReturn(result);
    when(useCase.validate()).thenReturn(result);
    when(useCase.clean()).thenReturn(result);

    assertThat(manager.migrate()).isSameAs(result);
    assertThat(manager.migrateToVersion("1.5.0")).isSameAs(result);
    assertThat(manager.repair()).isSameAs(result);
    assertThat(manager.baseline("1", "baseline")).isSameAs(result);
    assertThat(manager.validate()).isSameAs(result);
    assertThat(manager.clean()).isSameAs(result);

    verify(useCase).migrate();
    verify(useCase).migrateToVersion("1.5.0");
    verify(useCase).repair();
    verify(useCase).baseline("1", "baseline");
    verify(useCase).validate();
    verify(useCase).clean();
  }
}
