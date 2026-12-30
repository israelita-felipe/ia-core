package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.ia.core.security.model.authentication.AuthenticationRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

/**
 * Testes unitários para {@link SecurityRefreshTokenHandler}.
 * <p>
 * Valida o comportamento de refresh de token com controle de concorrência.
 *
 * @see SecurityRefreshTokenHandler
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityRefreshTokenHandler - Testes de Refresh de Token")
class SecurityRefreshTokenHandlerTest {

    @Test
    @DisplayName("refreshAccessToken deve delegar para AuthenticationDetails.refreshAccessToken")
    void refreshAccessTokenDeveDelegarParaAuthenticationDetails() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(provider, tokenRefreshManager);
        AuthenticationRequest request = new AuthenticationRequest("refresh-token");

        // Act
        handler.refreshAccessToken(request);

        // Assert
        verify(details).refreshAccessToken(request);
    }

    @Test
    @DisplayName("hasRefreshToken deve delegar para AuthenticationDetails.hasRefreshToken")
    void hasRefreshTokenDeveDelegarParaAuthenticationDetails() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        when(details.hasRefreshToken()).thenReturn(true);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(provider, tokenRefreshManager);

        // Act
        boolean result = handler.hasRefreshToken();

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("isAuthenticated deve delegar para AuthenticationDetails.isAuthenticated")
    void isAuthenticatedDeveDelegarParaAuthenticationDetails() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        when(details.isAuthenticated()).thenReturn(true);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(provider, tokenRefreshManager);

        // Act
        boolean result = handler.isAuthenticated();

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("refreshAccessToken não deve falhar quando provider está vazio")
    void refreshAccessTokenNaoDeveFalharQuandoProviderVazio() {
        // Arrange
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);

        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(provider, tokenRefreshManager);
        AuthenticationRequest request = new AuthenticationRequest("refresh-token");

        // Act (não deve lançar exceção)
        handler.refreshAccessToken(request);

        // Assert - apenas verifica que não lançou exceção
    }
}
