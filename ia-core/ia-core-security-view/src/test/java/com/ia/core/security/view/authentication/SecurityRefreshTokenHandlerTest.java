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
        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(details, tokenRefreshManager);
        AuthenticationRequest request = new AuthenticationRequest("refresh-token");

        // Act
        handler.refreshAccessToken(request);

        // Assert
        verify(details).refreshAccessToken();
    }

    @Test
    @DisplayName("hasRefreshToken deve delegar para AuthenticationDetails.hasRefreshToken")
    void hasRefreshTokenDeveDelegarParaAuthenticationDetails() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        when(details.hasRefreshToken()).thenReturn(true);
        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(details, tokenRefreshManager);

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
        SecurityRefreshTokenHandler handler = new SecurityRefreshTokenHandler(details, tokenRefreshManager);

        // Act
        boolean result = handler.isAuthenticated();

        // Assert
        assertThat(result).isTrue();
    }
}
