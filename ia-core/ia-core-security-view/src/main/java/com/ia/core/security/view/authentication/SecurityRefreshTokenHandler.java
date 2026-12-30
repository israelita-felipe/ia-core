package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.view.feign.RefreshTokenHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementação de {@link RefreshTokenHandler} que usa o
 * {@link AuthenticationDetails} para renovar o token de acesso.
 * <p>
 * Delegada a renovação real para o {@link TokenRefreshManager}, que
 * implementa controle de concorrência via {@code ReentrantLock}, garantindo
 * que apenas uma renovação de token seja executada por vez.
 * <p>
 * O {@link AuthenticationDetails} é resolvido via {@link ObjectProvider} para
 * permitir que este handler seja um bean singleton enquanto o
 * {@code BibliaAuthenticationDetails} tem escopo {@code @VaadinSessionScope}.
 * A resolução ocorre apenas quando os métodos são invocados, ou seja, durante
 * uma requisição real com sessão Vaadin ativa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuthenticationDetails
 * @see TokenRefreshManager
 * @see RefreshTokenHandler
 */
@Component
public class SecurityRefreshTokenHandler implements RefreshTokenHandler {

    private final ObjectProvider<AuthenticationDetails> authenticationDetailsProvider;
    private final TokenRefreshManager tokenRefreshManager;

    /**
     * Constrói o handler com um provedor de detalhes de autenticação corrente
     * e o gerenciador de refresh.
     *
     * @param authenticationDetailsProvider provedor de detalhes da autenticação corrente
     * @param tokenRefreshManager           gerenciador de refresh de token
     */
    @Autowired
    public SecurityRefreshTokenHandler(ObjectProvider<AuthenticationDetails> authenticationDetailsProvider,
                                       TokenRefreshManager tokenRefreshManager) {
        this.authenticationDetailsProvider = authenticationDetailsProvider;
        this.tokenRefreshManager = tokenRefreshManager;
    }

    /**
     * Realiza o refresh do access token usando o refresh token real do request
     * (quando presente) ou o refresh token armazenado no
     * {@link AuthenticationDetails}.
     *
     * @param request requisição contendo o refresh token
     */
    @Override
    public void refreshAccessToken(AuthenticationRequest request) {
        AuthenticationDetails authenticationDetails = authenticationDetailsProvider.getIfAvailable();
        if (authenticationDetails == null) {
            return;
        }
        if (request != null && request.getRefreshToken() != null
            && !request.getRefreshToken().isBlank()) {
            authenticationDetails.refreshAccessToken(request);
        } else {
            authenticationDetails.refreshAccessToken();
        }
    }

    /**
     * Retorna o refresh token atual do {@link AuthenticationDetails}.
     *
     * @return refresh token atual ou {@code null} se não houver
     */
    @Override
    public String getRefreshToken() {
        AuthenticationDetails authenticationDetails = authenticationDetailsProvider.getIfAvailable();
        return authenticationDetails != null ? authenticationDetails.getRefreshToken() : null;
    }

    /**
     * Verifica se há refresh token disponível para refresh.
     *
     * @return {@code true} se refresh token estiver disponível, {@code false} caso contrário
     */
    @Override
    public boolean hasRefreshToken() {
        AuthenticationDetails authenticationDetails = authenticationDetailsProvider.getIfAvailable();
        return authenticationDetails != null && authenticationDetails.hasRefreshToken();
    }

    /**
     * Verifica se há usuário autenticado na sessão.
     *
     * @return {@code true} se houver usuário autenticado, {@code false} caso contrário
     */
    @Override
    public boolean isAuthenticated() {
        AuthenticationDetails authenticationDetails = authenticationDetailsProvider.getIfAvailable();
        return authenticationDetails != null && authenticationDetails.isAuthenticated();
    }
}
