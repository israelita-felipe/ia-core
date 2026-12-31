package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.view.feign.RefreshTokenHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementação de {@link RefreshTokenHandler} que usa o
 * {@link AuthenticationDetails} para renovar o token de acesso.
 * <p>
 * Delegada a renovação real para o {@link AuthenticationDetails}, que
 * executa a chamada ao serviço de autenticação.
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
 * @see RefreshTokenHandler
 */
@Component
public class SecurityRefreshTokenHandler implements RefreshTokenHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityRefreshTokenHandler.class);

    private final ObjectProvider<AuthenticationDetails> authenticationDetailsProvider;

    /**
     * Constrói o handler com um provedor de detalhes de autenticação corrente.
     *
     * @param authenticationDetailsProvider provedor de detalhes da autenticação corrente
     */
    @Autowired
    public SecurityRefreshTokenHandler(ObjectProvider<AuthenticationDetails> authenticationDetailsProvider) {
        this.authenticationDetailsProvider = authenticationDetailsProvider;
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
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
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
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        return authenticationDetails != null ? authenticationDetails.getRefreshToken() : null;
    }

    /**
     * Verifica se há refresh token disponível para refresh.
     *
     * @return {@code true} se refresh token estiver disponível, {@code false} caso contrário
     */
    @Override
    public boolean hasRefreshToken() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        return authenticationDetails != null && authenticationDetails.hasRefreshToken();
    }

    /**
     * Verifica se há usuário autenticado na sessão.
     *
     * @return {@code true} se houver usuário autenticado, {@code false} caso contrário
     */
    @Override
    public boolean isAuthenticated() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        return authenticationDetails != null && authenticationDetails.isAuthenticated();
    }

    private AuthenticationDetails getAuthenticationDetails() {
        try {
            return authenticationDetailsProvider.getIfAvailable();
        } catch (RuntimeException e) {
            log.warn("Sessão Vaadin inativa ao resolver AuthenticationDetails: {}", e.getMessage());
            return null;
        }
    }
}
