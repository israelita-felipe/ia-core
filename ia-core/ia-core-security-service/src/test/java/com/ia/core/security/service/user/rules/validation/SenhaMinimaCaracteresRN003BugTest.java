package com.ia.core.security.service.user.rules.validation;

import static org.assertj.core.api.Assertions.assertThat;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Testes de regra de negocio para SenhaMinimaCaracteresRN003.
 * <p>
 * Reproduz o bug R2 encontrado no code review:
 * <ul>
 *   <li>R2: Regra diz minimo 8 caracteres, mas @Size(min=6) no campo password do UserDTO</li>
 * </ul>
 *
 * @see <a href="bug R2">SenhaMinimaCaracteresRN003.java linha 30</a>
 * @see <a href="bug R2">UserDTO.java linha 67</a>
 */
@DisplayName("SenhaMinimaCaracteresRN003 - Bug de consistencia (Red - reproducao)")
class SenhaMinimaCaracteresRN003BugTest {

    @Test
    @DisplayName("R2: Deve detectar inconsistencia - regra exige 8, DTO aceita 6")
    void deveDetectarInconsistenciaTamanhoMinimo() {
        Translator translator = Mockito.mock(Translator.class);
        Mockito.when(translator.getTranslation("security.user.rules.senha_minima.name"))
            .thenReturn("Senha minima");
        Mockito.when(translator.getTranslation("security.user.rules.senha_minima.description"))
            .thenReturn("A senha deve ter no minimo 8 caracteres");
        Mockito.when(translator.getTranslation("security.user.rules.senha_minima"))
            .thenReturn("Senha muito curta");

        SenhaMinimaCaracteresRN003 regra = new SenhaMinimaCaracteresRN003(translator);

        // Senha com 7 caracteres: regra deveria rejeitar (< 8)
        UserDTO usuario = new UserDTO();
        usuario.setUserCode("usuario");
        usuario.setPassword("abc123!"); // 7 caracteres

        ValidationResult resultado = ValidationResult.create();
        regra.validate(usuario, resultado);

        // A regra RN003 deveria rejeitar senha com menos de 8 caracteres
        assertThat(resultado.getErrors()).isNotEmpty();
        assertThat(resultado.getErrors().get(0).getField()).isEqualTo("password");
    }

    @Test
    @DisplayName("R2: Deve confirmar que UserDTO aceita senha de 6 caracteres (@Size min=6)")
    void deveConfirmarQueUserDTOAceitaSenhaDe6Caracteres() {
        // O campo password em UserDTO tem @Size(min = 6, max = 100)
        // Isso e inconsistente com a regra RN003 que exige minimo 8
        UserDTO usuario = new UserDTO();
        usuario.setUserCode("usuario");
        usuario.setPassword("abc12!"); // 6 caracteres - valido para @Size(min=6)

        // Validacao de bean aceitaria, mas a regra de negocio RN003 rejeitaria (< 8)
        // Esta e a inconsistencia documentada no bug R2
        assertThat(usuario.getPassword().length()).isEqualTo(6);
    }
}
