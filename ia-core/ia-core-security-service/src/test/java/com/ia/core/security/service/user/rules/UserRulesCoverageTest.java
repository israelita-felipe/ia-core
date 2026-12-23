package com.ia.core.security.service.user.rules;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserTranslator;
import com.ia.core.security.service.user.rules.validation.SenhaMinimaCaracteresRN003;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes complementares das regras de usuário: nome/descrição das regras e
 * ramos de validação ainda não cobertos.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Regras de usuário")
class UserRulesCoverageTest {

    @Mock
    private Translator translator;

    @Test
    @DisplayName("UserCodeUnicoRN001 expõe nome/descrição e ignora DTO nulo")
    void userCodeUnico() {
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.CODIGO_UNICO + ".name")).thenReturn("Código único");
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.CODIGO_UNICO + ".description")).thenReturn("Descrição");
        UserCodeUnicoRN001 rule = new UserCodeUnicoRN001(translator);
        ValidationResult result = ValidationResult.create();

        rule.validate(null, result);

        assertThat(rule.getName()).isEqualTo("Código único");
        assertThat(rule.getDescription()).isEqualTo("Descrição");
        assertThat(rule.getTranslator()).isSameAs(translator);
        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("SenhaMinimaCaracteresRN003 expõe nome/descrição e ignora DTO nulo")
    void senhaMinima() {
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.SENHA_MINIMA + ".name")).thenReturn("Senha mínima");
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.SENHA_MINIMA + ".description")).thenReturn("Descrição");
        SenhaMinimaCaracteresRN003 rule = new SenhaMinimaCaracteresRN003(translator);
        ValidationResult result = ValidationResult.create();

        rule.validate(null, result);

        assertThat(rule.getName()).isEqualTo("Senha mínima");
        assertThat(rule.getDescription()).isEqualTo("Descrição");
        assertThat(rule.getTranslator()).isSameAs(translator);
        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("UsuarioAtivoRN002 expõe nome/descrição e valida usuário ativo")
    void usuarioAtivo() {
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.USUARIO_ATIVO + ".name")).thenReturn("Usuário ativo");
        org.mockito.Mockito.when(translator.getTranslation(UserTranslator.RULE.USUARIO_ATIVO + ".description")).thenReturn("Descrição");
        UsuarioAtivoRN002 rule = new UsuarioAtivoRN002(translator);
        ValidationResult result = ValidationResult.create();
        UserDTO dto = UserDTO.builder()
            .userCode("joao")
            .enabled(true)
            .accountNotExpired(true)
            .accountNotLocked(true)
            .credentialsNotExpired(true)
            .build();

        rule.validate(dto, result);

        assertThat(rule.getName()).isEqualTo("Usuário ativo");
        assertThat(rule.getDescription()).isEqualTo("Descrição");
        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("UsuarioAtivoRN002 registra erro para usuário expirado")
    void usuarioAtivoExpirado() {
        UsuarioAtivoRN002 rule = new UsuarioAtivoRN002(translator);
        ValidationResult result = ValidationResult.create();
        UserDTO dto = UserDTO.builder()
            .enabled(true)
            .accountNotExpired(false)
            .accountNotLocked(true)
            .credentialsNotExpired(true)
            .build();

        rule.validate(dto, result);

        assertThat(result.hasErrorLevelErrors()).isTrue();
    }
}
