package com.ia.core.view.manager;

import com.ia.core.service.usecase.CrudUseCase;

import java.io.Serializable;


/**
 * Classe de configuração para default base manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a DefaultBaseManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class DefaultBaseManagerConfig<T extends Serializable>
  extends AbstractBaseManagerConfig<T> {

  /**
   * @param useCase {@link CrudUseCase} de comunicação
   */
  public DefaultBaseManagerConfig(CrudUseCase<T> useCase) {
    super(useCase);
  }

}
