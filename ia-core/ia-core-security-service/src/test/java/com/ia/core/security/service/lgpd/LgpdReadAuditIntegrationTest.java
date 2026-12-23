package com.ia.core.security.service.lgpd;

import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.CrudSecuredBaseService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.mapstruct.factory.Mappers;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Teste de integração da auditoria de acesso de leitura (T-040..T-043): hooks
 * reais em {@link com.ia.core.security.service.FindSecuredBaseService} e
 * {@link com.ia.core.security.service.ListSecuredBaseService}, cadeia de
 * handlers real e banco H2, provando as linhas {@code LgpdAuditAccess} READ, a
 * ausência para DTO não anotado, os modos de falha e o commit fora da transação
 * somente leitura da consulta.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@SpringBootTest(classes = LgpdReadAuditIntegrationTest.TestConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:readaudit;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;INIT=CREATE SCHEMA IF NOT EXISTS SECURITY",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.jakarta.persistence.schema-generation.create-database-schemas=true",
    "spring.jpa.properties.hibernate.hbm2ddl.create_schemas=true"
})
@DisplayName("Auditoria de leitura LGPD (integração)")
class LgpdReadAuditIntegrationTest {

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
        "com.ia.core.security.service.lgpd"
    })
    static class TestConfig {

        @Bean
        AuditHandlerChain auditHandlerChain() {
            return new AuditHandlerChain();
        }

        @Bean
        LogOperationService logOperationService() {
            // READ não usa a trilha técnica; o mock prova a não-interação.
            return mock(LogOperationService.class);
        }

        @Bean
        LogOperationHandler logOperationHandler(LogOperationService service,
                                                AuditHandlerChain chain) {
            return new LogOperationHandler(service, chain);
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
        LgpdReadAuditProperties lgpdReadAuditProperties() {
            return new LgpdReadAuditProperties();
        }

        @Bean
        LgpdReadAuditSupport lgpdReadAuditSupport(LgpdReadAuditProperties properties) {
            return new LgpdReadAuditSupport(properties);
        }

        @Bean
        LgpdReadAuditService lgpdReadAuditService(LgpdAuditService lgpdAuditService) {
            return new LgpdReadAuditService(lgpdAuditService);
        }

        @Bean
        LgpdAuditHandler lgpdAuditHandler(LgpdAuditService lgpdAuditService,
                                          LgpdReadAuditService lgpdReadAuditService,
                                          AuditHandlerChain chain) {
            return new LgpdAuditHandler(lgpdAuditService, lgpdReadAuditService, chain);
        }

        @Bean
        CoreAuthorizationManager authorizationManager() {
            CoreAuthorizationManager manager = mock(CoreAuthorizationManager.class);
            when(manager.canRead(any(), any())).thenReturn(true);
            return manager;
        }

        @Bean
        DefaultContextBuilder contextBuilder() {
            DefaultContextBuilder builder = new DefaultContextBuilder();
            builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
                map.put(userCodeLabel, "COD-IT");
                map.put(userNameLabel, "Usuário IT");
            });
            return builder;
        }

        @Bean
        SearchRequestMapper searchRequestMapper() {
            return new SearchRequestMapper() {
                @Override
                public SearchRequest toModel(SearchRequestDTO dto) {
                    if (dto == null) {
                        return null;
                    }
                    List<com.ia.core.model.filter.FilterRequest> filters = new java.util.ArrayList<>();
                    for (com.ia.core.service.dto.filter.FilterRequestDTO filter : dto.getFilters()) {
                        filters.add(com.ia.core.model.filter.FilterRequest.builder()
                            .key(filter.getKey())
                            .operator(Operator.valueOf(filter.getOperator().name()))
                            .fieldType(filter.getFieldType())
                            .value(filter.getValue())
                            .negate(filter.isNegate())
                            .build());
                    }
                    return SearchRequest.builder()
                        .filters(filters)
                        .page(dto.getPage())
                        .size(dto.getSize())
                        .disjunction(dto.isDisjunction())
                        .build();
                }

                @Override
                public SearchRequestDTO toDTO(SearchRequest model) {
                    return null;
                }
            };
        }

        @Bean
        ReadAuditTestService readAuditTestService(ReadAuditTestRepository repository,
                                                  CoreAuthorizationManager authorizationManager,
                                                  LogOperationService logOperationService,
                                                  LgpdAuditHandler lgpdAuditHandler,
                                                  AuditHandlerChain chain,
                                                  DefaultContextBuilder contextBuilder,
                                                  SearchRequestMapper searchRequestMapper,
                                                  LgpdReadAuditSupport support) {
            var config = new CrudSecuredBaseService.CrudSecuredBaseServiceConfig
                <ReadAuditTestEntity, ReadAuditTestDTO>(
                repository,
                new ReadAuditTestMapper(),
                searchRequestMapper,
                mock(Translator.class),
                authorizationManager,
                logOperationService,
                lgpdAuditHandler,
                chain,
                contextBuilder,
                List.of(),
                null);
            ReadAuditTestService service = new ReadAuditTestService(config);
            service.setLgpdReadAuditSupport(support);
            return service;
        }

        @Bean
        SemAnotacaoTestService semAnotacaoTestService(ReadAuditTestRepository repository,
                                                      CoreAuthorizationManager authorizationManager,
                                                      LogOperationService logOperationService,
                                                      LgpdAuditHandler lgpdAuditHandler,
                                                      AuditHandlerChain chain,
                                                      DefaultContextBuilder contextBuilder,
                                                      SearchRequestMapper searchRequestMapper,
                                                      LgpdReadAuditSupport support) {
            var config = new CrudSecuredBaseService.CrudSecuredBaseServiceConfig
                <ReadAuditTestEntity, SemAnotacaoTestDTO>(
                repository,
                new SemAnotacaoTestMapper(),
                searchRequestMapper,
                mock(Translator.class),
                authorizationManager,
                logOperationService,
                lgpdAuditHandler,
                chain,
                contextBuilder,
                List.of(),
                null);
            SemAnotacaoTestService service = new SemAnotacaoTestService(config);
            service.setLgpdReadAuditSupport(support);
            return service;
        }
    }

    /**
     * DTO anotado com LGPD usado nas leituras auditadas.
     */
    static class ReadAuditTestDTO extends AbstractBaseEntityDTO<ReadAuditTestEntity> {
        private static final long serialVersionUID = 1L;

        @LgpdPersonalData(description = "Nome")
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String nome;

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        @Override
        public ReadAuditTestDTO cloneObject() {
            return this;
        }
    }

    /**
     * DTO sem anotações LGPD: não gera registro.
     */
    static class SemAnotacaoTestDTO extends AbstractBaseEntityDTO<ReadAuditTestEntity> {
        private static final long serialVersionUID = 1L;

        @Override
        public SemAnotacaoTestDTO cloneObject() {
            return this;
        }
    }

    static class ReadAuditTestMapper implements Mapper<ReadAuditTestEntity, ReadAuditTestDTO> {
        @Override
        public ReadAuditTestDTO toDTO(ReadAuditTestEntity entity) {
            if (entity == null) {
                return null;
            }
            ReadAuditTestDTO dto = new ReadAuditTestDTO();
            dto.setId(entity.getId());
            dto.setNome(entity.getNome());
            return dto;
        }

        @Override
        public ReadAuditTestEntity toModel(ReadAuditTestDTO dto) {
            if (dto == null) {
                return null;
            }
            ReadAuditTestEntity entity = new ReadAuditTestEntity();
            entity.setId(dto.getId());
            entity.setNome(dto.getNome());
            return entity;
        }
    }

    static class SemAnotacaoTestMapper implements Mapper<ReadAuditTestEntity, SemAnotacaoTestDTO> {
        @Override
        public SemAnotacaoTestDTO toDTO(ReadAuditTestEntity entity) {
            if (entity == null) {
                return null;
            }
            SemAnotacaoTestDTO dto = new SemAnotacaoTestDTO();
            dto.setId(entity.getId());
            return dto;
        }

        @Override
        public ReadAuditTestEntity toModel(SemAnotacaoTestDTO dto) {
            return dto == null ? null : new ReadAuditTestEntity();
        }
    }

    static class ReadAuditTestService extends CrudSecuredBaseService<ReadAuditTestEntity, ReadAuditTestDTO> {
        ReadAuditTestService(CrudSecuredBaseServiceConfig<ReadAuditTestEntity, ReadAuditTestDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "READ_AUDIT_TESTE";
        }
    }

    static class SemAnotacaoTestService extends CrudSecuredBaseService<ReadAuditTestEntity, SemAnotacaoTestDTO> {
        SemAnotacaoTestService(CrudSecuredBaseServiceConfig<ReadAuditTestEntity, SemAnotacaoTestDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "SEM_ANOTACAO_TESTE";
        }
    }

    /**
     * Handler que falha antes do handler LGPD, para exercitar os modos de falha
     * sem gravar registro.
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    static class FalhaHandler implements AuditHandler {
        @Override
        public <D extends Serializable> boolean handle(AuditContext<D> context) {
            throw new IllegalStateException("falha simulada na auditoria");
        }
    }

    @Autowired
    private ReadAuditTestService service;

    @Autowired
    private SemAnotacaoTestService semAnotacaoService;

    @Autowired
    private ReadAuditTestRepository readAuditTestRepository;

    @Autowired
    private LgpdAuditAccessRepository lgpdAuditAccessRepository;

    @Autowired
    private AuditHandlerChain chain;

    @Autowired
    private LgpdReadAuditProperties properties;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void limpar() {
        lgpdAuditAccessRepository.deleteAll();
        readAuditTestRepository.deleteAll();
    }

    @AfterEach
    void restaurar() {
        properties.setEnabled(true);
        properties.setFailureMode(LgpdReadAuditProperties.FailureMode.LOG);
    }

    private Long criarEntidade(String nome) {
        ReadAuditTestEntity entity = new ReadAuditTestEntity();
        entity.setNome(nome);
        return readAuditTestRepository.save(entity).getId();
    }

    private List<LgpdAuditAccess> registrosRead() {
        return lgpdAuditAccessRepository.findAll().stream()
            .filter(registro -> registro.getOperacao() == LgpdAuditAccess.OperationType.READ)
            .toList();
    }

    @Test
    @DisplayName("T-040: findAll grava READ com userId, dataAffected, executionContext e timestamp")
    void findAllGravaRegistroRead() {
        criarEntidade("Maria");
        criarEntidade("João");

        Page<ReadAuditTestDTO> page = service.findAll(SearchRequestDTO.builder().build());

        assertThat(page.getContent()).hasSize(2);
        List<LgpdAuditAccess> registros = registrosRead();
        assertThat(registros).hasSize(1);
        LgpdAuditAccess registro = registros.getFirst();
        assertThat(registro.getUserId()).isEqualTo("COD-IT");
        assertThat(registro.getOperacao()).isEqualTo(LgpdAuditAccess.OperationType.READ);
        assertThat(registro.getDataAffected()).startsWith("ids=[").contains("total=2");
        assertThat(registro.getExecutionContext()).endsWith("#findAll");
        assertThat(registro.getOperationTimestamp()).isNotNull();
        // READ não grava trilha técnica (D-03)
        assertThat(registro.getLogOperationId()).isNull();
    }

    @Test
    @DisplayName("T-040: find grava READ com dataAffected id=Y")
    void findGravaRegistroRead() {
        Long id = criarEntidade("Maria");

        ReadAuditTestDTO dto = service.find(id);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        List<LgpdAuditAccess> registros = registrosRead();
        assertThat(registros).hasSize(1);
        assertThat(registros.getFirst().getDataAffected()).isEqualTo("id=" + id);
        assertThat(registros.getFirst().getExecutionContext()).endsWith("#find");
        assertThat(registros.getFirst().getUserId()).isEqualTo("COD-IT");
    }

    @Test
    @DisplayName("T-041: DTO não anotado não gera linha LGPD")
    void dtoNaoAnotadoNaoGeraLinha() {
        criarEntidade("Maria");

        semAnotacaoService.findAll(SearchRequestDTO.builder().build());

        assertThat(lgpdAuditAccessRepository.count()).isZero();
    }

    @Test
    @DisplayName("T-042: failure-mode LOG não interrompe a leitura")
    void failureModeLogNaoInterrompe() {
        criarEntidade("Maria");
        FalhaHandler falha = new FalhaHandler();
        chain.addHandler(falha);
        try {
            Page<ReadAuditTestDTO> page = service.findAll(SearchRequestDTO.builder().build());

            assertThat(page.getContent()).hasSize(1);
        } finally {
            chain.removeHandler(falha);
        }
        assertThat(lgpdAuditAccessRepository.count()).isZero();
    }

    @Test
    @DisplayName("T-042: failure-mode FAIL propaga a exceção")
    void failureModeFailPropaga() {
        criarEntidade("Maria");
        properties.setFailureMode(LgpdReadAuditProperties.FailureMode.FAIL);
        FalhaHandler falha = new FalhaHandler();
        chain.addHandler(falha);
        try {
            assertThatThrownBy(() -> service.findAll(SearchRequestDTO.builder().build()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("falha simulada");
        } finally {
            chain.removeHandler(falha);
        }
    }

    @Test
    @DisplayName("T-042: enabled=false não gera registro")
    void desabilitadoNaoGeraRegistro() {
        criarEntidade("Maria");
        properties.setEnabled(false);

        Page<ReadAuditTestDTO> page = service.findAll(SearchRequestDTO.builder().build());

        assertThat(page.getContent()).hasSize(1);
        assertThat(lgpdAuditAccessRepository.count()).isZero();
    }

    @Test
    @DisplayName("T-043: READ é commitado mesmo com a consulta em transação somente leitura que sofre rollback")
    void registroReadCommitadoForaDaTransacaoReadOnly() {
        criarEntidade("Maria");
        TransactionTemplate readOnly = new TransactionTemplate(transactionManager);
        readOnly.setReadOnly(true);
        AtomicReference<Page<ReadAuditTestDTO>> pageRef = new AtomicReference<>();

        readOnly.execute(status -> {
            pageRef.set(service.findAll(SearchRequestDTO.builder().build()));
            // A transação externa de leitura é desfeita...
            status.setRollbackOnly();
            return null;
        });

        assertThat(pageRef.get().getContent()).hasSize(1);
        // ...mas o registro de auditoria foi commitado em REQUIRES_NEW.
        assertThat(lgpdAuditAccessRepository.count()).isEqualTo(1);
        assertThat(lgpdAuditAccessRepository.findAll().getFirst().getOperacao())
            .isEqualTo(LgpdAuditAccess.OperationType.READ);
    }
}
