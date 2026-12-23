package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Testes dos métodos default de {@link ContextBuilder}: resolução do usuário
 * via {@code SecurityContextHolder} e detecção de anotações LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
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

    private ContextBuilder builder;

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
    @DisplayName("Sem autenticação resolve como anonymous")
    void semAutenticacao() {
        assertThat(builder.resolveUserName()).isEqualTo("anonymous");
        assertThat(builder.resolveUserCode()).isEqualTo("anonymous");
    }

    @Test
    @DisplayName("Autenticação não autenticada resolve como anonymous")
    void naoAutenticado() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("joao", "senha"));

        assertThat(builder.resolveUserName()).isEqualTo("anonymous");
        assertThat(builder.resolveUserCode()).isEqualTo("anonymous");
    }

    @Test
    @DisplayName("Principal UserDetails usa o username")
    void principalUserDetails() {
        UserDetails user = new User("joao", "senha", List.of());
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(user, "senha", user.getAuthorities()));

        assertThat(builder.resolveUserName()).isEqualTo("joao");
        assertThat(builder.resolveUserCode()).isEqualTo("joao");
    }

    @Test
    @DisplayName("Principal simples usa String.valueOf")
    void principalSimples() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("joao", "senha", List.of()));

        assertThat(builder.resolveUserName()).isEqualTo("joao");
        assertThat(builder.resolveUserCode()).isEqualTo("joao");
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
