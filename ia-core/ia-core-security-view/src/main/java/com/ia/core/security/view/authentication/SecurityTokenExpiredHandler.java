package com.ia.core.security.view.authentication;

import com.ia.core.view.feign.TokenExpiredHandler;
import com.ia.core.view.feign.UIContextHolder;
import com.vaadin.flow.component.UI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenRefreshManager#handleRefreshFailure(UI, String)
 * @see TokenExpiredHandler
 */
@Component
public class SecurityTokenExpiredHandler implements TokenExpiredHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityTokenExpiredHandler.class);

    private final TokenRefreshManager tokenRefreshManager;

    /**
     * Constrói o handler com o gerenciador de refresh de token.
     *
     * @param tokenRefreshManager gerenciador de refresh de token
     */
    @Autowired
    public SecurityTokenExpiredHandler(TokenRefreshManager tokenRefreshManager) {
        this.tokenRefreshManager = tokenRefreshManager;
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
            log.warn("UI corrente não disponível; executando fallback de logout sem notificação visual");
            tokenRefreshManager.handleRefreshFailure(null, mensagem);
            return;
        }
        if (current == ui) {
            // Já na thread da UI: executa direto (notificação e redirecionamento).
            tokenRefreshManager.handleRefreshFailure(ui, mensagem);
            return;
        }
        // Thread assíncrona: agenda a limpeza/notificação/redirecionamento na
        // thread da UI, pois Vaadin só permite manipular a UI a partir dela.
        log.debug("UI obtida via contexto de resiliência; agendando logout na thread da UI");
        try {
            ui.access(() -> tokenRefreshManager.handleRefreshFailure(ui, mensagem));
        } catch (Exception e) {
            log.warn("Não foi possível agendar logout na thread da UI: {}", e.getMessage());
            tokenRefreshManager.handleRefreshFailure(null, mensagem);
        }
    }
}
