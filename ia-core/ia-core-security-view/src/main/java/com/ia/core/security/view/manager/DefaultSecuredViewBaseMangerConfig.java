package com.ia.core.security.view.manager;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.usecase.CrudUseCase;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import lombok.Getter;

import java.io.Serializable;


/**
 * Classe de configuração para default secured view base manger.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a DefaultSecuredViewBaseMangerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class DefaultSecuredViewBaseMangerConfig<D extends DTO<? extends Serializable>>
  extends DefaultBaseManagerConfig<D> {
  /** Gestor de autorizações */
  @Getter
  private final CoreSecurityAuthorizationManager authorizationManager;


  /**
   * @param useCase              caso de uso de comunicação
   * @param authorizationManager gestor de autorizações
   */
  public DefaultSecuredViewBaseMangerConfig(CrudUseCase<D> useCase,
                                             CoreSecurityAuthorizationManager authorizationManager) {
    super(useCase);
    this.authorizationManager = authorizationManager;
  }
}
