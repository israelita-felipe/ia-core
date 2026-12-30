package com.ia.core.view.feign;

import com.ia.core.security.model.authentication.AuthenticationRequest;

/**
 * Interface para refresh de token de acesso.
 *
 * <p>Implementações devem usar o refresh token armazenado na sessão para
 * obter um novo access token e atualizar o contexto de segurança.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface RefreshTokenHandler {

    /**
     * Realiza o refresh do access token usando o refresh token disponível.
     *
     * @param request requisição contendo o refresh token
     */
    void refreshAccessToken(AuthenticationRequest request);

    /**
     * Retorna o refresh token atual, quando disponível.
     *
     * @return refresh token atual ou {@code null} se não houver
     */
    default String getRefreshToken() {
        return null;
    }

    /**
     * Verifica se há refresh token disponível para refresh.
     *
     * @return {@code true} se refresh token estiver disponível, {@code false} caso contrário
     */
    boolean hasRefreshToken();

    /**
     * Verifica se há usuário autenticado na sessão.
     *
     * @return {@code true} se houver usuário autenticado, {@code false} caso contrário
     */
    boolean isAuthenticated();
}
