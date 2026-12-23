package com.ia.core.security.service.crypto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários de {@link EncryptionException}: código de erro derivado do
 * nome da classe e preservação de mensagem/causa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("EncryptionException")
class EncryptionExceptionTest {

    @Test
    @DisplayName("Construtor com mensagem define o código de erro ENCRYPTION")
    void construtorComMensagem() {
        EncryptionException exception = new EncryptionException("falha");

        assertThat(exception).hasMessage("falha");
        assertThat(exception.getErrorCode()).isEqualTo("ENCRYPTION");
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("Construtor com mensagem e causa preserva a causa original")
    void construtorComMensagemECausa() {
        IllegalStateException causa = new IllegalStateException("causa");
        EncryptionException exception = new EncryptionException("falha", causa);

        assertThat(exception).hasMessage("falha").hasCause(causa);
        assertThat(exception.getErrorCode()).isEqualTo("ENCRYPTION");
    }
}
