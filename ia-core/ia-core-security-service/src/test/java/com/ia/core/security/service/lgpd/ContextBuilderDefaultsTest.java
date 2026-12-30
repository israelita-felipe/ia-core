package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Testes dos métodos default de {@link ContextBuilder}: detecção de anotações
 * LGPD e comportamento do {@code setUserDetails} padrão (no-op).
 *
 * @author Israel Araújo
 * @since 2.0.0
 */
@DisplayName("ContextBuilder (defaults)")
class ContextBuilderDefaultsTest {

    static class DadosPessoaisDTO implements DTO<Long> {
        @com.ia.core.security.model.lgpd.annotations.LgpdPersonalData(description = "cpf")
        private String cpf;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class PessoaSemAnotacaoDTO implements DTO<Long> {
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    private ContextBuilder<DadosPessoaisDTO> builder;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        builder = mock(ContextBuilder.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Sem autenticação: sem consumer, userName/userCode ficam nulos")
    void semAutenticacaoSemConsumer() {
        DefaultContextBuilder<DadosPessoaisDTO> cb = new DefaultContextBuilder<>();
        // sem consumer registrado: userName e userCode ficam nulos
        var ctx = cb
            .oldValue(null)
            .newValue(new DadosPessoaisDTO())
            .entityType("DadosPessoais")
            .entityId(1L)
            .operation(com.ia.core.security.model.functionality.OperationEnum.READ)
            .build();

        assertThat(ctx).isNotNull();
        assertThat(ctx.getUserName()).isNull();
        assertThat(ctx.getUserCode()).isNull();
    }

    @Test
    @DisplayName("Com consumer: valores do mapa prevalecem")
    void comConsumerValoresDoMapa() {
        DefaultContextBuilder<DadosPessoaisDTO> cb = new DefaultContextBuilder<>();
        cb.setUserDetails((codeLabel, nameLabel, map) -> {
            map.put(codeLabel, "COD-123");
            map.put(nameLabel, "João Silva");
        });

        var ctx = cb
            .oldValue(null)
            .newValue(new DadosPessoaisDTO())
            .entityType("DadosPessoais")
            .entityId(1L)
            .operation(com.ia.core.security.model.functionality.OperationEnum.READ)
            .build();

        assertThat(ctx).isNotNull();
        assertThat(ctx.getUserName()).isEqualTo("João Silva");
        assertThat(ctx.getUserCode()).isEqualTo("COD-123");
    }

    @Test
    @DisplayName("hasPersonalDataAnnotations detecta anotações LGPD")
    void hasPersonalDataAnnotations() {
        assertThat(builder.hasPersonalDataAnnotations(null)).isFalse();
        assertThat(builder.hasPersonalDataAnnotations(new PessoaSemAnotacaoDTO())).isFalse();
        assertThat(builder.hasPersonalDataAnnotations(new DadosPessoaisDTO())).isTrue();
    }

    @Test
    @DisplayName("setUserDetails padrão é no-op")
    void setUserDetailsPadrao() {
        builder.setUserDetails((codeLabel, nameLabel, map) -> {
            map.put(codeLabel, "COD");
            map.put(nameLabel, "Nome");
        });

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(UserDetailsKeys.USER_CODE_PARAMETER).isNotBlank();
    }
}
