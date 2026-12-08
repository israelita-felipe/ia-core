package com.ia.core.llm.service.exception;

import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para {@link AcpCommunicationException}.
 *
 * <p>Verifica o código de erro padronizado e a mensagem da exceção de domínio
 * lançada em falhas de comunicação com agentes via ACP.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class AcpCommunicationExceptionTest {

    private static final String CODIGO_ESPERADO = "llm.acp.communication.error";
    private static final String MENSAGEM_ESPERADA = "Falha na comunicação com o agente via ACP";

    @Test
    @DisplayName("Construtor armazena código de erro e mensagem")
    void construtorErroEMensagem() {
        AcpCommunicationException ex = new AcpCommunicationException(CODIGO_ESPERADO, MENSAGEM_ESPERADA);

        assertThat(ex.getErrorCode()).isEqualTo(CODIGO_ESPERADO);
        assertThat(ex.getMessage()).isEqualTo(MENSAGEM_ESPERADA);
    }

    @Test
    @DisplayName("Constante ERROR_CODE expõe o código padronizado")
    void constanteErroPadronizado() {
        assertThat(AcpCommunicationException.ERROR_CODE).isEqualTo(CODIGO_ESPERADO);
    }

    @Test
    @DisplayName("É uma exceção de serviço (ServiceException)")
    void eServiceException() {
        AcpCommunicationException ex = new AcpCommunicationException(CODIGO_ESPERADO, MENSAGEM_ESPERADA);

        assertThat(ex).isInstanceOf(ServiceException.class);
    }

    @Test
    @DisplayName("Pode ser lançada e capturada preservando código e mensagem")
    void lancarECapturar() {
        try {
            throw new AcpCommunicationException(CODIGO_ESPERADO, MENSAGEM_ESPERADA);
        } catch (AcpCommunicationException ex) {
            assertThat(ex.getErrorCode()).isEqualTo(CODIGO_ESPERADO);
            assertThat(ex.getMessage()).isEqualTo(MENSAGEM_ESPERADA);
        }
    }
}
