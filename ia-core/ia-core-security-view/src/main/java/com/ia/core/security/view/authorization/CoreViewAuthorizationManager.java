package com.ia.core.security.view.authorization;

import lombok.Getter;
import lombok.Setter;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
/**
 * Classe que representa o gerenciamento de core view authorization.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a CoreViewAuthorizationManager
 * dentro do sistema.
 *
 * @since 1.0
 */

public abstract class CoreViewAuthorizationManager
  implements CoreSecurityViewAuthorizationManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreViewAuthorizationManager.class);


  @Getter
  private Map<Class<?>, Set<String>> accessMap = new ConcurrentHashMap<>();
  @Getter
  private Map<Class<?>, Boolean> authenticationMap = new ConcurrentHashMap<>();

  @Getter
  @Setter
  private boolean updateEnabled = false;
  @Getter
  @Setter
  private boolean deleteEnabled = false;
  @Getter
  @Setter
  private boolean createEnabled = false;
  @Getter
  @Setter
  private boolean readEnabled = false;

}
