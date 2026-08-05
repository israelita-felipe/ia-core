package com.ia.core.service.exception;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes avançados para ServiceException cobrindo cenários não cobertos.
 */
@DisplayName("ServiceException Advanced Tests")
class ServiceExceptionAdvancedTest extends CoreBaseUnitTest {

    @Nested
    @DisplayName("getMessage")
    class GetMessageTests {

        @Test
        @DisplayName("Deve concatenar erros com newline")
        void deveConcatenarErrosComNewline() {
            ServiceException ex = new ServiceException();
            ex.add("Erro 1");
            ex.add("Erro 2");
            assertThat(ex.getMessage()).isEqualTo("Erro 1\nErro 2");
        }

        @Test
        @DisplayName("Deve retornar string vazia quando construtor com mensagem sem erros adicionados")
        void deveRetornarStringVaziaQuandoConstrutorComMensagemSemErrosAdicionados() {
            ServiceException ex = new ServiceException("CODE", "Mensagem custom");
            // getMessage() retorna erros concatenados, não a mensagem do construtor
            assertThat(ex.getMessage()).isEqualTo("");
        }
    }

    @Nested
    @DisplayName("add")
    class AddTests {

        @Test
        @DisplayName("add(Exception) deve usar getMessage() como causa")
        void addExceptionDeveUsarGetMessageComoCausa() {
            ServiceException ex = new ServiceException();
            Exception cause = new RuntimeException("root");
            ex.add(cause);
            assertThat(ex.getCause()).isEqualTo(cause);
        }

        @Test
        @DisplayName("add(String) não deve alterar a causa se já houver erros")
        void addStringNaoDeveAlterarCausaSeJaHouverErros() {
            ServiceException ex = new ServiceException();
            Exception cause = new RuntimeException("root");
            ex.add(cause);
            ex.add("Erro 1");
            // A causa deve permanecer como a primeira exceção adicionada
            assertThat(ex.getCause()).isEqualTo(cause);
            assertThat(ex.getCause().getMessage()).isEqualTo("root");
        }

        @Test
        @DisplayName("add(String) não define causa se for o primeiro add")
        void addStringNaoDefineCausaSeForPrimeiroAdd() {
            ServiceException ex = new ServiceException();
            ex.add("Erro 1");
            // add(String) não chama initCause, então a causa permanece null
            assertThat(ex.getCause()).isNull();
        }

        @Test
        @DisplayName("add(String) deve criar Exception internamente")
        void addStringDeveCriarExceptionInternamente() {
            ServiceException ex = new ServiceException();
            ex.add("Minha mensagem");
            assertThat(ex.hasErros()).isTrue();
            assertThat(ex.getErrors()).anyMatch(e -> e.equals("Minha mensagem"));
        }
    }

    @Nested
    @DisplayName("hasErros")
    class HasErrosTests {

        @Test
        @DisplayName("hasErros deve retornar false para construtor padrão sem adds")
        void hasErrosDeveRetornarFalseParaConstrutorPadraoSemAdds() {
            ServiceException ex = new ServiceException();
            assertThat(ex.hasErros()).isFalse();
        }

        @Test
        @DisplayName("hasErros deve retornar true após add(String)")
        void hasErrosDeveRetornarTrueAposAddString() {
            ServiceException ex = new ServiceException();
            ex.add("Erro");
            assertThat(ex.hasErros()).isTrue();
        }

        @Test
        @DisplayName("hasErros deve retornar true após construtor com mensagem")
        void hasErrosDeveRetornarTrueAposConstrutorComMensagem() {
            ServiceException ex = new ServiceException("Erro inicial");
            assertThat(ex.hasErros()).isTrue();
        }
    }
}
