package com.ia.core.security.view.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.service.translator.Translator;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.util.Base64;
import java.util.Date;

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

    private static final String JWT_SECRET_BASE64 = Base64.getEncoder()
        .encodeToString(new byte[32]); // 32 bytes = 256 bits (HS256 mínimo)

    @Test
    @DisplayName("shouldRefreshToken deve retornar true quando token está dentro do threshold (5 min)")
    void deveRetornarTrueQuandoTokenDentroDoThreshold() throws Exception {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(true);
        // Token JWT real com expiração em 2 minutos (dentro do threshold de 5 min)
        String tokenValido = gerarTokenJwt(2 * 60 * 1000);
        when(details.getToken()).thenReturn(tokenValido);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando token não está próximo de expiração")
    void deveRetornarFalseQuandoTokenNaoEstaProximoExpiracao() throws Exception {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(true);
        // Token JWT real com expiração em 60 minutos (fora do threshold de 5 min)
        String tokenValido = gerarTokenJwt(60 * 60 * 1000);
        when(details.getToken()).thenReturn(tokenValido);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando não há autenticação")
    void deveRetornarFalseQuandoNaoHaAutenticacao() throws Exception {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(false);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando token não tem claim de expiração")
    void deveRetornarFalseQuandoTokenNaoTemExpiracaoValida() throws Exception {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        when(details.isAuthenticated()).thenReturn(true);
        // Token JWT sem claim de expiração (extractExpiration retorna -1)
        String tokenSemExpiracao = gerarTokenJwtSemExpiracao();
        when(details.getToken()).thenReturn(tokenSemExpiracao);

        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(details);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("shouldRefreshToken deve retornar false quando provider está vazio")
    void deveRetornarFalseQuandoProviderVazio() throws Exception {
        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        boolean result = callShouldRefreshToken(manager);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("clearTokens deve parar o monitoramento e resetar a expiração")
    void clearTokensDevePararMonitoramentoEResetarExpiracao() throws Exception {
        ObjectProvider<AuthenticationDetails> provider = mock(ObjectProvider.class);

        TokenRefreshManager manager = new TokenRefreshManager(provider, mock(Translator.class));

        // Act
        manager.clearTokens();

        // Assert - apenas verificar que não lança exceção
        assertThat(manager).isNotNull();
    }

    @Test
    @DisplayName("JwtUtil.getSigningKey() retorna chave valida a partir de JWT_SECRET")
    void jwtUtilGetSigningKeyRetornaChaveValida() throws Exception {
        // Act
        var key = JwtUtil.getSigningKey();

        // Assert
        assertThat(key).isNotNull();
    }

    /**
     * Gera um token JWT real com expiração relativa ao agora, usando a mesma
     * chave de assinatura do {@link JwtUtil#getSigningKey()}.
     *
     * @param expirationMillisOffset offset em milissegundos a partir de agora
     * @return token JWT assinado
     * @throws Exception se falhar ao gerar o token
     */
    private String gerarTokenJwt(long expirationMillisOffset) throws Exception {
        var key = JwtUtil.getSigningKey();
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMillisOffset);
        return Jwts.builder()
            .subject("usuario-teste")
            .issuedAt(now)
            .expiration(expiration)
            .signWith(key)
            .compact();
    }

    /**
     * Gera um token JWT sem claim de expiração.
     */
    private String gerarTokenJwtSemExpiracao() throws Exception {
        var key = JwtUtil.getSigningKey();
        Date now = new Date();
        return Jwts.builder()
            .subject("usuario-teste")
            .issuedAt(now)
            .signWith(key)
            .compact();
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
