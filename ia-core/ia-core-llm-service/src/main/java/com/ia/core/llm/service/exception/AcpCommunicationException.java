package com.ia.core.llm.service.exception;

import com.ia.core.service.exception.ServiceException;

/**
 * Exceção de domínio lançada em falhas de comunicação com um agente via protocolo ACP.
 * <p>
 * Encapsula erros de conexão, timeout, respostas HTTP 4xx/5xx e falhas de protocolo
 * ocorridas durante o envio de requisições {@link AcpChatRequest} a um agente ACP.
 * Permite identificação programática do tipo de falha através do código de erro
 * padronizado {@value #ERROR_CODE}.
 *
 * @see AcpClient
 * @see ServiceException
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AcpCommunicationException extends ServiceException {

    private static final long serialVersionUID = 1L;

    /**
     * Código de erro padronizado para falhas de comunicação ACP.
     */
    public static final String ERROR_CODE = "llm.acp.communication.error";

    /**
     * Constrói a exceção com código de erro e mensagem descritiva.
     * <p>
     * A mensagem é repassada para a coleção de erros da {@link ServiceException} de
     * modo que {@link #getMessage()} retorne a mensagem informada, além do código de
     * erro ser mantido em {@link #getErrorCode()}.
     *
     * @param errorCode código de erro que identifica o tipo de falha de comunicação
     * @param message   mensagem descritiva do erro
     */
    public AcpCommunicationException(String errorCode, String message) {
        super(errorCode, message);
        if (message != null && !message.isEmpty()) {
            add(message);
        }
    }

    /**
     * Constrói a exceção com código de erro, mensagem descritiva e causa.
     *
     * @param errorCode código de erro que identifica o tipo de falha de comunicação
     * @param message   mensagem descritiva do erro
     * @param cause     causa original da exceção
     */
    public AcpCommunicationException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
        if (message != null && !message.isEmpty()) {
            add(message);
        }
    }
}
