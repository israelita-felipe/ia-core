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

@DisplayName("CancelReasonInformadoRule Tests")
class CancelReasonInformadoRuleTest extends CoreBaseUnitTest {

    @Mock
    private Translator translator;

    private CancelReasonInformadoRule rule;

    @BeforeEach
    void setUp() {
        rule = new CancelReasonInformadoRule(translator);
    }

    @Test
    @DisplayName("Deve retornar código CTX_006")
    void deveRetornarCodigoCTX006() {
        assertThat(rule.getCode()).isEqualTo("CTX_006");
    }

    @Test
    @DisplayName("Deve alertar quando cancelamento sem motivo")
    void deveAlertarQuandoCancelamentoSemMotivo() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto);
        context.cancel(null);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getField()).isEqualTo("cancelReason");
        assertThat(result.getErrors().get(0).getSeverity()).isEqualTo(Severity.WARNING);
    }

    @Test
    @DisplayName("Deve alertar quando cancelamento com motivo vazio")
    void deveAlertarQuandoCancelamentoComMotivoVazio() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto);
        context.cancel("");

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().get(0).getField()).isEqualTo("cancelReason");
    }

    @Test
    @DisplayName("Não deve alertar quando cancelamento tem motivo")
    void naoDeveAlertarQuandoCancelamentoTemMotivo() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto);
        context.cancel("Validação falhou");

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

    @Test
    @DisplayName("Não deve alertar quando não cancelado")
    void naoDeveAlertarQuandoNaoCancelado() {
        TestDTO dto = new TestDTO();
        ServiceExecutionContext<? extends BaseEntity, TestDTO> context = new ServiceExecutionContext<>(dto);

        ValidationResult result = ValidationResult.create();
        rule.validate(context, result);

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
