package com.ia.core.model.util;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes avançados para Patterns cobrindo cenários não cobertos.
 */
@DisplayName("Patterns Advanced Tests")
class PatternsAdvancedTest extends CoreBaseUnitTest {

    @Nested
    @DisplayName("EMAIL")
    class EmailTests {

        @Test
        @DisplayName("Deve validar email com subdomínio")
        void deveValidarEmailComSubdominio() {
            assertThat("user@mail.example.com".matches(Patterns.EMAIL)).isTrue();
        }

        @Test
        @DisplayName("Deve validar email com plus addressing")
        void deveValidarEmailComPlusAddressing() {
            assertThat("user+tag@example.com".matches(Patterns.EMAIL)).isTrue();
        }

        @Test
        @DisplayName("Deve validar email com hífen no domínio")
        void deveValidarEmailComHifenNoDominio() {
            assertThat("user@my-domain.com".matches(Patterns.EMAIL)).isTrue();
        }

        @Test
        @DisplayName("Deve invalidar email sem domínio")
        void deveInvalidarEmailSemDominio() {
            assertThat("user@".matches(Patterns.EMAIL)).isFalse();
        }

        @Test
        @DisplayName("Deve invalidar email sem usuário")
        void deveInvalidarEmailSemUsuario() {
            assertThat("@example.com".matches(Patterns.EMAIL)).isFalse();
        }

        @Test
        @DisplayName("Deve invalidar email com espaços")
        void deveInvalidarEmailComEspacos() {
            assertThat("user @example.com".matches(Patterns.EMAIL)).isFalse();
        }

        @Test
        @DisplayName("Deve invalidar email com múltiplos @")
        void deveInvalidarEmailComMultiplosArroba() {
            assertThat("user@@example.com".matches(Patterns.EMAIL)).isFalse();
        }
    }

    @Nested
    @DisplayName("TELEFONE_CELULAR")
    class CelularTests {

        @Test
        @DisplayName("Deve validar celular com DDD e 9 dígitos")
        void deveValidarCelularComDDDE9Digitos() {
            assertThat("(11) 99999-9999".matches(Patterns.TELEFONE_CELULAR)).isTrue();
        }

        @Test
        @DisplayName("Deve validar celular sem formatação")
        void deveValidarCelularSemFormatacao() {
            assertThat("11999999999".matches(Patterns.TELEFONE_CELULAR)).isTrue();
        }

        @Test
        @DisplayName("Deve validar celular com traço")
        void deveValidarCelularComTraco() {
            assertThat("(11)99999-9999".matches(Patterns.TELEFONE_CELULAR)).isTrue();
        }

        @Test
        @DisplayName("Deve invalidar celular com menos dígitos")
        void deveInvalidarCelularComMenosDigitos() {
            assertThat("1199999999".matches(Patterns.TELEFONE_CELULAR)).isFalse();
        }

        @Test
        @DisplayName("Deve invalidar celular com mais dígitos")
        void deveInvalidarCelularComMaisDigitos() {
            assertThat("119999999999".matches(Patterns.TELEFONE_CELULAR)).isFalse();
        }

        @Test
        @DisplayName("Deve invalidar fixo como celular")
        void deveInvalidarFixoComoCelular() {
            assertThat("(11) 1234-5678".matches(Patterns.TELEFONE_CELULAR)).isFalse();
        }
    }

    @Nested
    @DisplayName("TELEFONE_FIXO")
    class FixoTests {

        @Test
        @DisplayName("Deve validar fixo com DDD")
        void deveValidarFixoComDDD() {
            assertThat("(11) 1234-5678".matches(Patterns.TELEFONE_FIXO)).isTrue();
        }

        @Test
        @DisplayName("Deve validar fixo sem formatação")
        void deveValidarFixoSemFormatacao() {
            assertThat("1112345678".matches(Patterns.TELEFONE_FIXO)).isTrue();
        }

        @Test
        @DisplayName("Deve invalidar fixo com 9 dígitos (celular)")
        void deveInvalidarFixoCom9Digitos() {
            assertThat("(11) 91234-5678".matches(Patterns.TELEFONE_FIXO)).isFalse();
        }
    }
}
