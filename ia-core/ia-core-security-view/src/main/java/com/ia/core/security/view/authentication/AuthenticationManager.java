package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.authentication.AuthenticationUseCase;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;

/**
 * Gerenciador de authentication.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a AuthenticationManager
 * dentro do sistema, consumindo o {@link AuthenticationUseCase}.
 *
 * @since 1.0
 */
public interface AuthenticationManager {

  default JwtAuthenticationResponseDTO authenticate(AuthenticationRequest request) {
    return getAuthenticationUseCase().authenticate(request);
  }

  default JwtAuthenticationResponseDTO createFirstUser(AuthenticationRequest request) {
    return getAuthenticationUseCase().createFirstUser(request);
  }

  default JwtAuthenticationResponseDTO refreshAccessToken(AuthenticationRequest request) {
    return getAuthenticationUseCase().refreshToken(request);
  }

  default Boolean initializeSecurity() {
    return getAuthenticationUseCase().initializeSecurity();
  }

  default void authenticate(AuthenticationRequest request,
                           AuthenticationDetails details) {
    details.setAuthentication(authenticate(request));
  }

  default void createFirstUser(AuthenticationRequest request,
                              AuthenticationDetails details) {
    details.setAuthentication(createFirstUser(request));
  }

  default void refreshAccessToken(AuthenticationRequest request,
                                 AuthenticationDetails details) {
    details.setAuthentication(refreshAccessToken(request));
  }

  AuthenticationUseCase getAuthenticationUseCase();
}
