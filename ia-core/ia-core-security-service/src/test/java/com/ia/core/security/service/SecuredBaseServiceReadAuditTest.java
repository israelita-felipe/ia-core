package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.AuditHandler;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.lgpd.LgpdReadAuditProperties;
import com.ia.core.security.service.lgpd.LgpdReadAuditSupport;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes dos hooks de auditoria de leitura em {@link FindSecuredBaseService} e
 * {@link ListSecuredBaseService} (T-020/T-021/T-023): DTO anotado audita, DTO
 * não anotado não audita, resultado preservado e chamadas aninhadas geram um
 * único registro.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Serviços seguros (auditoria de leitura)")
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
    private LgpdAuditHandler lgpdAuditHandler;

    private final ContextBuilder contextBuilder = new DefaultContextBuilder();

    private LgpdReadAuditProperties properties;
    private LgpdReadAuditSupport support;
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
        lenient().when(config.getLgpdAuditHandler()).thenReturn(lgpdAuditHandler);
        lenient().when(config.getValidators()).thenReturn(List.of());

        lenient().when(configSemAnotacao.getRepository()).thenReturn(repository);
        lenient().when(configSemAnotacao.getMapper()).thenReturn(mapperSemAnotacao);
        lenient().when(configSemAnotacao.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(configSemAnotacao.getTranslator()).thenReturn(translator);
        lenient().when(configSemAnotacao.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(configSemAnotacao.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(configSemAnotacao.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(configSemAnotacao.getValidators()).thenReturn(List.of());

        properties = new LgpdReadAuditProperties();
        support = new LgpdReadAuditSupport(properties);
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

    @Test
    @DisplayName("find de DTO anotado audita READ ITEM e mantém o retorno")
    void findAnotadoAudita() {
        TestDTO dto = new TestDTO();
        dto.setId(99L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(99L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);
        AuditHandlerChain chain = org.mockito.Mockito.mock(AuditHandlerChain.class);
        when(config.getAuditHandlerChain()).thenReturn(chain);

        TestDTO result = service.find(99L);

        assertThat(result).isSameAs(dto);
        // 1 execução da chain para LGPD (readScope ITEM)
        verify(chain, times(1)).execute(any());
        ArgumentCaptor<AuditContext> captor = ArgumentCaptor.forClass(AuditContext.class);
        verify(chain).execute(captor.capture());
        AuditContext lgpdCtx = captor.getValue();
        assertThat(lgpdCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.ITEM);
        assertThat(lgpdCtx.getDataAffected()).isEqualTo("id=99");
        assertThat(lgpdCtx.getAffectedIds()).containsExactly(99L);
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TestableCrudSecuredService#find");
        // 1 chamada a LogOperationService.logRead() para a trilha técnica de leitura
        verify(logOperationService, times(1)).logRead(org.mockito.ArgumentMatchers.any());
        ArgumentCaptor<AuditContext> logCaptor = ArgumentCaptor.forClass(AuditContext.class);
        verify(logOperationService).logRead(logCaptor.capture());
        AuditContext logOpCtx = logCaptor.getValue();
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getReadScope()).isNull();
        assertThat(logOpCtx.getNewValue()).isSameAs(dto);
    }

    @Test
    @DisplayName("find de DTO não anotado não audita")
    void findNaoAnotadoNaoAudita() {
        SemAnotacaoDTO dto = new SemAnotacaoDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(serviceSemAnotacao), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapperSemAnotacao.toDTO(any(TestEntity.class))).thenReturn(dto);
        AuditHandlerChain chain = org.mockito.Mockito.mock(AuditHandlerChain.class);
        when(configSemAnotacao.getAuditHandlerChain()).thenReturn(chain);

        assertThat(serviceSemAnotacao.find(1L)).isSameAs(dto);
        // LGPD não audita DTO não anotado: chain nunca executada
        verify(chain, never()).execute(any());
        // Mas a trilha técnica LogOperation ainda grava a leitura READ
        verify(logOperationService, times(1)).logRead(org.mockito.ArgumentMatchers.any());
        ArgumentCaptor<AuditContext> captor = ArgumentCaptor.forClass(AuditContext.class);
        verify(logOperationService).logRead(captor.capture());
        AuditContext context = captor.getValue();
        assertThat(context.getReadScope()).isNull();
        assertThat(context.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(context.getNewValue()).isSameAs(dto);
    }

    @Test
    @DisplayName("find sem resultado não audita")
    void findSemResultadoNaoAudita() {
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class))).thenReturn(new PageImpl<>(List.of()));

        assertThat(service.find(1L)).isNull();
    }

    @Test
    @DisplayName("findAll audita READ LIST e retorna a mesma página")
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
        AuditHandlerChain chain = org.mockito.Mockito.mock(AuditHandlerChain.class);
        when(config.getAuditHandlerChain()).thenReturn(chain);

        var page = service.findAll(SearchRequestDTO.builder().build());

        assertThat(page.getContent()).containsExactly(dto1, dto2);
        // 1 execução da chain para LGPD (readScope LIST)
        verify(chain, times(1)).execute(any());
        ArgumentCaptor<AuditContext> captor = ArgumentCaptor.forClass(AuditContext.class);
        verify(chain).execute(captor.capture());
        AuditContext lgpdCtx = captor.getValue();
        assertThat(lgpdCtx.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        assertThat(lgpdCtx.getAffectedIds()).containsExactly(1L, 2L);
        assertThat(lgpdCtx.getDataAffected()).isEqualTo("ids=[1,2] total=2");
        assertThat(lgpdCtx.getExecutionContext()).isEqualTo("TestableCrudSecuredService#findAll");
        // 1 chamada a LogOperationService.logRead() para a trilha técnica de leitura
        verify(logOperationService, times(1)).logRead(org.mockito.ArgumentMatchers.any());
        ArgumentCaptor<AuditContext> logCaptor = ArgumentCaptor.forClass(AuditContext.class);
        verify(logOperationService).logRead(logCaptor.capture());
        AuditContext logOpCtx = logCaptor.getValue();
        assertThat(logOpCtx.getOperationType().value()).isEqualTo(OperationType.READ);
        assertThat(logOpCtx.getReadScope()).isNull();
    }

    @Test
    @DisplayName("Chamada aninhada de serviço seguro gera um único registro")
    void chamadaAninhadaGeraUmRegistro() {
        TestDTO dto = new TestDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);

        AuditHandlerChain chain = new AuditHandlerChain();
        List<AuditContext<?>> auditados = new ArrayList<>();
        chain.addHandler(new AuditHandler() {
            @Override
            public <D extends Serializable> boolean handle(AuditContext<D> context) {
                auditados.add(context);
                // Leitura aninhada durante a auditoria da leitura externa
                service.find(1L);
                return true;
            }
        });
        when(config.getAuditHandlerChain()).thenReturn(chain);

        service.findAll(SearchRequestDTO.builder().build());

        // 1 execução para LGPD (LIST) da chamada externa.
        // LogOperation usa logOperationService.log() diretamente (não a chain).
        // Chamada aninhada bloqueada por ReadAuditScope (depth > 1).
        assertThat(auditados).hasSize(1);
        assertThat(auditados.get(0).getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
    }

    @Test
    @DisplayName("enabled=false desabilita apenas a auditoria LGPD, não a trilha técnica")
    void desabilitadoNaoAudita() {
        properties.setEnabled(false);
        TestDTO dto = new TestDTO();
        dto.setId(1L);
        when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new PageImpl<>(List.of(entityComId(1L))));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(dto);
        AuditHandlerChain chain = org.mockito.Mockito.mock(AuditHandlerChain.class);
        when(config.getAuditHandlerChain()).thenReturn(chain);

        assertThat(service.findAll(SearchRequestDTO.builder().build()).getContent())
            .containsExactly(dto);
        // enabled=false desabilita apenas a auditoria de conformidade LGPD;
        // a trilha técnica LogOperation continua gravando a leitura READ.
        verify(chain, never()).execute(any());
        verify(logOperationService, times(1)).logRead(org.mockito.ArgumentMatchers.any());
    }
}
