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
 * autenticação) e comportamento sem consumer.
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
    void fluent_build_comConsumer_devePopularMapaECamposDoUsuario() {
        DefaultContextBuilder<PessoaDTO> builder = new DefaultContextBuilder<>();
        builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-REST");
            map.put(userNameLabel, "Nome REST");
        });

        AuditContext<PessoaDTO> context = builder
            .oldValue(null)
            .newValue(new PessoaDTO())
            .entityType("Pessoa")
            .entityId(7L)
            .operation(OperationEnum.CREATE)
            .build();

        assertThat(context).isNotNull();
        assertThat(context.getUserDetails())
            .containsEntry(UserDetailsKeys.USER_CODE_PARAMETER, "COD-REST")
            .containsEntry(UserDetailsKeys.USER_NAME_PARAMETER, "Nome REST");
        assertThat(context.getUserName()).isEqualTo("Nome REST");
        assertThat(context.getUserCode()).isEqualTo("COD-REST");
        assertThat(context.getUserCodeFromDetails()).isEqualTo("COD-REST");
    }

    @Test
    void fluent_build_semConsumer_userNameUserCodeNulos() {
        DefaultContextBuilder<PessoaDTO> builder = new DefaultContextBuilder();

        AuditContext<PessoaDTO> context = builder
            .oldValue(null)
            .newValue(new PessoaDTO())
            .entityType("Pessoa")
            .entityId(7L)
            .operation(OperationEnum.CREATE)
            .build();

        assertThat(context).isNotNull();
        assertThat(context.getUserDetails()).isEmpty();
        assertThat(context.getUserName()).isNull();
        assertThat(context.getUserCode()).isNull();
    }

    @Test
    void fluent_build_comConsumer_eCamposAdicionais() {
        DefaultContextBuilder<PessoaDTO> builder = new DefaultContextBuilder<>();
        builder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-MAPA");
            map.put(userNameLabel, "Nome Mapa");
        });

        AuditContext<PessoaDTO> context = builder
            .oldValue(null)
            .newValue(new PessoaDTO())
            .entityType("Pessoa")
            .entityId(7L)
            .operation(OperationEnum.UPDATE)
            .executionContext("PessoaService#update")
            .sourceIp("192.168.1.1")
            .build();

        assertThat(context).isNotNull();
        assertThat(context.getUserName()).isEqualTo("Nome Mapa");
        assertThat(context.getUserCode()).isEqualTo("COD-MAPA");
        assertThat(context.getExecutionContext()).isEqualTo("PessoaService#update");
        assertThat(context.getSourceIp()).isEqualTo("192.168.1.1");
    }

    @Test
    void copy_deveCriarBuilderLimpoComMesmoConsumer() {
        DefaultContextBuilder<PessoaDTO> configurado = new DefaultContextBuilder<>();
        configurado.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-COPY");
            map.put(userNameLabel, "Nome COPY");
        });

        PessoaDTO primeiro = new PessoaDTO();
        ContextBuilder<PessoaDTO> primeiroBuilder = configurado.copy();
        AuditContext<PessoaDTO> primeiroContexto = primeiroBuilder
            .oldValue(null)
            .newValue(primeiro)
            .entityType("Pessoa")
            .entityId(1L)
            .operation(OperationEnum.CREATE)
            .build();

        ContextBuilder<PessoaDTO> segundoBuilder = configurado.copy();
        AuditContext<PessoaDTO> segundoContexto = segundoBuilder
            .oldValue(null)
            .newValue(null)
            .entityType("Pessoa")
            .entityId(2L)
            .operation(OperationEnum.READ)
            .build();

        assertThat(primeiroContexto.getNewValue()).isSameAs(primeiro);
        assertThat(primeiroContexto.getEntityId()).isEqualTo(1L);
        assertThat(segundoContexto.getNewValue()).isNull();
        assertThat(segundoContexto.getEntityId()).isEqualTo(2L);
        assertThat(segundoContexto.getUserCode()).isEqualTo("COD-COPY");
        assertThat(segundoContexto.getUserName()).isEqualTo("Nome COPY");
    }
}
