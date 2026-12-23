package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/**
 * Testes para {@link ComponentAccessor}.
 *
 * @author Israel Araújo
 */
@DisplayName("ComponentAccessor")
class ComponentAccessorTest {

    private BaseEntityRepository<TestEntity> repository;
    private Mapper<TestEntity, TestDTO> mapper;
    private SearchRequestMapper searchRequestMapper;
    private Translator translator;
    private ApplicationEventPublisher eventPublisher;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repository = mock(BaseEntityRepository.class);
        mapper = mock(Mapper.class);
        searchRequestMapper = mock(SearchRequestMapper.class);
        translator = mock(Translator.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
    }

    private ComponentAccessor<TestEntity, TestDTO> accessor(
        BaseEntityRepository<TestEntity> repo, Mapper<TestEntity, TestDTO> m,
        Translator t, ApplicationEventPublisher publisher) {
        return new ComponentAccessor<>(
            new AbstractBaseServiceConfig<>(repo, m, searchRequestMapper, t, publisher));
    }

    @Nested
    @DisplayName("getMapper")
    class TestesGetMapper {

        @Test
        @DisplayName("Deve retornar mapper configurado")
        void deveRetornarMapper() {
            assertThat(accessor(repository, mapper, translator, eventPublisher).<Mapper<TestEntity, TestDTO>>getMapper())
                .isSameAs(mapper);
        }

        @Test
        @DisplayName("Deve lançar exceção quando mapper for null")
        void deveLancarQuandoMapperNull() {
            ComponentAccessor<TestEntity, TestDTO> accessor = accessor(repository, null, translator, eventPublisher);

            assertThatThrownBy(accessor::getMapper)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Mapper");
        }
    }

    @Nested
    @DisplayName("getRepository")
    class TestesGetRepository {

        @Test
        @DisplayName("Deve retornar repositório configurado")
        void deveRetornarRepositorio() {
            assertThat(accessor(repository, mapper, translator, eventPublisher)
                .<BaseEntityRepository<TestEntity>>getRepository()).isSameAs(repository);
        }

        @Test
        @DisplayName("Deve lançar exceção quando repositório for null")
        void deveLancarQuandoRepositoryNull() {
            ComponentAccessor<TestEntity, TestDTO> accessor = accessor(null, mapper, translator, eventPublisher);

            assertThatThrownBy(accessor::getRepository)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Repository");
        }
    }

    @Nested
    @DisplayName("getSearchRequestMapper")
    class TestesGetSearchRequestMapper {

        @Test
        @DisplayName("Deve retornar search request mapper")
        void deveRetornarSearchRequestMapper() {
            assertThat(accessor(repository, mapper, translator, eventPublisher).getSearchRequestMapper())
                .isSameAs(searchRequestMapper);
        }
    }

    @Nested
    @DisplayName("getTranslator")
    class TestesGetTranslator {

        @Test
        @DisplayName("Deve retornar tradutor configurado")
        void deveRetornarTradutor() {
            assertThat(accessor(repository, mapper, translator, eventPublisher).getTranslator())
                .isSameAs(translator);
        }

        @Test
        @DisplayName("Deve lançar exceção quando tradutor for null")
        void deveLancarQuandoTranslatorNull() {
            ComponentAccessor<TestEntity, TestDTO> accessor = accessor(repository, mapper, null, eventPublisher);

            assertThatThrownBy(accessor::getTranslator)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Translator");
        }
    }

    @Nested
    @DisplayName("getEventPublisher")
    class TestesGetEventPublisher {

        @Test
        @DisplayName("Deve retornar event publisher quando configurado")
        void deveRetornarEventPublisher() {
            assertThat(accessor(repository, mapper, translator, eventPublisher).getEventPublisher())
                .isSameAs(eventPublisher);
        }

        @Test
        @DisplayName("Deve retornar null quando não houver event publisher")
        void deveRetornarNullQuandoSemPublisher() {
            assertThat(accessor(repository, mapper, translator, null).getEventPublisher())
                .isNull();
        }
    }

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }

    static class TestDTO implements DTO<TestEntity> {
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
