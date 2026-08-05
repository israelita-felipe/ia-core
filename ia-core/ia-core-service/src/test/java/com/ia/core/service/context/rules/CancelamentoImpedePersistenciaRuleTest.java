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

@DisplayName("CancelamentoImpedePersistenciaRule Tests")
class CancelamentoImpedePersistenciaRuleTest extends CoreBaseUnitTest {

    @Mock
    private Translator translator;

    private CancelamentoImpedePersistenciaRule rule;

    @BeforeEach
    void setUp() {
        rule = new CancelamentoImpedePersistenciaRule(translator);
    }

    @Test
    @DisplayName("Deve retornar código CTX_002")
    void deveRetornarCodigoCTX002() {
        assertThat(rule.getCode()).isEqualTo("CTX_002");
    }

    @Test
    @DisplayName("Deve detectar persistência de operação cancelada")
    void deveDetectarPersistenciaDeOperacaoCancelada() {
        TestEntity saved = new TestEntity();
        saved.setId(1L);

        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
            .setSavedEntity(saved);
        context.cancel("Validação falhou");

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getMessage()).contains("cancelada");
    }

    @Test
    @DisplayName("Não deve adicionar erro quando operação não foi cancelada")
    void naoDeveAdicionarErroQuandoOperacaoNaoFoiCancelada() {
        TestEntity saved = new TestEntity();
        saved.setId(1L);

        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto)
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
