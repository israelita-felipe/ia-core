package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários para {@link AuthenticationDetails}.
 * <p>
 * Valida o comportamento de limpeza de estado de autenticação
 * através do método {@link AuthenticationDetails#clearAuthentication()}.
 *
 * @see AuthenticationDetails
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationDetails - Testes de Limpeza de Autenticação")
class AuthenticationDetailsTest {

    @Test
    @DisplayName("clearAuthentication deve parar o tokenRefreshManager")
    void clearAuthenticationDevePararTokenRefreshManager() {
        // Arrange
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        AuthenticationDetails details = new AuthenticationDetails(
            null, tokenRefreshManager
        );

        // Act
        details.clearAuthentication();

        // Assert
        verify(tokenRefreshManager).clearTokens();
    }

    @Test
    @DisplayName("clearAuthentication deve limpar o token de autenticação")
    void clearAuthenticationDeveLimparTokenDeAutenticacao() {
        // Arrange
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        AuthenticationDetails details = new AuthenticationDetails(
            null, tokenRefreshManager
        );
        org.springframework.security.core.context.SecurityContextHolder.getContext()
            .setAuthentication(new org.springframework.security.authentication
                .UsernamePasswordAuthenticationToken("u", null, java.util.List.of()));

        // Act
        details.clearAuthentication();

        // Assert
        assertThat(AuthenticationDetails.getCurrent()).isNull();
        assertThat(org.springframework.security.core.context.SecurityContextHolder
            .getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("getCurrent deve retornar null quando não há autenticação corrente")
    void getCurrentDeveRetornarNullQuandoNaoHaAutenticacao() {
        // Act
        AuthenticationDetails result = AuthenticationDetails.getCurrent();

        // Assert
        assertThat(result).isNull();
    }
}
