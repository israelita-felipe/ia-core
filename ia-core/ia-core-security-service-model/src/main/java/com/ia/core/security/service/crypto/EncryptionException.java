package com.ia.core.security.service.crypto;

/**
 * Exceção lançada para erros de criptografia/descriptografia.
 * <p>
 * Abrange falhas de cifra, chave inválida, tag de autenticação incorreta,
 * dados corrompidos e qualquer erro durante operações de {@link EncryptionService}.
 * </p>
 *
 * @author Israel Araújo
 * @version 1.0.0
 * @since 1.0.0
 */
public class EncryptionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Código de erro associado à falha de criptografia.
     */
    private final String errorCode;

    /**
     * Cria uma nova exceção com a mensagem especificada.
     *
     * @param message mensagem descritiva do erro
     */
    public EncryptionException(String message) {
        super(message);
        this.errorCode = determineErrorCode(EncryptionException.class.getSimpleName());
    }

    /**
     * Cria uma nova exceção com mensagem e causa.
     *
     * @param message mensagem descritiva do erro
     * @param cause   exceção causadora
     */
    public EncryptionException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = determineErrorCode(EncryptionException.class.getSimpleName());
    }

    /**
     * Retorna o código de erro associado à exceção.
     *
     * @return código de erro
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Determina o código de erro baseado no nome da classe.
     * <p>
     * Converte CamelCase para SCREAMING_SNAKE_CASE removendo o sufixo "Exception".
     * </p>
     *
     * @param className nome da classe
     * @return código de erro formatado
     */
    private static String determineErrorCode(String className) {
        if (className == null) {
            throw new IllegalArgumentException("className não pode ser null");
        }
        String snakeCase = className.replaceAll("(?<!^)(?=[A-Z])", "_");
        if (snakeCase.endsWith("_EXCEPTION")) {
            snakeCase = snakeCase.substring(0, snakeCase.length() - "_EXCEPTION".length());
        }
        return snakeCase.toUpperCase();
    }
}
