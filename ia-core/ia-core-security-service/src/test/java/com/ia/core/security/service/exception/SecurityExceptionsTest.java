package com.ia.core.security.service.exception;

import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes das exceções de segurança: código do usuário e mensagem.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Exceções de segurança")
class SecurityExceptionsTest {

    @Test
    @DisplayName("InvalidPasswordException carrega o código do usuário")
    void invalidPasswordException() {
        InvalidPasswordException exception = new InvalidPasswordException("joao");

        assertThat(exception).isInstanceOf(ServiceException.class);
        assertThat(exception.getUserCode()).isEqualTo("joao");
        assertThat(exception.getMessage()).contains("joao");
    }

    @Test
    @DisplayName("UserNotFountException carrega o código do usuário")
    void userNotFountException() {
        UserNotFountException exception = new UserNotFountException("joao");

        assertThat(exception).isInstanceOf(ServiceException.class);
        assertThat(exception.getUserCode()).isEqualTo("joao");
    }
}
