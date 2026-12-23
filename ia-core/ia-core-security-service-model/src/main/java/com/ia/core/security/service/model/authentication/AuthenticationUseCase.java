package com.ia.core.security.service.model.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;

/**
 * Interface de Use Case para autenticação.
 * <p>
 * Porta de condução consumida pela camada de view para autenticar usuários,
 * renovar tokens e inicializar a segurança da aplicação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AuthenticationUseCase {

  /**
   * Autentica um usuário e devolve os tokens de acesso.
   *
   * @param request credenciais do usuário
   * @return resposta com access token e refresh token
   */
  JwtAuthenticationResponseDTO authenticate(AuthenticationRequest request);

  /**
   * Cria o primeiro usuário do sistema e o autentica.
   *
   * @param request dados do primeiro usuário
   * @return resposta com access token e refresh token
   */
  JwtAuthenticationResponseDTO createFirstUser(AuthenticationRequest request);

  /**
   * Renova o access token a partir do refresh token.
   *
   * @param request requisição com o refresh token
   * @return resposta com o novo access token
   */
  JwtAuthenticationResponseDTO refreshToken(AuthenticationRequest request);

  /**
   * Inicializa o contexto de segurança da aplicação.
   *
   * @return {@code true} se a segurança foi inicializada
   */
  Boolean initializeSecurity();
}
