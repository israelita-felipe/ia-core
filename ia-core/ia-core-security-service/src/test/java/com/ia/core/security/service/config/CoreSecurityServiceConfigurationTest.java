package com.ia.core.security.service.config;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.authentication.AuthenticationService;
import com.ia.core.security.service.authentication.CoreJwtAuthenticationService;
import com.ia.core.security.service.authentication.JwtCoreManager;
import com.ia.core.security.service.functionality.DefaultFunctionalityManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditSaveHandler;
import com.ia.core.security.service.lgpd.LgpdAuditReadHandler;
import com.ia.core.security.service.lgpd.LgpdAuditService;
import com.ia.core.security.service.lgpd.LgpdReadAuditService;
import com.ia.core.security.service.lgpd.LogOperationDeleteHandler;
import com.ia.core.security.service.lgpd.LogOperationListHandler;
import com.ia.core.security.service.lgpd.LogOperationReadHandler;
import com.ia.core.security.service.lgpd.LogOperationSaveHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes de {@link CoreSecurityServiceConfiguration}: criação dos beans de
 * segurança e do {@link ContextBuilder}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CoreSecurityServiceConfiguration")
class CoreSecurityServiceConfigurationTest {

    static class TestDTO implements DTO<Long> {
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @Mock
    private SecurityConfigurationProvider securityConfigurationProvider;

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PrivilegeRepositoryPort privilegeRepository;

    @Mock
    private BaseEntityMapper<User, UserDTO> userMapper;

    @Mock
    private JwtCoreManager jwtCoreManager;

    @Mock
    private FunctionalityMapper functionalityMapper;

    @Mock
    private LgpdAuditService lgpdAuditService;

    @Mock
    private LgpdReadAuditService lgpdReadAuditService;

    @Mock
    private LogOperationService logOperationService;

    private CoreSecurityServiceConfiguration configuration;

    @BeforeEach
    void setUp() {
        configuration = new CoreSecurityServiceConfiguration(securityConfigurationProvider) {
            @Override
            protected UserDetailsConsumer userDetailsConsumer() {
                return (userCodeLabel, userNameLabel, map) -> {
                    map.put(userCodeLabel, "COD");
                    map.put(userNameLabel, "Nome");
                };
            }
        };
    }

    @Test
    @DisplayName("Expõe o provider de configuração recebido")
    void provider() {
        assertThat(configuration.getSecurityConfigurationProvider()).isSameAs(securityConfigurationProvider);
    }

    @Test
    @DisplayName("authenticationService cria o serviço JWT do core")
    void authenticationService() {
        AuthenticationService<?> service = configuration.authenticationService(
            userRepository, privilegeRepository, userMapper, jwtCoreManager, securityConfigurationProvider);

        assertThat(service).isInstanceOf(CoreJwtAuthenticationService.class);
    }

    @Test
    @DisplayName("defaultFunctionalityManager cria o gerenciador de funcionalidades")
    void defaultFunctionalityManager() {
        FunctionalityManager manager = configuration.defaultFunctionalityManager(
            privilegeRepository, List.of(), functionalityMapper);

        assertThat(manager).isInstanceOf(DefaultFunctionalityManager.class);
    }

    @Test
    @DisplayName("auditHandlerChain cria uma cadeia vazia")
    void auditHandlerChain() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        assertThat(chain.getHandlers()).isEmpty();
    }

    @Test
    @DisplayName("handlers LGPD de escrita e leitura se registram na cadeia")
    void lgpdAuditHandlers() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        LgpdAuditSaveHandler saveHandler = configuration.lgpdAuditSaveHandler(
            lgpdAuditService, chain);
        LgpdAuditReadHandler readHandler = configuration.lgpdAuditReadHandler(
            lgpdAuditService, lgpdReadAuditService, chain);

        assertThat(chain.getHandlers()).containsExactly(saveHandler, readHandler);
    }

    @Test
    @DisplayName("logOperationSaveHandler se registra na cadeia")
    void logOperationSaveHandler() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        LogOperationSaveHandler handler = configuration.logOperationSaveHandler(logOperationService, chain);

        assertThat(chain.getHandlers()).containsExactly(handler);
    }

    @Test
    @DisplayName("logOperationDeleteHandler se registra na cadeia")
    void logOperationDeleteHandler() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        LogOperationDeleteHandler handler = configuration.logOperationDeleteHandler(logOperationService, chain);

        assertThat(chain.getHandlers()).containsExactly(handler);
    }

    @Test
    @DisplayName("logOperationReadHandler se registra na cadeia")
    void logOperationReadHandler() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        LogOperationReadHandler handler = configuration.logOperationReadHandler(logOperationService, chain);

        assertThat(chain.getHandlers()).containsExactly(handler);
    }

    @Test
    @DisplayName("logOperationListHandler se registra na cadeia")
    void logOperationListHandler() {
        AuditHandlerChain chain = configuration.auditHandlerChain();

        LogOperationListHandler handler = configuration.logOperationListHandler(logOperationService, chain);

        assertThat(chain.getHandlers()).containsExactly(handler);
    }

    @Test
    @DisplayName("contextBuilder resolve os detalhes do usuário pelo consumidor configurado")
    void contextBuilder() {
        ContextBuilder<TestDTO> builder = configuration.contextBuilder();

        AuditContext<TestDTO> context = builder
            .oldValue(null)
            .newValue(new TestDTO())
            .entityType("Teste")
            .entityId(1L)
            .operation((OperationType) () -> "INSERT")
            .build();

        assertThat(context.getUserDetails())
            .containsEntry(UserDetailsKeys.USER_CODE_PARAMETER, "COD")
            .containsEntry(UserDetailsKeys.USER_NAME_PARAMETER, "Nome");
        assertThat(context.getUserCode()).isEqualTo("COD");
        assertThat(context.getUserName()).isEqualTo("Nome");
    }

    @Test
    @DisplayName("contextBuilder sem consumidor: userName/userCode nulos")
    void contextBuilderSemConsumidor() {
        CoreSecurityServiceConfiguration semConsumidor =
            new CoreSecurityServiceConfiguration(securityConfigurationProvider) {
                @Override
                protected UserDetailsConsumer userDetailsConsumer() {
                    return null;
                }
            };
        org.springframework.security.core.context.SecurityContextHolder.clearContext();

        AuditContext<TestDTO> context = semConsumidor.contextBuilder()
            .oldValue(null)
            .newValue(new TestDTO())
            .entityType("Teste")
            .entityId(1L)
            .operation((OperationType) () -> "INSERT")
            .build();

        assertThat(context.getUserCode()).isNull();
        assertThat(context.getUserName()).isNull();
    }

    @Test
    @DisplayName("A configuração é abstrata mas instanciável por subclasse")
    void instanciaPorSubclasse() {
        assertThat(configuration).isNotNull();
        assertThat(mock(AuditHandlerChain.class)).isNotNull();
    }
}
