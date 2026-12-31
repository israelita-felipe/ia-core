package com.ia.core.security.service.exception;

import com.ia.core.service.exception.ServiceException;
import lombok.RequiredArgsConstructor;
/**
 * Exceção para erros relacionados a user not fount.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a UserNotFountException
 * dentro do sistema.
 *
 * @since 1.0
 */
@RequiredArgsConstructor
public class UserNotFountException
  extends ServiceException {
  private final String userCode;

  /**
   * @return {@link #userCode}
   */
  public String getUserCode() {
    return userCode;
  }
}
