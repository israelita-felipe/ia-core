package com.ia.core.security.view.authentication;

import com.ia.core.view.feign.TokenExpiredHandler;
import com.ia.core.view.feign.UIContextHolder;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementação de {@link TokenExpiredHandler} que executa logout limpo
 * quando o token expira e o refresh não é possível.
 * <p>
 * Aciona o fallback de logout do {@link TokenRefreshManager}, que limpa
 * todo o estado de autenticação, exibe notificação amigável ao usuário e
 * redireciona para a página de login.
 *
 * <p>
 * Este handler é um bean singleton: a dependência {@link TokenRefreshManager}
 * tem escopo de sessão Vaadin e é resolvida via {@link ObjectProvider} apenas
 * quando {@link #handleTokenExpired()} é invocado, ou seja, durante uma
 * requisição real com sessão ativa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenRefreshManager#handleRefreshFailure(UI, String)
 * @see TokenExpiredHandler
 */
@Component
public class SecurityTokenExpiredHandler implements TokenExpiredHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityTokenExpiredHandler.class);

    private final ObjectProvider<TokenRefreshManager> tokenRefreshManagerProvider;

    /**
     * Constrói o handler com o provedor do gerenciador de refresh de token.
     *
     * @param tokenRefreshManagerProvider provedor do gerenciador de refresh da sessão atual
     */
    @Autowired
    public SecurityTokenExpiredHandler(ObjectProvider<TokenRefreshManager> tokenRefreshManagerProvider) {
        this.tokenRefreshManagerProvider = tokenRefreshManagerProvider;
    }

    /**
     * Resolve o {@link TokenRefreshManager} da sessão corrente.
     *
     * @return gerenciador da sessão corrente ou {@code null} quando não há sessão Vaadin ativa
     */
    private TokenRefreshManager getTokenRefreshManager(UI ui) {
        VaadinSession previous = VaadinSession.getCurrent();
        try {
            if (ui != null && ui.getSession() != null) {
                VaadinSession.setCurrent(ui.getSession());
            }
            return tokenRefreshManagerProvider.getIfAvailable();
        } catch (RuntimeException e) {
            log.warn("Sessão Vaadin inativa ao resolver TokenRefreshManager: {}", e.getMessage());
            return null;
        } finally {
            VaadinSession.setCurrent(previous);
        }
    }

    /**
     * Realiza logout do usuário devido a token expirado ou inválido.
     * <p>
     * Aciona o fallback de logout que limpa todo o estado de autenticação,
     * exibe notificação e redireciona para a página de login.
     */
    @Override
    public void handleTokenExpired() {
        // UI.getCurrent() pode ser null em threads assíncronas (ex.: métodos
        // @Resilient executados no pool do executor). Nesse caso, usa-se a UI
        // propagada via UIContextHolder pelo mecanismo de contexto da resiliência.
        UI current = UI.getCurrent();
        UI ui = current != null ? current : UIContextHolder.getCurrentUI();
        String mensagem = "Sua sessão expirou. Faça login novamente.";

        if (ui == null) {
            TokenRefreshManager tokenRefreshManager = getTokenRefreshManager(null);
            if (tokenRefreshManager != null) {
                tokenRefreshManager.handleRefreshFailure(null, mensagem);
            }
            return;
        }

        if (current == ui) {
            // Já na thread da UI: executa direto (notificação e redirecionamento).
            TokenRefreshManager tokenRefreshManager = getTokenRefreshManager(ui);
            if (tokenRefreshManager != null) {
                tokenRefreshManager.handleRefreshFailure(ui, mensagem);
            }
            return;
        }

        // Thread assíncrona: agenda a limpeza/notificação/redirecionamento na
        // thread da UI, pois Vaadin só permite manipular a UI a partir dela.
        // O TokenRefreshManager (escopo de sessão) é resolvido dentro da thread
        // da UI, onde a VaadinSession está vinculada.
        log.debug("UI obtida via contexto de resiliência; agendando logout na thread da UI");
        try {
            ui.access(() -> {
                TokenRefreshManager tokenRefreshManager = getTokenRefreshManager(ui);
                if (tokenRefreshManager != null) {
                    tokenRefreshManager.handleRefreshFailure(ui, mensagem);
                }
            });
        } catch (Exception e) {
            log.warn("Não foi possível agendar logout na thread da UI: {}", e.getMessage());
            TokenRefreshManager tokenRefreshManager = getTokenRefreshManager(null);
            if (tokenRefreshManager != null) {
                tokenRefreshManager.handleRefreshFailure(null, mensagem);
            }
        }
    }
}
