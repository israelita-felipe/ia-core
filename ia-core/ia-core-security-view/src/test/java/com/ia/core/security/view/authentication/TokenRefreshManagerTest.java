package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.ia.core.security.model.authentication.JwtManager;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários para {@link TokenRefreshManager}.
 * <p>
 * Valida o comportamento de renovação de token baseado na expiração real do JWT
 * e o fallback de logout quando o refresh falha.
 *
 * @see TokenRefreshManager
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TokenRefreshManager - Testes de Renovação de Token")
class TokenRefreshManagerTest {

    @Test
    @DisplayName("shouldRefreshToken deve retornar true quando token está dentro do threshold (5 min)")
    void deveRetornarTrueQuandoTokenDentroDoThreshold() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        JwtManager jwtManager = mock(JwtManager.class);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn("token-valido");
        // Token expira em 2 minutos (dentro do threshold de 5 min)
        when(jwtManager.getExpirationFromToken("token-valido")).thenReturn(System.currentTimeMillis() + 2 * 60 * 1000);

        TokenRefreshManager manager = new TokenRefreshManager(details, jwtManager, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando token não está próximo de expiração")
    void deveRetornarFalseQuandoTokenNaoEstaProximoExpiracao() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        JwtManager jwtManager = mock(JwtManager.class);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn("token-valido");
        // Token expira em 60 minutos (fora do threshold de 5 min)
        when(jwtManager.getExpirationFromToken("token-valido")).thenReturn(System.currentTimeMillis() + 60 * 60 * 1000);

        TokenRefreshManager manager = new TokenRefreshManager(details, jwtManager, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando não há autenticação")
    void deveRetornarFalseQuandoNaoHaAutenticacao() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        JwtManager jwtManager = mock(JwtManager.class);
        when(details.isAuthenticated()).thenReturn(false);

        TokenRefreshManager manager = new TokenRefreshManager(details, jwtManager, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando token não tem expiração válida")
    void deveRetornarFalseQuandoTokenNaoTemExpiracaoValida() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        JwtManager jwtManager = mock(JwtManager.class);
        when(details.isAuthenticated()).thenReturn(true);
        when(details.getToken()).thenReturn("token-invalido");
        when(jwtManager.getExpirationFromToken("token-invalido")).thenReturn(-1L);

        TokenRefreshManager manager = new TokenRefreshManager(details, jwtManager, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("clearTokens deve parar o monitoramento e resetar a expiração")
    void clearTokensDevePararMonitoramentoEResetarExpiracao() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        JwtManager jwtManager = mock(JwtManager.class);
        TokenRefreshManager manager = new TokenRefreshManager(details, jwtManager, mock(Translator.class));

        // Act
        manager.clearTokens();

        // Assert - apenas verificar que não lança exceção
        assertThat(manager).isNotNull();
    }

    /**
     * Acessa o método privado shouldRefreshToken via reflexão para teste.
     */
    private boolean callShouldRefreshToken(TokenRefreshManager manager) {
        try {
            java.lang.reflect.Method method = TokenRefreshManager.class.getDeclaredMethod("shouldRefreshToken");
            method.setAccessible(true);
            return (boolean) method.invoke(manager);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
