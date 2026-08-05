package com.ia.core.security.service.authorization;

/**
 * Interface segregada para fornecer gerenciamento de autorização.
 *
 * Princípio: ISP (Interface Segregation Principle)
 * Responsabilidade Única: Fornecer acesso ao gerenciador de autorização.
 *
 * @author Israel Araújo
 */
public interface HasAuthorizationManager {

  /**
   * Obtém o gerenciador de autorização baseado em funcionalidades.
   *
   * @return {@link CoreAuthorizationManager}
   */
  CoreAuthorizationManager getAuthorizationManager();
}
