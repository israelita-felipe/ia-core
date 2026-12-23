package com.ia.core.quartz.view.quartz;

import com.ia.core.quartz.service.model.scheduler.SchedulerUseCase;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes do manager unificado do Quartz.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("QuartzManager")
class QuartzManagerTest {

  @Mock
  private SchedulerUseCase useCase;

  @Mock
  private CoreSecurityAuthorizationManager authorizationManager;

  private QuartzManager manager;

  /**
   * Cria o manager sobre a configuração real.
   */
  @BeforeEach
  void setUp() {
    manager = new QuartzManager(
        new QuartzManagerConfig(useCase, authorizationManager));
  }

  @Test
  @DisplayName("expõe o caso de uso configurado")
  void getUseCase_deveExporUseCase() {
    assertThat(manager.getUseCase()).isSameAs(useCase);
    assertThat(manager.getConfig().getAuthorizationManager())
        .isSameAs(authorizationManager);
  }

  @Test
  @DisplayName("devolve o nome do tipo de funcionalidade")
  void getFunctionalityTypeName_deveDevolverNome() {
    assertThat(manager.getFunctionalityTypeName())
        .isEqualTo(SchedulerConfigTranslator.SCHEDULER_CONFIG);
  }

  @Test
  @DisplayName("delega as classes de job disponíveis ao cliente")
  void getAvaliableJobClasses_deveDelegar() {
    Map<String, String> classes = Map.of("com.ia.core.Job", "Job");
    when(useCase.getAvaliableJobClasses()).thenReturn(classes);

    assertThat(manager.getAvaliableJobClasses()).isSameAs(classes);
  }
}
