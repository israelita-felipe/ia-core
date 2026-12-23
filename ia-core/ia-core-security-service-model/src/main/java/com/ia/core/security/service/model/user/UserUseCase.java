package com.ia.core.security.service.model.user;

import com.ia.core.security.model.user.User;
import com.ia.core.service.usecase.CrudUseCase;

/**
 * Interface de Use Case para User.
 *
 * @author Israel Araújo
 */
public interface UserUseCase
  extends CrudUseCase<UserDTO> {


  /**
   * Altera a senha do usuário.
   *
   * @param change dados da alteração
   */
  void changePassword(UserPasswordChangeDTO change);

  /**
   * Reseta a senha do usuário.
   *
   * @param reset dados do reset
   */
  void resetPassword(UserPasswordResetDTO reset);
}
