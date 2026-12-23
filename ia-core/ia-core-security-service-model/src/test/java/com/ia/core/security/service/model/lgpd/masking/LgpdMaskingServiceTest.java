package com.ia.core.security.service.model.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.MaskType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Testes de {@link LgpdMaskingService}: semântica de cada {@link MaskType},
 * bordas (nulo, vazio, curto demais) e ausência de exceções para entradas de
 * usuário.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("LgpdMaskingService")
class LgpdMaskingServiceTest {

    @Nested
    @DisplayName("regras transversais")
    class RegrasTransversais {

        @Test
        @DisplayName("null retorna null para qualquer estratégia")
        void nullRetornaNull() {
            for (MaskType type : MaskType.values()) {
                assertThat(LgpdMaskingService.mask(type, null)).as("tipo %s", type).isNull();
            }
        }

        @Test
        @DisplayName("estratégia nula equivale a NONE")
        void estrategiaNulaEquivaleNone() {
            assertThat(LgpdMaskingService.mask(null, "joao@x.com")).isEqualTo("joao@x.com");
        }

        @Test
        @DisplayName("valor em branco retorna vazio")
        void valorEmBrancoRetornaVazio() {
            for (MaskType type : MaskType.values()) {
                if (type == MaskType.NONE) {
                    continue;
                }
                assertThat(LgpdMaskingService.mask(type, "   ")).as("tipo %s", type).isEmpty();
            }
        }

        @Test
        @DisplayName("NONE mantém o valor original, inclusive em branco")
        void noneMantemValor() {
            assertThat(LgpdMaskingService.mask(MaskType.NONE, "  ")).isEqualTo("  ");
            assertThat(LgpdMaskingService.mask(MaskType.NONE, "abc")).isEqualTo("abc");
        }

        @Test
        @DisplayName("nenhuma entrada de usuário lança exceção")
        void nuncaLancaExcecao() {
            for (MaskType type : MaskType.values()) {
                for (String value : new String[]{"", " ", "a", "ab", "@", "@@", "a@", "@b", "😀@x.com", "123"}) {
                    assertThatCode(() -> LgpdMaskingService.mask(type, value))
                        .as("tipo %s valor '%s'", type, value)
                        .doesNotThrowAnyException();
                }
            }
        }
    }

    @Nested
    @DisplayName("FULL")
    class Full {

        @Test
        @DisplayName("oculta todo o conteúdo preservando o tamanho")
        void ocultaTudo() {
            assertThat(LgpdMaskingService.mask(MaskType.FULL, "joao@x.com")).isEqualTo("**********");
            assertThat(LgpdMaskingService.mask(MaskType.FULL, "abc")).isEqualTo("***");
        }
    }

    @Nested
    @DisplayName("PARTIAL")
    class Partial {

        @Test
        @DisplayName("preserva os dois primeiros e os dois últimos")
        void preservaPontas() {
            assertThat(LgpdMaskingService.mask(MaskType.PARTIAL, "João Silva")).isEqualTo("Jo******va");
            assertThat(LgpdMaskingService.mask(MaskType.PARTIAL, "abcde")).isEqualTo("ab*de");
        }

        @Test
        @DisplayName("valor curto demais cai para FULL")
        void curtoCaiParaFull() {
            assertThat(LgpdMaskingService.mask(MaskType.PARTIAL, "abcd")).isEqualTo("****");
            assertThat(LgpdMaskingService.mask(MaskType.PARTIAL, "ab")).isEqualTo("**");
        }
    }

    @Nested
    @DisplayName("EMAIL")
    class Email {

        @Test
        @DisplayName("preserva a primeira letra do local e o domínio")
        void preservaLocalEDominio() {
            assertThat(LgpdMaskingService.mask(MaskType.EMAIL, "joao@x.com")).isEqualTo("j***@x.com");
            assertThat(LgpdMaskingService.mask(MaskType.EMAIL, "maria@exemplo.com")).isEqualTo("m****@exemplo.com");
        }

        @Test
        @DisplayName("valor sem e-mail válido cai para FULL")
        void invalidoCaiParaFull() {
            assertThat(LgpdMaskingService.mask(MaskType.EMAIL, "joao")).isEqualTo("****");
            assertThat(LgpdMaskingService.mask(MaskType.EMAIL, "@x.com")).isEqualTo("******");
            assertThat(LgpdMaskingService.mask(MaskType.EMAIL, "joao@")).isEqualTo("*****");
        }
    }

    @Nested
    @DisplayName("DOCUMENT")
    class Document {

        @Test
        @DisplayName("CPF sem pontuação é devolvido na máscara pontuada")
        void cpfSemPontuacao() {
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "12345678901")).isEqualTo("***.***.***-01");
        }

        @Test
        @DisplayName("CPF pontuado preserva separadores e os dois últimos dígitos")
        void cpfPontuado() {
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "123.456.789-01")).isEqualTo("***.***.***-01");
        }

        @Test
        @DisplayName("CNPJ sem pontuação é devolvido na máscara pontuada")
        void cnpjSemPontuacao() {
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "12345678000199"))
                .isEqualTo("**.***.***/****-99");
        }

        @Test
        @DisplayName("outros formatos mantêm separadores e mascaram os demais dígitos")
        void outrosFormatos() {
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "12-34")).isEqualTo("**-34");
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "123")).isEqualTo("*23");
        }

        @Test
        @DisplayName("menos de dois dígitos cai para FULL")
        void curtoCaiParaFull() {
            assertThat(LgpdMaskingService.mask(MaskType.DOCUMENT, "12")).isEqualTo("**");
        }
    }

    @Nested
    @DisplayName("LAST4")
    class Last4 {

        @Test
        @DisplayName("preserva os quatro últimos caracteres")
        void preservaQuatro() {
            assertThat(LgpdMaskingService.mask(MaskType.LAST4, "4111111111111234"))
                .isEqualTo("************1234");
            assertThat(LgpdMaskingService.mask(MaskType.LAST4, "12345")).isEqualTo("*2345");
        }

        @Test
        @DisplayName("valor com até quatro caracteres cai para FULL")
        void curtoCaiParaFull() {
            assertThat(LgpdMaskingService.mask(MaskType.LAST4, "1234")).isEqualTo("****");
        }
    }
}
