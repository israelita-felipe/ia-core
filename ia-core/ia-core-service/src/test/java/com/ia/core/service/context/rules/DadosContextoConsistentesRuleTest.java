package com.ia.core.service.context.rules;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DadosContextoConsistentesRule Tests")
class DadosContextoConsistentesRuleTest extends CoreBaseUnitTest {

    @Mock
    private Translator translator;

    private DadosContextoConsistentesRule rule;

    @BeforeEach
    void setUp() {
        rule = new DadosContextoConsistentesRule(translator);
    }

    @Test
    @DisplayName("Deve retornar código CTX_004")
    void deveRetornarCodigoCTX004() {
        assertThat(rule.getCode()).isEqualTo("CTX_004");
    }

    @Test
    @DisplayName("Deve detectar savedEntity sem model")
    void deveDetectarSavedEntitySemModel() {
        TestEntity saved = new TestEntity();
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setSavedEntity(saved);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getField()).isEqualTo("model");
    }

    @Test
    @DisplayName("Deve detectar result sem toSave")
    void deveDetectarResultSemToSave() {
        TestDTO resultDto = new TestDTO();
        TestDTO toSaveNull = null;
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(toSaveNull)
            .setResult(resultDto);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getField()).isEqualTo("toSave");
    }

    @Test
    @DisplayName("Deve ignorar dados consistentes")
    void deveIgnorarDadosConsistentes() {
        TestEntity model = new TestEntity();
        TestEntity saved = new TestEntity();
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setModel(model)
            .setSavedEntity(saved);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("Deve ignorar context null")
    void deveIgnorarContextNull() {
        ValidationResult result = ValidationResult.create();
        rule.validate(null, result);
        assertThat(result.hasErrors()).isFalse();
    }

    static class TestEntity extends BaseEntity {
    }

    static class TestDTO implements DTO<TestEntity> {
        @Override
        public TestDTO cloneObject() {
            return new TestDTO();
        }
    }
}
