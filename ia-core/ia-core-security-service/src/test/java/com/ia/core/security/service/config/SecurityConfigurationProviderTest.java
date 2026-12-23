package com.ia.core.security.service.config;

import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.service.model.config.SecurityPropertiesConstants;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link SecurityConfigurationProvider}: construção das
 * configurações/propriedades a partir de {@link SecurityProperties}, validação
 * e aplicação de cada chave permitida.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SecurityConfigurationProvider")
class SecurityConfigurationProviderTest {

    private SecurityProperties securityProperties;
    private Translator translator;
    private SecurityConfigurationProvider provider;

    @BeforeEach
    void setUp() {
        securityProperties = new SecurityProperties();
        translator = mock(Translator.class);
        lenient().when(translator.getTranslation(anyString(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(translator.getTranslation(anyString(), any(Locale.class), any(Object[].class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        provider = new SecurityConfigurationProvider(securityProperties, translator);
    }

    private static ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
        return ConfiguracaoSistemaDTO.builder().chave(chave).valor(valor).build();
    }

    @Test
    @DisplayName("getModulo retorna o nome do módulo Security")
    void getModulo_deveRetornarNomeDoModuloSecurity() {
        assertThat(provider.getModulo()).isEqualTo(SecurityModel.NAME);
    }

    @Test
    @DisplayName("Construtor constrói todas as configurações e propriedades a partir das SecurityProperties")
    void construtor_deveConstruirConfiguracoesEPropriedades() {
        assertThat(provider.getConfigurations()).hasSize(26);
        assertThat(provider.getConfigurations())
            .extracting(ConfiguracaoSistemaDTO::getChave)
            .contains(
                SecurityPropertiesConstants.JWT_SECRET,
                SecurityPropertiesConstants.JWT_EXPIRATION,
                SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION,
                SecurityPropertiesConstants.JWT_ISSUER,
                SecurityPropertiesConstants.PASSWORD_MIN_LENGTH,
                SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE,
                SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE,
                SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS,
                SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL,
                SecurityPropertiesConstants.HTTP_CORS_ENABLED,
                SecurityPropertiesConstants.HTTP_CORS_ALLOWED_ORIGINS,
                SecurityPropertiesConstants.HTTP_CORS_ALLOWED_METHODS,
                SecurityPropertiesConstants.HTTP_CORS_ALLOWED_HEADERS,
                SecurityPropertiesConstants.HTTP_CSRF_ENABLED,
                SecurityPropertiesConstants.HTTP_SESSION_ENABLED,
                SecurityPropertiesConstants.ENABLED,
                SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES,
                SecurityPropertiesConstants.SWAGGER_UI_PATH,
                SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH,
                SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML,
                SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE,
                SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION,
                SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION,
                SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME,
                SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME,
                SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT);

        assertThat(provider.getProperties()).isNotEmpty();
        assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.JWT_ISSUER))
            .isEqualTo(securityProperties.getJwt().getIssuer());
        assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH))
            .isEqualTo(String.valueOf(securityProperties.getPassword().getMinLength()));
        assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.ENABLED))
            .isEqualTo(String.valueOf(securityProperties.isEnabled()));
        assertThat(provider.getSecurityProperties()).isSameAs(securityProperties);
    }

    @Nested
    @DisplayName("validar")
    class ValidarTests {

        @Test
        @DisplayName("Chave fora da lista permitida é ignorada")
        void chaveDesconhecida_deveSerIgnorada() {
            provider.validar(config("security.chave.desconhecida", "qualquer"));
        }

        @Test
        @DisplayName("JWT secret nulo ou com 32+ caracteres é aceito")
        void jwtSecret_valido() {
            provider.validar(config(SecurityPropertiesConstants.JWT_SECRET, null));
            provider.validar(config(SecurityPropertiesConstants.JWT_SECRET,
                "0123456789012345678901234567890123456789"));
        }

        @Test
        @DisplayName("JWT secret curto é rejeitado")
        void jwtSecret_curto_deveFalhar() {
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.JWT_SECRET, "curto")))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"0", "-1"})
        @DisplayName("Expiração JWT não positiva é rejeitada")
        void jwtExpiration_naoPositiva_deveFalhar(String valor) {
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.JWT_EXPIRATION, valor)))
                .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, valor)))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Expiração JWT não numérica é rejeitada")
        void jwtExpiration_naoNumerica_deveFalhar() {
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.JWT_EXPIRATION, "abc")))
                .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, "abc")))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Expiração JWT nula ou positiva é aceita")
        void jwtExpiration_valida() {
            provider.validar(config(SecurityPropertiesConstants.JWT_EXPIRATION, null));
            provider.validar(config(SecurityPropertiesConstants.JWT_EXPIRATION, "1000"));
            provider.validar(config(SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, "2000"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"3", "101"})
        @DisplayName("Tamanho mínimo de senha fora de [4, 100] é rejeitado")
        void passwordMinLength_foraDoIntervalo_deveFalhar(String valor) {
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, valor)))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Tamanho mínimo de senha não numérico é rejeitado")
        void passwordMinLength_naoNumerico_deveFalhar() {
            assertThatThrownBy(() -> provider.validar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, "abc")))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Tamanho mínimo de senha nulo ou dentro do intervalo é aceito")
        void passwordMinLength_valido() {
            provider.validar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, null));
            provider.validar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, "4"));
            provider.validar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, "100"));
        }

        @ParameterizedTest
        @ValueSource(strings = {
            SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE,
            SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE,
            SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS,
            SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL,
            SecurityPropertiesConstants.HTTP_CORS_ENABLED,
            SecurityPropertiesConstants.HTTP_CSRF_ENABLED,
            SecurityPropertiesConstants.HTTP_SESSION_ENABLED
        })
        @DisplayName("Chaves booleanas são aceitas com valor e com nulo")
        void chavesBooleanas_validas(String chave) {
            provider.validar(config(chave, "true"));
            provider.validar(config(chave, null));
        }

        @Test
        @DisplayName("Chaves de Swagger caem no caso padrão sem erro")
        void chavesSwagger_casoPadrao() {
            provider.validar(config(SecurityPropertiesConstants.SWAGGER_UI_PATH, "/ui"));
        }
    }

    @Nested
    @DisplayName("aplicar")
    class AplicarTests {

        @Test
        @DisplayName("Aplica configurações de JWT")
        void aplicar_jwt() {
            String secret = "0123456789012345678901234567890123456789";
            provider.aplicar(config(SecurityPropertiesConstants.JWT_SECRET, secret));
            provider.aplicar(config(SecurityPropertiesConstants.JWT_EXPIRATION, "5000"));
            provider.aplicar(config(SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, "9000"));
            provider.aplicar(config(SecurityPropertiesConstants.JWT_ISSUER, "emissor"));

            assertThat(securityProperties.getJwt().getSecret()).isEqualTo(secret);
            assertThat(securityProperties.getJwt().getExpiration()).isEqualTo(5000L);
            assertThat(securityProperties.getJwt().getRefreshExpiration()).isEqualTo(9000L);
            assertThat(securityProperties.getJwt().getIssuer()).isEqualTo("emissor");
            assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.JWT_ISSUER))
                .isEqualTo("emissor");
        }

        @Test
        @DisplayName("Aplica configurações de senha")
        void aplicar_senha() {
            provider.aplicar(config(SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, "12"));
            provider.aplicar(config(SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE, "false"));
            provider.aplicar(config(SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE, "false"));
            provider.aplicar(config(SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS, "false"));
            provider.aplicar(config(SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL, "true"));

            assertThat(securityProperties.getPassword().getMinLength()).isEqualTo(12);
            assertThat(securityProperties.getPassword().isRequireUppercase()).isFalse();
            assertThat(securityProperties.getPassword().isRequireLowercase()).isFalse();
            assertThat(securityProperties.getPassword().isRequireDigits()).isFalse();
            assertThat(securityProperties.getPassword().isRequireSpecial()).isTrue();
        }

        @Test
        @DisplayName("Aplica configurações HTTP")
        void aplicar_http() {
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_CORS_ENABLED, "false"));
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_CORS_ALLOWED_ORIGINS, "http://a"));
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_CORS_ALLOWED_METHODS, "GET"));
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_CORS_ALLOWED_HEADERS, "X-A"));
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_CSRF_ENABLED, "false"));
            provider.aplicar(config(SecurityPropertiesConstants.HTTP_SESSION_ENABLED, "true"));

            assertThat(securityProperties.getHttp().isCorsEnabled()).isFalse();
            assertThat(securityProperties.getHttp().getCorsAllowedOrigins()).isEqualTo("http://a");
            assertThat(securityProperties.getHttp().getCorsAllowedMethods()).isEqualTo("GET");
            assertThat(securityProperties.getHttp().getCorsAllowedHeaders()).isEqualTo("X-A");
            assertThat(securityProperties.getHttp().isCsrfEnabled()).isFalse();
            assertThat(securityProperties.getHttp().isSessionEnabled()).isTrue();
        }

        @Test
        @DisplayName("Aplica configurações de Swagger/OpenAPI")
        void aplicar_swagger() {
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_UI_PATH, "/ui"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH, "/docs"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML, "/docs.yaml"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE, "Título"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION, "Descrição"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION, "2.0"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME, "Esquema"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME, "Basic"));
            provider.aplicar(config(SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT, "OPAQUE"));

            assertThat(securityProperties.getSwagger().getUiPath()).isEqualTo("/ui");
            assertThat(securityProperties.getSwagger().getApiDocsPath()).isEqualTo("/docs");
            assertThat(securityProperties.getSwagger().getApiDocsYaml()).isEqualTo("/docs.yaml");
            assertThat(securityProperties.getSwagger().getOpenapiTitle()).isEqualTo("Título");
            assertThat(securityProperties.getSwagger().getOpenapiDescription()).isEqualTo("Descrição");
            assertThat(securityProperties.getSwagger().getOpenapiVersion()).isEqualTo("2.0");
            assertThat(securityProperties.getSwagger().getSecuritySchemeName()).isEqualTo("Esquema");
            assertThat(securityProperties.getSwagger().getSecurityScheme()).isEqualTo("Basic");
            assertThat(securityProperties.getSwagger().getSecurityBearerFormat()).isEqualTo("OPAQUE");
        }

        @Test
        @DisplayName("Aplica a flag enabled")
        void aplicar_enabled() {
            provider.aplicar(config(SecurityPropertiesConstants.ENABLED, "false"));

            assertThat(securityProperties.isEnabled()).isFalse();
            assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.ENABLED)).isEqualTo("false");
        }

        @Test
        @DisplayName("Aplica os pacotes de escaneamento de ferramentas")
        void aplicar_agentToolScanPackages() {
            provider.aplicar(config(SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES, "  com.exemplo.tool  "));

            assertThat(securityProperties.getAgent().getToolScanPackages()).containsExactly("com.exemplo.tool");
        }

        @Test
        @DisplayName("Pacote de escaneamento vazio não altera a lista")
        void aplicar_agentToolScanPackagesVazio_naoAltera() {
            var antes = provider.getSecurityProperties().getAgent().getToolScanPackages();
            provider.aplicar(config(SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES, "   "));

            assertThat(securityProperties.getAgent().getToolScanPackages()).isEqualTo(antes);
        }

        @Test
        @DisplayName("Chave não mapeada é ignorada sem alterar as propriedades")
        void chaveNaoMapeada_deveSerIgnorada() {
            String antes = provider.getProperties().getProperty(SecurityPropertiesConstants.JWT_ISSUER);

            provider.aplicar(config("security.chave.nao.mapeada", "valor"));

            assertThat(provider.getProperties().getProperty(SecurityPropertiesConstants.JWT_ISSUER)).isEqualTo(antes);
        }
    }
}
