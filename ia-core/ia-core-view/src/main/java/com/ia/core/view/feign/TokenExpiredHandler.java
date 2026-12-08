package com.ia.core.view.feign;

/**
 * Interface para tratamento de logout quando o token expira.
 *
 * <p>Implementações devem realizar logout do usuário e limpar o contexto de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface TokenExpiredHandler {

    /**
     * Realiza logout do usuário devido a token expirado ou inválido.
     */
    void handleTokenExpired();
}
