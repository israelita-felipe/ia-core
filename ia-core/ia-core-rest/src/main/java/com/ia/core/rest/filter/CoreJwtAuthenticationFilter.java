package com.ia.core.rest.filter;

import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.model.exception.InvalidTokenException;
import com.ia.core.security.service.exception.UserNotFountException;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import java.util.Objects;

/**
 * Filtro de autenticação JWT para APIs REST. Processa tokens JWT nas requisições
 * e estabelece o contexto de segurança.
 * <p>
 * Este filtro é aplicado apenas a endpoints que requerem autenticação. Endpoints
 * de autenticação (como /authentication/**) são automaticamente ignorados.
 * </p>
 *
 * @author Israel Araújo
 */
@RequiredArgsConstructor
public class CoreJwtAuthenticationFilter
  extends OncePerRequestAuthenticationFilter {

  private static final String BEARER_HEADER = "Bearer ";

  private static final String AUTHORIZATION_HEADER = "Authorization";

  private static final String REFRESH_TOKEN_HEADER = "X-Refresh-Token";

  private final UserDetailsService userDetailService;
  private final JwtCoreManager jwtCoreManager;

  @Override
  public Authentication getAuthentication(HttpServletRequest request)
    throws UserNotFountException {
    String token = getTokenFromRequest(request);
    if (token == null || token.isBlank()) {
      token = getRefreshTokenFromRequest(request);
    }
    if (token == null || token.isBlank()) {
      // Sem token: deixa a cadeia do Spring Security responder 401.
      return null;
    }
    if (!jwtCoreManager.validateToken(token)) {
      if (jwtCoreManager.isTokenExpired(token)) {
        // Assinatura válida e expiração passou: falha específica de expiração,
        // mapeada pelo filtro para o header de token expirado.
        throw new ExpiredJwtException(null, null, "Token expirado");
      }
      // Token revogado, sem registro ou de tipo divergente (ex.: REFRESH usado
      // como ACCESS), fail-closed: rejeita 401 como inválido.
      throw new InvalidTokenException("Token revogado, sem registro ou de tipo divergente");
    }
    UsernamePasswordAuthenticationToken userDetailsFromToken = getUserDetailsFromToken(token);
    userDetailsFromToken.setDetails(new WebAuthenticationDetails(request));
    return userDetailsFromToken;
  }

  /**
   * @param request
   * @return
   */
  String getTokenFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
    if (Objects.nonNull(bearerToken)
        && bearerToken.startsWith(BEARER_HEADER)) {
      return bearerToken.substring(BEARER_HEADER.length(),
                                   bearerToken.length());
    }
    return null;
  }
    String getRefreshTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(REFRESH_TOKEN_HEADER);
        if (Objects.nonNull(bearerToken)) {
            if (bearerToken.startsWith(BEARER_HEADER)) {
                return bearerToken.substring(BEARER_HEADER.length(),
                    bearerToken.length());
            }
            return bearerToken;
        }
        return null;
    }

  /**
   * @param userCode
   * @return
   */
  public UserDetails getUserByUserCode(String userCode) {
    return userDetailService.loadUserByUsername(userCode);
  }

  /**
   * @param token
   * @throws UserNotFountException
   */
  protected UsernamePasswordAuthenticationToken getUserDetailsFromToken(String token)
    throws UserNotFountException {
    if (token == null) {
      throw new IllegalArgumentException("Token jwt não informado");
    }
    String userCode = jwtCoreManager.getUserCodeFromJWT(token);
    UserDetails user = getUserByUserCode(userCode);
    if (user == null) {
      throw new UserNotFountException(userCode);
    }
    return new UsernamePasswordAuthenticationToken(token, null,
                                                   user.getAuthorities());
  }

}
