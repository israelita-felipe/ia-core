package com.ia.core.security.service.config;

import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.authentication.AuthenticationService;
import com.ia.core.security.service.authentication.CoreJwtAuthenticationService;
import com.ia.core.security.service.functionality.DefaultFunctionalityManager;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRegistryService;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import com.ia.core.security.service.jwt.JwtTokenValidationService;

import com.ia.core.security.service.authentication.event.TokenIssuedEventListener;
import com.ia.core.security.service.authentication.event.TokenRevokedEventListener;
import com.ia.core.security.service.authentication.event.TokenIssuedEventListener;
import com.ia.core.security.service.authentication.event.TokenRevokedEventListener;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.lgpd.LgpdAuditSaveHandler;
import com.ia.core.security.service.lgpd.LgpdAuditReadHandler;
import com.ia.core.security.service.lgpd.LgpdAuditService;
import com.ia.core.security.service.lgpd.LgpdReadAuditService;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.lgpd.LogOperationSaveHandler;
import com.ia.core.security.service.lgpd.LogOperationDeleteHandler;
import com.ia.core.security.service.lgpd.LogOperationReadHandler;
import com.ia.core.security.service.lgpd.LogOperationListHandler;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import java.util.Collection;

/**
 * @author Israel Araújo
 */

/**
 * Classe que representa as configurações para core security service.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a CoreSecurityServiceConfiguration
 * dentro do sistema.
 *
 * @since 1.0
 */
@RequiredArgsConstructor
public abstract class CoreSecurityServiceConfiguration {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreSecurityServiceConfiguration.class);


    @Getter
    private final SecurityConfigurationProvider securityConfigurationProvider;


    @Bean
    AuthenticationService<?> authenticationService(UserRepositoryPort userRepository,
                                                   PrivilegeRepositoryPort privilegeRepository,
                                                   BaseEntityMapper<User, UserDTO> mapper,
                                                   JwtCoreManager jwtCoreManager,
                                                   SecurityConfigurationProvider securityConfigurationProvider) {
        log.info("INICIALIZANDO AUTHENTICATION SERVICE");
        return new CoreJwtAuthenticationService(userRepository,
            privilegeRepository, mapper, jwtCoreManager, securityConfigurationProvider);
    }

    @Bean
    FunctionalityManager defaultFunctionalityManager(PrivilegeRepositoryPort repository,
                                                     Collection<HasFunctionality> hasFunctionalities,
                                                     FunctionalityMapper functionalityMapper) {
        log.info("INICIALIZANDO FUNCTIONALITY MANAGER");
        return new DefaultFunctionalityManager(repository, hasFunctionalities, functionalityMapper);
    }

    @Bean
    LgpdAuditSaveHandler lgpdAuditSaveHandler(LgpdAuditService lgpdAuditService,
                                              AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LGPD AUDIT SAVE HANDLER");
        return new LgpdAuditSaveHandler(lgpdAuditService, auditHandlerChain);
    }

    @Bean
    LgpdAuditReadHandler lgpdAuditReadHandler(LgpdAuditService lgpdAuditService,
                                              LgpdReadAuditService lgpdReadAuditService,
                                              AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LGPD AUDIT READ HANDLER");
        return new LgpdAuditReadHandler(lgpdAuditService, lgpdReadAuditService, auditHandlerChain);
    }

    @Bean
    LogOperationSaveHandler logOperationSaveHandler(LogOperationService logOperationService,
                                                    AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LOG OPERATION SAVE HANDLER");
        return new LogOperationSaveHandler(logOperationService, auditHandlerChain);
    }

    @Bean
    LogOperationDeleteHandler logOperationDeleteHandler(LogOperationService logOperationService,
                                                        AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LOG OPERATION DELETE HANDLER");
        return new LogOperationDeleteHandler(logOperationService, auditHandlerChain);
    }

    @Bean
    LogOperationReadHandler logOperationReadHandler(LogOperationService logOperationService,
                                                    AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LOG OPERATION READ HANDLER");
        return new LogOperationReadHandler(logOperationService, auditHandlerChain);
    }

    @Bean
    LogOperationListHandler logOperationListHandler(LogOperationService logOperationService,
                                                    AuditHandlerChain auditHandlerChain) {
        log.info("INICIALIZANDO LOG OPERATION LIST HANDLER");
        return new LogOperationListHandler(logOperationService, auditHandlerChain);
    }

    @Bean
    AuditHandlerChain auditHandlerChain() {
        log.info("INICIALIZANDO AUDIT HANDLER CHAIN");
        // Vazia: cada handler se auto-registra em seu construtor; a ordem de
        // execução é definida pela anotação @Order de cada handler.
        return new AuditHandlerChain();
    }

    @Bean
    ContextBuilder contextBuilder() {
        log.info("INICIALIZANDO CONTEXT BUILDER");
        DefaultContextBuilder contextBuilder = new DefaultContextBuilder();
        contextBuilder.setUserDetails(userDetailsConsumer());
        return contextBuilder;
    }

    /**
     * Consumidor que resolve nome/código do usuário autenticado e os deposita no
     * mapa de detalhes do {@link AuditContext} (mesmo contrato do
     * {@code LogOperationService.setUserDetails}). A implementação concreta fica
     * na configuração de cada mecanismo de autenticação (ex.:
     * {@code CoreRestSecurityConfig} para REST/JWT), para que trocar o mecanismo
     * de autenticação/autorização não exija tocar na cadeia de auditoria.
     *
     * @return resolvedor de detalhes do usuário, ou {@code null} para manter o
     *         fallback baseado em {@code SecurityContextHolder}
     */
    protected abstract UserDetailsConsumer userDetailsConsumer();

    // -----------------------------------------------------------------------
    // Beans do change token-storage-management
    // -----------------------------------------------------------------------

    /**
     * Registro de tokens JWT (contrato), implementado por
     * {@link JwtTokenRegistryService}.
     */
    @Bean
    JwtTokenRegistry jwtTokenRegistry(JwtTokenRecordRepository repository) {
        log.info("REGISTRANDO JWT TOKEN REGISTRY");
        return new JwtTokenRegistryService(repository);
    }

    /**
     * Serviço de revogação de tokens JWT.
     */
    @Bean
    JwtTokenRevocationService jwtTokenRevocationService(JwtTokenRegistry registry,
                                                        ApplicationEventPublisher eventPublisher) {
        log.info("REGISTRANDO JWT TOKEN REVOCATION SERVICE");
        return new JwtTokenRevocationService(registry, eventPublisher);
    }

    /**
     * Publicador de eventos de token emitido.
     */
    @Bean
    TokenIssuedEventPublisher tokenIssuedEventPublisher(ApplicationEventPublisher eventPublisher) {
        log.info("REGISTRANDO TOKEN ISSUED EVENT PUBLISHER");
        return new TokenIssuedEventPublisher(eventPublisher);
    }

    /**
     * Listener que persiste o registro do token ap\u00f3s a emissão.
     */
    @Bean
    TokenIssuedEventListener tokenIssuedEventListener(JwtTokenRegistry registry) {
        log.info("REGISTRANDO TOKEN ISSUED EVENT LISTENER");
        return new TokenIssuedEventListener(registry);
    }

    /**
     * Listener que invalida o cache e audita a revogação de token.
     */
    @Bean
    TokenRevokedEventListener tokenRevokedEventListener(JwtTokenValidationService validationService) {
        log.info("REGISTRANDO TOKEN REVOKED EVENT LISTENER");
        return new TokenRevokedEventListener(validationService);
    }

    /**
     * Servico de rotacao de tokens JWT.
     */
    @Bean
    JwtTokenRotationService jwtTokenRotationService(JwtTokenRegistry registry,
                                                    ApplicationEventPublisher eventPublisher) {
        log.info("REGISTRANDO JWT TOKEN ROTATION SERVICE");
        return new JwtTokenRotationService(registry, eventPublisher);
    }
}
