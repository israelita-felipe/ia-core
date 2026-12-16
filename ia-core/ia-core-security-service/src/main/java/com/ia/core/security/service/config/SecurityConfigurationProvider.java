package com.ia.core.security.service.config;

import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.service.model.config.SecurityPropertiesConstants;
import com.ia.core.service.configuracao.ConfigurationProvider;
import com.ia.core.service.configuracao.ConfigPropertyUtils;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.service.translator.Translator;
import lombok.Getter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Provider de configuração para o módulo Security.
 * <p>
 * Fornece configurações específicas para segurança do sistema,
 * incluindo JWT, tokens, e configurações de autenticação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfigurationProvider implements ConfigurationProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SecurityConfigurationProvider.class);


    private static final Set<String> ALLOWED_CHAVES = Set.of(
        SecurityPropertiesConstants.ENABLED,
        SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES,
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
        SecurityPropertiesConstants.SWAGGER_UI_PATH,
        SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH,
        SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML,
        SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE,
        SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION,
        SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION,
        SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME,
        SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME,
        SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT
    );

    @Getter
    private final SecurityProperties securityProperties;

    @Getter
    private final Properties properties;

    @Getter
    private final List<ConfiguracaoSistemaDTO<?>> configurations;

    private final Translator translator;

    public SecurityConfigurationProvider(SecurityProperties securityProperties,
                                         Translator translator) {
        this.securityProperties = securityProperties;
        this.translator = translator;
        this.properties = createProperties();
        this.configurations = buildConfigurations();
    }

    @Override
    public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
        return configurations;
    }

    @Override
    public String getModulo() {
        return SecurityModel.NAME;
    }

    @Override
    public void validar(ConfiguracaoSistemaDTO<?> config) {
        if (!ALLOWED_CHAVES.contains(config.getChave())) {
            log.debug("Chave de configuração ignorada: {}", config.getChave());
            return;
        }

        switch (config.getChave()) {
            case SecurityPropertiesConstants.JWT_SECRET:
                if (config.getValor() != null && config.getValor().length() < 32) {
                    throw new IllegalArgumentException(
                        translator.getTranslation("security.config.jwt.secret.min.length", 32));
                }
                break;
            case SecurityPropertiesConstants.JWT_EXPIRATION:
            case SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION:
                if (config.getValor() != null) {
                    try {
                        long expiration = Long.parseLong(config.getValor());
                        if (expiration <= 0) {
                            throw new IllegalArgumentException(
                                translator.getTranslation("security.config.jwt.expiration.positive"));
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(
                            translator.getTranslation("security.config.jwt.expiration.invalid",
                                config.getValor()));
                    }
                }
                break;
            case SecurityPropertiesConstants.PASSWORD_MIN_LENGTH:
                if (config.getValor() != null) {
                    try {
                        int minLength = Integer.parseInt(config.getValor());
                        if (minLength < 4 || minLength > 100) {
                            throw new IllegalArgumentException(
                                translator.getTranslation("security.config.password.min.length.range",
                                4, 100));
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(
                            translator.getTranslation("security.config.password.min.length.invalid",
                                config.getValor()));
                    }
                }
                break;
            case SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE,
                 SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE,
                 SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS,
                 SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL,
                 SecurityPropertiesConstants.HTTP_CORS_ENABLED,
                 SecurityPropertiesConstants.HTTP_CSRF_ENABLED,
                 SecurityPropertiesConstants.HTTP_SESSION_ENABLED:
                if (config.getValor() != null) {
                    Boolean.parseBoolean(config.getValor());
                }
                break;
            default:
                break;
        }
        log.debug("Validação concluída para configuração Security: {}", config.getChave());
    }

    @Override
    public void aplicar(ConfiguracaoSistemaDTO<?> config) {
        validar(config);

        String chave = config.getChave();
        String valor = config.getValor();

        ConfigPropertyUtils.aplicarConfiguracao(configurations, config);

        switch (chave) {
            case SecurityPropertiesConstants.JWT_SECRET -> securityProperties.getJwt().setSecret(valor);
            case SecurityPropertiesConstants.JWT_EXPIRATION -> securityProperties.getJwt().setExpiration(Long.parseLong(valor));
            case SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION -> securityProperties.getJwt().setRefreshExpiration(Long.parseLong(valor));
            case SecurityPropertiesConstants.JWT_ISSUER -> securityProperties.getJwt().setIssuer(valor);
            case SecurityPropertiesConstants.PASSWORD_MIN_LENGTH -> securityProperties.getPassword().setMinLength(Integer.parseInt(valor));
            case SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE -> securityProperties.getPassword().setRequireUppercase(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE -> securityProperties.getPassword().setRequireLowercase(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS -> securityProperties.getPassword().setRequireDigits(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL -> securityProperties.getPassword().setRequireSpecial(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.HTTP_CORS_ENABLED -> securityProperties.getHttp().setCorsEnabled(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.HTTP_CORS_ALLOWED_ORIGINS -> securityProperties.getHttp().setCorsAllowedOrigins(valor);
            case SecurityPropertiesConstants.HTTP_CORS_ALLOWED_METHODS -> securityProperties.getHttp().setCorsAllowedMethods(valor);
            case SecurityPropertiesConstants.HTTP_CORS_ALLOWED_HEADERS -> securityProperties.getHttp().setCorsAllowedHeaders(valor);
            case SecurityPropertiesConstants.HTTP_CSRF_ENABLED -> securityProperties.getHttp().setCsrfEnabled(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.HTTP_SESSION_ENABLED -> securityProperties.getHttp().setSessionEnabled(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.SWAGGER_UI_PATH -> securityProperties.getSwagger().setUiPath(valor);
            case SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH -> securityProperties.getSwagger().setApiDocsPath(valor);
            case SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML -> securityProperties.getSwagger().setApiDocsYaml(valor);
            case SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE -> securityProperties.getSwagger().setOpenapiTitle(valor);
            case SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION -> securityProperties.getSwagger().setOpenapiDescription(valor);
            case SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION -> securityProperties.getSwagger().setOpenapiVersion(valor);
            case SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME -> securityProperties.getSwagger().setSecuritySchemeName(valor);
            case SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME -> securityProperties.getSwagger().setSecurityScheme(valor);
            case SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT -> securityProperties.getSwagger().setSecurityBearerFormat(valor);
            case SecurityPropertiesConstants.ENABLED -> securityProperties.setEnabled(Boolean.parseBoolean(valor));
            case SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES -> {
                String pkg = valor.trim();
                if (!pkg.isEmpty()) {
                    securityProperties.getAgent().getToolScanPackages().clear();
                    securityProperties.getAgent().getToolScanPackages().add(pkg);
                }
            }
            default -> {
                log.debug("Chave de configuração Security não mapeada para aplicação: {}", chave);
                return;
            }
        }

        this.properties.clear();
        this.properties.putAll(createProperties());

        log.info("Configuração Security aplicada: chave={}, valor={}", chave, valor);
    }

    private List<ConfiguracaoSistemaDTO<?>> buildConfigurations() {
        List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();

        // JWT
        add(configs, SecurityPropertiesConstants.JWT_SECRET, securityProperties.getJwt().getSecret(), TipoConfiguracao.STRING, "JWT", "Secret JWT", false);
        add(configs, SecurityPropertiesConstants.JWT_EXPIRATION, securityProperties.getJwt().getExpiration(), TipoConfiguracao.INTEGER, "JWT", "Expiração JWT em ms", true);
        add(configs, SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, securityProperties.getJwt().getRefreshExpiration(), TipoConfiguracao.INTEGER, "JWT", "Expiração do refresh JWT em ms", true);
        add(configs, SecurityPropertiesConstants.JWT_ISSUER, securityProperties.getJwt().getIssuer(), TipoConfiguracao.STRING, "JWT", "Emissor JWT", true);

        // Password
        add(configs, SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, securityProperties.getPassword().getMinLength(), TipoConfiguracao.INTEGER, "Senha", "Tamanho mínimo da senha", false);
        add(configs, SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE, securityProperties.getPassword().isRequireUppercase(), TipoConfiguracao.BOOLEAN, "Senha", "Requer maiúscula", false);
        add(configs, SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE, securityProperties.getPassword().isRequireLowercase(), TipoConfiguracao.BOOLEAN, "Senha", "Requer minúscula", false);
        add(configs, SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS, securityProperties.getPassword().isRequireDigits(), TipoConfiguracao.BOOLEAN, "Senha", "Requer dígitos", false);
        add(configs, SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL, securityProperties.getPassword().isRequireSpecial(), TipoConfiguracao.BOOLEAN, "Senha", "Requer caracteres especiais", false);

        // HTTP
        add(configs, SecurityPropertiesConstants.HTTP_CORS_ENABLED, securityProperties.getHttp().isCorsEnabled(), TipoConfiguracao.BOOLEAN, "HTTP", "Habilitar CORS", false);
        add(configs, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_ORIGINS, securityProperties.getHttp().getCorsAllowedOrigins(), TipoConfiguracao.STRING, "HTTP", "Origens permitidas", false);
        add(configs, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_METHODS, securityProperties.getHttp().getCorsAllowedMethods(), TipoConfiguracao.STRING, "HTTP", "Métodos permitidos", false);
        add(configs, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_HEADERS, securityProperties.getHttp().getCorsAllowedHeaders(), TipoConfiguracao.STRING, "HTTP", "Headers permitidos", false);
        add(configs, SecurityPropertiesConstants.HTTP_CSRF_ENABLED, securityProperties.getHttp().isCsrfEnabled(), TipoConfiguracao.BOOLEAN, "HTTP", "Habilitar CSRF", false);
        add(configs, SecurityPropertiesConstants.HTTP_SESSION_ENABLED, securityProperties.getHttp().isSessionEnabled(), TipoConfiguracao.BOOLEAN, "HTTP", "Habilitar session", false);

        // Core
        add(configs, SecurityPropertiesConstants.ENABLED, securityProperties.isEnabled(), TipoConfiguracao.BOOLEAN, "Security", "Habilitar módulo de segurança", false);
        add(configs, SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES, String.join(",", securityProperties.getAgent().getToolScanPackages()), TipoConfiguracao.STRING, "Security", "Pacotes para escaneamento de ferramentas", true);

        // Swagger
        add(configs, SecurityPropertiesConstants.SWAGGER_UI_PATH, securityProperties.getSwagger().getUiPath(), TipoConfiguracao.STRING, "Swagger", "Caminho da UI do Swagger", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH, securityProperties.getSwagger().getApiDocsPath(), TipoConfiguracao.STRING, "Swagger", "Caminho dos documentos da API", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML, securityProperties.getSwagger().getApiDocsYaml(), TipoConfiguracao.STRING, "Swagger", "Caminho do YAML dos documentos da API", true);

        // OpenAPI
        add(configs, SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE, securityProperties.getSwagger().getOpenapiTitle(), TipoConfiguracao.STRING, "Swagger", "Título da API na documentação", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION, securityProperties.getSwagger().getOpenapiDescription(), TipoConfiguracao.STRING, "Swagger", "Descrição da API na documentação", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION, securityProperties.getSwagger().getOpenapiVersion(), TipoConfiguracao.STRING, "Swagger", "Versão da API na documentação", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME, securityProperties.getSwagger().getSecuritySchemeName(), TipoConfiguracao.STRING, "Swagger", "Nome do esquema de segurança", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME, securityProperties.getSwagger().getSecurityScheme(), TipoConfiguracao.STRING, "Swagger", "Tipo de esquema de segurança", true);
        add(configs, SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT, securityProperties.getSwagger().getSecurityBearerFormat(), TipoConfiguracao.STRING, "Swagger", "Formato do bearer token", true);

        return configs;
    }

    private void add(List<ConfiguracaoSistemaDTO<?>> configs, String chave, Object valor, TipoConfiguracao tipo, String categoria, String descricao, boolean somenteLeitura) {
        configs.add(ConfigPropertyUtils.criarConfiguracao(
                getModulo(), chave, valor, tipo, categoria, descricao, somenteLeitura));
    }

    private String convertValue(Object valor) {
        return ConfigPropertyUtils.convertValue(valor);
    }

    private Properties createProperties() {
        Properties properties = new Properties();

        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.JWT_SECRET, securityProperties.getJwt().getSecret());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.JWT_EXPIRATION, String.valueOf(securityProperties.getJwt().getExpiration()));
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.JWT_REFRESH_EXPIRATION, String.valueOf(securityProperties.getJwt().getRefreshExpiration()));
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.JWT_ISSUER, securityProperties.getJwt().getIssuer());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.PASSWORD_MIN_LENGTH, String.valueOf(securityProperties.getPassword().getMinLength()));
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.PASSWORD_REQUIRE_UPPERCASE, securityProperties.getPassword().isRequireUppercase());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.PASSWORD_REQUIRE_LOWERCASE, securityProperties.getPassword().isRequireLowercase());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.PASSWORD_REQUIRE_DIGITS, securityProperties.getPassword().isRequireDigits());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.PASSWORD_REQUIRE_SPECIAL, securityProperties.getPassword().isRequireSpecial());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.HTTP_CORS_ENABLED, securityProperties.getHttp().isCorsEnabled());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_ORIGINS, securityProperties.getHttp().getCorsAllowedOrigins());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_METHODS, securityProperties.getHttp().getCorsAllowedMethods());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.HTTP_CORS_ALLOWED_HEADERS, securityProperties.getHttp().getCorsAllowedHeaders());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.HTTP_CSRF_ENABLED, securityProperties.getHttp().isCsrfEnabled());
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.HTTP_SESSION_ENABLED, securityProperties.getHttp().isSessionEnabled());

        // Core
        ConfigPropertyUtils.setBooleanProperty(properties, SecurityPropertiesConstants.ENABLED, securityProperties.isEnabled());
        properties.setProperty(SecurityPropertiesConstants.AGENT_TOOL_SCAN_PACKAGES, String.join(",", securityProperties.getAgent().getToolScanPackages()));

        // Swagger
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_UI_PATH, securityProperties.getSwagger().getUiPath());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_API_DOCS_PATH, securityProperties.getSwagger().getApiDocsPath());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_API_DOCS_YAML, securityProperties.getSwagger().getApiDocsYaml());

        // OpenAPI
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_OPENAPI_TITLE, securityProperties.getSwagger().getOpenapiTitle());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_OPENAPI_DESCRIPTION, securityProperties.getSwagger().getOpenapiDescription());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_OPENAPI_VERSION, securityProperties.getSwagger().getOpenapiVersion());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME_NAME, securityProperties.getSwagger().getSecuritySchemeName());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_SECURITY_SCHEME, securityProperties.getSwagger().getSecurityScheme());
        ConfigPropertyUtils.setProperty(properties, SecurityPropertiesConstants.SWAGGER_SECURITY_BEARER_FORMAT, securityProperties.getSwagger().getSecurityBearerFormat());

        return properties;
    }
}
