package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.authentication.AuthenticationUseCase;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link AuthenticationUseCase}.
 * <p>
 * Implementa a porta de condução na camada de view delegando ao
 * {@link AuthenticationBaseClient}, para que os managers dependam do contrato
 * de caso de uso.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuthenticationUseCase
 * @see AuthenticationBaseClient
 */
@Component
public class AuthenticationUseCaseFeignAdapter implements AuthenticationUseCase {

  private final AuthenticationBaseClient client;

  /**
   * @param client cliente de autenticação
   */
  public AuthenticationUseCaseFeignAdapter(AuthenticationBaseClient client) {
    this.client = client;
  }

  @Override
  public JwtAuthenticationResponseDTO authenticate(AuthenticationRequest request) {
    return client.authenticate(request);
  }

  @Override
  public JwtAuthenticationResponseDTO createFirstUser(AuthenticationRequest request) {
    return client.createFirstUser(request);
  }

  @Override
  public JwtAuthenticationResponseDTO refreshToken(AuthenticationRequest request) {
    return client.refreshToken(request);
  }

  @Override
  public Boolean initializeSecurity() {
    return client.initializeSecurity();
  }
}
