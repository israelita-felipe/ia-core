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
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.LgpdAuditService;
import com.ia.core.security.service.lgpd.LgpdReadAuditProperties;
import com.ia.core.security.service.lgpd.LgpdReadAuditSupport;
import com.ia.core.security.service.lgpd.LogOperationListHandler;
import com.ia.core.security.service.lgpd.LogOperationReadHandler;
import com.ia.core.security.service.lgpd.ReadAuditScope;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.AfterEach;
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
 * {@link ListSecuredBaseService} (T-020/T-021/T-023): DTO anotado audita, DTO
 * n\u00e3o anotado n\u00e3o audita, resultado preservado e chamadas aninhadas geram
 * um \u00fanico registro.
 * <p>
 * As leituras atravessam a {@link AuditHandlerChain} (via
 * {@link LogOperationReadHandler}/{@link LogOperationListHandler} para a trilha
 * t\u00e9cnica LogOperation e via {@link LgpdAuditHandler} para a auditoria LGPD).
 * Cada leitura resulta em duas execu\u00e7\u00f5es da chain: uma com contexto LGPD
 * (newValue null) e outra com contexto LogOperation (newValue preenchido).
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

    private LgpdReadAuditProperties properties;
    private LgpdReadAuditSupport support;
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

        properties = new LgpdReadAuditProperties();
        support = new LgpdReadAuditSupport(properties);

        // Cadeia real com os handlers divididos por opera\u00e7\u00e3o + LGPD.
        chain = org.mockito.Mockito.spy(new AuditHandlerChain());
        new LogOperationReadHandler(logOperationService, chain);
        new LogOperationListHandler(logOperationService, chain);
        new LgpdAuditHandler(lgpdAuditService, null, chain);

        lenient().when(config.getAuditHandlerChain()).thenReturn(chain);
        lenient().when(configSemAnotacao.getAuditHandlerChain()).thenReturn(chain);

        service = new TestableCrudSecuredService(config);
        service.setLgpdReadAuditSupport(support);
        serviceSemAnotacao = new SemAnotacaoSecuredService(configSemAnotacao);
        serviceSemAnotacao.setLgpdReadAuditSupport(support);
    }

    @AfterEach
    void tearDown() {
        ReadAuditScope.clear();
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
    @DisplayName("find de DTO anotado audita READ ITEM e mant\u00e9m o retorno")
    void findAnotadoAudita() {
        TestDTO dto = new TestDTO();
        dto.setId(99L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(99L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);
        when(lgpdAuditService.log(any(AuditContext.class))).thenReturn(null);

        TestDTO result = service.find(99L);

        assertThat(result).isSameAs(dto);
        // 2 execu\u00e7\u00f5es da chain: LGPD (newValue null) + LogOperation (newValue preenchido)
        List<AuditContext> contexts = captureChainContexts(2);

        // Primeira execu\u00e7\u00e3o: LGPD (newValue null, readScope ITEM)
        AuditContext lgpdCtx = contexts.get(0);
        assertThat(lgpdCtx.getNewValue()).isNull();
        assertThat(lgpdCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.ITEM);
        assertThat(lgpdCtx.getDataAffected()).isEqualTo("id=99");
        assertThat(lgpdCtx.getAffectedIds()).containsExactly(99L);
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TestableCrudSecuredService#find");

        // Segunda execu\u00e7\u00e3o: LogOperation (newValue preenchido, readScope ITEM)
        AuditContext logOpCtx = contexts.get(1);
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.ITEM);
        assertThat(logOpCtx.getNewValue()).isSameAs(dto);

        // 1 chamada a LogOperationService.logRead() atrav\u00e9s do LogOperationReadHandler
        verify(logOperationService, times(1)).logRead(any());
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
        // Apenas 1 execu\u00e7\u00e3o da chain (LogOperation; LGPD pula DTO n\u00e3o anotado)
        List<AuditContext> contexts = captureChainContexts(1);
        AuditContext context = contexts.get(0);
        assertThat(context.getNewValue()).isSameAs(dto);
        assertThat(context.getReadScope()).isEqualTo(AuditContext.ReadScope.ITEM);
        assertThat(context.getOperationType().value()).isEqualTo(OperationType.READ);

        // 1 chamada a LogOperationService.logRead() atrav\u00e9s do LogOperationReadHandler
        verify(logOperationService, times(1)).logRead(any());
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
    @DisplayName("findAll audita READ LIST e retorna a mesma p\u00e1gina")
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
        when(lgpdAuditService.log(any(AuditContext.class))).thenReturn(null);

        var page = service.findAll(SearchRequestDTO.builder().build());

        assertThat(page.getContent()).containsExactly(dto1, dto2);
        // 2 execu\u00e7\u00f5es da chain: LGPD (newValue null) + LogOperation (newValue preenchido)
        List<AuditContext> contexts = captureChainContexts(2);

        // Primeira execu\u00e7\u00e3o: LGPD (readScope LIST)
        AuditContext lgpdCtx = contexts.get(0);
        assertThat(lgpdCtx.getNewValue()).isNull();
        assertThat(lgpdCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        assertThat(lgpdCtx.getAffectedIds()).containsExactly(1L, 2L);
        assertThat(lgpdCtx.getDataAffected()).isEqualTo("ids=[1,2] total=2");
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TestableCrudSecuredService#findAll");

        // Segunda execu\u00e7\u00e3o: LogOperation (readScope LIST)
        AuditContext logOpCtx = contexts.get(1);
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);

        // 1 chamada a LogOperationService.logRead() atrav\u00e9s do LogOperationListHandler
        verify(logOperationService, times(1)).logRead(any());
    }

    @Test
    @DisplayName("Chamada aninhada de servi\u00e7o seguro gera um \u00fanico registro")
    void chamadaAninhadaGeraUmRegistro() {
        TestDTO dto = new TestDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);
        when(lgpdAuditService.log(any(AuditContext.class))).thenReturn(null);

        service.findAll(SearchRequestDTO.builder().build());

        // Apenas a leitura externa audita (ReadAuditScope bloqueia a aninhada).
        // 2 execu\u00e7\u00f5es da chain para a chamada externa (LGPD + LogOperation).
        List<AuditContext> contexts = captureChainContexts(2);
        assertThat(contexts.get(0).getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        assertThat(contexts.get(1).getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        verify(logOperationService, times(1)).logRead(any());
    }

    @Test
    @DisplayName("enabled=false desabilita apenas a auditoria LGPD, n\u00e3o a trilha t\u00e9cnica")
    void desabilitadoNaoAudita() {
        properties.setEnabled(false);
        TestDTO dto = new TestDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);

        assertThat(service.findAll(SearchRequestDTO.builder().build()).getContent())
            .containsExactly(dto);
        // LGPD desabilitado: apenas 1 execu\u00e7\u00e3o da chain (LogOperation)
        List<AuditContext> contexts = captureChainContexts(1);
        AuditContext context = contexts.get(0);
        assertThat(context.getNewValue()).isNotNull();
        assertThat(context.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        // A trilha t\u00e9cnica LogOperation continua gravando a leitura READ atrav\u00e9s do handler
        verify(logOperationService, times(1)).logRead(any());
    }
}
