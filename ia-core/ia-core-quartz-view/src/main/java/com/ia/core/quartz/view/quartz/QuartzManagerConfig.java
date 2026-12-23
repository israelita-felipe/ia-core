package com.ia.core.quartz.view.quartz;

import com.ia.core.quartz.service.model.scheduler.SchedulerUseCase;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Classe que representa as configurações para quartz manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a QuartzManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class QuartzManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<SchedulerConfigDTO> {

  /**
   * @param useCase              caso de uso do scheduler
   * @param authorizationManager gerenciador de autorização
   */
  public QuartzManagerConfig(SchedulerUseCase useCase,
                             CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }

}
