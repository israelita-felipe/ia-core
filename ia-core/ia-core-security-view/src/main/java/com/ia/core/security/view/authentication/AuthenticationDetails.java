package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPrivilegeDTO;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.util.List;

/**
 * @author Israel Araújo
 */
@RequiredArgsConstructor
public class AuthenticationDetails {

  private static final ThreadLocal<AuthenticationDetails> CURRENT = new ThreadLocal<>();

  private JwtAuthenticationResponseDTO authentication = null;

  private final AuthenticationManager service;

  private final TokenRefreshManager tokenRefreshManager;

  /**
   * Executa autenticar.
   *
   * @param request requisição
   */
  public void authenticate(AuthenticationRequest request) {
    service.authenticate(request, this);
  }

  /**
   * Cria o primeiro usuário do sistema.
   *
   * @param request dados do usuário inicial
   */
  public void createFirstUser(AuthenticationRequest request) {
    service.createFirstUser(request, this);
  }

  /**
   * Renova o token de acesso usando o refresh token atual.
   */
  public void refreshAccessToken() {
    refreshAccessToken(null);
  }

  /**
   * Renova o token de acesso usando o refresh token informado no request ou,
   * na ausência dele, o refresh token armazenado.
   *
   * @param request requisição com o refresh token; pode ser {@code null}
   */
  public void refreshAccessToken(AuthenticationRequest request) {
      ensureAuthenticated();
    String refreshToken = request != null
        && request.getRefreshToken() != null
        && !request.getRefreshToken().isEmpty()
        ? request.getRefreshToken()
        : authentication.getRefreshToken();
    if (refreshToken == null || refreshToken.isEmpty()) {
      throw new IllegalStateException("Refresh token not available");
    }
    AuthenticationRequest effectiveRequest = new AuthenticationRequest(refreshToken);
    service.refreshAccessToken(effectiveRequest, this);
  }

  /**
   * Inicializa o contexto de segurança da aplicação.
   *
   * @return {@code true} se inicializado
   */
  public boolean initializeSecurity() {
    return service.initializeSecurity();
  }

  /**
   * @param user
   * @return
   */
  protected UsernamePasswordAuthenticationToken createAuthenticationToken(UserDTO user) {
    return UsernamePasswordAuthenticationToken
        .authenticated(user, getToken(), getAuthorities(user));
  }

  /**
   * @return
   */
  protected UserDTO createUser() {
      JwtUserProvider userProvider = new JwtUserProvider();
    UserDTO userDTO = userProvider.get(authentication);
    return userDTO;
  }

  /**
   * @return
   */
  public UserDTO getAuthenticatedUser() {
    if (authentication == null) {
      return null;
    }
    return createUser();
  }

  /**
   * @param userDTO
   * @return
   */
  private List<? extends GrantedAuthority> getAuthorities(UserDTO userDTO) {
    return userDTO.getPrivileges().stream()
        .map(UserPrivilegeDTO::getPrivilege).map(PrivilegeDTO::getName)
        .map(SimpleGrantedAuthority::new).toList();
  }

  /**
   * @return
   */
  protected VaadinServletRequest getCurrentRequest() {
    return (VaadinServletRequest) VaadinRequest.getCurrent();
  }

  /**
   * @return token de acesso atual, ou {@code null} se não autenticado
   */
  public String getToken() {
    if (isAuthenticated()) {
      return authentication.getToken();
    }
    return null;
  }

  /**
   * @return refresh token atual
   */
  public String getRefreshToken() {
    if (authentication == null) {
      return null;
    }
    return authentication.getRefreshToken();
  }

  /**
   * @return {@code true} se há usuário autenticado
   */
  public boolean isAuthenticated() {
    return authentication != null;
  }

  /**
   * @return {@code true} se existe refresh token
   */
  public boolean hasRefreshToken() {
      if (authentication == null) {
          return false;
      }
    return authentication.getRefreshToken() != null && !authentication.getRefreshToken().isEmpty();
  }

  /**
   * @param authentication atualiza {@link #authentication}.
   */
  public void setAuthentication(JwtAuthenticationResponseDTO authentication) {
    this.authentication = authentication;
    CURRENT.set(this);
    UserDTO user = createUser();
    UsernamePasswordAuthenticationToken authenticated = createAuthenticationToken(user);
    setAuthenticationOnSecurityContext(authenticated);
    if (tokenRefreshManager != null) {
      tokenRefreshManager.startProactiveRefresh();
    }
  }

  /**
   * @param refreshToken atualiza {@link #refreshToken}.
   */
    public void setRefreshToken(String refreshToken) {
        ensureAuthenticated();
      this.authentication.setRefreshToken(refreshToken);
    }

  /**
   * Limpa todo o estado de autenticação: SecurityContext, HttpSession,
   * AuthenticationDetails.authentication e para o TokenRefreshManager.
   * Funciona também fora de uma requisição/UI Vaadin, sem lançar exceção.
   */
  public void clearAuthentication() {
    // Parar o monitoramento proativo de refresh
    if (tokenRefreshManager != null) {
      tokenRefreshManager.clearTokens();
    }

    // Limpar o SecurityContextHolder
    SecurityContextHolder.clearContext();

    // Invalidar a HttpSession quando houver requisição Vaadin disponível
    try {
      VaadinServletRequest currentRequest = getCurrentRequest();
      if (currentRequest != null) {
        HttpSession session = currentRequest.getSession(false);
        if (session != null) {
          session.invalidate();
        }
      }
    } catch (Exception e) {
      org.slf4j.LoggerFactory.getLogger(AuthenticationDetails.class)
          .debug("Sessão HTTP indisponível ao limpar autenticação: {}", e.getMessage());
    }

    // Limpar o token de autenticação
    this.authentication = null;

    // Limpar o ThreadLocal da instância corrente
    CURRENT.remove();
  }

  /**
   * Retorna a instância corrente de {@link AuthenticationDetails} para a thread atual.
   *
   * @return instância corrente ou null se não houver
   */
  public static AuthenticationDetails getCurrent() {
    return CURRENT.get();
  }

  /**
   * Define a instância corrente para testes.
   *
   * @param details instância corrente ou null para limpar
   */
  public static void setCurrent(AuthenticationDetails details) {
    if (details == null) {
      CURRENT.remove();
    } else {
      CURRENT.set(details);
    }
  }

    /**
     * Garante que haja autenticação corrente; caso contrário lança IllegalStateException.
     */
    private void ensureAuthenticated() {
        if (authentication == null) {
            throw new IllegalStateException("Nenhuma autenticação corrente. Autentique-se antes de executar esta operação.");
        }
    }

  /**
   * @param authenticated
   */
  protected void setAuthenticationOnSecurityContext(UsernamePasswordAuthenticationToken authenticated) {
    VaadinServletRequest currentRequest = getCurrentRequest();
    // previne o monitoramento de sessão
    currentRequest.changeSessionId();
    WebAuthenticationDetails webAuthenticationDetails = new WebAuthenticationDetailsSource()
        .buildDetails(currentRequest);
    authenticated.setDetails(webAuthenticationDetails);
    setAuthenticationOnSecurityContext(authenticated, currentRequest);
  }

  /**
   * @param authenticated
   * @param currentRequest
   */
  protected void setAuthenticationOnSecurityContext(UsernamePasswordAuthenticationToken authenticated,
                                                    VaadinServletRequest currentRequest) {
    SecurityContext context = SecurityContextHolder.getContext();
    context.setAuthentication(authenticated);
    HttpSession session = currentRequest.getSession(true);
    if (session != null) {
      session
          .setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                        context);
    }
  }
}
