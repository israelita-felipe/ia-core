package com.ia.core.security.service.lgpd.spi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link SubjectDataProvider.SubjectData} e de
 * {@link SubjectDataProvider.SubjectDataProviderException}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("SubjectDataProvider")
class SubjectDataProviderTest {

    @Test
    @DisplayName("SubjectData expõe titular, entidade e dados")
    void subjectData() {
        SubjectDataProvider.SubjectData data =
            new SubjectDataProvider.SubjectData("titular", "User", "conteúdo");

        assertThat(data.getDataSubjectId()).isEqualTo("titular");
        assertThat(data.getEntityName()).isEqualTo("User");
        assertThat(data.getData()).isEqualTo("conteúdo");
    }

    @Test
    @DisplayName("SubjectDataProviderException preserva mensagem e causa")
    void exception() {
        SubjectDataProvider.SubjectDataProviderException simples =
            new SubjectDataProvider.SubjectDataProviderException("falha");
        IllegalStateException causa = new IllegalStateException("causa");
        SubjectDataProvider.SubjectDataProviderException comCausa =
            new SubjectDataProvider.SubjectDataProviderException("falha", causa);

        assertThat(simples).hasMessage("falha").hasNoCause();
        assertThat(comCausa).hasMessage("falha").hasCause(causa);
    }
}
