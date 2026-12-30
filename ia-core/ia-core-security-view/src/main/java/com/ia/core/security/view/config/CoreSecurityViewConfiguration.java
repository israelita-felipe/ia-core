package com.ia.core.security.view.config;

import com.ia.core.security.service.model.authentication.AuthenticationUseCase;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.model.config.SecurityPropertiesConstants;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPasswordEncoder;
import com.ia.core.security.view.authentication.AuthenticationManager;
import com.ia.core.security.view.authentication.DefaultAuthenticationManager;
import com.ia.core.security.view.authorization.CoreSecurityViewAuthorizationManager;
import com.ia.core.security.view.authorization.CoreViewAuthorizationManager;
import com.ia.core.security.view.components.login.LoginView;
import com.ia.core.security.view.functionality.DefaultViewFunctionalityManager;
import com.ia.core.security.view.login.CustomAccessDeniedError;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.vaadin.flow.router.RouteAccessDeniedError;
import com.vaadin.flow.spring.SpringSecurityAutoConfiguration;
import com.vaadin.flow.spring.security.NavigationAccessControlConfigurer;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;
import java.util.List;

/**
 * Configuração de segurança para views do Vaadin integrada com Spring Security.
 *
 * @author Israel Araújo
 */
@RequiredArgsConstructor
@Import({SpringSecurityAutoConfiguration.class, SecurityFeignConfig.class})
public abstract class CoreSecurityViewConfiguration {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreSecurityViewConfiguration.class);

    /**
     * Path de login
     */
    public static final String LOGIN_PATH = "/login";

    /**
     * {@link CoreSecurityViewAuthorizationManager}
     */
    private final CoreSecurityViewAuthorizationManager authorizationManager;
    /**
     * {@link NavigationAccessControlConfigurer}
     */
    private final NavigationAccessControlConfigurer navigationAccessControlConfigurer;
    /**
     * {@link FunctionalityManager}
     */
    private final FunctionalityManager functionalityManager;
    /**
     * {@link AuthenticationManager}
     */
    private final AuthenticationManager authenticationService;
    /**
     * {@link RouteAccessDeniedError}
     */
    private final RouteAccessDeniedError accessDeniedError;
    /**
     * {@link PasswordEncoder}
     */
    private final PasswordEncoder passwordEncoder;
    /**
     * {@link Environment} do Spring para leitura de propriedades (security-view.yml).
     *
     * @since 2.0
     */
    private final Environment environment;

    /**
     * * Configura a página de acesso negado
     *
     * @return {@link RouteAccessDeniedError}
     */
    @Bean
    static RouteAccessDeniedError accessDeniedError() {
        return new CustomAccessDeniedError();
    }

    /**
     * * Configura o serviço de autenticação
     *
     * @param useCase {@link AuthenticationUseCase}
     * @return {@link AuthenticationManager}
     */
    @Bean
    static AuthenticationManager authenticationService(AuthenticationUseCase useCase) {
        return new DefaultAuthenticationManager(useCase);
    }

    /**
     * * Configura o gerenciador de funcionalidades
     *
     * @param service             {@link PrivilegeManager}
     * @param hasFunctionalities  Lista de funcionalidades {@link HasFunctionality}
     * @param functionalityMapper {@link FunctionalityMapper}
     * @return {@link FunctionalityManager}
     */
    @Bean
    static FunctionalityManager functionalityManager(PrivilegeManager service,
                                                     List<HasFunctionality> hasFunctionalities,
                                                     FunctionalityMapper functionalityMapper) {
        return new DefaultViewFunctionalityManager(service, hasFunctionalities, functionalityMapper);
    }

    /**
     * Configura o codificador de senhas
     *
     * @return {@link UserPasswordEncoder}
     */
    @Bean
    static UserPasswordEncoder passwordEncoder() {
        log.info("CONFIGURA passwordEncoder");
        return new ViewPasswordEncoder();
    }


    /**
     * @return {@link CoreSecurityViewAuthorizationManager}
     */
    @Bean
    static CoreSecurityViewAuthorizationManager viewAuthorizationManager() {
        return new CoreViewAuthorizationManager() {
            @Override
            public HasRoles getCurrentRoles() {
                return () -> {
                    Authentication authentication = SecurityContextHolder.getContext()
                        .getAuthentication();
                    if (authentication == null) {
                        return Collections.emptyList();
                    }
                    Object principal = authentication.getPrincipal();
                    if (!(principal instanceof UserDTO user)) {
                        return Collections.emptyList();
                    }
                    return user.getAllPrivileges().stream().map(PrivilegeDTO::getName)
                        .toList();
                };
            }
        };
    }

    /**
     * @param customAuthenticationService {@link AuthenticationManager}
     */
    public void configure(AuthenticationManager customAuthenticationService) {

    }

    /**
     * @param customAuthorizationManager {@link CoreSecurityViewAuthorizationManager}
     */
    public void configure(CoreSecurityViewAuthorizationManager customAuthorizationManager) {

    }

    /**
     * @param customFunctionalityManager {@link FunctionalityManager}
     */
    public void configure(FunctionalityManager customFunctionalityManager) {

    }

    /**
     * @param customNavigationAccessControlConfigurer {@link NavigationAccessControlConfigurer}
     */
    public void configure(NavigationAccessControlConfigurer customNavigationAccessControlConfigurer) {
        customNavigationAccessControlConfigurer.withAnnotatedViewAccessChecker().withDecisionResolver(new ViewAcessDecisionResolver(authorizationManager))
            .withLoginView(getLoginClass());
    }

    /**
     * @param customPasswordEncoder {@link PasswordEncoder}
     */
    public void configure(PasswordEncoder customPasswordEncoder) {

    }

    /**
     * @param customAccessDeniedError {@link RouteAccessDeniedError}
     */
    public void configure(RouteAccessDeniedError customAccessDeniedError) {

    }

    /**
     * @return Classe de login {@link LoginView}
     */
    protected Class<? extends com.vaadin.flow.component.Component> getLoginClass() {
        log.info("GET LOGIN CLASS");
        return LoginView.class;
    }

    /**
     * Configura a chain de {@link JwtUtil.SecretProvider} adicionando o provedor
     * do Spring Environment ({@code ia-core.security.jwt.secret} via
     * {@link Environment}).
     * <p>
     * Os provedores de variável de ambiente ({@link JwtUtil#environment_provider})
     * e propriedade de sistema ({@link JwtUtil#system_property_provider}) são
     * adicionados automaticamente pelo bloco estático de {@link JwtUtil}, não
     * sendo necessário adicioná-los novamente aqui.
     *
     * @since 2.0
     */
    protected void configureJwtSecretProviders() {
        // Provedor 3: Spring Environment (security-view.yml via Environment)
        JwtUtil.addSecretProvider(() -> {
            String secret = environment.getProperty(String.format("%s.%s", SecurityPropertiesConstants.PREFIX, SecurityPropertiesConstants.JWT_SECRET));
            return secret == null || secret.isBlank() ? null : secret;
        });
    }

    /**
     * @return Path de login {@link #LOGIN_PATH}
     */
    protected String loginPath() {
        log.info("GET LOGIN PATH");
        return String.format("%s**", LOGIN_PATH);
    }

    /**
     * Configura o filtro de segurança
     *
     * @param http {@link HttpSecurity} a ser configurado
     * @return {@link SecurityFilterChain} configurado
     * @throws Exception caso ocorra algum erro na configuração
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {

        configureJwtSecretProviders();

        return http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
            configurer.loginView(getLoginClass(), loginPath());
            configure(authorizationManager);
            configure(navigationAccessControlConfigurer);
            configure(functionalityManager);
            configure(authenticationService);
            configure(accessDeniedError);
            configure(passwordEncoder);
        }).build();
    }

}
