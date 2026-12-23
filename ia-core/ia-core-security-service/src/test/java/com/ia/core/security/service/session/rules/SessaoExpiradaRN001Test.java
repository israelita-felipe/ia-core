package com.ia.core.security.service.session.rules;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link SessaoExpiradaRN001}: identificação da regra e detecção de
 * sessão expirada por inatividade.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessaoExpiradaRN001")
class SessaoExpiradaRN001Test {

    @Mock
    private Translator translator;

    private SessaoExpiradaRN001 rule;

    @BeforeEach
    void setUp() {
        rule = new SessaoExpiradaRN001(translator);
    }

    @Test
    @DisplayName("Código, nome e descrição da regra")
    void identificacao() {
        when(translator.getTranslation(UserTranslator.RULE.SESSAO_EXPIRADA + ".name")).thenReturn("Sessão expirada");
        when(translator.getTranslation(UserTranslator.RULE.SESSAO_EXPIRADA + ".description")).thenReturn("Descrição");

        assertThat(rule.getCode()).isEqualTo("SESSION_RN001");
        assertThat(rule.getName()).isEqualTo("Sessão expirada");
        assertThat(rule.getDescription()).isEqualTo("Descrição");
        assertThat(rule.getTranslator()).isSameAs(translator);
    }

    @Test
    @DisplayName("validate não adiciona erros (regra de runtime)")
    void validateSemErros() {
        ValidationResult result = ValidationResult.create();
        UserDTO dto = UserDTO.builder().userCode("joao").build();

        rule.validate(dto, result);
        rule.validate(null, result);

        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("Sessão sem último acesso ou com mais de 30 minutos expirou")
    void sessaoExpirada() {
        assertThat(rule.isSessionExpired(null)).isTrue();
        assertThat(rule.isSessionExpired(LocalDateTime.now().minusMinutes(31))).isTrue();
    }

    @Test
    @DisplayName("Acesso recente não expirou")
    void sessaoAtiva() {
        assertThat(rule.isSessionExpired(LocalDateTime.now().minusMinutes(10))).isFalse();
    }
}
