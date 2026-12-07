package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import feign.RequestTemplate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

/**
 * Testes unitários para {@link JwtRefreshRequestInterceptor}.
 * <p>
 * Valida que o interceptor adiciona o cabeçalho Authorization com token Bearer
 * às requisições Feign quando há autenticação corrente.
 *
 * @see JwtRefreshRequestInterceptor
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtRefreshRequestInterceptor - Testes de Interceptor Feign")
class JwtRefreshRequestInterceptorTest {

    @Test
    @DisplayName("apply deve adicionar cabeçalho Authorization quando autenticado")
    void applyDeveAdicionarCabecalhoAuthorizationQuandoAutenticado() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn("meu-token-jwt");
        JwtRefreshRequestInterceptor interceptor = new JwtRefreshRequestInterceptor(details);
        RequestTemplate template = new RequestTemplate();

        // Act
        interceptor.apply(template);

        // Assert
        Map<String, java.util.Collection<String>> headers = template.headers();
        assertThat(headers.get("Authorization")).containsExactly("Bearer meu-token-jwt");
    }

    @Test
    @DisplayName("apply não deve adicionar cabeçalho Authorization quando não autenticado")
    void applyNaoDeveAdicionarCabecalhoQuandoNaoAutenticado() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(false);
        JwtRefreshRequestInterceptor interceptor = new JwtRefreshRequestInterceptor(details);
        RequestTemplate template = new RequestTemplate();

        // Act
        interceptor.apply(template);

        // Assert
        Map<String, java.util.Collection<String>> headers = template.headers();
        assertThat(headers.get("Authorization")).isNullOrEmpty();
    }

    @Test
    @DisplayName("apply não deve adicionar cabeçalho quando token é nulo")
    void applyNaoDeveAdicionarCabecalhoQuandoTokenNulo() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn(null);
        JwtRefreshRequestInterceptor interceptor = new JwtRefreshRequestInterceptor(details);
        RequestTemplate template = new RequestTemplate();

        // Act
        interceptor.apply(template);

        // Assert
        Map<String, java.util.Collection<String>> headers = template.headers();
        assertThat(headers.get("Authorization")).isNullOrEmpty();
    }
}
