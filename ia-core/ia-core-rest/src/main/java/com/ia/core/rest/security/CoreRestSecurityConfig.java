package com.ia.core.rest.security;

import com.ia.core.rest.filter.CoreJwtAuthenticationFilter;
import com.ia.core.rest.filter.OncePerRequestAuthenticationFilter;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.authentication.JwtAuthenticationService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.config.CoreSecurityServiceConfiguration;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import com.ia.core.security.service.context.ContextRegistry;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.security.service.privilege.PrivilegeRepository;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Collections;
import java.util.Map;

/**
 * Classe abstrata de configuração de segurança para APIs REST que utiliza
 * autenticação JWT. Configura múltiplas cadeias de filtro de segurança para
 * diferentes padrões de endpoints.
 * <p>
 * Esta classe estabelece três cadeias de segurança distintas:
 * <ol>
 * <li>Cadeia de login - para endpoints de autenticação</li>
 * <li>Cadeia pública - para endpoints acessíveis sem autenticação</li>
 * <li>Cadeia de segurança - para endpoints protegidos que requerem autenticação
 * JWT</li>
 * </ol>
 * </p>
 *
 * @author Israel Araújo
 * @version 1.0
 * @see SecurityFilterChain
 * @see AuthenticationManager
 * @see CoreAuthorizationManager
 */
public abstract class CoreRestSecurityConfig
    extends CoreSecurityServiceConfiguration {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreRestSecurityConfig.class);

    private final JwtCoreManager jwtCoreManager;


    /**
     * Padrão de URL para endpoints de autorização e autenticação. Utiliza
     * placeholders do Spring para versionamento da API. Exemplo:
     * /api/${api.version}/authentication/login
     */
    public static final String AUTHORIZATION_ENDPOINT_PATTERN = "/api/${api.version}/authentication/**";

    /**
     * Padrão de URL para endpoints públicos que não requerem autenticação.
     * Exemplo: /api/${api.version}/public/info
     */
    public static final String PUBLIC_ENDPOINT_PATTERN = "/api/${api.version}/public/**";

    /**
     * Nome do bean para a cadeia de filtros de login. Utilizado para qualificação
     * e injeção de dependência específica.
     */
    public static final String LOGIN_FILTER_CHAIN_BEAN_NAME = "filter.chain.login";

    /**
     * Nome do bean para a cadeia de filtros de segurança principal. Utilizado
     * para qualificação e injeção de dependência específica.
     */
    public static final String SECURITY_FILTER_CHAIN_BEAN_NAME = "filter.chain.security";

    /**
     * Nome do bean para a cadeia de filtros públicos. Utilizado para qualificação
     * e injeção de dependência específica.
     */
    public static final String PUBLIC_CHAIN_BEAN_NAME = "filter.chain.public";

    /**
     * Nome do bean para a cadeia de filtros MCP. Utilizado para qualificação
     * e injeção de dependência específica.
     */
    public static final String MCP_CHAIN_BEAN_NAME = "filter.chain.mcp";
    /**
     * Mensagem de log para inicialização do ponto de entrada de autenticação.
     */
    private static final String LOG_INICIALIZANDO_ENTRY_POINT = "Inicializando Authentication Entry Point para tratamento de falhas de autenticação";
    /**
     * Mensagem de log para inicialização do filtro de autorização JWT.
     */
    private static final String LOG_INICIALIZANDO_AUTH_FILTER = "Inicializando Authorization Filter para processamento JWT";
    /**
     * Mensagem de log para inicialização do gerenciador de autorização.
     */
    private static final String LOG_INICIALIZANDO_AUTH_MANAGER = "Inicializando Authorization Manager para controle de acesso";
    /**
     * Mensagem de log para inicialização do codificador de senhas.
     */
    private static final String LOG_INICIALIZANDO_PASSWORD_ENCODER = "Inicializando Password Encoder para codificação de senhas";
    /**
     * Mensagem de log para inicialização do serviço de detalhes do usuário.
     */
    private static final String LOG_INICIALIZANDO_USER_DETAILS_SERVICE = "Inicializando User Details Service para carregamento de dados do usuário";
    /**
     * Mensagem de log para inicialização geral da configuração de segurança.
     */
    private static final String LOG_INICIALIZANDO_SEGURANCA = "Inicializando configuração de segurança REST";
    /**
     * Valor padrão para usuário não autenticado em operações de log.
     */
    private static final String USUARIO_ANONIMO = "anonymous";

    /**
     * Construtor principal para injeção de dependências.
     * <p>
     * O parâmetro {@code logOperationService} é mantido apenas por
     * compatibilidade com subclasses existentes: a resolução de detalhes do
     * usuário para a trilha de auditoria não passa mais pelos métodos legados
     * do {@code LogOperationService} (removidos), e sim pelo
     * {@link #userDetailsConsumer()} consumido pelo {@code ContextBuilder} da
     * cadeia de auditoria.
     *
     * @param configurationProvider provedor de configuração de segurança
     * @param logOperationService serviço de operações de log (legado, sem uso)
     * @param jwtCoreManager gerenciador JWT core
     */
    public CoreRestSecurityConfig(SecurityConfigurationProvider configurationProvider,
                                  LogOperationService logOperationService,
                                  JwtCoreManager jwtCoreManager) {
        super(configurationProvider);
        this.jwtCoreManager = jwtCoreManager;
        configureJwtSecretProviders();
    }

    /**
     * Configura a chain de {@link JwtUtil.SecretProvider} adicionando o provedor
     * do Spring Environment ({@code ia-core.security.jwt.secret} via
     * {@link SecurityConfigurationProvider}).
     * <p>
     * Os provedores de variável de ambiente ({@link JwtUtil#environment_provider})
     * e propriedade de sistema ({@link JwtUtil#system_property_provider}) são
     * adicionados automaticamente pelo bloco estático de {@link JwtUtil}, não
     * sendo necessário adicioná-los novamente aqui.
     *
     * @since 2.0
     */
    protected void configureJwtSecretProviders() {
        // Provedor 3: Spring Environment (application.yml via SecurityConfigurationProvider)
        JwtUtil.addSecretProvider(() ->
            getSecurityConfigurationProvider()
                .getSecurityProperties()
                .getJwt()
                .getSecret()
        );
    }

    /**
     * Cria e retorna o AuthenticationEntryPoint para tratamento de falhas de
     * autenticação.
     *
     * @return AuthenticationEntryPoint configurado para respostas de erro de
     * autenticação
     */
    protected AuthenticationEntryPoint authenticationEntryPoint() {
        log.info(LOG_INICIALIZANDO_ENTRY_POINT);
        CoreJwtAuthenticationEntryPoint authenticationEntryPoint = new CoreJwtAuthenticationEntryPoint();
        configure(authenticationEntryPoint);
        return authenticationEntryPoint;
    }

    /**
     * Cria e retorna o filtro de autenticação JWT para processamento de tokens.
     *
     * @param userDetailsService serviço para carregar detalhes do usuário
     * @return OncePerRequestAuthenticationFilter configurado para validação JWT
     */
    protected OncePerRequestAuthenticationFilter authenticationFilter(UserDetailsService userDetailsService,
                                                                      JwtCoreManager jwtCoreManager) {
        log.info(LOG_INICIALIZANDO_AUTH_FILTER);
        CoreJwtAuthenticationFilter authenticationFilter = new CoreJwtAuthenticationFilter(userDetailsService, jwtCoreManager);
        configure(authenticationFilter);
        return authenticationFilter;
    }

    /**
     * Bean para fornecer o AuthenticationManager do Spring Security.
     *
     * @param authenticationConfiguration configuração de autenticação do Spring
     * @return AuthenticationManager instância do gerenciador de autenticação
     * @throws Exception se a configuração falhar
     */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
        throws Exception {
        AuthenticationManager authenticationManager = authenticationConfiguration.getAuthenticationManager();
        configure(authenticationManager);
        return authenticationManager;
    }

    /**
     * Bean para fornecer o gerenciador de autorização com suporte a roles.
     *
     * @return CoreAuthorizationManager gerenciador de autorização
     * configurado
     */
    @Bean
    CoreAuthorizationManager authorizationManager(ContextRegistry contextRegistry, PrivilegeRepository privilegeRepository) {
        log.info(LOG_INICIALIZANDO_AUTH_MANAGER);
        CoreAuthorizationManager authorizationManager = new CoreAuthorizationManager(contextRegistry) {
            @Override
            public HasRoles getCurrentRoles() {
                return () -> {
                    Authentication authentication = getAuthentication();
                    if (authentication == null) {
                        return Collections.emptyList();
                    }
                    Object principal = authentication.getPrincipal();
                    if (principal == null) {
                        return Collections.emptyList();
                    }
                    return jwtCoreManager.getFunctionalitiesFromJWT((String) principal);
                };
            }

            @Override
            public HasContext getCurrentContexts() {
                return contextName -> {
                    Authentication authentication = getAuthentication();
                    if (authentication == null) {
                        return Collections.emptyList();
                    }
                    Object principal = authentication.getPrincipal();
                    if (principal == null) {
                        return Collections.emptyList();
                    }
                    return privilegeRepository.loadAllContextValueByUserName((String) principal, contextName);
                };
            }

        };
        configure(authorizationManager);
        return authorizationManager;
    }

    /**
     * Obtém a autenticação atual do contexto de segurança.
     *
     * @return Authentication objeto de autenticação atual ou null se não
     * autenticado
     */
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Bean para fornecer o codificador de senhas.
     *
     * @return UserPasswordEncoder instância do codificador de senhas
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        log.info(LOG_INICIALIZANDO_PASSWORD_ENCODER);
        RestPasswordEncoder passwordEncoder = new RestPasswordEncoder();
        configure(passwordEncoder);
        return passwordEncoder;
    }

    /**
     * Configura a cadeia de filtros de segurança principal para endpoints
     * protegidos.
     *
     * @param http               configuração de segurança HTTP
     * @param userDetailsService serviço de detalhes do usuário
     * @return SecurityFilterChain cadeia de filtros de segurança configurada
     * @throws Exception se a configuração falhar
     */
    @Bean(name = SECURITY_FILTER_CHAIN_BEAN_NAME)
    @Order(3)
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            UserDetailsService userDetailsService, JwtAuthenticationService jwtAuthenticationService)
        throws Exception {
        http.securityMatcher("/**")
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize.anyRequest()
                .authenticated())
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint(authenticationEntryPoint()))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(Customizer.withDefaults())
            .addFilterBefore(authenticationFilter(userDetailsService, jwtCoreManager),
                UsernamePasswordAuthenticationFilter.class);
        DefaultSecurityFilterChain filterChain = http.build();
        configure(filterChain);
        return filterChain;
    }

    /**
     * Configura a cadeia de filtros para endpoints de login (autenticação).
     *
     * @param http                 configuração de segurança HTTP
     * @param authorizationPattern padrão de URL para endpoints de autorização
     * @return SecurityFilterChain cadeia de filtros de login configurada
     * @throws Exception se a configuração falhar
     */
    @Bean(name = LOGIN_FILTER_CHAIN_BEAN_NAME)
    @Order(1)
    SecurityFilterChain securityLoginFilterChain(HttpSecurity http,
                                                 @Value(AUTHORIZATION_ENDPOINT_PATTERN) String authorizationPattern)
        throws Exception {
        http.securityMatcher(authorizationPattern).csrf(csrf -> csrf.disable())
            .authorizeHttpRequests((requests) -> requests.anyRequest()
                .permitAll());
        DefaultSecurityFilterChain filterChain = http.build();
        configureLogin(filterChain);
        return filterChain;
    }

    /**
     * Configura a cadeia de filtros para endpoints públicos.
     *
     * @param http                 configuração de segurança HTTP
     * @param authorizationPattern padrão de URL para endpoints públicos
     * @return SecurityFilterChain cadeia de filtros públicos configurada
     * @throws Exception se a configuração falhar
     */
    @Bean(name = PUBLIC_CHAIN_BEAN_NAME)
    @Order(2)
    SecurityFilterChain securityPublicFilterChain(HttpSecurity http,
                                                  @Value(PUBLIC_ENDPOINT_PATTERN) String authorizationPattern)
        throws Exception {
        String swaggerUiPath = getSecurityConfigurationProvider().getSecurityProperties().getSwagger().getUiPath();
        String swaggerApiDocsPath = getSecurityConfigurationProvider().getSecurityProperties().getSwagger().getApiDocsPath();
        String swaggerApiDocsYaml = getSecurityConfigurationProvider().getSecurityProperties().getSwagger().getApiDocsYaml();
        http.securityMatcher(authorizationPattern,
                "/swagger-ui/**", swaggerApiDocsPath,
                swaggerApiDocsYaml, swaggerUiPath)
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests((requests) -> requests.anyRequest()
                .permitAll());
        DefaultSecurityFilterChain filterChain = http.build();
        configure(filterChain);
        return filterChain;
    }

    /**
     * Configura a cadeia de filtros para endpoints MCP (Model Context Protocol).
     * Protege os endpoints MCP com autenticação JWT.
     *
     * @param http               configuração de segurança HTTP
     * @param userDetailsService serviço de detalhes do usuário
     * @return SecurityFilterChain cadeia de filtros MCP configurada
     * @throws Exception se a configuração falhar
     */
    @Bean(name = MCP_CHAIN_BEAN_NAME)
    @Order(4)
    SecurityFilterChain securityMcpFilterChain(HttpSecurity http,
                                               UserDetailsService userDetailsService,
                                               JwtAuthenticationService jwtAuthenticationService)
        throws Exception {
        http.securityMatcher("/mcp/**", "/.well-known/agent-card.json")
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize.anyRequest()
                .authenticated())
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint(authenticationEntryPoint()))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(Customizer.withDefaults())
            .addFilterBefore(authenticationFilter(userDetailsService, jwtCoreManager),
                UsernamePasswordAuthenticationFilter.class);
        DefaultSecurityFilterChain filterChain = http.build();
        configureMcp(filterChain);
        return filterChain;
    }

    /**
     * Bean para fornecer o serviço de detalhes do usuário.
     *
     * @param repository repositório de usuários
     * @return UserDetailsService serviço de detalhes do usuário configurado
     */
    @Bean
    UserDetailsService userDetailsService(UserRepositoryPort repository) {
        log.info(LOG_INICIALIZANDO_USER_DETAILS_SERVICE);
        CoreUserDetailsService userDetailsService = new CoreUserDetailsService(repository);
        configure(userDetailsService);
        return userDetailsService;
    }

    /**
     * Configura a documentação OpenAPI com suporte a autenticação JWT.
     *
     * @return OpenAPI configuração da documentação da API com esquema de
     * segurança JWT
     */
    @Bean
    OpenAPI customOpenAPI() {
        SecurityProperties.SwaggerConfig swagger = getSecurityConfigurationProvider().getSecurityProperties().getSwagger();
        SecurityScheme securityScheme = new SecurityScheme()
            .name(swagger.getSecuritySchemeName()).type(SecurityScheme.Type.HTTP)
            .scheme(swagger.getSecurityScheme()).bearerFormat(swagger.getSecurityBearerFormat());

        return new OpenAPI()
            .info(new Info().title(swagger.getOpenapiTitle()).version(swagger.getOpenapiVersion())
                .description(swagger.getOpenapiDescription()))
            .addSecurityItem(new SecurityRequirement()
                .addList(swagger.getSecuritySchemeName()))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(swagger.getSecuritySchemeName(), securityScheme));
    }

    /**
     * Método de configuração para AuthenticationEntryPoint. Pode ser sobrescrito
     * por classes filhas para customização.
     *
     * @param authenticationEntryPoint ponto de entrada de autenticação a ser
     *                                 configurado
     */
    public void configure(AuthenticationEntryPoint authenticationEntryPoint) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração para AuthenticationManager. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param authenticationManager gerenciador de autenticação a ser configurado
     */
    public void configure(AuthenticationManager authenticationManager) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração para AuthorizationManager. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param authorizationManager gerenciador de autorização a ser configurado
     */
    public void configure(CoreAuthorizationManager authorizationManager) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Resolvedor de detalhes do usuário para a cadeia de auditoria
     * ({@code AuditHandlerChain}): reutiliza {@link #configureUserDetails(String, String, Map)}
     * para popular o mapa de detalhes do {@code AuditContext} com código/nome
     * do usuário extraídos do token JWT, no mesmo padrão do mapa de contexto do
     * {@link LogOperationService}. Centralizar aqui a resolução permite trocar o
     * mecanismo de autenticação/autorização (ex.: JWT por sessão) sem tocar nos
     * handlers de auditoria.
     *
     * @return resolvedor de detalhes do usuário para o {@code AuditContext}
     */
    @Override
    protected UserDetailsConsumer userDetailsConsumer() {
        return this::configureUserDetails;
    }

    /**
     * Configura os detalhes do usuário para registro em log. Extrai informações
     * do usuário do token JWT e popula o mapa fornecido.
     *
     * @param userCodeLabel rótulo para o código do usuário
     * @param userNameLabel rótulo para o nome do usuário
     * @param map           mapa a ser populado com detalhes do usuário
     */
    protected void configureUserDetails(String userCodeLabel,
                                        String userNameLabel,
                                        Map<String, Object> map) {
        Authentication authentication = getAuthentication();
        if (authentication != null) {
            String token = authentication.getName();
            String userName = jwtCoreManager.getUserNameFromJWT(token);
            String userCode = jwtCoreManager.getUserCodeFromJWT(token);
            map.put(userCodeLabel, userCode);
            map.put(userNameLabel, userName);
        } else {
            map.put(userCodeLabel, USUARIO_ANONIMO);
            map.put(userNameLabel, USUARIO_ANONIMO);
        }
    }

    /**
     * Método de configuração para AuthenticationFilter. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param authenticationFilter filtro de autenticação a ser configurado
     */
    public void configure(OncePerRequestAuthenticationFilter authenticationFilter) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração para SecurityFilterChain. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param securityFilterChain cadeia de filtros de segurança a ser configurada
     */
    public void configure(SecurityFilterChain securityFilterChain) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração para UserDetailsService. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param userDetailsService serviço de detalhes do usuário a ser configurado
     */
    public void configure(UserDetailsService userDetailsService) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração para PasswordEncoder. Pode ser sobrescrito por
     * classes filhas para customização.
     *
     * @param passwordEncoder codificador de senhas a ser configurado
     */
    public void configure(UserPasswordEncoder passwordEncoder) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração específico para cadeia de filtros de login. Pode ser
     * sobrescrito por classes filhas para customização.
     *
     * @param loginFilterChain cadeia de filtros de login a ser configurada
     */
    public void configureLogin(SecurityFilterChain loginFilterChain) {
        // Implementação pode ser fornecida por classes filhas
    }

    /**
     * Método de configuração específico para cadeia de filtros MCP. Pode ser
     * sobrescrito por classes filhas para customização.
     *
     * @param mcpFilterChain cadeia de filtros MCP a ser configurada
     */
    public void configureMcp(SecurityFilterChain mcpFilterChain) {
        // Implementação pode ser fornecida por classes filhas
    }

}
