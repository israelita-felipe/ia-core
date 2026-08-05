package com.ia.core.service.context.rules;

import com.ia.core.model.BaseEntity;
import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationResult;
import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetToSaveRetornaDTOOriginalRule Tests")
class GetToSaveRetornaDTOOriginalRuleTest extends CoreBaseUnitTest {

    @Mock
    private Translator translator;

    private GetToSaveRetornaDTOOriginalRule rule;

    @BeforeEach
    void setUp() {
        rule = new GetToSaveRetornaDTOOriginalRule(translator);
    }

    @Test
    @DisplayName("Deve retornar código CTX_005")
    void deveRetornarCodigoCTX005() {
        assertThat(rule.getCode()).isEqualTo("CTX_005");
    }

    @Test
    @DisplayName("Deve alertar quando toSave é null")
    void deveAlertarQuandoToSaveENull() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(null);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getField()).isEqualTo("toSave");
        assertThat(result.getErrors().get(0).getSeverity()).isEqualTo(Severity.WARNING);
    }

    @Test
    @DisplayName("Não deve alertar quando toSave está presente")
    void naoDeveAlertarQuandoToSaveEstaPresente() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto);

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
