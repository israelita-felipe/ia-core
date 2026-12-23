package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;
import com.ia.core.security.service.lgpd.spi.SubjectDataProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes complementares de {@link LgpdAccessService}: coleta de dados junto
 * aos provedores, tolerância a falhas e dossiê de portabilidade.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdAccessService")
class LgpdAccessServiceCoverageTest {

    @Mock
    private LgpdForgettablePayloadRepositoryPort payloadRepository;

    @Mock
    private SubjectDataProvider providerComDados;

    @Mock
    private SubjectDataProvider providerSemDados;

    @Mock
    private SubjectDataProvider providerComFalha;

    private LgpdAccessService service() {
        return new LgpdAccessService(
            List.of(providerComDados, providerSemDados, providerComFalha), payloadRepository);
    }

    @Test
    @DisplayName("Coleta dados dos provedores, ignorando nulos e falhas")
    void requestAccess() throws Exception {
        when(providerComDados.getSubjectData("titular"))
            .thenReturn(new SubjectDataProvider.SubjectData("titular", "User", "dados"));
        when(providerSemDados.getSubjectData("titular")).thenReturn(null);
        when(providerComFalha.getSubjectData("titular"))
            .thenThrow(new SubjectDataProvider.SubjectDataProviderException("falha"));

        LgpdAccessService.SubjectDataDossier dossier = service().requestAccess("titular");

        assertThat(dossier.getDataSubjectId()).isEqualTo("titular");
        assertThat(dossier.getEntityData()).containsEntry("User", "dados").hasSize(1);
        assertThat(dossier.getGeneratedAt()).isNotNull();
    }

    @Test
    @DisplayName("Portabilidade serializa o dossiê em JSON")
    void requestPortability() throws Exception {
        when(providerComDados.getSubjectData("titular"))
            .thenReturn(new SubjectDataProvider.SubjectData("titular", "User", "dados"));
        when(providerSemDados.getSubjectData("titular")).thenReturn(null);
        when(providerComFalha.getSubjectData("titular")).thenReturn(null);

        String json = service().requestPortability("titular");

        assertThat(json)
            .startsWith("{")
            .contains("\"dataSubjectId\":\"titular\"")
            .contains("\"entities\":{\"User\":dados}");
    }

    @Test
    @DisplayName("Dossiê expõe seus dados por entidade")
    void dossier() {
        LgpdAccessService.SubjectDataDossier dossier = new LgpdAccessService.SubjectDataDossier("titular");
        dossier.addEntityData("User", "dados");

        assertThat(dossier.getEntityData()).containsEntry("User", "dados");
        assertThat(dossier.getDataSubjectId()).isEqualTo("titular");
        assertThat(dossier.getGeneratedAt()).isNotNull();
    }
}
