package com.ia.core.model;

import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de lógica para BaseEntity cobrindo cenários não cobertos anteriormente.
 */
@DisplayName("BaseEntity Logic Tests")
class BaseEntityLogicTest extends CoreBaseUnitTest {

    static class TestEntity extends BaseEntity {
    }

    @Nested
    @DisplayName("equals")
    class EqualsTests {

        @Test
        @DisplayName("Mesma instância deve ser igual")
        void mesmaInstanciaDeveSerIgual() {
            TestEntity entity = new TestEntity();
            assertThat(entity.equals(entity)).isTrue();
        }


        @Test
        @DisplayName("Instâncias com mesmo id não-nulo devem ser iguais")
        void instanciasComMesmoIdNaoNuloDevemSerIguais() {
            TestEntity e1 = new TestEntity();
            e1.setId(42L);
            TestEntity e2 = new TestEntity();
            e2.setId(42L);
            assertThat(e1.equals(e2)).isTrue();
            assertThat(e2.equals(e1)).isTrue();
        }

        @Test
        @DisplayName("Instâncias com ids diferentes não-nulos não são iguais")
        void instanciasComIdsDiferentesNaoSaoIguais() {
            TestEntity e1 = new TestEntity();
            e1.setId(1L);
            TestEntity e2 = new TestEntity();
            e2.setId(2L);
            assertThat(e1.equals(e2)).isFalse();
            assertThat(e2.equals(e1)).isFalse();
        }

        @Test
        @DisplayName("Uma com id nulo e outra com id não-nulo não são iguais")
        void umaComIdNuloEOutraComIdNaoNuloNaoSaoIguais() {
            TestEntity e1 = new TestEntity();
            TestEntity e2 = new TestEntity();
            e2.setId(1L);
            assertThat(e1.equals(e2)).isFalse();
            assertThat(e2.equals(e1)).isFalse();
        }

        @Test
        @DisplayName("Objeto de outra classe não é igual")
        void objetoDeOutraClasseNaoEIgual() {
            TestEntity entity = new TestEntity();
            String other = "not an entity";
            assertThat(entity.equals(other)).isFalse();
        }

        @Test
        @DisplayName("Null não é igual")
        void nullNaoEIgual() {
            TestEntity entity = new TestEntity();
            assertThat(entity.equals(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("hashCode")
    class HashCodeTests {

        @Test
        @DisplayName("Entidades com mesmo id devem ter mesmo hashCode")
        void entidadesComMesmoIdDevemTerMesmoHashCode() {
            TestEntity e1 = new TestEntity();
            e1.setId(100L);
            TestEntity e2 = new TestEntity();
            e2.setId(100L);
            assertThat(e1.hashCode()).isEqualTo(e2.hashCode());
        }

        @Test
        @DisplayName("Entidades com ids diferentes devem ter hashCode diferente (provavelmente)")
        void entidadesComIdsDiferentesDevemTerHashCodeDiferente() {
            TestEntity e1 = new TestEntity();
            e1.setId(1L);
            TestEntity e2 = new TestEntity();
            e2.setId(2L);
            // Não é garantido, mas altamente provável para ids distintos
            assertThat(e1.hashCode()).isNotEqualTo(e2.hashCode());
        }

        @Test
        @DisplayName("Entidades com id nulo devem ter hashCode estável")
        void entidadesComIdNuloDevemTerHashCodeEstavel() {
            TestEntity e1 = new TestEntity();
            int hash1 = e1.hashCode();
            int hash2 = e1.hashCode();
            assertThat(hash1).isEqualTo(hash2);
        }
    }

    @Nested
    @DisplayName("compareTo")
    class CompareToTests {

        @Test
        @DisplayName("Id nulo é menor que id não-nulo")
        void idNuloEMenorQueIdNaoNulo() {
            TestEntity e1 = new TestEntity();
            TestEntity e2 = new TestEntity();
            e2.setId(1L);
            assertThat(e1.compareTo(e2)).isNegative();
            assertThat(e2.compareTo(e1)).isPositive();
        }

        @Test
        @DisplayName("Ids não-nulos são comparados numericamente")
        void idsNaoNulosSaoComparadosNumericamente() {
            TestEntity e1 = new TestEntity();
            e1.setId(5L);
            TestEntity e2 = new TestEntity();
            e2.setId(10L);
            assertThat(e1.compareTo(e2)).isNegative();
            assertThat(e2.compareTo(e1)).isPositive();
        }

        @Test
        @DisplayName("Ids iguais resultam em comparação zero")
        void idsIguaisResultamEmComparacaoZero() {
            TestEntity e1 = new TestEntity();
            e1.setId(7L);
            TestEntity e2 = new TestEntity();
            e2.setId(7L);
            assertThat(e1.compareTo(e2)).isZero();
        }

        @Test
        @DisplayName("Ambos com id nulo resultam em comparação zero")
        void ambosComIdNuloResultamEmComparacaoZero() {
            TestEntity e1 = new TestEntity();
            TestEntity e2 = new TestEntity();
            assertThat(e1.compareTo(e2)).isZero();
        }

        @Test
        @DisplayName("Null é tratado como maior que id nulo")
        void nullTratadoComoMaiorQueIdNulo() {
            TestEntity e1 = new TestEntity();
            assertThat(e1.compareTo(null)).isPositive();
        }
    }
}
