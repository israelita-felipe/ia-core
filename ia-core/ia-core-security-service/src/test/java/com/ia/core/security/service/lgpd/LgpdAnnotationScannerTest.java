package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.model.lgpd.ConsentRequestDTO;
import com.ia.core.security.service.model.user.UserDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link LgpdAnnotationScanner} (R3/R4): detecção única de anotações
 * LGPD varrendo campos, hierarquia e nível de tipo, com extração da base legal.
 */
class LgpdAnnotationScannerTest {

    static class SemAnotacaoDTO {
        private String codigo;
    }

    static class BaseComPersonalDataDTO {
        @LgpdPersonalData
        private String cpf;
    }

    static class FilhaDeBaseComPersonalDataDTO extends BaseComPersonalDataDTO {
    }

    @LgpdPersonalData
    static class AnotadaNoTipoDTO {
        private String nome;
    }

    static class ComLegalBasisEmCampoDTO {
        @LgpdPersonalData
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String email;
    }

    @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONTRACT)
    static class ComLegalBasisNoTipoDTO {
        private String nome;
    }

    static class BaseLegalBasisDTO {
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.LEGAL_OBLIGATION)
        private String documento;
    }

    static class FilhaLegalBasisDTO extends BaseLegalBasisDTO {
    }

    @Test
    void scan_semAnotacao_deveRetornarTudoFalsoEVazio() {
        var result = LgpdAnnotationScanner.scan(SemAnotacaoDTO.class);

        assertThat(result.personalData()).isFalse();
        assertThat(result.legalBasis()).isFalse();
        assertThat(result.legalBasisValue()).isNull();
        assertThat(LgpdAnnotationScanner.hasAny(SemAnotacaoDTO.class)).isFalse();
        assertThat(LgpdAnnotationScanner.findLegalBasis(SemAnotacaoDTO.class)).isEmpty();
    }

    @Test
    void scan_personalDataEmSuperclasse_deveDetectarNaFilha() {
        assertThat(LgpdAnnotationScanner.hasPersonalData(FilhaDeBaseComPersonalDataDTO.class)).isTrue();
        assertThat(LgpdAnnotationScanner.hasAny(FilhaDeBaseComPersonalDataDTO.class)).isTrue();
    }

    @Test
    void scan_personalDataNoTipo_deveDetectar() {
        assertThat(LgpdAnnotationScanner.hasPersonalData(AnotadaNoTipoDTO.class)).isTrue();
    }

    @Test
    void scan_legalBasisEmCampo_deveExtrairValor() {
        var result = LgpdAnnotationScanner.scan(ComLegalBasisEmCampoDTO.class);

        assertThat(result.personalData()).isTrue();
        assertThat(result.legalBasis()).isTrue();
        assertThat(result.legalBasisValue()).isEqualTo("CONSENT");
        assertThat(LgpdAnnotationScanner.findLegalBasis(ComLegalBasisEmCampoDTO.class))
            .contains("CONSENT");
    }

    @Test
    void scan_legalBasisNoTipo_deveExtrairValor() {
        assertThat(LgpdAnnotationScanner.findLegalBasis(ComLegalBasisNoTipoDTO.class))
            .contains("CONTRACT");
    }

    @Test
    void scan_legalBasisEmSuperclasse_deveExtrairValorNaFilha() {
        assertThat(LgpdAnnotationScanner.findLegalBasis(FilhaLegalBasisDTO.class))
            .contains("LEGAL_OBLIGATION");
    }

    @Test
    void scan_dtoDeServicoAnotado_deveDetectarDadoPessoal() {
        assertThat(LgpdAnnotationScanner.hasPersonalData(UserDTO.class)).isTrue();
        assertThat(LgpdAnnotationScanner.hasAny(UserDTO.class)).isTrue();
    }

    @Test
    void scan_dtoDeConsentimento_deveExtrairBaseLegalDoTipo() {
        assertThat(LgpdAnnotationScanner.findLegalBasis(ConsentRequestDTO.class))
            .contains("CONSENT");
    }

    @Test
    void scan_classeNull_deveRetornarResultadoVazio() {
        var result = LgpdAnnotationScanner.scan(null);

        assertThat(result.personalData()).isFalse();
        assertThat(result.legalBasis()).isFalse();
        assertThat(LgpdAnnotationScanner.hasAny(null)).isFalse();
    }
}
