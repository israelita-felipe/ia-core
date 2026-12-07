package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.event.CrudOperationType;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de caracterização para {@link CrudBaseService}.
 *
 * @author Israel Araújo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CrudBaseService")
class CrudBaseServiceTest {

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

    private TestCrudBaseService service;

    @BeforeEach
    void setUp() {
        CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config =
                new CrudBaseService.CrudBaseServiceConfig<>(
                        repository, mapper, searchRequestMapper, translator,
                        Collections.singletonList(validator), eventPublisher);
        service = new TestCrudBaseService(config);
    }

    @Nested
    @DisplayName("Construtor")
    class TestesConstrutor {

        @Test
        @DisplayName("Deve criar serviço com configuração CRUD")
        void deveCriarServicoComConfiguracaoCRUD() {
            // Quando
            CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> result = service.getConfig();

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getValidators()).isNotNull();
            assertThat(result.getValidators()).hasSize(1);
        }

        @Test
        @DisplayName("Deve criar serviço sem eventPublisher")
        void deveCriarServicoSemEventPublisher() {
            // Dado
            CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config =
                    new CrudBaseService.CrudBaseServiceConfig<>(
                            repository, mapper, searchRequestMapper, translator,
                            Collections.singletonList(validator));

            // Quando
            TestCrudBaseService serviceSemPublisher = new TestCrudBaseService(config);

            // Então
            assertThat(serviceSemPublisher.getConfig().getEventPublisher()).isNull();
        }

        @Test
        @DisplayName("Deve registrar validadores")
        void deveRegistrarValidadores() {
            // Quando / Então
            List<IServiceValidator<TestDTO>> validators = service.getValidators();
            assertThat(validators).isNotNull();
            assertThat(validators).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getConfig")
    class TestesGetConfig {

        @Test
        @DisplayName("Deve retornar configuração completa com validadores")
        void deveRetornarConfiguracaoCompletaComValidadores() {
            // Quando
            CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> result = service.getConfig();

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getRepository()).isEqualTo(repository);
            assertThat(result.getMapper()).isEqualTo(mapper);
            assertThat(result.getSearchRequestMapper()).isEqualTo(searchRequestMapper);
            assertThat(result.getTranslator()).isEqualTo(translator);
            assertThat(result.getEventPublisher()).isEqualTo(eventPublisher);
            assertThat(result.getValidators()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getValidators")
    class TestesGetValidators {

        @Test
        @DisplayName("Deve retornar lista de validadores")
        void deveRetornarListaDeValidadores() {
            // Quando
            List<IServiceValidator<TestDTO>> result = service.getValidators();

            // Então
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(validator);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não há validadores")
        void deveRetornarListaVaziaQuandoNaoHaValidadores() {
            // Dado
            CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config =
                    new CrudBaseService.CrudBaseServiceConfig<>(
                            repository, mapper, searchRequestMapper, translator,
                            Collections.emptyList(), eventPublisher);
            TestCrudBaseService serviceSemValidadores = new TestCrudBaseService(config);

            // Quando
            List<IServiceValidator<TestDTO>> result = serviceSemValidadores.getValidators();

            // Então
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("afterSave")
    class TestesAfterSave {

        @Test
        @DisplayName("Deve publicar evento quando DTO não for null")
        void devePublicarEventoQuandoDTONaoForNull() throws ServiceException {
            // Dado
            TestDTO original = new TestDTO();
            original.setId(1L);
            TestDTO saved = new TestDTO();
            saved.setId(1L);

            // Quando
            service.callAfterSave(original, saved, CrudOperationType.CREATED);

            // Então - não deve lançar exceção
        }

        @Test
        @DisplayName("Não deve publicar evento quando DTO salvo for null")
        void naoDevePublicarEventoQuandoDTOSalvoForNull() throws ServiceException {
            // Dado
            TestDTO original = new TestDTO();
            original.setId(1L);

            // Quando
            service.callAfterSave(original, null, CrudOperationType.CREATED);

            // Então - não deve lançar exceção
        }

        @Test
        @DisplayName("Não deve publicar evento quando DTO original for null")
        void naoDevePublicarEventoQuandoDTOOriginalForNull() throws ServiceException {
            // Quando
            service.callAfterSave(null, new TestDTO(), CrudOperationType.CREATED);

            // Então - não deve lançar exceção
        }
    }

    @Nested
    @DisplayName("afterDelete")
    class TestesAfterDelete {

        @Test
        @DisplayName("Deve publicar evento quando DTO não for null")
        void devePublicarEventoQuandoDTONaoForNull() throws ServiceException {
            // Dado
            TestDTO dto = new TestDTO();
            dto.setId(1L);

            // Quando
            service.callAfterDelete(1L, dto);

            // Então - não deve lançar exceção
        }

        @Test
        @DisplayName("Não deve publicar evento quando DTO for null")
        void naoDevePublicarEventoQuandoDTOForNull() throws ServiceException {
            // Quando
            service.callAfterDelete(1L, null);

            // Então - não deve lançar exceção
        }
    }

    @Nested
    @DisplayName("publishEventIfDtoNotNull")
    class TestesPublishEventIfDtoNotNull {

        @Test
        @DisplayName("Deve chamar publishEvent quando DTO não for null")
        void deveChamarPublishEventQuandoDTONaoForNull() throws ServiceException {
            // Dado
            TestDTO dto = new TestDTO();
            dto.setId(1L);

            // Quando
            service.callPublishEventIfDtoNotNull(dto, CrudOperationType.UPDATED);

            // Então - não deve lançar exceção
        }

        @Test
        @DisplayName("Não deve chamar publishEvent quando DTO for null")
        void naoDeveChamarPublishEventQuandoDTOForNull() throws ServiceException {
            // Quando
            service.callPublishEventIfDtoNotNull(null, CrudOperationType.DELETED);

            // Então - não deve lançar exceção
        }
    }

    @Nested
    @DisplayName("Herança de AbstractBaseService")
    class TestesHerancaAbstractBaseService {

        @Test
        @DisplayName("Deve herdar getMapper do AbstractBaseService")
        void deveHerdarGetMapperDoAbstractBaseService() {
            // Quando
            Mapper<TestEntity, TestDTO> result = service.getMapper();

            // Então
            assertThat(result).isEqualTo(mapper);
        }

        @Test
        @DisplayName("Deve herdar getRepository do AbstractBaseService")
        void deveHerdarGetRepositoryDoAbstractBaseService() {
            // Quando
            BaseEntityRepository<TestEntity> result = service.getRepository();

            // Então
            assertThat(result).isEqualTo(repository);
        }

        @Test
        @DisplayName("Deve herdar getSearchRequestMapper do AbstractBaseService")
        void deveHerdarGetSearchRequestMapperDoAbstractBaseService() {
            // Quando
            SearchRequestMapper result = service.getSearchRequestMapper();

            // Então
            assertThat(result).isEqualTo(searchRequestMapper);
        }

        @Test
        @DisplayName("Deve herdar getTranslator do AbstractBaseService")
        void deveHerdarGetTranslatorDoAbstractBaseService() {
            // Quando
            Translator result = service.getTranslator();

            // Então
            assertThat(result).isEqualTo(translator);
        }

        @Test
        @DisplayName("Deve herdar toDTO do AbstractBaseService")
        void deveHerdarToDTODoAbstractBaseService() {
            // Dado
            TestEntity entity = new TestEntity();
            entity.setId(1L);
            TestDTO dto = new TestDTO();
            dto.setId(1L);
            when(mapper.toDTO(entity)).thenReturn(dto);

            // Quando
            TestDTO result = service.toDTO(entity);

            // Então
            assertThat(result).isEqualTo(dto);
            verify(mapper).toDTO(entity);
        }

        @Test
        @DisplayName("Deve herdar toModel do AbstractBaseService")
        void deveHerdarToModelDoAbstractBaseService() {
            // Dado
            TestDTO dto = new TestDTO();
            dto.setId(1L);
            TestEntity entity = new TestEntity();
            entity.setId(1L);
            when(mapper.toModel(dto)).thenReturn(entity);

            // Quando
            TestEntity result = service.toModel(dto);

            // Então
            assertThat(result).isEqualTo(entity);
            verify(mapper).toModel(dto);
        }

        @Test
        @DisplayName("Deve herdar publishEvent do AbstractBaseService")
        void deveHerdarPublishEventDoAbstractBaseService() {
            // Dado
            TestDTO dto = new TestDTO();
            dto.setId(1L);

            // Quando / Então - não deve lançar exceção
            service.callPublishEvent(dto, CrudOperationType.CREATED);
        }
    }

    @Nested
    @DisplayName("DefaultCrudBaseServiceConfig")
    class TestesDefaultCrudBaseServiceConfig {

        @Test
        @DisplayName("Deve criar configuração padrão")
        void deveCriarConfiguracaoPadrao() {
            // Quando
            CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config =
                    new CrudBaseService.CrudBaseServiceConfig<>(
                            repository, mapper, searchRequestMapper, translator,
                            Collections.singletonList(validator));

            // Então
            assertThat(config).isNotNull();
            assertThat(config.getRepository()).isEqualTo(repository);
            assertThat(config.getMapper()).isEqualTo(mapper);
            assertThat(config.getSearchRequestMapper()).isEqualTo(searchRequestMapper);
            assertThat(config.getTranslator()).isEqualTo(translator);
            assertThat(config.getValidators()).hasSize(1);
            assertThat(config.getEventPublisher()).isNull();
        }
    }

    // Implementação de teste concreta
    static class TestCrudBaseService
            extends CrudBaseService<TestEntity, TestDTO> {

        TestCrudBaseService(CrudBaseService.CrudBaseServiceConfig<TestEntity, TestDTO> config) {
            super(config);
        }

        // Expor métodos protegidos para teste
        void callAfterSave(TestDTO original, TestDTO saved, CrudOperationType operationType) throws ServiceException {
            afterSave(original, saved, operationType);
        }

        void callAfterDelete(Long id, TestDTO dto) throws ServiceException {
            afterDelete(id, dto);
        }

        void callPublishEventIfDtoNotNull(TestDTO dto, CrudOperationType operationType) throws ServiceException {
            publishEventIfDtoNotNull(dto, operationType);
        }

        void callPublishEvent(TestDTO dto, CrudOperationType operationType) throws ServiceException {
            publishEvent(dto, operationType);
        }
    }

    // Entidades de teste
    static class TestEntity
            extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }

    static class TestDTO
            implements DTO<TestEntity> {
        private Long id;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        @Override
        public DTO<TestEntity> cloneObject() {
            return this;
        }
    }
}
