package com.ia.core.security.view.role;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.role.RoleDTO;
import com.ia.core.security.service.model.role.RoleUseCase;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Classe que representa as configurações para role manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a RoleManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class RoleManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<RoleDTO> {

  /**
   * @param useCase              caso de uso de papéis
   * @param authorizationManager gestor de autorizações
   */
  public RoleManagerConfig(RoleUseCase useCase,
                           CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }

}
