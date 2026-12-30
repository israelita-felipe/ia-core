package com.ia.core.rest.filter;

import com.ia.core.security.model.exception.InvalidTokenException;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.exception.UserNotFountException;
import com.ia.core.security.service.model.jwt.JwtTokenErrorHeaders;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos filtros de autenticação JWT da camada REST.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Filtros REST de autenticação JWT")
class JwtAuthenticationFilterTest {

    private static final String HEADER_INVALID_TOKEN = JwtTokenErrorHeaders.HEADER_INVALID_TOKEN;
    private static final String HEADER_EXPIRED_TOKEN = JwtTokenErrorHeaders.HEADER_EXPIRED_TOKEN;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("OncePerRequestAuthenticationFilter")
    class OncePerRequest {

        private HttpServletRequest request = mock(HttpServletRequest.class);
        private HttpServletResponse response = mock(HttpServletResponse.class);
        private FilterChain chain = mock(FilterChain.class);

        private OncePerRequestAuthenticationFilter filterWith(
            RuntimeException toThrow, Authentication authentication) {
            return new OncePerRequestAuthenticationFilter() {
                @Override
                public Authentication getAuthentication(HttpServletRequest req) {
                    if (toThrow != null) {
                        throw toThrow;
                    }
                    return authentication;
                }
            };
        }

        private void assert401Sem500() {
            verify(response).setStatus(401);
            verify(response, never()).setStatus(500);
            verify(response, never()).addHeader("x-error", "INTERNAL_ERROR");
            verify(response, never()).addHeader("x-service-error", "INTERNAL_ERROR");
        }

        @Test
        @DisplayName("InvalidTokenException responde 401 com INVALID_TOKEN e sem header expirado")
        void invalidTokenExceptionResponde401() throws Exception {
            OncePerRequestAuthenticationFilter filter =
                filterWith(new InvalidTokenException("Token revogado"), null);

            filter.doFilter(request, response, chain);

            assert401Sem500();
            verify(response).addHeader(HEADER_INVALID_TOKEN, JwtTokenErrorHeaders.CODE_INVALID_TOKEN);
            verify(response, never()).addHeader(HEADER_EXPIRED_TOKEN, JwtTokenErrorHeaders.CODE_EXPIRED_TOKEN);
            verify(chain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("ExpiredJwtException responde 401 com INVALID_TOKEN e EXPIRED_TOKEN")
        void expiredJwtExceptionResponde401() throws Exception {
            OncePerRequestAuthenticationFilter filter = filterWith(
                new ExpiredJwtException(null, null, "expirado"), null);

            filter.doFilter(request, response, chain);

            assert401Sem500();
            verify(response).addHeader(HEADER_INVALID_TOKEN, JwtTokenErrorHeaders.CODE_INVALID_TOKEN);
            verify(response).addHeader(HEADER_EXPIRED_TOKEN, JwtTokenErrorHeaders.CODE_EXPIRED_TOKEN);
            verify(chain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("UserNotFountException responde 401 com USER_NOT_FOUND no header inválido")
        void userNotFoundResponde401() throws Exception {
            OncePerRequestAuthenticationFilter filter =
                filterWith(new UserNotFountException("usuario"), null);

            filter.doFilter(request, response, chain);

            assert401Sem500();
            verify(response).addHeader(HEADER_INVALID_TOKEN, JwtTokenErrorHeaders.CODE_USER_NOT_FOUND);
            verify(response, never()).addHeader(HEADER_EXPIRED_TOKEN, JwtTokenErrorHeaders.CODE_EXPIRED_TOKEN);
            verify(chain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Exceção genérica responde 500 com x-error")
        void excecaoGenericaResponde500() throws Exception {
            OncePerRequestAuthenticationFilter filter =
                filterWith(new IllegalStateException("falha"), null);

            filter.doFilter(request, response, chain);

            verify(response).setStatus(500);
            verify(response).addHeader("x-error", "INTERNAL_ERROR");
            verify(response, never()).addHeader(HEADER_INVALID_TOKEN, "falha");
        }

        @Test
        @DisplayName("Autenticação válida define SecurityContext e segue a cadeia")
        void autenticacaoValidaSegueCadeia() throws Exception {
            Authentication authentication = mock(Authentication.class);
            OncePerRequestAuthenticationFilter filter = filterWith(null, authentication);

            filter.doFilter(request, response, chain);

            assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isSameAs(authentication);
            verify(chain).doFilter(request, response);
        }
    }

    @Nested
    @DisplayName("CoreJwtAuthenticationFilter")
    class CoreJwtFilter {

        private final HttpServletRequest request = mock(HttpServletRequest.class);
        private final JwtCoreManager jwtCoreManager = mock(JwtCoreManager.class);
        private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
        private final CoreJwtAuthenticationFilter filter =
            new CoreJwtAuthenticationFilter(userDetailsService, jwtCoreManager);

        @Test
        @DisplayName("Sem token retorna null sem validar")
        void semTokenRetornaNull() {
            when(request.getHeader("Authorization")).thenReturn(null);
            when(request.getHeader("X-Refresh-Token")).thenReturn(null);

            assertThat(filter.getAuthentication(request)).isNull();
            verify(jwtCoreManager, never()).validateToken(anyString());
        }

        @Test
        @DisplayName("Token em branco retorna null")
        void tokenEmBrancoRetornaNull() {
            when(request.getHeader("Authorization")).thenReturn("Bearer ");
            when(request.getHeader("X-Refresh-Token")).thenReturn("   ");

            assertThat(filter.getAuthentication(request)).isNull();
        }

        @Test
        @DisplayName("validateToken falso lança InvalidTokenException")
        void validateTokenFalsoLancaInvalidTokenException() {
            when(request.getHeader("Authorization")).thenReturn("Bearer token-invalido");
            when(jwtCoreManager.validateToken("token-invalido")).thenReturn(false);

            assertThatThrownBy(() -> filter.getAuthentication(request))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("Token");
        }

        @Test
        @DisplayName("validateToken falso e isTokenExpired verdadeiro lança ExpiredJwtException")
        void validateTokenFalsoExpiradoLancaExpiredJwtException() {
            when(request.getHeader("Authorization")).thenReturn("Bearer token-expirado");
            when(jwtCoreManager.validateToken("token-expirado")).thenReturn(false);
            when(jwtCoreManager.isTokenExpired("token-expirado")).thenReturn(true);

            assertThatThrownBy(() -> filter.getAuthentication(request))
                .isInstanceOf(ExpiredJwtException.class);
        }

        @Test
        @DisplayName("validateToken verdadeiro monta autenticação do usuário")
        void validateTokenVerdadeiroMontaAutenticacao() {
            when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
            when(jwtCoreManager.validateToken("token-valido")).thenReturn(true);
            when(jwtCoreManager.getUserCodeFromJWT("token-valido")).thenReturn("usuario");
            UserDetails user = User.withUsername("usuario")
                .password("senha")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();
            when(userDetailsService.loadUserByUsername("usuario")).thenReturn(user);

            Authentication authentication = filter.getAuthentication(request);

            assertThat(authentication).isNotNull();
            assertThat(authentication.getPrincipal()).isEqualTo("token-valido");
            assertThat(authentication.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
        }

        @Test
        @DisplayName("Refresh token no header X-Refresh-Token é validado como access (rejeitado)")
        void refreshTokenNoHeaderEhValidado() {
            when(request.getHeader("Authorization")).thenReturn(null);
            when(request.getHeader("X-Refresh-Token")).thenReturn("refresh-token");
            when(jwtCoreManager.validateToken("refresh-token")).thenReturn(false);

            assertThatThrownBy(() -> filter.getAuthentication(request))
                .isInstanceOf(InvalidTokenException.class);
        }

        @Test
        @DisplayName("Usuário não encontrado lança UserNotFountException")
        void usuarioNaoEncontradoLancaUserNotFountException() {
            when(request.getHeader("Authorization")).thenReturn("Bearer token-valido");
            when(jwtCoreManager.validateToken("token-valido")).thenReturn(true);
            when(jwtCoreManager.getUserCodeFromJWT("token-valido")).thenReturn("inexistente");
            when(userDetailsService.loadUserByUsername("inexistente")).thenReturn(null);

            assertThatThrownBy(() -> filter.getAuthentication(request))
                .isInstanceOf(UserNotFountException.class);
        }
    }
}
