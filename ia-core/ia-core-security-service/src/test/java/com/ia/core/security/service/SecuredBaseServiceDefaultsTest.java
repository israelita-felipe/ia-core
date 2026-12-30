package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos métodos default das interfaces seguras ({@link CrudSecuredService},
 * {@link SaveSecuredBaseService}, {@link FindSecuredBaseService},
 * {@link ListSecuredBaseService}, {@link CountSecuredBaseService},
 * {@link DeleteSecuredBaseService}) através de um serviço concreto de teste.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CrudSecuredBaseService (defaults)")
class SecuredBaseServiceDefaultsTest {

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, TestDTO> config;

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private Mapper<TestEntity, TestDTO> mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;


    @Mock
    private AuditHandlerChain auditHandlerChain;

    private final ContextBuilder contextBuilder = new com.ia.core.security.service.lgpd.DefaultContextBuilder();

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TestableCrudSecuredService service;

    static class TestEntity extends BaseEntity {
    }

    static class TestDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;

        @Override
        public TestDTO cloneObject() {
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

    private TestEntity entity;
    private TestDTO dto;

    @BeforeEach
    void setUp() {
        lenient().when(config.getRepository()).thenReturn(repository);
        lenient().when(config.getMapper()).thenReturn(mapper);
        lenient().when(config.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(config.getTranslator()).thenReturn(translator);
        lenient().when(config.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(config.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(config.getAuditHandlerChain()).thenReturn(auditHandlerChain);
        lenient().when(config.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(config.getValidators()).thenReturn(List.of());

        service = new TestableCrudSecuredService(config);

        entity = new TestEntity();
        entity.setId(1L);
        dto = new TestDTO();
        dto.setId(1L);
    }

    private SearchRequest modelRequest() {
        return SearchRequest.builder()
            .page(0)
            .size(10)
            .filters(List.of(
                FilterRequest.builder().key("id").operator(Operator.EQUAL).value(1L).build(),
                FilterRequest.builder().operator(Operator.EQUAL).build()))
            .build();
    }

    @Nested
    @DisplayName("find")
    class FindTests {

        @Test
        @DisplayName("Autorizado retorna o primeiro DTO encontrado e cria contexto")
        void find_autorizado() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));
            when(mapper.toDTO(entity)).thenReturn(dto);

            TestDTO result = service.find(1L);

            assertThat(result).isSameAs(dto);
            verify(authorizationManager).createContext(eq("TESTE"), any(SearchRequestDTO.class));
        }

        @Test
        @DisplayName("Não autorizado retorna null")
        void find_naoAutorizado() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(false);

            assertThat(service.find(1L)).isNull();
        }

        @Test
        @DisplayName("Sem resultado retorna null")
        void find_semResultado() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(new PageImpl<>(List.of()));

            assertThat(service.find(1L)).isNull();
        }

        @Test
        @DisplayName("Filtros nulos são preservados como null na requisição")
        void find_filtrosNulos() {
            SearchRequest semFiltros = mock(SearchRequest.class);
            when(semFiltros.getFilters()).thenReturn(null);
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(semFiltros);
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));
            when(mapper.toDTO(entity)).thenReturn(dto);

            assertThat(service.find(1L)).isSameAs(dto);
        }
    }

    @Nested
    @DisplayName("findAll/count")
    class ListCountTests {

        @Test
        @DisplayName("findAll cria contexto e pagina os DTOs")
        void findAll() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));
            when(mapper.toDTO(entity)).thenReturn(dto);

            var page = service.findAll(SearchRequestDTO.builder().build());

            assertThat(page.getContent()).containsExactly(dto);
            verify(authorizationManager, org.mockito.Mockito.atLeastOnce()).createContext(eq("TESTE"), any(SearchRequestDTO.class));
        }

        @Test
        @DisplayName("count cria contexto e conta os registros")
        void count() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.count(any(SearchRequest.class))).thenReturn(3);

            assertThat(service.count(SearchRequestDTO.builder().build())).isEqualTo(3);
            verify(authorizationManager, org.mockito.Mockito.atLeastOnce()).createContext(eq("TESTE"), any(SearchRequestDTO.class));
        }

        @Test
        @DisplayName("canList e canCount delegam ao authorization manager")
        void canListECanCount() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(true);

            assertThat(service.canList(SearchRequestDTO.builder().build())).isTrue();
            assertThat(service.canCount(SearchRequestDTO.builder().build())).isTrue();
        }

        @Test
        @DisplayName("canList e canCount retornam false quando não autorizado")
        void canListECanCount_naoAutorizado() {
            when(authorizationManager.canRead(eq(service), any(SearchRequestDTO.class))).thenReturn(false);

            assertThat(service.canList(SearchRequestDTO.builder().build())).isFalse();
            assertThat(service.canCount(SearchRequestDTO.builder().build())).isFalse();
        }

        @Test
        @DisplayName("auditList com page null não lança exceção")
        void auditList_pageNull() {
            service.auditList(null);
        }

        @Test
        @DisplayName("resolveAuditDtoClass com page null usa argumentos genéricos")
        void resolveAuditDtoClass_pageNull() {
            Class<?> clazz = service.resolveAuditDtoClass(null);
            assertThat(clazz).isEqualTo(TestDTO.class);
        }

        @Test
        @DisplayName("resolveAuditDtoClass com pagina vazia usa argumentos genéricos")
        void resolveAuditDtoClass_paginaVazia() {
            Page<TestDTO> emptyPage = new PageImpl<>(List.of());
            Class<?> clazz = service.resolveAuditDtoClass(emptyPage);
            assertThat(clazz).isEqualTo(TestDTO.class);
        }

        @Test
        @DisplayName("resolveAuditDtoClass com item null na pagina usa argumentos genericos")
        void resolveAuditDtoClass_itemNull() {
            java.util.List<TestDTO> content = new java.util.ArrayList<>();
            content.add(null);
            Page<TestDTO> pageWithNull = new PageImpl<>(content);
            Class<?> clazz = service.resolveAuditDtoClass(pageWithNull);
            assertThat(clazz).isEqualTo(TestDTO.class);
        }
    }

    @Nested
    @DisplayName("save")
    class SaveTests {

        @Test
        @DisplayName("Cria a entidade quando id é nulo e executa a cadeia de auditoria")
        void save_create() throws ServiceException {
            TestDTO novo = new TestDTO();
            TestEntity modelo = new TestEntity();

            when(authorizationManager.canCreate(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(mapper.toModel(any())).thenReturn(modelo);
            when(repository.save(modelo)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(dto);
            when(auditHandlerChain.execute(any())).thenReturn(true);

            TestDTO result = service.save(novo);

            assertThat(result).isSameAs(dto);
            org.mockito.ArgumentCaptor<AuditContext> captor = org.mockito.ArgumentCaptor.forClass(AuditContext.class);
            verify(auditHandlerChain).execute(captor.capture());
            assertThat(captor.getValue().getNewValue()).isSameAs(dto);
            assertThat(captor.getValue().getOldValue()).isNull();
        }

        @Test
        @DisplayName("Atualiza a entidade quando id existe, capturando o DTO anterior")
        void save_update() throws ServiceException {
            TestEntity modelo = new TestEntity();
            modelo.setId(1L);
            TestEntity anterior = new TestEntity();
            anterior.setId(1L);

            when(authorizationManager.canUpdate(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(mapper.toModel(dto)).thenReturn(modelo);
            when(repository.findById(1L)).thenReturn(Optional.of(anterior));
            when(mapper.toDTO(anterior)).thenReturn(dto);
            when(repository.save(modelo)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(dto);
            when(auditHandlerChain.execute(any())).thenReturn(true);

            assertThat(service.save(dto)).isSameAs(dto);
        }

        @Test
        @DisplayName("Atualização de entidade inexistente prossegue sem exceção (oldValue nulo)")
        void save_update_inexistente() throws ServiceException {
            TestEntity modelo = new TestEntity();
            modelo.setId(99L);
            TestDTO alterado = new TestDTO();
            alterado.setId(99L);

            when(authorizationManager.canUpdate(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            when(mapper.toModel(alterado)).thenReturn(modelo);
            when(repository.findById(99L)).thenReturn(Optional.empty());
            when(repository.save(modelo)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(dto);

            TestDTO result = service.save(alterado);

            assertThat(result).isSameAs(dto);
        }

        @Test
        @DisplayName("Sem autorização para criar retorna null")
        void save_semAutorizacaoCriar() throws ServiceException {
            TestDTO novo = new TestDTO();
            when(mapper.toModel(novo)).thenReturn(new TestEntity());
            when(authorizationManager.canCreate(eq(service), any(SearchRequestDTO.class))).thenReturn(false);

            assertThat(service.save(novo)).isNull();
        }

        @Test
        @DisplayName("Sem autorização para atualizar retorna null")
        void save_semAutorizacaoAtualizar() throws ServiceException {
            TestEntity modelo = new TestEntity();
            modelo.setId(1L);
            when(mapper.toModel(dto)).thenReturn(modelo);
            when(authorizationManager.canUpdate(eq(service), any(SearchRequestDTO.class))).thenReturn(false);

            assertThat(service.save(dto)).isNull();
        }

        @Test
        @DisplayName("Sem cadeia de auditoria o save não tenta auditar")
        void save_semCadeiaDeAuditoria() throws ServiceException {
            TestDTO novo = new TestDTO();
            TestEntity modelo = new TestEntity();
            when(config.getAuditHandlerChain()).thenReturn(null);
            when(authorizationManager.canCreate(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(mapper.toModel(any())).thenReturn(modelo);
            when(repository.save(modelo)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(dto);

            assertThat(service.save(novo)).isSameAs(dto);
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        @DisplayName("Remove pelo id encontrado e executa a cadeia de auditoria")
        void delete() throws ServiceException {
            when(authorizationManager.canDelete(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(mapper.toDTO(entity)).thenReturn(dto);
            when(auditHandlerChain.execute(any())).thenReturn(true);

            service.delete(1L);

            verify(repository).deleteById(1L);
            verify(auditHandlerChain).execute(any());
        }

        @Test
        @DisplayName("Sem autorização não remove")
        void delete_semAutorizacao() throws ServiceException {
            when(authorizationManager.canDelete(eq(service), any(SearchRequestDTO.class))).thenReturn(false);

            service.delete(1L);

            verify(repository, org.mockito.Mockito.never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("Entidade não encontrada não remove")
        void delete_entidadeNaoEncontrada() throws ServiceException {
            when(authorizationManager.canDelete(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());

            service.delete(1L);

            verify(repository, org.mockito.Mockito.never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("Falha na remoção é relançada como ServiceException")
        void delete_falha() {
            when(authorizationManager.canDelete(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(mapper.toDTO(entity)).thenReturn(dto);
            org.mockito.Mockito.doThrow(new IllegalStateException("falha"))
                .when(repository).deleteById(1L);

            assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ServiceException.class);
        }

        @Test
        @DisplayName("Sem cadeia de auditoria o delete não tenta auditar")
        void delete_semCadeiaDeAuditoria() throws ServiceException {
            when(config.getAuditHandlerChain()).thenReturn(null);
            when(authorizationManager.canDelete(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
            lenient().when(searchRequestMapper.toModel(any(SearchRequestDTO.class))).thenReturn(modelRequest());
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(mapper.toDTO(entity)).thenReturn(dto);

            service.delete(1L);

            verify(repository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("registryFunctionalities")
    class RegistryFunctionalitiesTests {

        @Test
        @DisplayName("Registra as funcionalidades de todas as capacidades do CRUD")
        void registryFunctionalities() {
            FunctionalityManager manager = mock(FunctionalityManager.class);
            Functionality functionality = mock(Functionality.class);
            when(manager.addFunctionality(any(HasFunctionality.class))).thenReturn(functionality);

            Set<Functionality> result = service.registryFunctionalities(manager);

            assertThat(result).containsExactly(functionality);
            verify(manager, org.mockito.Mockito.times(5)).addFunctionality(any(HasFunctionality.class));
        }
    }

    @Nested
    @DisplayName("configuração")
    class ConfigTests {

        @Test
        @DisplayName("DefaultCrudSecuredBaseServiceConfig expõe os componentes configurados")
        void defaultConfig() {
            var defaultConfig = new DefaultCrudSecuredBaseServiceConfig<>(
                repository, mapper, searchRequestMapper, translator, authorizationManager,
                logOperationService, auditHandlerChain, contextBuilder,
                List.of(), eventPublisher);

            assertThat(defaultConfig.getRepository()).isSameAs(repository);
            assertThat(defaultConfig.getMapper()).isSameAs(mapper);
            assertThat(defaultConfig.getSearchRequestMapper()).isSameAs(searchRequestMapper);
            assertThat(defaultConfig.getTranslator()).isSameAs(translator);
            assertThat(defaultConfig.getAuthorizationManager()).isSameAs(authorizationManager);
            assertThat(defaultConfig.getLogOperationService()).isSameAs(logOperationService);
            assertThat(defaultConfig.getAuditHandlerChain()).isSameAs(auditHandlerChain);
            assertThat(defaultConfig.getContextBuilder()).isSameAs(contextBuilder);
            assertThat(defaultConfig.getValidators()).isEmpty();
            assertThat(defaultConfig.getEventPublisher()).isSameAs(eventPublisher);
        }

        @Test
        @DisplayName("AbstractSecuredBaseServiceConfig rejeita authorization manager nulo")
        void configSemAuthorizationManager() {
            when(translator.getTranslation(anyString())).thenReturn("mensagem");

            assertThatThrownBy(() -> new AbstractSecuredBaseServiceConfig<>(
                repository, mapper, searchRequestMapper, translator, null,
                logOperationService, auditHandlerChain, contextBuilder, eventPublisher))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("mensagem");
        }

        @Test
        @DisplayName("AbstractSecuredBaseServiceConfig rejeita log operation service nulo")
        void configSemLogOperationService() {
            when(translator.getTranslation(anyString())).thenReturn("mensagem");

            assertThatThrownBy(() -> new AbstractSecuredBaseServiceConfig<>(
                repository, mapper, searchRequestMapper, translator, authorizationManager,
                null, auditHandlerChain, contextBuilder, eventPublisher))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("mensagem");
        }

        @Test
        @DisplayName("Os acessores do serviço delegam para a configuração")
        void acessoresDoServico() {
            assertThat(service.getAuthorizationManager()).isSameAs(authorizationManager);
            assertThat(service.getLogOperationService()).isSameAs(logOperationService);
            assertThat(service.getAuditHandlerChain()).isSameAs(auditHandlerChain);
            assertThat(service.getContextBuilder()).isSameAs(contextBuilder);
            assertThat(service.getConfig()).isSameAs(config);
        }
    }
}
