package com.ia.core.security.service.lgpd.anonymization;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes complementares de anonimização: enum de estratégias e ramos ainda
 * não cobertos de {@link KAnonymityAnonymizationStrategy}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Anonimização")
class AnonymizationCoverageTest {

    @Test
    @DisplayName("StrategyType expõe todas as estratégias disponíveis")
    void strategyType() {
        assertThat(AnonymizationStrategy.StrategyType.values()).containsExactly(
            AnonymizationStrategy.StrategyType.K_ANONYMITY,
            AnonymizationStrategy.StrategyType.GENERALIZATION,
            AnonymizationStrategy.StrategyType.PERTURBATION,
            AnonymizationStrategy.StrategyType.CRYPTO_SHRED);
        assertThat(AnonymizationStrategy.StrategyType.valueOf("K_ANONYMITY"))
            .isEqualTo(AnonymizationStrategy.StrategyType.K_ANONYMITY);
        assertThat(AnonymizationStrategy.StrategyType.values())
            .extracting(Enum::name)
            .contains("GENERALIZATION", "PERTURBATION", "CRYPTO_SHRED");
    }

    @Test
    @DisplayName("K-anonimato usa k=5 por padrão")
    void kPadrao() {
        assertThat(new KAnonymityAnonymizationStrategy().getK()).isEqualTo(5);
        assertThat(new KAnonymityAnonymizationStrategy(7).getK()).isEqualTo(7);
    }

    @Test
    @DisplayName("K-anonimato não suporta tipo nulo")
    void supportsNulo() {
        assertThat(new KAnonymityAnonymizationStrategy().supports(null)).isFalse();
    }

    @Test
    @DisplayName("K-anonimato trata valor nulo e tipos não generalizáveis")
    void valoresNaoGeneralizaveis() {
        KAnonymityAnonymizationStrategy strategy = new KAnonymityAnonymizationStrategy();

        assertThat(strategy.anonymize(null)).isNull();
        Boolean valor = Boolean.TRUE;
        assertThat(strategy.anonymize(valor)).isSameAs(valor);
    }

    @Test
    @DisplayName("K-anonimato generaliza Long e Double")
    void generalizaNumeros() {
        KAnonymityAnonymizationStrategy strategy = new KAnonymityAnonymizationStrategy();

        assertThat(strategy.anonymize(123L)).isEqualTo(120L);
        assertThat(strategy.anonymize(123.4d)).isEqualTo(120.0d);
        assertThat(strategy.anonymize((short) 7)).isEqualTo((short) 7);
    }
}
