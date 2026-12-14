package com.ia.core.security.service.user.rules;

import static org.assertj.core.api.Assertions.assertThat;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Testes de regra de negocio para UsuarioAtivoRN002.
 * <p>
 * Reproduz o bug R1 encontrado no code review:
 * <ul>
 *   <li>R1: UsuarioAtivoRN002.validate nao adiciona erro ao result quando usuario esta inativo</li>
 * </ul>
 *
 * @see <a href="bug R1">UsuarioAtivoRN002.java linhas 53-59</a>
 */
@DisplayName("UsuarioAtivoRN002 - Bug de regra nao validada (Red - reproducao)")
class UsuarioAtivoRN002BugTest {

    @Test
    @DisplayName("R1: Deve adicionar erro quando usuario esta inativo (enabled=false)")
    void deveAdicionarErroQuandoUsuarioInativo() {
        Translator translator = Mockito.mock(Translator.class);
        Mockito.when(translator.getTranslation("security.user.rules.usuario_ativo"))
            .thenReturn("Usuario nao esta ativo");
        UsuarioAtivoRN002 regra = new UsuarioAtivoRN002(translator);

        UserDTO usuarioInativo = new UserDTO();
        usuarioInativo.setUserCode("usuario-inativo");
        usuarioInativo.setEnabled(false);
        usuarioInativo.setAccountNotExpired(true);
        usuarioInativo.setAccountNotLocked(true);
        usuarioInativo.setCredentialsNotExpired(true);

        ValidationResult resultado = ValidationResult.create();
        regra.validate(usuarioInativo, resultado);

        // CORRIGIDO: O metodo validate agora adiciona erro quando usuario esta inativo
        assertThat(resultado.getErrors()).isNotEmpty();
        assertThat(resultado.getErrors().get(0).getField()).isEqualTo("user");
    }

    @Test
    @DisplayName("R1: Deve adicionar erro quando usuario esta com account locked")
    void deveAdicionarErroQuandoContaBloqueada() {
        Translator translator = Mockito.mock(Translator.class);
        Mockito.when(translator.getTranslation("security.user.rules.usuario_ativo"))
            .thenReturn("Usuario nao esta ativo");
        UsuarioAtivoRN002 regra = new UsuarioAtivoRN002(translator);

        UserDTO usuarioBloqueado = new UserDTO();
        usuarioBloqueado.setUserCode("usuario-bloqueado");
        usuarioBloqueado.setEnabled(true);
        usuarioBloqueado.setAccountNotExpired(true);
        usuarioBloqueado.setAccountNotLocked(false); // bloqueado
        usuarioBloqueado.setCredentialsNotExpired(true);

        ValidationResult resultado = ValidationResult.create();
        regra.validate(usuarioBloqueado, resultado);

        // CORRIGIDO: O metodo validate agora adiciona erro quando conta esta bloqueada
        assertThat(resultado.getErrors()).isNotEmpty();
        assertThat(resultado.getErrors().get(0).getField()).isEqualTo("user");
    }

    @Test
    @DisplayName("R1: isUserActive funciona corretamente (metodo alternativo)")
    void isUserActiveDeveRetornarFalseParaUsuarioInativo() {
        Translator translator = Mockito.mock(Translator.class);
        UsuarioAtivoRN002 regra = new UsuarioAtivoRN002(translator);

        UserDTO usuarioInativo = new UserDTO();
        usuarioInativo.setEnabled(false);

        assertThat(regra.isUserActive(usuarioInativo)).isFalse();
    }
}
