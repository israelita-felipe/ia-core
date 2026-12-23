package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.operation.OperationType;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.event.BaseServiceEvent;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes das implementações default de {@link SaveBaseService},
 * {@link FindBaseService}, {@link CountBaseService}, {@link ListBaseService},
 * {@link DeleteBaseService}, {@link CrudService} e {@link ValidationBaseService},
 * exercitadas através de {@link CrudBaseService}.
 *
 * @author Israel Araújo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Operações CRUD dos serviços base")
class CrudOperationsTest {

    @Mock
    private BaseEntityMapper<TestEntity, TestDTO> mapper;

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private IServiceValidator<TestDTO> validator;

    private TestCrudService service;

    @BeforeEach
    void setUp() {
        service = new TestCrudService(
            new CrudBaseService.CrudBaseServiceConfig<>(
                repository, mapper, searchRequestMapper, translator,
                List.of(validator), eventPublisher));
    }

    private TestDTO dto(String nome, Long id) {
        TestDTO dto = new TestDTO();
        dto.setNome(nome);
        dto.setId(id);
        return dto;
    }

    private TestEntity entity(Long id) {
        TestEntity entity = new TestEntity();
        entity.setId(id);
        return entity;
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve rejeitar DTO null")
        void deveRejeitarDtoNull() {
            assertThatThrownBy(() -> service.save(null))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Deve inserir novo registro e publicar evento")
        void deveInserirNovoRegistro() throws ServiceException {
            TestDTO toSave = dto("nome", null);
            TestEntity model = entity(null);
            TestEntity saved = entity(1L);
            TestDTO savedDto = dto("nome", 1L);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            TestDTO result = service.save(toSave);

            assertThat(result).isSameAs(savedDto);
            verify(repository).save(model);
            ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
            verify(eventPublisher).publishEvent(captor.capture());
            BaseServiceEvent<?> event = (BaseServiceEvent<?>) captor.getValue();
            assertThat(event.getEventType().value()).isEqualTo(OperationType.UPDATE);
            assertThat(event.getDto()).isSameAs(savedDto);
        }

        @Test
        @DisplayName("Deve atualizar registro existente")
        void deveAtualizarRegistroExistente() throws ServiceException {
            TestDTO toSave = dto("nome", 1L);
            TestEntity model = entity(1L);
            TestEntity saved = entity(1L);
            TestDTO savedDto = dto("nome", 1L);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            assertThat(service.save(toSave)).isSameAs(savedDto);
        }

        @Test
        @DisplayName("Deve retornar null quando criação não for permitida")
        void deveRetornarNullQuandoCriacaoNaoPermitida() throws ServiceException {
            TestCrudService semCriacao = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canCreate(TestDTO toSave) {
                    return false;
                }
            };
            TestDTO toSave = dto("nome", null);
            when(mapper.toModel(toSave)).thenReturn(entity(null));

            assertThat(semCriacao.save(toSave)).isNull();
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("Deve retornar null quando atualização não for permitida")
        void deveRetornarNullQuandoAtualizacaoNaoPermitida() throws ServiceException {
            TestCrudService semAtualizacao = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canUpdate(TestDTO toSave) {
                    return false;
                }
            };
            TestDTO toSave = dto("nome", 1L);
            when(mapper.toModel(toSave)).thenReturn(entity(1L));

            assertThat(semAtualizacao.save(toSave)).isNull();
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("Deve acumular erro de validação de negócio em ServiceException")
        void deveAcumularErroDeValidacao() {
            TestDTO toSave = dto("nome", null);
            doThrow(new IllegalArgumentException("regra violada"))
                .when(validator).validate(toSave);

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("regra violada");
        }

        @Test
        @DisplayName("Deve acumular erro de validação Jakarta em ServiceException")
        void deveAcumularErroDeValidacaoJakarta() {
            TestDTO toSave = dto(" ", null);

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class);
        }

        @Test
        @DisplayName("Deve acumular erro do repositório em ServiceException")
        void deveAcumularErroDoRepositorio() {
            TestDTO toSave = dto("nome", null);
            TestEntity model = entity(null);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenThrow(new IllegalStateException("db error"));

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("db error");
        }

        @Test
        @DisplayName("Deve chamar beforeSave e afterSave com o tipo da operação")
        void deveChamarBeforeEAfterSave() throws ServiceException {
            TestCrudService comHooks = new TestCrudService(service.getConfig());
            TestDTO toSave = dto("nome", null);
            TestEntity model = entity(null);
            TestEntity saved = entity(1L);
            TestDTO savedDto = dto("nome", 1L);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            comHooks.save(toSave);

            assertThat(comHooks.beforeSaveChamado).isTrue();
            assertThat(comHooks.afterSaveChamado).isTrue();
            assertThat(comHooks.operationTypeRecebido.value()).isEqualTo(OperationType.UPDATE);
        }

        @Test
        @DisplayName("Deve usar modelo sincronizado no save")
        void deveUsarModeloSincronizado() throws ServiceException {
            TestCrudService comSync = new TestCrudService(service.getConfig()) {
                @Override
                public TestEntity synchronize(TestEntity model) {
                    model.setId(99L);
                    return model;
                }
            };
            TestDTO toSave = dto("nome", null);
            TestEntity model = entity(null);
            TestEntity saved = entity(99L);
            TestDTO savedDto = dto("nome", 99L);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            assertThat(comSync.save(toSave)).isSameAs(savedDto);
            assertThat(model.getId()).isEqualTo(99L);
        }
    }

    @Nested
    @DisplayName("find")
    class TestesFind {

        @Test
        @DisplayName("Deve encontrar registro por id")
        void deveEncontrarPorId() {
            TestEntity model = entity(1L);
            TestDTO dto = dto("nome", 1L);
            when(repository.findById(1L)).thenReturn(java.util.Optional.of(model));
            when(mapper.toDTO(model)).thenReturn(dto);

            assertThat(service.find(1L)).isSameAs(dto);
        }

        @Test
        @DisplayName("Deve lançar exceção quando registro não existir")
        void deveLancarQuandoNaoExistir() {
            when(repository.findById(1L)).thenReturn(java.util.Optional.empty());

            assertThatThrownBy(() -> service.find(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1");
        }

        @Test
        @DisplayName("Deve retornar null quando busca não for permitida")
        void deveRetornarNullQuandoBuscaNaoPermitida() {
            TestCrudService semBusca = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canFind(Long id) {
                    return false;
                }
            };

            assertThat(semBusca.find(1L)).isNull();
            verify(repository, never()).findById(any());
        }
    }

    @Nested
    @DisplayName("count")
    class TestesCount {

        @Test
        @DisplayName("Deve contar com filtros válidos, descartando filtros incompletos")
        void deveContarComFiltros() {
            SearchRequestDTO requestDTO = new SearchRequestDTO();
            SearchRequest request = new SearchRequest();
            List<FilterRequest> filters = new ArrayList<>();
            filters.add(FilterRequest.builder().key("nome").operator(Operator.EQUAL).build());
            filters.add(FilterRequest.builder().key(null).operator(Operator.EQUAL).build());
            filters.add(FilterRequest.builder().key("chave").operator(null).build());
            request.setFilters(filters);
            when(searchRequestMapper.toModel(requestDTO)).thenReturn(request);
            when(repository.count(any(SearchRequest.class)))
                .thenReturn(7);

            assertThat(service.count(requestDTO)).isEqualTo(7);
        }

        @Test
        @DisplayName("Deve contar quando filtros forem null")
        void deveContarComFiltrosNull() {
            SearchRequestDTO requestDTO = new SearchRequestDTO();
            SearchRequest request = new SearchRequest();
            request.setFilters(null);
            when(searchRequestMapper.toModel(requestDTO)).thenReturn(request);
            when(repository.count(any(SearchRequest.class)))
                .thenReturn(2);

            assertThat(service.count(requestDTO)).isEqualTo(2);
        }

        @Test
        @DisplayName("Deve retornar zero quando contagem não for permitida")
        void deveRetornarZeroQuandoNaoPermitida() {
            TestCrudService semContagem = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canCount(SearchRequestDTO requestDTO) {
                    return false;
                }
            };

            assertThat(semContagem.count(new SearchRequestDTO())).isZero();
            verify(repository, never()).count(any(org.springframework.data.jpa.domain.Specification.class));
        }
    }

    @Nested
    @DisplayName("findAll")
    class TestesFindAll {

        @Test
        @DisplayName("Deve listar convertendo entidades em DTOs")
        void deveListar() {
            SearchRequestDTO requestDTO = new SearchRequestDTO();
            SearchRequest request = new SearchRequest();
            request.setPage(1);
            request.setSize(2);
            request.setFilters(new ArrayList<>(
                List.of(FilterRequest.builder().key("nome").operator(Operator.EQUAL).build())));
            when(searchRequestMapper.toModel(requestDTO)).thenReturn(request);
            TestEntity model = entity(1L);
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(new PageImpl<>(List.of(model)));
            when(mapper.toDTO(model)).thenReturn(dto("nome", 1L));

            Page<TestDTO> result = service.findAll(requestDTO);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getNome()).isEqualTo("nome");
        }

        @Test
        @DisplayName("Deve listar quando filtros forem null")
        void deveListarComFiltrosNull() {
            SearchRequestDTO requestDTO = new SearchRequestDTO();
            SearchRequest request = new SearchRequest();
            request.setFilters(null);
            when(searchRequestMapper.toModel(requestDTO)).thenReturn(request);
            when(repository.findAll(any(SearchRequest.class)))
                .thenReturn(Page.empty());

            assertThat(service.findAll(requestDTO)).isEmpty();
        }

        @Test
        @DisplayName("Deve retornar página vazia quando listagem não for permitida")
        void deveRetornarPaginaVaziaQuandoNaoPermitida() {
            TestCrudService semListagem = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canList(SearchRequestDTO requestDTO) {
                    return false;
                }
            };

            assertThat(semListagem.findAll(new SearchRequestDTO())).isEmpty();
            verify(repository, never()).findAll(
                any(org.springframework.data.jpa.domain.Specification.class), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("delete")
    class TestesDelete {

        @Test
        @DisplayName("Deve deletar registro e publicar evento")
        void deveDeletarRegistro() throws ServiceException {
            TestEntity model = entity(1L);
            TestDTO dto = dto("nome", 1L);
            when(repository.findById(1L)).thenReturn(java.util.Optional.of(model));
            when(mapper.toDTO(model)).thenReturn(dto);

            service.delete(1L);

            verify(repository).deleteById(1L);
            ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
            verify(eventPublisher).publishEvent(captor.capture());
            BaseServiceEvent<?> event = (BaseServiceEvent<?>) captor.getValue();
            assertThat(event.getEventType().value()).isEqualTo(OperationType.DELETE);
            assertThat(event.getDto()).isSameAs(dto);
        }

        @Test
        @DisplayName("Deve acumular erro quando registro não existir")
        void deveAcumularErroQuandoNaoExistir() {
            when(repository.findById(1L)).thenReturn(java.util.Optional.empty());

            assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(ServiceException.class);
            verify(repository, never()).deleteById(1L);
        }

        @Test
        @DisplayName("Não deve deletar quando não permitido")
        void naoDeveDeletarQuandoNaoPermitido() throws ServiceException {
            TestCrudService semDelete = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canDelete(Long id) {
                    return false;
                }
            };

            semDelete.delete(1L);

            verify(repository, never()).findById(any());
            verify(repository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Deve acumular erro do repositório em ServiceException")
        void deveAcumularErroDoRepositorio() {
            TestEntity model = entity(1L);
            when(repository.findById(1L)).thenReturn(java.util.Optional.of(model));
            when(mapper.toDTO(model)).thenReturn(dto("nome", 1L));
            doThrow(new IllegalStateException("db error")).when(repository).deleteById(1L);

            assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("db error");
        }
    }

    @Nested
    @DisplayName("validate")
    class TestesValidate {

        @Test
        @DisplayName("Deve rejeitar objeto null")
        void deveRejeitarObjetoNull() {
            assertThatThrownBy(() -> service.validate(null))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Deve ignorar validação quando não permitida")
        void deveIgnorarValidacaoQuandoNaoPermitida() throws ServiceException {
            TestCrudService semValidacao = new TestCrudService(service.getConfig()) {
                @Override
                public boolean canValidate(TestDTO dto) {
                    return false;
                }
            };
            TestDTO toSave = dto(" ", null);
            TestEntity model = entity(null);
            TestEntity saved = entity(1L);
            TestDTO savedDto = dto(" ", 1L);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            assertThat(semValidacao.save(toSave)).isSameAs(savedDto);
            verify(validator, never()).validate(any(TestDTO.class));
        }
    }

    /**
     * Implementação concreta de {@link CrudBaseService} usada nos testes.
     */
    static class TestCrudService extends CrudBaseService<TestEntity, TestDTO> {

        boolean beforeSaveChamado;
        boolean afterSaveChamado;
        OperationType operationTypeRecebido;

        TestCrudService(CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config) {
            super(config);
        }

        @Override
        public void beforeSave(TestDTO toSave) {
            beforeSaveChamado = true;
        }

        @Override
        public void afterSave(TestDTO original, TestDTO saved, OperationType operationType) {
            afterSaveChamado = true;
            operationTypeRecebido = operationType;
            super.afterSave(original, saved, operationType);
        }
    }

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }

    static class TestDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;

        @NotBlank
        private String nome;

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        @Override
        public TestDTO cloneObject() {
            TestDTO clone = new TestDTO();
            clone.setId(getId());
            clone.setNome(nome);
            return clone;
        }
    }
}
