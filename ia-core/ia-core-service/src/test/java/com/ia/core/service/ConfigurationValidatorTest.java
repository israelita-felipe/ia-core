package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/**
 * Testes para {@link ConfigurationValidator}.
 *
 * @author Israel Araújo
 */
@DisplayName("ConfigurationValidator")
class ConfigurationValidatorTest {

    private final BaseEntityRepository<TestEntity> repository = mock(BaseEntityRepository.class);
    private final Mapper<TestEntity, TestDTO> mapper = mock(Mapper.class);
    private final SearchRequestMapper searchRequestMapper = mock(SearchRequestMapper.class);
    private final Translator translator = mock(Translator.class);

    private ConfigurationValidator<TestEntity, TestDTO> validator(AbstractBaseServiceConfig<TestEntity, TestDTO> config) {
        return new ConfigurationValidator<>(config);
    }

    private AbstractBaseServiceConfig<TestEntity, TestDTO> config(
        BaseEntityRepository<TestEntity> repo, Mapper<TestEntity, TestDTO> m,
        Translator t, ApplicationEventPublisher publisher) {
        return new AbstractBaseServiceConfig<>(repo, m, searchRequestMapper, t, publisher);
    }

    @Nested
    @DisplayName("validate")
    class TestesValidate {

        @Test
        @DisplayName("Deve lançar exceção quando configuração for null")
        void deveLancarQuandoConfigNull() {
            ConfigurationValidator<TestEntity, TestDTO> validator = validator(null);

            assertThatThrownBy(validator::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Configuração");
        }

        @Test
        @DisplayName("Deve lançar exceção quando repositório for null")
        void deveLancarQuandoRepositoryNull() {
            assertThatThrownBy(() -> validator(config(null, mapper, translator, null)).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Repository");
        }

        @Test
        @DisplayName("Deve lançar exceção quando mapper for null")
        void deveLancarQuandoMapperNull() {
            assertThatThrownBy(() -> validator(config(repository, null, translator, null)).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Mapper");
        }

        @Test
        @DisplayName("Deve lançar exceção quando translator for null")
        void deveLancarQuandoTranslatorNull() {
            assertThatThrownBy(() -> validator(config(repository, mapper, null, null)).validate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Translator");
        }

        @Test
        @DisplayName("Não deve lançar exceção quando configuração completa")
        void naoDeveLancarQuandoCompleta() {
            validator(config(repository, mapper, translator, null)).validate();
        }
    }

    @Nested
    @DisplayName("hasEventPublisher")
    class TestesHasEventPublisher {

        @Test
        @DisplayName("Deve retornar false quando configuração for null")
        void deveRetornarFalseQuandoConfigNull() {
            assertThat(validator(null).hasEventPublisher()).isFalse();
        }

        @Test
        @DisplayName("Deve retornar false quando não houver event publisher")
        void deveRetornarFalseQuandoSemPublisher() {
            assertThat(validator(config(repository, mapper, translator, null)).hasEventPublisher())
                .isFalse();
        }

        @Test
        @DisplayName("Deve retornar true quando houver event publisher")
        void deveRetornarTrueQuandoComPublisher() {
            ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

            assertThat(validator(config(repository, mapper, translator, publisher)).hasEventPublisher())
                .isTrue();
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
