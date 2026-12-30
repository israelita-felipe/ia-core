package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeType;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.privilege.PrivilegeMapper;
import com.ia.core.security.service.privilege.PrivilegeRepository;
import com.ia.core.security.service.privilege.PrivilegeService;
import com.ia.core.security.service.privilege.PrivilegeServiceConfig;
import com.ia.core.security.service.user.UserPrivilegeMapper;
import com.ia.core.security.service.log.adapter.LogOperationJpaRepositoryAdapter;
import com.ia.core.security.service.log.operation.LogOperationMapper;
import com.ia.core.security.service.log.operation.LogOperationRepository;
import com.ia.core.security.service.log.operation.LogOperationServiceConfig;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.BaseEntityDTO;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.security.model.functionality.OperationEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.mapstruct.factory.Mappers;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Teste de integração (R7): entidade modificada + {@link LogOperation} +
 * {@link LgpdAuditAccess} na MESMA transação/sessão, com handlers e
 * repositórios reais sobre H2 (perfil {@code test}, ver
 * {@code application-test.properties}).
 *
 * <p>Cenários:
 * <ul>
 *   <li>Sucesso: entidade, log genérico (com old/newValue e usuário do mapa de
 *       detalhes) e log LGPD correlacionado persistem juntos;</li>
 *   <li>Falha em handler posterior à escrita LGPD: rollback conjunto — nenhuma
 *       entidade sem log e nenhum log sem entidade.</li>
 * </ul>
 */
@SpringBootTest(classes = AuditChainRollbackIntegrationTest.TestConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:auditchain;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;INIT=CREATE SCHEMA IF NOT EXISTS SECURITY",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.jakarta.persistence.schema-generation.create-database-schemas=true",
    "spring.jpa.properties.hibernate.hbm2ddl.create_schemas=true"
})
class AuditChainRollbackIntegrationTest {

    @Configuration
    @ImportAutoConfiguration({
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        DataJpaRepositoriesAutoConfiguration.class,
        TransactionAutoConfiguration.class
    })
    @EntityScan(basePackages = {
        "com.ia.core.security.model",
        "com.ia.core.security.service.lgpd"
    })
    @EnableJpaRepositories(basePackages = {
        "com.ia.core.security.service.lgpd",
        "com.ia.core.security.service.log.operation",
        "com.ia.core.security.service.privilege"
    })
    static class TestConfig {

        @Bean
        AuditHandlerChain auditHandlerChain(LogOperationService service) {
            AuditHandlerChain chain = new AuditHandlerChain();
            new LogOperationSaveHandler(service, chain);
            new LogOperationDeleteHandler(service, chain);
            new LogOperationReadHandler(service, chain);
            new LogOperationListHandler(service, chain);
            return chain;
        }

        @Bean
        LogOperationRepositoryPort logOperationRepositoryPort(LogOperationRepository repository) {
            return new LogOperationJpaRepositoryAdapter(repository);
        }

        @Bean
        LogOperationService logOperationService(LogOperationRepository repository) {
            return new LogOperationService(new LogOperationServiceConfig(
                new com.ia.core.security.service.log.adapter.LogOperationJpaRepositoryAdapter(repository),
                Mappers.getMapper(LogOperationMapper.class),
                mock(SearchRequestMapper.class),
                mock(Translator.class),
                List.of()));
        }

        @Bean
        LgpdAuditService lgpdAuditService(LgpdAuditAccessRepository repository) {
            return new LgpdAuditService(new LgpdAuditServiceConfig(
                new com.ia.core.security.service.lgpd.adapter.LgpdAuditAccessJpaRepositoryAdapter(repository),
                Mappers.getMapper(LgpdAuditAccessMapper.class),
                mock(SearchRequestMapper.class),
                mock(Translator.class),
                List.of()));
        }

        @Bean
        LgpdAuditSaveHandler lgpdAuditSaveHandler(LgpdAuditService lgpdAuditService,
                                                  AuditHandlerChain chain) {
            return new LgpdAuditSaveHandler(lgpdAuditService, chain);
        }

        @Bean
        LgpdAuditReadHandler lgpdAuditReadHandler(LgpdAuditService lgpdAuditService,
                                                  LgpdReadAuditService lgpdReadAuditService,
                                                  AuditHandlerChain chain) {
            return new LgpdAuditReadHandler(lgpdAuditService, lgpdReadAuditService, chain);
        }

        @Bean
        LgpdReadAuditService lgpdReadAuditService(LgpdAuditService lgpdAuditService) {
            return new LgpdReadAuditService(lgpdAuditService);
        }

        @Bean
        CoreAuthorizationManager authorizationManager() {
            CoreAuthorizationManager manager = mock(CoreAuthorizationManager.class);
            when(manager.canCreate(any(), any())).thenReturn(true);
            when(manager.canUpdate(any(), any())).thenReturn(true);
            return manager;
        }

        @Bean
        PrivilegeService privilegeService(PrivilegeRepository repository,
                                          LogOperationService logOperationService,
                                          AuditHandlerChain chain,
                                          ContextBuilder contextBuilder,
                                          CoreAuthorizationManager authorizationManager) {
            return new PrivilegeService(new PrivilegeServiceConfig(
                new com.ia.core.security.service.privilege.adapter.PrivilegeJpaRepositoryAdapter(repository),
                Mappers.getMapper(PrivilegeMapper.class),
                mock(SearchRequestMapper.class),
                mock(Translator.class),
                authorizationManager,
                logOperationService,
                chain,
                contextBuilder,
                List.of(),
                null,
                mock(UserPrivilegeMapper.class),
                mock(com.ia.core.security.service.context.ContextRegistry.class)));
        }

        @Bean
        DefaultContextBuilder contextBuilder() {
            DefaultContextBuilder builder = new DefaultContextBuilder();
            // Mesmo contrato usado pelo CoreRestSecurityConfig (JWT): popula o
            // mapa de detalhes do AuditContext com código/nome do usuário.
            builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
                map.put(userCodeLabel, "COD-IT");
                map.put(userNameLabel, "Usuário IT");
            });
            return builder;
        }
    }

    static class TestEntityDTO implements BaseEntityDTO<Long> {
        @LgpdPersonalData
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String nome;
        private Long id;
        private Long version;

        @Override
        public Long getId() {
            return id;
        }

        @Override
        public Long getVersion() {
            return version;
        }

        @Override
        public void setVersion(Long version) {
            this.version = version;
        }

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @Order(0)
    static class FailingHandler implements AuditHandler {
        FailingHandler(AuditHandlerChain chain) {
            if (chain != null) {
                chain.addHandler(this);
            }
        }

        @Override
        public <D extends Serializable> boolean handle(AuditContext<D> context) {
            throw new IllegalStateException("falha simulada pós-escrita LGPD");
        }
    }

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private AuditHandlerChain chain;

    @Autowired
    private DefaultContextBuilder contextBuilder;

    @Autowired
    private LogOperationRepositoryPort logOperationRepositoryPort;

    @Autowired
    private LogOperationService logOperationService;

    @Autowired
    private LgpdAuditAccessRepository lgpdAuditAccessRepository;

    @Autowired
    private LgpdAuditService lgpdAuditService;

    @Autowired
    private PrivilegeService privilegeService;

    @Autowired
    private PrivilegeRepository privilegeRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate tx() {
        return new TransactionTemplate(transactionManager);
    }

    private long contarEntidades(String nome) {
        return tx().execute(status -> entityManager
            .createQuery("select count(e) from AuditRollbackTestEntity e where e.nome = :nome", Long.class)
            .setParameter("nome", nome)
            .getSingleResult());
    }

    @Test
    void transacaoComSucesso_devePersistirEntidadeLogELgpdCorrelacionados() {
        Long entityId = tx().execute(status -> {
            AuditRollbackTestEntity entity = new AuditRollbackTestEntity();
            entity.setNome("Maria");
            entityManager.persist(entity);
            entityManager.flush();
            return entity.getId();
        });

        long logsAntes = logOperationRepositoryPort.count();
        long lgpdAntes = lgpdAuditAccessRepository.count();

        tx().executeWithoutResult(status -> {
            AuditContext<TestEntityDTO> context = contextBuilder
                .oldValue(null)
                .newValue(new TestEntityDTO())
                .entityType("TestEntity")
                .entityId(entityId)
                .operation(OperationEnum.CREATE)
                .build();
            chain.execute(context);
        });

        // Os handlers de LogOperation gravam de verdade via LogOperationService até o banco
        assertThat(logOperationRepositoryPort.count()).isEqualTo(logsAntes + 1);
        LogOperation savedLog = logOperationRepositoryPort.findAll().stream()
            .max(Comparator.comparing(LogOperation::getId)).orElseThrow();
        assertThat(savedLog.getUserName()).isEqualTo("Usuário IT");
        assertThat(savedLog.getUserCode()).isEqualTo("COD-IT");
        assertThat(savedLog.getOperation()).isEqualTo(OperationEnum.CREATE);
        assertThat(savedLog.getType()).isEqualTo("TestEntity");
        assertThat(savedLog.getDateTimeOperation()).isNotNull();

        // O LgpdAuditSaveHandler grava de verdade via LgpdAuditService, correlacionado ao log genérico
        assertThat(lgpdAuditAccessRepository.count()).isEqualTo(lgpdAntes + 1);
        LgpdAuditAccess savedLgpd = lgpdAuditAccessRepository.findAll().stream()
            .max(Comparator.comparing(LgpdAuditAccess::getId)).orElseThrow();
        assertThat(savedLgpd.getLogOperationId()).isEqualTo(savedLog.getId());
        assertThat(savedLgpd.getUserId()).isEqualTo("COD-IT");
        assertThat(contarEntidades("Maria")).isEqualTo(1L);
    }

    @Test
    void saveSecured_devePersistirEntidadeELogOperationNoBanco() {
        long logsAntes = logOperationRepositoryPort.count();
        PrivilegeDTO dto = PrivilegeDTO.builder()
            .name("FUNCAO_AUDITADA_" + System.nanoTime())
            .type(PrivilegeType.SYSTEM)
            .build();

        // Serviço seguro real: abre a própria transação (@TransactionalWrite)
        privilegeService.save(dto);

        assertThat(privilegeRepository.existsByName(dto.getName())).isTrue();
        assertThat(logOperationRepositoryPort.count()).isEqualTo(logsAntes + 1);
        LogOperation savedLog = logOperationRepositoryPort.findAll().stream()
            .max(Comparator.comparing(LogOperation::getId)).orElseThrow();
        assertThat(savedLog.getType()).isEqualTo(PrivilegeDTO.class.getCanonicalName());
        assertThat(savedLog.getOperation()).isEqualTo(OperationEnum.CREATE);
        assertThat(savedLog.getUserName()).isNotNull();
        assertThat(savedLog.getUserCode()).isNotNull();
    }

    @Test
    void falhaAposEscritaLgpd_deveDesfazerEntidadeELogsConjuntamente() {
        long logsAntes = logOperationRepositoryPort.count();
        long lgpdAntes = lgpdAuditAccessRepository.count();

        assertThatThrownBy(() -> tx().executeWithoutResult(status -> {
            AuditRollbackTestEntity entity = new AuditRollbackTestEntity();
            entity.setNome("Rollback");
            entityManager.persist(entity);
            entityManager.flush();

            AuditHandlerChain failingChain = new AuditHandlerChain();
            new LogOperationSaveHandler(logOperationService, failingChain);
            new LogOperationDeleteHandler(logOperationService, failingChain);
            new LogOperationReadHandler(logOperationService, failingChain);
            new LogOperationListHandler(logOperationService, failingChain);
            new LgpdAuditSaveHandler(lgpdAuditService, failingChain);
            new LgpdAuditReadHandler(lgpdAuditService, new LgpdReadAuditService(lgpdAuditService), failingChain);
            new FailingHandler(failingChain);

            AuditContext<TestEntityDTO> context = contextBuilder
                .oldValue(null)
                .newValue(new TestEntityDTO())
                .entityType("TestEntity")
                .entityId(entity.getId())
                .operation(OperationEnum.CREATE)
                .build();
            failingChain.execute(context);
        })).isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("falha simulada");

        assertThat(contarEntidades("Rollback")).isZero();
        assertThat(logOperationRepositoryPort.count()).isEqualTo(logsAntes);
        assertThat(lgpdAuditAccessRepository.count()).isEqualTo(lgpdAntes);
    }
}
