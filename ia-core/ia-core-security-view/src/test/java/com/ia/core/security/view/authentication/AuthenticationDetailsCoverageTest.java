package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.model.user.UserDTO;
import com.vaadin.flow.server.VaadinServletRequest;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Testes complementares de {@link AuthenticationDetails} e {@link JwtUserProvider}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationDetails")
class AuthenticationDetailsCoverageTest {

  @Mock
  private AuthenticationManager authenticationManager;

  @Mock
  private TokenRefreshManager tokenRefreshManager;

  @Mock
  private VaadinServletRequest request;

  private TestAuthenticationDetails details;

  /**
   * Subclasse que devolve uma requisição Vaadin simulada.
   */
  private static class TestAuthenticationDetails extends AuthenticationDetails {

    private final VaadinServletRequest request;

    TestAuthenticationDetails(AuthenticationManager service,
                              TokenRefreshManager tokenRefreshManager,
                              VaadinServletRequest request) {
      super(service, tokenRefreshManager);
      this.request = request;
    }

    @Override
    protected VaadinServletRequest getCurrentRequest() {
      return request;
    }
  }

  @org.junit.jupiter.api.AfterEach
  void tearDown() {
    AuthenticationDetails.setCurrent(null);
    SecurityContextHolder.clearContext();
  }

  @BeforeEach
  void setUp() {
    HttpSession session = mock(HttpSession.class);
    lenient().when(session.getId()).thenReturn("sessao");
    lenient().when(request.getSession(true)).thenReturn(session);
    lenient().when(request.getSession(false)).thenReturn(session);
    lenient().when(request.changeSessionId()).thenReturn("novo");
    lenient().when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    details = new TestAuthenticationDetails(authenticationManager, tokenRefreshManager, request);
  }

  private String token(String subject, String userName, List<String> functionalities,
                       long expirationOffsetMillis) {
    Date now = new Date();
    return Jwts.builder()
        .subject(subject)
        .claim(JwtUtil.CLAIM_USER_NAME_KEY, userName)
        .claim(JwtUtil.CLAIM_FUNCTIONALITIES_KEY, functionalities)
        .issuedAt(now)
        .expiration(new Date(now.getTime() + expirationOffsetMillis))
        .signWith(JwtUtil.getSigningKey())
        .compact();
  }

  private JwtAuthenticationResponseDTO response(String refreshToken) {
    return JwtAuthenticationResponseDTO.builder()
        .token(token("usuario", "Usuario", List.of("Papel1", "Papel2"), 60000))
        .refreshToken(refreshToken)
        .build();
  }

  @Test
  @DisplayName("autentica e expõe o usuário e as autoridades")
  void deveAutenticar() {
    details.setAuthentication(response("refresh"));

    assertThat(details.isAuthenticated()).isTrue();
    assertThat(details.getToken()).isNotBlank();
    assertThat(details.getRefreshToken()).isEqualTo("refresh");
    assertThat(details.hasRefreshToken()).isTrue();
    UserDTO user = details.getAuthenticatedUser();
    assertThat(user.getUserCode()).isEqualTo("usuario");
    assertThat(user.getUserName()).isEqualTo("Usuario");
    assertThat(user.getPrivileges()).hasSize(2);

    UsernamePasswordAuthenticationToken authenticationToken =
        details.createAuthenticationToken(user);
    assertThat(authenticationToken.getAuthorities()).hasSize(2);
    assertThat(SecurityContextHolder.getContext().getAuthentication()
        .getAuthorities()).hasSize(2);
    verify(tokenRefreshManager).startProactiveRefresh();
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("sem autenticação não expõe token nem usuário")
  void semAutenticacao() {
    assertThat(details.isAuthenticated()).isFalse();
    assertThat(details.getToken()).isNull();
    assertThat(details.getRefreshToken()).isNull();
    assertThat(details.hasRefreshToken()).isFalse();
    assertThat(details.getAuthenticatedUser()).isNull();
  }

  @Test
  @DisplayName("refresh token ausente impede a renovação")
  void refreshSemTokenDeveFalhar() {
    details.setAuthentication(response(""));

    assertThat(details.hasRefreshToken()).isFalse();
    assertThatThrownBy(() -> details.refreshAccessToken())
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Refresh token");
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("renovação delega ao gerenciador de autenticação")
  void refreshDeveDelegar() {
    details.setAuthentication(response("refresh"));

    details.refreshAccessToken();

    verify(authenticationManager).refreshAccessToken(any(AuthenticationRequest.class),
        any(AuthenticationDetails.class));
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("renovação usa o refresh token do request quando informado")
  void refreshDeveUsarRefreshTokenDoRequest() {
    details.setAuthentication(response("refresh-armazenado"));
    org.mockito.ArgumentCaptor<AuthenticationRequest> captor =
        org.mockito.ArgumentCaptor.forClass(AuthenticationRequest.class);

    details.refreshAccessToken(new AuthenticationRequest("refresh-do-request"));

    verify(authenticationManager).refreshAccessToken(captor.capture(),
        any(AuthenticationDetails.class));
    assertThat(captor.getValue().getRefreshToken()).isEqualTo("refresh-do-request");
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("renovação usa o refresh token armazenado quando request é nulo ou vazio")
  void refreshDeveUsarRefreshTokenArmazenado() {
    details.setAuthentication(response("refresh-armazenado"));
    org.mockito.ArgumentCaptor<AuthenticationRequest> captor =
        org.mockito.ArgumentCaptor.forClass(AuthenticationRequest.class);

    details.refreshAccessToken(new AuthenticationRequest(""));

    verify(authenticationManager).refreshAccessToken(captor.capture(),
        any(AuthenticationDetails.class));
    assertThat(captor.getValue().getRefreshToken()).isEqualTo("refresh-armazenado");
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("autenticar e criar primeiro usuário delegam ao gerenciador")
  void deveDelegarAutenticacao() {
    AuthenticationRequest authenticationRequest = new AuthenticationRequest("u", "s");

    details.authenticate(authenticationRequest);
    details.createFirstUser(authenticationRequest);

    verify(authenticationManager).authenticate(any(AuthenticationRequest.class),
        any(AuthenticationDetails.class));
    verify(authenticationManager).createFirstUser(any(AuthenticationRequest.class),
        any(AuthenticationDetails.class));
  }

  @Test
  @DisplayName("initializeSecurity delega ao gerenciador")
  void deveInicializarSeguranca() {
    org.mockito.Mockito.when(authenticationManager.initializeSecurity()).thenReturn(true);

    assertThat(details.initializeSecurity()).isTrue();
  }

  @Test
  @DisplayName("atualiza o refresh token quando autenticado")
  void deveAtualizarRefreshToken() {
    details.setAuthentication(response("refresh"));

    details.setRefreshToken("novo");

    assertThat(details.getRefreshToken()).isEqualTo("novo");
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("atualizar refresh token sem autenticação falha")
  void naoDeveAtualizarRefreshTokenSemAutenticacao() {
    assertThatThrownBy(() -> details.setRefreshToken("novo"))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("limpar a autenticação invalida a sessão e o gerenciador")
  void deveLimparAutenticacao() {
    details.setAuthentication(response("refresh"));
    HttpSession session = request.getSession(false);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();

    details.clearAuthentication();

    verify(tokenRefreshManager).clearTokens();
    verify(session).invalidate();
    assertThat(details.isAuthenticated()).isFalse();
    assertThat(AuthenticationDetails.getCurrent()).isNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("JwtUserProvider sem resposta retorna usuário vazio")
  void jwtUserProviderSemResposta() {
    UserDTO user = new JwtUserProvider().get(null);

    assertThat(user.getUserCode()).isNull();
    assertThat(user.getPrivileges()).isEmpty();
  }

  @Test
  @DisplayName("JwtUserProvider extrai os dados do token")
  void jwtUserProviderComResposta() {
    UserDTO user = new JwtUserProvider().get(response("refresh"));

    assertThat(user.getUserCode()).isEqualTo("usuario");
    assertThat(user.getPrivileges()).hasSize(2);
  }
}
