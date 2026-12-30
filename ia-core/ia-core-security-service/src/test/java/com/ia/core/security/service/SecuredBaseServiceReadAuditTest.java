package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditService;
import com.ia.core.security.service.lgpd.LgpdAuditReadHandler;
import com.ia.core.security.service.lgpd.LgpdAuditSaveHandler;
import com.ia.core.security.service.lgpd.LgpdReadAuditService;
import com.ia.core.security.service.lgpd.LogOperationListHandler;
import com.ia.core.security.service.lgpd.LogOperationReadHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes dos hooks de auditoria de leitura em {@link FindSecuredBaseService} e
 * {@link ListSecuredBaseService} (T-020/T-021/T-023): DTO anotado gera registro
 * LGPD e trilha LogOperation, DTO n\u00e3o anotado gera apenas trilha LogOperation,
 * e o resultado da leitura \u00e9 preservado.
 * <p>
 * As leituras atravessam a {@link AuditHandlerChain} (via
 * {@link LogOperationReadHandler}/{@link LogOperationListHandler} para a trilha
 * t\u00e9cnica LogOperation e via os handlers LGPD para a auditoria LGPD).
 * Cada leitura resulta em duas execu\u00e7\u00f5es da chain: uma com contexto LogOperation
 * (newValue preenchido) e outra com contexto LGPD (newValue null, entityType do DTO).
 *
 * @author Israel Ara\u00fajo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Servi\u00e7os seguros (auditoria de leitura)")
class SecuredBaseServiceReadAuditTest {

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, TestDTO> config;

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, SemAnotacaoDTO> configSemAnotacao;

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private Mapper<TestEntity, TestDTO> mapper;

    @Mock
    private Mapper<TestEntity, SemAnotacaoDTO> mapperSemAnotacao;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    @Mock
    private LgpdAuditService lgpdAuditService;

    private final ContextBuilder contextBuilder = new DefaultContextBuilder();

    private AuditHandlerChain chain;
    private TestableCrudSecuredService service;
    private SemAnotacaoSecuredService serviceSemAnotacao;

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }

    static class TestDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "Nome")
        private String nome;

        @Override
        public TestDTO cloneObject() {
            return this;
        }
    }

    static class SemAnotacaoDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;

        @Override
        public SemAnotacaoDTO cloneObject() {
            return this;
        }
    }

    static class TestableCrudSecuredService extends CrudSecuredBaseService<TestEntity, TestDTO> {
        TestableCrudSecuredService(CrudSecuredBaseServiceConfig<TestEntity, TestDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE";
        }
    }

    static class SemAnotacaoSecuredService extends CrudSecuredBaseService<TestEntity, SemAnotacaoDTO> {
        SemAnotacaoSecuredService(CrudSecuredBaseServiceConfig<TestEntity, SemAnotacaoDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE_SEM_ANOTACAO";
        }
    }

    @BeforeEach
    void setUp() {
        lenient().when(config.getRepository()).thenReturn(repository);
        lenient().when(config.getMapper()).thenReturn(mapper);
        lenient().when(config.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(config.getTranslator()).thenReturn(translator);
        lenient().when(config.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(config.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(config.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(config.getValidators()).thenReturn(List.of());

        lenient().when(configSemAnotacao.getRepository()).thenReturn(repository);
        lenient().when(configSemAnotacao.getMapper()).thenReturn(mapperSemAnotacao);
        lenient().when(configSemAnotacao.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(configSemAnotacao.getTranslator()).thenReturn(translator);
        lenient().when(configSemAnotacao.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(configSemAnotacao.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(configSemAnotacao.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(configSemAnotacao.getValidators()).thenReturn(List.of());

        // Cadeia real com os handlers divididos por opera\u00e7\u00e3o + LGPD.
        chain = org.mockito.Mockito.spy(new AuditHandlerChain());
        new LogOperationReadHandler(logOperationService, chain);
        new LogOperationListHandler(logOperationService, chain);
        new LgpdAuditSaveHandler(lgpdAuditService, chain);
        new LgpdAuditReadHandler(lgpdAuditService, new LgpdReadAuditService(lgpdAuditService), chain);

        lenient().when(config.getAuditHandlerChain()).thenReturn(chain);
        lenient().when(configSemAnotacao.getAuditHandlerChain()).thenReturn(chain);

        service = new TestableCrudSecuredService(config);
        serviceSemAnotacao = new SemAnotacaoSecuredService(configSemAnotacao);
    }

    private SearchRequest modelRequest() {
        return SearchRequest.builder().page(0).size(10).filters(List.of()).build();
    }

    private TestEntity entityComId(Long id) {
        TestEntity entity = new TestEntity();
        entity.setId(id);
        return entity;
    }

    private List<AuditContext> captureChainContexts(int expectedTimes) {
        ArgumentCaptor<AuditContext> captor = ArgumentCaptor.forClass(AuditContext.class);
        verify(chain, times(expectedTimes)).execute(captor.capture());
        return captor.getAllValues();
    }

    @Test
    @DisplayName("find de DTO anotado audita READ na trilha t\u00e9cnica e na LGPD e mant\u00e9m o retorno")
    void findAnotadoAudita() {
        TestDTO dto = new TestDTO();
        dto.setId(99L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(99L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);
        when(logOperationService.logRead(any())).thenReturn(LogOperationDTO.builder().id(42L).build());

        TestDTO result = service.find(99L);

        assertThat(result).isSameAs(dto);
        // 2 execu\u00e7\u00f5es da chain: LogOperation (newValue preenchido) + LGPD (newValue null)
        List<AuditContext> contexts = captureChainContexts(2);

        // Primeira execu\u00e7\u00e3o: LogOperation (newValue = DTO)
        AuditContext logOpCtx = contexts.get(0);
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getNewValue()).isSameAs(dto);
        assertThat(logOpCtx.getEntityType()).isEqualTo(TestDTO.class.getCanonicalName());
        assertThat(logOpCtx.getEntityId()).isEqualTo(99L);
        assertThat(logOpCtx.getExecutionContext()).isEqualTo("TESTE");
        assertThat(logOpCtx.getLogOperationId()).isEqualTo(42L);

        // Segunda execu\u00e7\u00e3o: LGPD (newValue null, entityType do DTO, logOperationId propagado)
        AuditContext lgpdCtx = contexts.get(1);
        assertThat(lgpdCtx.getNewValue()).isNull();
        assertThat(lgpdCtx.getEntityType()).isEqualTo(TestDTO.class.getCanonicalName());
        assertThat(lgpdCtx.getEntityId()).isEqualTo(99L);
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TESTE");
        assertThat(lgpdCtx.getLogOperationId()).isEqualTo(42L);

        // 1 chamada a LogOperationService.logRead() e 1 persist\u00eancia LGPD
        verify(logOperationService, times(1)).logRead(any());
        verify(lgpdAuditService, times(1)).log(any());
    }

    @Test
    @DisplayName("find de DTO n\u00e3o anotado n\u00e3o audita LGPD, mas grava trilha t\u00e9cnica")
    void findNaoAnotadoNaoAudita() {
        SemAnotacaoDTO dto = new SemAnotacaoDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(serviceSemAnotacao), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapperSemAnotacao.toDTO(any(TestEntity.class))).thenReturn(dto);

        assertThat(serviceSemAnotacao.find(1L)).isSameAs(dto);
        // 2 execu\u00e7\u00f5es da chain; a guarda LGPD retorna null para DTO n\u00e3o anotado
        List<AuditContext> contexts = captureChainContexts(2);
        AuditContext logOpContext = contexts.get(0);
        assertThat(logOpContext.getNewValue()).isSameAs(dto);
        assertThat(logOpContext.getOperationType().value()).isEqualTo(OperationType.READ);
        AuditContext lgpdContext = contexts.get(1);
        assertThat(lgpdContext.getNewValue()).isNull();

        // 1 chamada a LogOperationService.logRead() atrav\u00e9s do LogOperationReadHandler
        verify(logOperationService, times(1)).logRead(any());
        verifyNoInteractions(lgpdAuditService);
    }

    @Test
    @DisplayName("find sem resultado n\u00e3o audita")
    void findSemResultadoNaoAudita() {
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class))).thenReturn(new PageImpl<>(List.of()));

        assertThat(service.find(1L)).isNull();
        // Sem DTO: nem LGPD nem LogOperation audita
        verify(chain, times(0)).execute(any());
        verifyNoInteractions(logOperationService);
    }

    @Test
    @DisplayName("findAll audita READ na trilha t\u00e9cnica e na LGPD e retorna a mesma p\u00e1gina")
    void findAllAudita() {
        TestDTO dto1 = new TestDTO();
        dto1.setId(1L);
        TestDTO dto2 = new TestDTO();
        dto2.setId(2L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L), entityComId(2L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto1, dto2);
        when(logOperationService.logRead(any())).thenReturn(LogOperationDTO.builder().id(43L).build());

        var page = service.findAll(SearchRequestDTO.builder().build());

        assertThat(page.getContent()).containsExactly(dto1, dto2);
        // 2 execu\u00e7\u00f5es da chain: LogOperation (newValue = p\u00e1gina) + LGPD (newValue null)
        List<AuditContext> contexts = captureChainContexts(2);

        // Primeira execu\u00e7\u00e3o: LogOperation (newValue = p\u00e1gina)
        AuditContext logOpCtx = contexts.get(0);
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getNewValue()).isSameAs(page);
        assertThat(logOpCtx.getEntityType()).isEqualTo(TestDTO.class.getCanonicalName());
        assertThat(logOpCtx.getExecutionContext()).isEqualTo("TESTE");
        assertThat(logOpCtx.getLogOperationId()).isEqualTo(43L);

        // Segunda execu\u00e7\u00e3o: LGPD (newValue null, entityType do DTO, logOperationId propagado)
        AuditContext lgpdCtx = contexts.get(1);
        assertThat(lgpdCtx.getNewValue()).isNull();
        assertThat(lgpdCtx.getEntityType()).isEqualTo(TestDTO.class.getCanonicalName());
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TESTE");
        assertThat(lgpdCtx.getLogOperationId()).isEqualTo(43L);

        // 1 chamada a LogOperationService.logRead() e 1 persist\u00eancia LGPD
        verify(logOperationService, times(1)).logRead(any());
        verify(lgpdAuditService, times(1)).log(any());
    }
}
