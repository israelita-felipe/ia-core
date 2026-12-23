package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.HasValidation;
import com.ia.core.service.validators.IServiceValidator;
import com.ia.core.service.validators.ServiceValidator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes das configurações reutilizáveis e do registro de validadores.
 *
 * @author Israel Araújo
 */
@DisplayName("Configurações de serviço")
class ServiceConfigsTest {

    private final BaseEntityRepository<TestEntity> repository = mock(BaseEntityRepository.class);
    private final BaseEntityMapper<TestEntity, TestDTO> mapper = mock(BaseEntityMapper.class);
    private final SearchRequestMapper searchRequestMapper = mock(SearchRequestMapper.class);
    private final Translator translator = mock(Translator.class);

    @Nested
    @DisplayName("CrudBaseServiceConfig")
    class TestesCrudBaseServiceConfig {

        @Test
        @DisplayName("Deve criar configuração com event publisher")
        void deveCriarComEventPublisher() {
            ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
            List<IServiceValidator<TestDTO>> validators = List.of();

            CrudBaseServiceConfig<TestEntity, TestDTO> config =
                new CrudBaseServiceConfig<>(repository, mapper, searchRequestMapper,
                    translator, validators, publisher);

            assertThat(config.getRepository()).isSameAs(repository);
            assertThat(config.getMapper()).isSameAs(mapper);
            assertThat(config.getSearchRequestMapper()).isSameAs(searchRequestMapper);
            assertThat(config.getTranslator()).isSameAs(translator);
            assertThat(config.getValidators()).isSameAs(validators);
            assertThat(config.getEventPublisher()).isSameAs(publisher);
        }

        @Test
        @DisplayName("Deve criar configuração sem event publisher")
        void deveCriarSemEventPublisher() {
            CrudBaseServiceConfig<TestEntity, TestDTO> config =
                new CrudBaseServiceConfig<>(repository, mapper, searchRequestMapper,
                    translator, List.of());

            assertThat(config.getEventPublisher()).isNull();
        }
    }

    @Nested
    @DisplayName("DefaultCrudBaseServiceConfig")
    class TestesDefaultCrudBaseServiceConfig {

        @Test
        @DisplayName("Deve criar configuração padrão")
        void deveCriarConfiguracaoPadrao() {
            DefaultCrudBaseServiceConfig<TestEntity, TestDTO> config =
                new DefaultCrudBaseServiceConfig<>(repository, mapper, searchRequestMapper,
                    translator, List.of());

            assertThat(config.getRepository()).isSameAs(repository);
            assertThat(config.getValidators()).isEmpty();
        }
    }

    @Nested
    @DisplayName("ServiceValidator")
    class TestesServiceValidator {

        @Test
        @DisplayName("Deve adicionar regra de negócio não nula")
        void deveAdicionarRegra() {
            BusinessRule<TestDTO> rule = mock(BusinessRule.class);
            TestValidator validator = new TestValidator(translator);

            validator.exporAddRule(rule);

            assertThat(validator.getBusinessRules()).containsExactly(rule);
        }

        @Test
        @DisplayName("Não deve adicionar regra nula")
        void naoDeveAdicionarRegraNula() {
            TestValidator validator = new TestValidator(translator);

            validator.exporAddRule(null);

            assertThat(validator.getBusinessRules()).isEmpty();
        }
    }

    @Nested
    @DisplayName("IServiceValidator.ValidatorRegistration")
    class TestesValidatorRegistration {

        @Test
        @DisplayName("Deve remover validador ao fechar o registro")
        void deveRemoverAoFechar() {
            TestValidator validator = new TestValidator(translator);
            HasValidation<TestDTO> hasValidation = new TestHasValidation();
            IServiceValidator.ValidatorRegistration registration =
                validator.registry(hasValidation);
            assertThat(validator.getHasValidation()).contains(hasValidation);

            registration.close();

            assertThat(validator.getHasValidation()).doesNotContain(hasValidation);
        }
    }

    /**
     * Validador concreto usado para expor métodos protegidos.
     */
    static class TestValidator extends ServiceValidator<TestDTO> {

        TestValidator(Translator translator) {
            super(translator);
        }

        void exporAddRule(BusinessRule<TestDTO> rule) {
            addRule(rule);
        }

        @Override
        public void validate(TestDTO object, ValidationResult result) {
            super.validate(object, result);
        }
    }

    /**
     * Implementação mínima de {@link HasValidation} para os testes.
     */
    static class TestHasValidation implements HasValidation<TestDTO> {

        @Override
        public Translator getTranslator() {
            return mock(Translator.class);
        }

        @Override
        public List<IServiceValidator<TestDTO>> getValidators() {
            return List.of();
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
