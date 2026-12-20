package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regressão de {@link AuditContext#hasPersonalDataAnnotations()}:
 * a varredura da hierarquia deve terminar (sem loop) e encontrar anotações
 * em superclasses distantes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class AuditContextTest {

    static class BaseSemAnotacaoDTO implements DTO<Long> {
        private String codigo;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class IntermediarioDTO extends BaseSemAnotacaoDTO {
    }

    static class FolhaDTO extends IntermediarioDTO {
    }

    static class BaseComAnotacaoDTO implements DTO<Long> {
        @LgpdPersonalData
        private String cpf;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class FolhaComHerancaDTO extends BaseComAnotacaoDTO {
    }

    @Test
    void hasPersonalDataAnnotations_hierarquiaSemAnotacao_deveRetornarFalseETerminar() {
        AuditContext<FolhaDTO> context = new AuditContext<>();
        context.setNewValue(new FolhaDTO());

        assertThat(context.hasPersonalDataAnnotations()).isFalse();
    }

    @Test
    void hasPersonalDataAnnotations_anotacaoNaSuperclasse_deveRetornarTrue() {
        AuditContext<FolhaComHerancaDTO> context = new AuditContext<>();
        context.setNewValue(new FolhaComHerancaDTO());

        assertThat(context.hasPersonalDataAnnotations()).isTrue();
    }
}
