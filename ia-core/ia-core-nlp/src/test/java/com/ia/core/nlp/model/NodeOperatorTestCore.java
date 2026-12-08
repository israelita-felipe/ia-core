package com.ia.core.nlp.model;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes para NodeOperator baseados nos casos de teste documentados.
 */
class NodeOperatorTestCore extends CoreBaseUnitTest {

    @Test
    void deveCalcularCossenoDeSimilaridadeEntreDoisNos() {
        // Arrange
        Node node1 = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE);
        Node node2 = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE);

        // Act
        BigDecimal coss = NodeOperator.coss(node1, node2);

        // Assert
        assertThat(coss).isNotNull();
        assertThat(coss.doubleValue()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    void deveCalcularCossenoDeNosIdenticos() {
        // Arrange
        Node node = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE);

        // Act
        BigDecimal coss = NodeOperator.coss(node, node);

        // Assert
        assertThat(coss).isNotNull();
        assertThat(coss.doubleValue()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    void deveCalcularCossenoEscalarEntreVetoresDeNos() {
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ZERO, BigDecimal.ONE,
            BigDecimal.ONE, BigDecimal.ZERO);
        Node c = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE,
            BigDecimal.ZERO, BigDecimal.ZERO);

        Node[] v1 = {a, b};
        Node[] v2 = {b, c};

        // Vetor 1: [a1,c1,t1,g1,a2,c2,t2,g2] = [1,0,0,1,0,1,1,0]
        // Vetor 2: [b1,c1,t1,g1,b2,c2,t2,g2] = [0,1,1,0,1,1,0,0]
        // Produto escalar: 1*0 + 0*1 + 0*1 + 1*0 + 0*1 + 1*1 + 1*0 + 0*0 = 1
        // Norma 1: sqrt(1^2+0^2+0^2+1^2+0^2+1^2+1^2+0^2) = sqrt(4) = 2
        // Norma 2: sqrt(0^2+1^2+1^2+0^2+1^2+1^2+0^2+0^2) = sqrt(4) = 2
        // Cosseno: 1/(2*2) = 0.25
        BigDecimal expected = BigDecimal.valueOf(1)
            .divide(BigDecimal.valueOf(4), MathContext.DECIMAL128);

        BigDecimal actual = NodeOperator.cossEscalar(v1, v2);

        assertThat(actual).isEqualByComparingTo(expected);
    }

    @Test
    void deveCompletarVetorMenorComIdentidadeSemAlterarEntradas() {
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ZERO, BigDecimal.ONE,
            BigDecimal.ONE, BigDecimal.ZERO);
        Node[] one = {a};
        Node[] two = {a, b};

        Node[] oneResult = NodeOperator.operateImplication(one);
        Node[] twoResult = NodeOperator.operateImplication(two);

        assertThat(oneResult).hasSize(1);
        assertThat(twoResult).hasSize(1);
        assertThat(one).containsExactly(a);
        assertThat(two).containsExactly(a, b);
    }

    @Test
    void deveManterIdentidadeQuandoNaoForPaddingTerminal() {
        Node a = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.ONE,
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ONE, BigDecimal.valueOf(2),
            BigDecimal.ONE, BigDecimal.ZERO);

        Node[] result = NodeOperator.operateImplication(
            new Node[] {a, NodeOperator.IDENTITY, b});

        assertThat(result).hasSize(2);
    }

    @Test
    void deveRejeitarEntradasNulasOuVazias() {
        assertThatThrownBy(() -> NodeOperator.operateImplication((Node[]) null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(new Node[0]))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(
            new Node[] {NodeOperator.IDENTITY, null, NodeOperator.IDENTITY}))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveExpandirGruposDisjuntivosComPaddingIdentidade() {
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.valueOf(2),
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ONE, BigDecimal.ZERO,
            BigDecimal.valueOf(3), BigDecimal.ONE);
        Node c = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.ONE,
            BigDecimal.ONE, BigDecimal.valueOf(3));
        Node d = Node.valueOf(BigDecimal.valueOf(3), BigDecimal.valueOf(2),
            BigDecimal.ONE, BigDecimal.valueOf(4));

        Node[] result = NodeOperator.operateImplication(new Node[][] {{a, b}, {c, d}});

        assertThat(result).hasSize(2);
    }

    @Test
    void gruposUnitariosDevemCoincidirComTermosSimples() {
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.valueOf(2),
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ONE, BigDecimal.ZERO,
            BigDecimal.valueOf(3), BigDecimal.ONE);
        Node c = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.ONE,
            BigDecimal.ONE, BigDecimal.valueOf(3));

        Node[] simple = NodeOperator.operateImplication(new Node[] {a, b, c});
        Node[] grouped = NodeOperator.operateImplication(
            new Node[][] {{a}, {b}, {c}});

        assertThat(grouped).hasSize(simple.length);
        for (int i = 0; i < simple.length; i++) {
            assertThat(grouped[i].getG()).isEqualByComparingTo(simple[i].getG());
            assertThat(grouped[i].getA()).isEqualByComparingTo(simple[i].getA());
            assertThat(grouped[i].getT()).isEqualByComparingTo(simple[i].getT());
            assertThat(grouped[i].getC()).isEqualByComparingTo(simple[i].getC());
        }
    }

    @Test
    void deveRejeitarMatrizDeGruposInvalida() {
        assertThatThrownBy(() -> NodeOperator.operateImplication((Node[][]) null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(new Node[0][]))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(
            new Node[][] {null}))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(
            new Node[][] {new Node[0]}))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NodeOperator.operateImplication(
            new Node[][] {{NodeOperator.IDENTITY, null}}))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deveRejeitarNormalizacaoDeResultadoNulo() {
        Node zero = Node.valueOf(BigDecimal.ZERO, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ZERO);

        assertThatThrownBy(() -> NodeOperator.operateImplication(
            new Node[] {zero, NodeOperator.IDENTITY, NodeOperator.IDENTITY}))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void deveOperateImplicationReduzirOuManterTamanhoEmChamadasRecursivas() {
        // Arrange
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.valueOf(2),
            BigDecimal.valueOf(3), BigDecimal.valueOf(4));
        Node b = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.valueOf(3),
            BigDecimal.valueOf(4), BigDecimal.valueOf(5));
        Node c = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.valueOf(3),
            BigDecimal.valueOf(4), BigDecimal.valueOf(5));
        Node d = Node.valueOf(BigDecimal.valueOf(2), BigDecimal.valueOf(3),
            BigDecimal.valueOf(4), BigDecimal.valueOf(5));

        // Primeira chamada
        Node[] resultado1 = NodeOperator.operateImplication(new Node[] {a, b, c, d});

        // Segunda chamada com o resultado da primeira
        Node[] resultado2 = NodeOperator.operateImplication(resultado1);

        // Terceira chamada com o resultado da segunda
        Node[] resultado3 = NodeOperator.operateImplication(resultado2);

        // Assert
        assertThat(resultado1).isNotNull();
        assertThat(resultado2).isNotNull();
        assertThat(resultado3).isNotNull();

        // Verificar se o tamanho diminui ou se mantém (não deve aumentar indefinidamente)
        assertThat(resultado2.length).isLessThanOrEqualTo(resultado1.length);
        assertThat(resultado3.length).isLessThanOrEqualTo(resultado2.length);
    }

    @Test
    void deveOperateImplicationTerCrescimentoLimitadoEMesmasDimensoes() {
        // Arrange
        Node a = Node.valueOf(BigDecimal.ONE, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ONE);
        Node b = Node.valueOf(BigDecimal.ZERO, BigDecimal.ONE,
            BigDecimal.ONE, BigDecimal.ZERO);

        // Primeira chamada com 2 nós
        Node[] resultado1 = NodeOperator.operateImplication(new Node[] {a, b});

        // Segunda chamada com o resultado
        Node[] resultado2 = NodeOperator.operateImplication(resultado1);

        // Terceira chamada com o resultado
        Node[] resultado3 = NodeOperator.operateImplication(resultado2);

        // Assert - o tamanho deve ser reduzido ou mantido, não crescer indefinidamente
        assertThat(resultado1.length).isGreaterThanOrEqualTo(1);
        assertThat(resultado2.length).isLessThanOrEqualTo(resultado1.length);
        assertThat(resultado3.length).isLessThanOrEqualTo(resultado2.length);

        // Todos devem ter exatamente 4 componentes (g, a, t, c)
        for (Node node : resultado1) {
            assertThat(node.getG()).isNotNull();
            assertThat(node.getA()).isNotNull();
            assertThat(node.getT()).isNotNull();
            assertThat(node.getC()).isNotNull();
        }
    }
}