package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.ia.core.view.feign.UIContextHolder;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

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

    private static ObjectProvider<TokenRefreshManager> provider(TokenRefreshManager manager) {
        ObjectProvider<TokenRefreshManager> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(manager);
        return provider;
    }

    @Test
    @DisplayName("handleTokenExpired deve chamar handleRefreshFailure do TokenRefreshManager")
    void handleTokenExpiredDeveChamarHandleRefreshFailure() {
        // Arrange
        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        UI ui = mock(UI.class);
        UI.setCurrent(ui);
        SecurityTokenExpiredHandler handler = new SecurityTokenExpiredHandler(provider(tokenRefreshManager));

        // Act
        handler.handleTokenExpired();

        // Assert
        verify(tokenRefreshManager).handleRefreshFailure(ui, "Sua sessão expirou. Faça login novamente.");
        assertThat(handler).isNotNull();
        // Limpar UI corrente
        UI.setCurrent(null);
    }

    @Test
    @DisplayName("handleTokenExpired usa a UI do UIContextHolder e agenda o logout na thread da UI quando UI.getCurrent() é null")
    void handleTokenExpiredUsaUIContextHolderEmThreadAssincrona() {
        // Arrange: simula thread do executor (sem UI corrente), com UI propagada via UIContextHolder
        UI.setCurrent(null);
        UI ui = mock(UI.class);
        UIContextHolder.setCurrentUI(ui);
        doAnswer(invocation -> {
            ((com.vaadin.flow.server.Command) invocation.getArgument(0)).execute();
            return null;
        }).when(ui).access(org.mockito.ArgumentMatchers.any(com.vaadin.flow.server.Command.class));

        TokenRefreshManager tokenRefreshManager = mock(TokenRefreshManager.class);
        SecurityTokenExpiredHandler handler = new SecurityTokenExpiredHandler(provider(tokenRefreshManager));

        // Act
        handler.handleTokenExpired();

        // Assert: o logout é agendado/executado com a UI propagada, não null
        verify(tokenRefreshManager).handleRefreshFailure(ui, "Sua sessão expirou. Faça login novamente.");
        UIContextHolder.clear();
    }
}
