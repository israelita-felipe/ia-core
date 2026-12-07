package com.ia.core.nlp.model;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes para NodeCreator baseados nos casos de teste documentados.
 */
class NodeCreatorTestCore extends CoreBaseUnitTest {

    @Test
    void deveConverterCaractereParaNos() {
        // Arrange
        Character caractere = 'A';

        // Act
        Node[] nodes = NodeCreator.fromChar(caractere);

        // Assert
        assertThat(nodes).isNotNull();
        assertThat(nodes).hasSize(4);
        assertThat(nodes).doesNotContainNull();
    }

    @Test
    void deveConverterTextoParaNos() {
        // Arrange
        String texto = "teste";

        // Act
        Node[] nodes = NodeCreator.fromText(texto);

        // Assert
        assertThat(nodes).isNotNull();
        assertThat(nodes).hasSize(1);
    }

    @Test
    void deveConverterArrayDeStringsParaNos() {
        // Arrange
        String[] texto = {"teste", "palavra"};

        // Act
        Node[] nodes = NodeCreator.fromText(texto);

        // Assert
        assertThat(nodes).isNotNull();
        assertThat(nodes).hasSize(2);
    }

    @Test
    void deveConverterPalavraParaNos() {
        // Arrange
        String palavra = "ola";

        // Act
        Node[] nodes = NodeCreator.fromWord(palavra);

        // Assert
        assertThat(nodes).isNotNull();
        assertThat(nodes).hasSize(3);
    }

    @Test
    void deveLancarExcecaoParaPalavraComEspacos() {
        // Arrange
        String palavra = "ola mundo";

        // Act & Assert
        assertThatThrownBy(() -> NodeCreator.fromWord(palavra))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("espaços");
    }

    @Test
    void deveConverterPalavraComOperadorDeImplicacao() {
        String palavra = "ola";
        Node[] actual = NodeCreator.fromWordImplication(palavra);

        assertThat(actual).hasSize(palavra.length() * 3);
        int offset = 0;
        for (char caractere : palavra.toCharArray()) {
            Node[] expected = NodeOperator.operateImplication(
                NodeCreator.fromChar(caractere));
            for (int i = 0; i < expected.length; i++) {
                assertNodeValues(actual[offset + i], expected[i]);
            }
            offset += expected.length;
        }
    }

    @Test
    void deveLancarExcecaoParaPalavraComEspacosNoModoImplicacao() {
        assertThatThrownBy(() -> NodeCreator.fromWordImplication("ola mundo"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("espaços");
        assertThatThrownBy(() -> NodeCreator.fromWordImplication(null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(NodeCreator.fromWordImplication("")).isEmpty();
    }

    @Test
    void deveConverterTextoEmNosPorImplicacaoPreservandoOrdemDasPalavras() {
        String texto = "ola mundo";

        Node[] actual = NodeCreator.fromTextImplication(texto);

        Node[] primeiraPalavra = NodeCreator.fromWordImplication("ola");
        Node[] segundaPalavra = NodeCreator.fromWordImplication("mundo");
        assertThat(actual).hasSize(primeiraPalavra.length + segundaPalavra.length);
        for (int i = 0; i < primeiraPalavra.length; i++) {
            assertNodeValues(actual[i], primeiraPalavra[i]);
        }
        for (int i = 0; i < segundaPalavra.length; i++) {
            assertNodeValues(actual[primeiraPalavra.length + i], segundaPalavra[i]);
        }
    }

    @Test
    void deveConverterArrayDePalavrasEmNosPorImplicacao() {
        Node[] actual = NodeCreator.fromTextImplication(new String[] {"ola", "mundo"});

        assertThat(actual).hasSize(NodeCreator.fromWordImplication("ola").length
            + NodeCreator.fromWordImplication("mundo").length);
    }

    @Test
    void textoVazioNoModoImplicacaoRetornaArrayVazio() {
        assertThat(NodeCreator.fromTextImplication("")).isEmpty();
        assertThat(NodeCreator.fromTextImplication("   ")).isEmpty();
    }

    private static void assertNodeValues(Node actual, Node expected) {
        assertThat(actual.getG()).isEqualByComparingTo(expected.getG());
        assertThat(actual.getA()).isEqualByComparingTo(expected.getA());
        assertThat(actual.getT()).isEqualByComparingTo(expected.getT());
        assertThat(actual.getC()).isEqualByComparingTo(expected.getC());
        double magnitude = Math.sqrt(actual.getG().doubleValue() * actual.getG().doubleValue()
            + actual.getA().doubleValue() * actual.getA().doubleValue()
            + actual.getT().doubleValue() * actual.getT().doubleValue()
            + actual.getC().doubleValue() * actual.getC().doubleValue());
        assertThat(magnitude).isCloseTo(1.0,
            org.assertj.core.data.Offset.offset(0.000000001));
    }

}
