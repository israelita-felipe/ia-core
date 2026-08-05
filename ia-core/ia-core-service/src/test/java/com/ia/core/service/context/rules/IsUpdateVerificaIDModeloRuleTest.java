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

@DisplayName("IsUpdateVerificaIDModeloRule Tests")
class IsUpdateVerificaIDModeloRuleTest extends CoreBaseUnitTest {

    @Mock
    private Translator translator;

    private IsUpdateVerificaIDModeloRule rule;

    @BeforeEach
    void setUp() {
        rule = new IsUpdateVerificaIDModeloRule(translator);
    }

    @Test
    @DisplayName("Deve retornar código CTX_003")
    void deveRetornarCodigoCTX003() {
        assertThat(rule.getCode()).isEqualTo("CTX_003");
    }

    @Test
    @DisplayName("Deve detectar inconsistência: isUpdate true sem ID")
    void deveDetectarInconsistenciaIsUpdateTrueSemID() {
        TestEntity model = new TestEntity();
        model.setId(null);

        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setModel(model)
            .setIsUpdate(true);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getSeverity()).isEqualTo(Severity.ERROR);
    }

    @Test
    @DisplayName("Deve detectar inconsistência: isUpdate false com ID")
    void deveDetectarInconsistenciaIsUpdateFalseComID() {
        TestEntity model = new TestEntity();
        model.setId(1L);

        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setModel(model)
            .setIsUpdate(false);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getSeverity()).isEqualTo(Severity.WARNING);
    }

    @Test
    @DisplayName("Não deve adicionar erro quando isUpdate está correto")
    void naoDeveAdicionarErroQuandoIsUpdateEstaCorreto() {
        TestEntity model = new TestEntity();
        model.setId(1L);

        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setModel(model)
            .setIsUpdate(true);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        // isUpdate() é true, model tem ID, sem erro esperado
        assertThat(result.getErrors()).noneMatch(e -> e.getField().equals("model"));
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
