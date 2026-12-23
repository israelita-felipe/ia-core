package com.ia.core.security.view.privilege;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.privilege.PrivilegeUseCase;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import org.springframework.stereotype.Component;

/**
 * Classe que representa as configurações para privilege manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class PrivilegeManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<PrivilegeDTO> {

  /**
   * @param useCase              caso de uso de privilégios
   * @param authorizationManager gestor de autorizações
   */
  public PrivilegeManagerConfig(PrivilegeUseCase useCase,
                                CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase, authorizationManager);
  }

}
