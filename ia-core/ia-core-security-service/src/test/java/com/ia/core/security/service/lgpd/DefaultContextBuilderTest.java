package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.service.dto.DTO;
import com.ia.core.security.model.functionality.OperationEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link DefaultContextBuilder}: população do mapa de detalhes do
 * usuário via consumer registrado (R2 — contrato do
 * {@code LogOperationService.setUserDetails}, centralizado na configuração de
 * autenticação) e fallback sem consumer.
 */
class DefaultContextBuilderTest {

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    static class PessoaDTO implements DTO<Long> {
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @Test
    void newContext_comConsumer_devePopularMapaECamposDoUsuario() {
        DefaultContextBuilder builder = new DefaultContextBuilder();
        builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-REST");
            map.put(userNameLabel, "Nome REST");
        });

        AuditContext<PessoaDTO> context = builder.newContext(
            null, new PessoaDTO(), "Pessoa", 7L, OperationEnum.CREATE);

        assertThat(context.getUserDetails())
            .containsEntry(UserDetailsKeys.USER_CODE_PARAMETER, "COD-REST")
            .containsEntry(UserDetailsKeys.USER_NAME_PARAMETER, "Nome REST");
        assertThat(context.getUserName()).isEqualTo("Nome REST");
        assertThat(context.getUserCode()).isEqualTo("COD-REST");
        assertThat(context.getUserId()).isEqualTo("COD-REST");
        assertThat(context.getUserCodeFromDetails()).isEqualTo("COD-REST");
    }

    @Test
    void newContext_semConsumer_deveManterFallbackAnonymous() {
        DefaultContextBuilder builder = new DefaultContextBuilder();

        AuditContext<PessoaDTO> context = builder.newContext(
            null, new PessoaDTO(), "Pessoa", 7L, OperationEnum.CREATE);

        assertThat(context.getUserDetails()).isEmpty();
        assertThat(context.getUserName()).isEqualTo("anonymous");
        assertThat(context.getUserCode()).isEqualTo("anonymous");
    }

    @Test
    void newContext_explicito_devePrevalecerSobreMapa() {
        DefaultContextBuilder builder = new DefaultContextBuilder();
        builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-MAPA");
            map.put(userNameLabel, "Nome Mapa");
        });

        AuditContext<PessoaDTO> context = builder.newContext(
            null, new PessoaDTO(), "Pessoa", 7L, OperationEnum.UPDATE,
            "Nome Explícito", "COD-EXP", "user-explicito", null, null, null, null, null);

        assertThat(context.getUserName()).isEqualTo("Nome Explícito");
        assertThat(context.getUserCode()).isEqualTo("COD-EXP");
        assertThat(context.getUserId()).isEqualTo("user-explicito");
    }
}
