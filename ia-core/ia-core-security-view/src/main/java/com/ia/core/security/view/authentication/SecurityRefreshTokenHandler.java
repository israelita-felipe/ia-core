package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.view.feign.RefreshTokenHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementação de {@link RefreshTokenHandler} que usa o
 * {@link AuthenticationDetails} para renovar o token de acesso.
 * <p>
 * Delegada a renovação real para o {@link TokenRefreshManager}, que
 * implementa controle de concorrência via {@code ReentrantLock}, garantindo
 * que apenas uma renovação de token seja executada por vez.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuthenticationDetails
 * @see TokenRefreshManager
 * @see RefreshTokenHandler
 */
@Component
public class SecurityRefreshTokenHandler implements RefreshTokenHandler {

    private final AuthenticationDetails authenticationDetails;
    private final TokenRefreshManager tokenRefreshManager;

    /**
     * Constrói o handler com os detalhes de autenticação e gerenciador de refresh.
     *
     * @param authenticationDetails detalhes da autenticação corrente
     * @param tokenRefreshManager   gerenciador de refresh de token
     */
    @Autowired
    public SecurityRefreshTokenHandler(AuthenticationDetails authenticationDetails,
                                       TokenRefreshManager tokenRefreshManager) {
        this.authenticationDetails = authenticationDetails;
        this.tokenRefreshManager = tokenRefreshManager;
    }

    /**
     * Realiza o refresh do access token usando o refresh token armazenado.
     * A renovação é executada com controle de concorrência via
     * {@link TokenRefreshManager#refreshAccessTokenWithLock()}.
     *
     * @param request requisição contendo o refresh token (não utilizado diretamente,
     *                o refresh token é obtido do {@link AuthenticationDetails})
     */
    @Override
    public void refreshAccessToken(AuthenticationRequest request) {
        authenticationDetails.refreshAccessToken();
    }

    /**
     * Verifica se há refresh token disponível para refresh.
     *
     * @return {@code true} se refresh token estiver disponível, {@code false} caso contrário
     */
    @Override
    public boolean hasRefreshToken() {
        return authenticationDetails.hasRefreshToken();
    }

    /**
     * Verifica se há usuário autenticado na sessão.
     *
     * @return {@code true} se houver usuário autenticado, {@code false} caso contrário
     */
    @Override
    public boolean isAuthenticated() {
        return authenticationDetails.isAuthenticated();
    }
}
