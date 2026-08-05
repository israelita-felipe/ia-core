package com.ia.core.service.validators;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes avançados para ValidationResult cobrindo cenários não cobertos.
 */
@DisplayName("ValidationResult Advanced Tests")
class ValidationResultAdvancedTest extends CoreBaseUnitTest {

    @Nested
    @DisplayName("hasErrorLevelErrors")
    class HasErrorLevelTests {

        @Test
        @DisplayName("Deve retornar true quando há erros ERROR")
        void deveRetornarTrueQuandoHaErrosError() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("field", "msg", Severity.ERROR, null));
            assertThat(result.hasErrorLevelErrors()).isTrue();
        }

        @Test
        @DisplayName("Deve retornar false quando há apenas WARNING")
        void deveRetornarFalseQuandoHaApenasWarning() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("field", "msg", Severity.WARNING, null));
            assertThat(result.hasErrorLevelErrors()).isFalse();
        }

        @Test
        @DisplayName("Deve retornar false quando há apenas INFO")
        void deveRetornarFalseQuandoHaApenasInfo() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("field", "msg", Severity.INFO, null));
            assertThat(result.hasErrorLevelErrors()).isFalse();
        }
    }

    @Nested
    @DisplayName("getErrorsByField")
    class GetErrorsByFieldTests {

        @Test
        @DisplayName("Deve retornar erros agrupados por campo")
        void deveRetornarErrosAgrupadosPorCampo() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("email", "Email inválido", Severity.ERROR, null));
            result.addError(new ValidationError("nome", "Nome obrigatório", Severity.ERROR, null));
            result.addError(new ValidationError("email", "Email já existe", Severity.WARNING, null));

            assertThat(result.getErrorsByField("email")).hasSize(2);
            assertThat(result.getErrorsByField("nome")).hasSize(1);
            assertThat(result.getErrorsByField("inexistente")).isEmpty();
        }

        @Test
        @DisplayName("getErrorsByField() sem argumento deve retornar todos agrupados")
        void getErrorsByFieldSemArgumentoDeveRetornarTodosAgrupados() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("email", "Email inválido", Severity.ERROR, null));
            result.addError(new ValidationError("nome", "Nome obrigatório", Severity.ERROR, null));

            assertThat(result.getErrorsByField()).hasSize(2);
            assertThat(result.getErrorsByField()).containsKeys("email", "nome");
        }
    }

    @Nested
    @DisplayName("getErrorsBySeverity")
    class GetErrorsBySeverityTests {

        @Test
        @DisplayName("Deve retornar apenas erros ERROR")
        void deveRetornarApenasErrosError() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("f1", "e1", Severity.ERROR, null));
            result.addError(new ValidationError("f2", "w1", Severity.WARNING, null));
            result.addError(new ValidationError("f3", "i1", Severity.INFO, null));
            result.addError(new ValidationError("f4", "e2", Severity.ERROR, null));

            List<ValidationError> errors = result.getErrorsBySeverity(Severity.ERROR);
            assertThat(errors).hasSize(2);
            assertThat(errors).extracting(ValidationError::getSeverity).containsOnly(Severity.ERROR);
        }

        @Test
        @DisplayName("Deve retornar lista vazia para severidade sem erros")
        void deveRetornarListaVaziaParaSeveridadeSemErros() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("f1", "e1", Severity.ERROR, null));

            assertThat(result.getErrorsBySeverity(Severity.WARNING)).isEmpty();
        }
    }

    @Nested
    @DisplayName("getErrors ordenação")
    class GetErrorsOrderingTests {

        @Test
        @DisplayName("Erros devem ser ordenados por severidade (ERROR antes de WARNING antes de INFO)")
        void errosDevemSerOrdenadosPorSeveridade() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("f1", "info", Severity.INFO, null));
            result.addError(new ValidationError("f2", "error", Severity.ERROR, null));
            result.addError(new ValidationError("f3", "warning", Severity.WARNING, null));

            List<ValidationError> errors = result.getErrors();
            assertThat(errors).hasSize(3);
            assertThat(errors.get(0).getSeverity()).isEqualTo(Severity.ERROR);
            assertThat(errors.get(1).getSeverity()).isEqualTo(Severity.WARNING);
            assertThat(errors.get(2).getSeverity()).isEqualTo(Severity.INFO);
        }
    }

    @Nested
    @DisplayName("addError")
    class AddErrorTests {

        @Test
        @DisplayName("addError deve recalcular errorsByField")
        void addErrorDeveRecalcularErrorsByField() {
            ValidationResult result = ValidationResult.create();
            result.addError(new ValidationError("email", "e1", Severity.ERROR, null));
            assertThat(result.getErrorsByField("email")).hasSize(1);

            result.addError(new ValidationError("email", "e2", Severity.WARNING, null));
            assertThat(result.getErrorsByField("email")).hasSize(2);
        }
    }

    @Nested
    @DisplayName("EmptyValidationResult")
    class EmptyValidationResultTests {

        @Test
        @DisplayName("addError deve lançar UnsupportedOperationException")
        void addErrorDeveLancarExcecao() {
            ValidationResult empty = ValidationResult.empty();
            assertThatThrownBy(() -> empty.addError(new ValidationError("f", "m")))
                .isInstanceOf(UnsupportedOperationException.class);
        }
    }
}
