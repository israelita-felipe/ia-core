package com.ia.core.security.service.authentication;

import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de cobertura de {@link JwtCoreManager}: geração de tokens de acesso e
 * refresh, extração de claims, validação de assinatura e expiração.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("JwtCoreManager")
class JwtCoreManagerCoverageTest {

    private static final byte[] KEY_BYTES = new byte[32];
    private static final String SECRET;

    static {
        for (int i = 0; i < KEY_BYTES.length; i++) {
            KEY_BYTES[i] = (byte) (i + 1);
        }
        SECRET = Base64.getEncoder().encodeToString(KEY_BYTES);
    }

    private JwtCoreManager manager;
    private JwtTokenValidationService validationService;

    @BeforeEach
    void setUp() {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret(SECRET);
        SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
        when(provider.getSecurityProperties()).thenReturn(properties);
        TokenIssuedEventPublisher publisher = mock(TokenIssuedEventPublisher.class);
        validationService = mock(JwtTokenValidationService.class);
        when(validationService.isValid(anyString(), anyString())).thenReturn(true);
        manager = new JwtCoreManager(provider, publisher, validationService);
    }

    @Test
    @DisplayName("Token de acesso carrega subject, nome do usuário e funcionalidades")
    void tokenDeAcesso() {
        String token = manager.generateToken("usuario", "Nome do Usuário", 60_000L, List.of("ADMIN", "USER"));

        assertThat(manager.getUserCodeFromJWT(token)).isEqualTo("usuario");
        assertThat(manager.getUserNameFromJWT(token)).isEqualTo("Nome do Usuário");
        Collection<String> functionalities = manager.getFunctionalitiesFromJWT(token);
        assertThat(functionalities).containsExactlyInAnyOrder("ADMIN", "USER");
        assertThat(manager.getExpirationFromToken(token)).isGreaterThan(System.currentTimeMillis());
        assertThat(manager.validateToken(token)).isTrue();
        assertThat(manager.validateRefreshToken(token)).isTrue();
        org.mockito.Mockito.verify(validationService).isValid(anyString(),
            org.mockito.ArgumentMatchers.eq(JwtTokenValidationService.TIPO_ACCESS));
        org.mockito.Mockito.verify(validationService).isValid(anyString(),
            org.mockito.ArgumentMatchers.eq(JwtTokenValidationService.TIPO_REFRESH));
    }

    @Test
    @DisplayName("Token de refresh não carrega funcionalidades")
    void tokenDeRefresh() {
        String token = manager.generateRefreshToken("usuario", "Nome do Usuário", 60_000L);

        assertThat(manager.getUserCodeFromJWT(token)).isEqualTo("usuario");
        assertThat(manager.getUserNameFromJWT(token)).isEqualTo("Nome do Usuário");
        assertThat(manager.getFunctionalitiesFromJWT(token)).isNull();
        assertThat(manager.validateRefreshToken(token)).isTrue();
    }

    @Test
    @DisplayName("Token expirado é inválido, mas a expiração ainda é extraída")
    void tokenExpirado() {
        String token = manager.generateToken("usuario", "Nome", -1_000L, List.of());

        assertThat(manager.validateToken(token)).isFalse();
        assertThat(manager.isTokenExpired(token)).isTrue();
        assertThat(manager.getExpirationFromToken(token)).isLessThan(System.currentTimeMillis());
    }

    @Test
    @DisplayName("Token ilegível é inválido e não é classificado como expirado")
    void tokenInvalido() {
        assertThat(manager.validateToken("token-invalido")).isFalse();
        assertThat(manager.isTokenExpired("token-invalido")).isFalse();
        assertThat(manager.getUserCodeFromJWT("token-invalido")).isNull();
        assertThat(manager.getUserNameFromJWT("token-invalido")).isNull();
        assertThat(manager.getFunctionalitiesFromJWT("token-invalido")).isNull();
        assertThat(manager.getExpirationFromToken("token-invalido")).isEqualTo(-1L);
    }

    @Test
    @DisplayName("Token assinado com outra chave é inválido e não expirado")
    void tokenDeOutraChave() {
        SecurityProperties properties = new SecurityProperties();
        byte[] outraChave = new byte[32];
        for (int i = 0; i < outraChave.length; i++) {
            outraChave[i] = (byte) (100 + i);
        }
        properties.getJwt().setSecret(Base64.getEncoder().encodeToString(outraChave));
        SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
        when(provider.getSecurityProperties()).thenReturn(properties);
        JwtCoreManager outroManager = new JwtCoreManager(provider, mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class));

        String token = outroManager.generateToken("usuario", "Nome", 60_000L, List.of());

        assertThat(manager.validateToken(token)).isFalse();
        assertThat(manager.isTokenExpired(token)).isFalse();
        assertThat(manager.getUserCodeFromJWT(token)).isNull();
    }

    @Test
    @DisplayName("Token nulo é inválido e não expirado")
    void tokenNulo() {
        assertThat(manager.validateToken(null)).isFalse();
        assertThat(manager.validateRefreshToken(null)).isFalse();
        assertThat(manager.isTokenExpired(null)).isFalse();
    }

    @Nested
    @DisplayName("argumentos nulos")
    class NullArguments {

        @Test
        @DisplayName("generateToken exige userCode, userName e functionalities")
        void generateToken() {
            assertThatThrownBy(() -> manager.generateToken(null, "nome", 1L, List.of()))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.generateToken("codigo", null, 1L, List.of()))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.generateToken("codigo", "nome", 1L, null))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("generateRefreshToken exige userCode e userName")
        void generateRefreshToken() {
            assertThatThrownBy(() -> manager.generateRefreshToken(null, "nome", 1L))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.generateRefreshToken("codigo", null, 1L))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Extração de claims exige token não nulo")
        void extracao() {
            assertThatThrownBy(() -> manager.getFunctionalitiesFromJWT(null))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.getUserCodeFromJWT(null))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.getUserNameFromJWT(null))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> manager.getExpirationFromToken(null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Test
    @DisplayName("Chaves de claim são as constantes de JwtUtil")
    void chavesDeClaim() {
        assertThat(manager.getClaimFunctionalitiesKey())
            .isEqualTo(com.ia.core.security.service.model.authentication.JwtUtil.CLAIM_FUNCTIONALITIES_KEY);
        assertThat(manager.getClaimUserCodeKey())
            .isEqualTo(com.ia.core.security.service.model.authentication.JwtUtil.CLAIM_USER_NAME_KEY);
    }
}
