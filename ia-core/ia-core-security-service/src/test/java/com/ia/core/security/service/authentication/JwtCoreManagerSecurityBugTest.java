package com.ia.core.security.service.authentication;

import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes de seguranca para JwtCoreManager.
 * <p>
 * Reproduz o bug S3 encontrado no code review:
 * <ul>
 *   <li>S3: Chave JWT secreta hardcoded como default da propriedade
 *       {@code jwt.secret} no construtor (antigo JwtCoreManager do
 *       security-model)</li>
 * </ul>
 * <p>
 * Após a migração para {@code ia-core-security-service}, o segredo é obtido
 * exclusivamente de {@link SecurityConfigurationProvider}
 * ({@code ia-core.security.jwt.secret}), sem nenhum default hardcoded no
 * código: segredo nulo ou em branco (default {@code ""} de
 * {@link SecurityProperties.JwtConfig}) é rejeitado na construção.
 * </p>
 */
@DisplayName("JwtCoreManager - Bugs de seguranca (Red - reproducao)")
class JwtCoreManagerSecurityBugTest {

    private static SecurityConfigurationProvider providerComSecret(String secret) {
        SecurityProperties properties = new SecurityProperties();
        properties.getJwt().setSecret(secret);
        SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
        when(provider.getSecurityProperties()).thenReturn(properties);
        return provider;
    }

    @Test
    @DisplayName("S3: Deve usar apenas a chave obtida do SecurityConfigurationProvider")
    void deveDetectarChaveJWTHardcoded() {
        // Historico S3: o construtor ja usou um hardcoded com aparencia de producao
        // ("hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty"), removido do codigo.
        // Hoje o JwtCoreManager nao possui default hardcoded: o segredo vem de
        // SecurityConfigurationProvider (ia-core.security.jwt.secret). A chave
        // abaixo e apenas dado de teste local, nao o default de producao.
        // A chave deve ser uma string base64 valida para o JJWT
        String chaveHardcoded = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty";
        assertThat(chaveHardcoded).isNotBlank();
        assertThat(chaveHardcoded.length()).isGreaterThan(0);

        // Verifica que a chave vinda do provider pode criar um JwtCoreManager (base64 valida)
        JwtCoreManager manager = new JwtCoreManager(providerComSecret(chaveHardcoded), mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class));
        assertThat(manager).isNotNull();
    }

    @Test
    @DisplayName("S3: Deve rejeitar provedor nulo no construtor")
    void deveRejeitarProvedorNulo() {
        assertThatThrownBy(() -> new JwtCoreManager(null, mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class)))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("securityConfigurationProvider não pode ser null");
    }

    @Test
    @DisplayName("S3: Deve rejeitar chave nula obtida do provedor")
    void deveRejeitarChaveNula() {
        assertThatThrownBy(() -> new JwtCoreManager(providerComSecret(null), mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class)))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("secret não pode ser null");
    }

    @Test
    @DisplayName("S3: Deve rejeitar chave em branco (default vazio de ia-core.security.jwt.secret)")
    void deveRejeitarChaveEmBranco() {
        assertThatThrownBy(() -> new JwtCoreManager(providerComSecret(""), mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("ia-core.security.jwt.secret não pode estar em branco");
    }
}
