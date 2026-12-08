package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários para {@link SecurityTokenExpiredHandler}.
 * <p>
 * Valida o comportamento de fallback de logout quando o refresh falha.
 *
 * @see SecurityTokenExpiredHandler
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityTokenExpiredHandler - Testes de Fallback de Logout")
class SecurityTokenExpiredHandlerTest {

    @Test
    @DisplayName("handleTokenExpired deve chamar handleRefreshFailure do TokenRefreshManager")
    void handleTokenExpiredDeveChamarHandleRefreshFailure() {
        // Arrange
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        UI ui = mock(UI.class);
        UI.setCurrent(ui);
        SecurityTokenExpiredHandler handler = new SecurityTokenExpiredHandler(tokenRefreshManager);

        // Act
        handler.handleTokenExpired();

        // Assert
        verify(tokenRefreshManager).handleRefreshFailure(ui, "Sua sessão expirou. Faça login novamente.");
        assertThat(handler).isNotNull();
        // Limpar UI corrente
        UI.setCurrent(null);
    }
}
