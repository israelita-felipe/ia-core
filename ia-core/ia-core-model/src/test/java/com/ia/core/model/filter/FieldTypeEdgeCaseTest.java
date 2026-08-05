package com.ia.core.model.filter;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de edge case para FieldType.
 */
@DisplayName("FieldType Edge Case Tests")
class FieldTypeEdgeCaseTest extends CoreBaseUnitTest {

    @Nested
    @DisplayName("BOOLEAN")
    class BooleanTests {

        @Test
        @DisplayName("Deve parsear 'true' como true")
        void deveParsearTrueComoTrue() {
            assertThat(FieldType.BOOLEAN.parse("true")).isEqualTo(Boolean.TRUE);
        }

        @Test
        @DisplayName("Deve parsear 'false' como false")
        void deveParsearFalseComoFalse() {
            assertThat(FieldType.BOOLEAN.parse("false")).isEqualTo(Boolean.FALSE);
        }

        @Test
        @DisplayName("Deve parsear 'TRUE' como true (case-insensitive)")
        void deveParsearTrueMaiusculoComoTrue() {
            assertThat(FieldType.BOOLEAN.parse("TRUE")).isEqualTo(Boolean.TRUE);
        }

        @Test
        @DisplayName("Deve retornar false para valor inválido")
        void deveRetornarFalseParaValorInvalido() {
            assertThat(FieldType.BOOLEAN.parse("invalido")).isEqualTo(Boolean.FALSE);
        }

        @Test
        @DisplayName("Deve retornar false para null")
        void deveRetornarFalseParaNull() {
            assertThat(FieldType.BOOLEAN.parse(null)).isEqualTo(Boolean.FALSE);
        }
    }

    @Nested
    @DisplayName("DATE")
    class DateTests {

        @Test
        @DisplayName("Deve parsear data válida")
        void deveParsearDataValida() {
            assertThat(FieldType.DATE.parse("01/01/2025"))
                .isEqualTo(LocalDate.of(2025, 1, 1));
        }

        @Test
        @DisplayName("Deve retornar super.parse para valor não-String")
        void deveRetornarSuperParseParaValorNaoString() {
            LocalDate date = LocalDate.of(2025, 1, 1);
            assertThat(FieldType.DATE.parse(date)).isEqualTo(date);
        }

        @Test
        @DisplayName("Deve retornar valor original para data inválida")
        void deveRetornarValorOriginalParaDataInvalida() {
            assertThat(FieldType.DATE.parse("invalid-date"))
                .isEqualTo("invalid-date");
        }
    }

    @Nested
    @DisplayName("TIME")
    class TimeTests {

        @Test
        @DisplayName("Deve parsear hora válida")
        void deveParsearHoraValida() {
            assertThat(FieldType.TIME.parse("14:30:00"))
                .isEqualTo(LocalTime.of(14, 30, 0));
        }

        @Test
        @DisplayName("Deve retornar super.parse para valor não-String")
        void deveRetornarSuperParseParaValorNaoString() {
            LocalTime time = LocalTime.of(14, 30, 0);
            assertThat(FieldType.TIME.parse(time)).isEqualTo(time);
        }
    }

    @Nested
    @DisplayName("DATE_TIME")
    class DateTimeTests {

        @Test
        @DisplayName("Deve parsear data/hora válida")
        void deveParsearDataHoraValida() {
            assertThat(FieldType.DATE_TIME.parse("01/01/2025 14:30:00.000"))
                .isEqualTo(LocalDateTime.of(2025, 1, 1, 14, 30, 0));
        }

        @Test
        @DisplayName("Deve retornar super.parse para valor não-String")
        void deveRetornarSuperParseParaValorNaoString() {
            LocalDateTime dt = LocalDateTime.of(2025, 1, 1, 14, 30, 0);
            assertThat(FieldType.DATE_TIME.parse(dt)).isEqualTo(dt);
        }
    }

    @Nested
    @DisplayName("LONG")
    class LongTests {

        @Test
        @DisplayName("Deve parsear Long válido")
        void deveParsearLongValido() {
            assertThat(FieldType.LONG.parse("42")).isEqualTo(42L);
        }

        @Test
        @DisplayName("Deve retornar 0L para valor inválido")
        void deveRetornar0LParaValorInvalido() {
            assertThat(FieldType.LONG.parse("abc")).isEqualTo(0L);
        }

        @Test
        @DisplayName("Deve retornar 0L para null")
        void deveRetornar0LParaNull() {
            assertThat(FieldType.LONG.parse(null)).isEqualTo(0L);
        }

        @Test
        @DisplayName("Deve retornar o próprio Long se já for Long")
        void deveRetornarProprioLongSeJaForLong() {
            assertThat(FieldType.LONG.parse(99L)).isEqualTo(99L);
        }
    }

    @Nested
    @DisplayName("INTEGER")
    class IntegerTests {

        @Test
        @DisplayName("Deve parsear Integer válido")
        void deveParsearIntegerValido() {
            assertThat(FieldType.INTEGER.parse("42")).isEqualTo(42);
        }

        @Test
        @DisplayName("Deve retornar 0 para valor inválido")
        void deveRetornar0ParaValorInvalido() {
            assertThat(FieldType.INTEGER.parse("abc")).isEqualTo(0);
        }

        @Test
        @DisplayName("Deve retornar 0 para null")
        void deveRetornar0ParaNull() {
            assertThat(FieldType.INTEGER.parse(null)).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("DOUBLE")
    class DoubleTests {

        @Test
        @DisplayName("Deve parsear Double válido")
        void deveParsearDoubleValido() {
            assertThat(FieldType.DOUBLE.parse("3.14")).isEqualTo(3.14);
        }

        @Test
        @DisplayName("Deve retornar 0.0 para valor inválido")
        void deveRetornar0ParaValorInvalido() {
            assertThat(FieldType.DOUBLE.parse("abc")).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Deve retornar 0.0 para null")
        void deveRetornar0ParaNull() {
            assertThat(FieldType.DOUBLE.parse(null)).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("CHAR")
    class CharTests {

        @Test
        @DisplayName("Deve retornar primeiro caractere de string")
        void deveRetornarPrimeiroCaractereDeString() {
            assertThat(FieldType.CHAR.parse("abc")).isEqualTo('a');
        }

        @Test
        @DisplayName("Deve retornar null para string vazia")
        void deveRetornarNullParaStringVazia() {
            assertThat(FieldType.CHAR.parse("")).isNull();
        }

        @Test
        @DisplayName("Deve retornar null para null")
        void deveRetornarNullParaNull() {
            assertThat(FieldType.CHAR.parse(null)).isNull();
        }
    }

    @Nested
    @DisplayName("STRING")
    class StringTests {

        @Test
        @DisplayName("Deve retornar toString do valor")
        void deveRetornarToStringDoValor() {
            assertThat(FieldType.STRING.parse(42)).isEqualTo("42");
        }

        @Test
        @DisplayName("Deve retornar string vazia para null")
        void deveRetornarStringVaziaParaNull() {
            assertThat(FieldType.STRING.parse(null)).isEqualTo("");
        }
    }
}
