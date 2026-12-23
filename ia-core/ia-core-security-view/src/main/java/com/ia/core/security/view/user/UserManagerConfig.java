package com.ia.core.security.view.user;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.security.service.model.user.UserUseCase;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseMangerConfig;
import lombok.Getter;
import org.springframework.stereotype.Component;

/**
 * Classe que representa as configurações para user manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

@Component
public class UserManagerConfig
  extends DefaultSecuredViewBaseMangerConfig<UserDTO> {
  /**
   * Codificador de senha do usuário
   */
  @Getter
  private final UserPasswordEncoder passwordEncoder;

  /**
   * @param useCase              caso de uso de usuários
   * @param authorizationManager gestor de autorizações
   * @param passwordEncoder      codificador de senha do usuário
   */
  public UserManagerConfig(UserUseCase useCase,
                           CoreSecurityAuthorizationManager authorizationManager,
                           UserPasswordEncoder passwordEncoder) {
    super(useCase, authorizationManager);
    this.passwordEncoder = passwordEncoder;
  }
}
