package com.ia.core.security.view.authentication;

import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.service.translator.Translator;
import com.vaadin.flow.component.UI;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Gerenciador de refresh token para a camada view.
 * <p>
 * Responsável por gerenciar o refresh proativo de tokens de acesso
 * antes que expirem, garantindo uma experiência contínua para o usuário.
 * <p>
 * Implementa controle de concorrência para garantir que apenas uma renovação
 * de token seja executada por vez, evitando múltiplas chamadas concorrentes
 * ao endpoint de refresh.
 * <p>
 * O {@link AuthenticationDetails} é resolvido via {@link ObjectProvider} para
 * permitir que este gerenciador seja um bean singleton enquanto o
 * {@code BibliaAuthenticationDetails} tem escopo {@code @VaadinSessionScope}.
 * <p>
 * A chave de assinatura JWT é obtida via {@link JwtUtil#getSigningKey()},
 * que lê o segredo da variável de ambiente {@code JWT_SECRET}.
 *
 * @author Israel Araújo
 */
@Component
public class TokenRefreshManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenRefreshManager.class);

    private static final long REFRESH_THRESHOLD_MINUTES = 5;
    private static final long REFRESH_CHECK_INTERVAL_MINUTES = 1;

    private final ObjectProvider<AuthenticationDetails> authenticationDetailsProvider;
    private final Translator translator;
    private final Timer refreshTimer;
    private final ReentrantLock refreshLock = new ReentrantLock();

    private volatile long accessTokenExpirationMillis = -1;

    /**
     * Constrói o gerenciador com um provedor de detalhes de autenticação corrente
     * e tradutor.
     *
     * @param authenticationDetailsProvider provedor de detalhes da autenticação corrente
     * @param translator                    tradutor para mensagens internacionalizadas
     */
    @Autowired
    public TokenRefreshManager(ObjectProvider<AuthenticationDetails> authenticationDetailsProvider,
                               Translator translator) {
        this.authenticationDetailsProvider = authenticationDetailsProvider;
        this.translator = translator;
        this.refreshTimer = new Timer("TokenRefreshTimer", true);
    }

    private AuthenticationDetails getAuthenticationDetails() {
        return authenticationDetailsProvider.getIfAvailable();
    }

    /**
     * Inicia o monitoramento proativo de refresh token.
     */
    public void startProactiveRefresh() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        if (authenticationDetails == null || !authenticationDetails.hasRefreshToken()) {
            log.warn("Refresh token não disponível, monitoramento proativo não iniciado");
            return;
        }

        long checkInterval = TimeUnit.MINUTES.toMillis(REFRESH_CHECK_INTERVAL_MINUTES);
        refreshTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    if (shouldRefreshToken()) {
                        log.info("Iniciando refresh proativo do access token");
                        refreshAccessTokenWithLock();
                        log.info("Access token renovado com sucesso");
                    }
                } catch (Exception e) {
                    log.error("Erro ao renovar access token proativamente: {}", e.getLocalizedMessage(), e);
                    stopProactiveRefresh();
                }
            }
        }, checkInterval, checkInterval);

        log.info("Monitoramento proativo de refresh token iniciado");
    }

    /**
     * Para o monitoramento proativo de refresh token.
     */
    public void stopProactiveRefresh() {
        refreshTimer.cancel();
        log.info("Monitoramento proativo de refresh token parado");
    }

    /**
     * Verifica se o token deve ser renovado.
     * O token é renovado se estiver próximo de expirar (dentro do threshold),
     * baseado na expiração real do JWT (claim exp).
     *
     * @return true se o token deve ser renovado, false caso contrário
     */
    private boolean shouldRefreshToken() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        if (authenticationDetails == null || !authenticationDetails.isAuthenticated()) {
            return false;
        }

        String token = authenticationDetails.getToken();
        if (token == null || token.isEmpty()) {
            return false;
        }

        long expirationMillis = JwtUtil.extractExpiration(token, JwtUtil.getSigningKey());
        if (expirationMillis <= 0) {
            // Não foi possível extrair a expiração, assume que não precisa renovar
            return false;
        }

        long now = System.currentTimeMillis();
        long thresholdMillis = TimeUnit.MINUTES.toMillis(REFRESH_THRESHOLD_MINUTES);

        // Renova se o token expira dentro do threshold ou já expirou
        return (expirationMillis - now) <= thresholdMillis;
    }

    /**
     * Executa o refresh de token com controle de concorrência.
     * Apenas uma renovação é executada por vez; outras chamadas concorrentes
     * aguardam o lock e reutilizam o token renovado.
     */
    private void refreshAccessTokenWithLock() {
        if (refreshLock.tryLock()) {
            try {
                AuthenticationDetails authenticationDetails = getAuthenticationDetails();
                if (authenticationDetails != null) {
                    authenticationDetails.refreshAccessToken();
                    // Atualiza a expiração do token após renovação bem-sucedida
                    String newToken = authenticationDetails.getToken();
                    if (newToken != null && !newToken.isEmpty()) {
                        long expiration = JwtUtil.extractExpiration(newToken, JwtUtil.getSigningKey());
                        if (expiration > 0) {
                            accessTokenExpirationMillis = expiration;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Erro ao renovar access token: {}", e.getLocalizedMessage(), e);
                throw e;
            } finally {
                refreshLock.unlock();
            }
        } else {
            // Outra thread está renovando; aguarda e reutiliza o token
            log.debug("Outra thread está renovando o token, aguardando conclusão");
            refreshLock.lock();
            try {
                // Token já foi renovado pela outra thread, nada a fazer
            } finally {
                refreshLock.unlock();
            }
        }
    }

    /**
     * Tenta renovar o token de acesso de forma reativa (após erro 401).
     *
     * @return true se o refresh foi bem-sucedido, false caso contrário
     */
    public boolean tryReactiveRefresh() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        if (authenticationDetails == null || !authenticationDetails.hasRefreshToken()) {
            log.warn("Refresh token não disponível para refresh reativo");
            return false;
        }

        try {
            log.info("Iniciando refresh reativo do access token");
            refreshAccessTokenWithLock();
            log.info("Access token renovado com sucesso");
            return true;
        } catch (Exception e) {
            log.error("Erro ao renovar access token reativamente: {}", e.getLocalizedMessage(), e);
            return false;
        }
    }

    /**
     * Limpa os tokens e para o monitoramento.
     */
    public void clearTokens() {
        stopProactiveRefresh();
        accessTokenExpirationMillis = -1;
        log.info("Tokens limpos e monitoramento parado");
    }

    /**
     * Trata a falha de renovação de token, forçando logout limpo.
     *
     * @param ui interface do usuário para notificação e redirecionamento
     * @param mensagem mensagem opcional para exibir ao usuário
     */
    public void handleRefreshFailure(UI ui, String mensagem) {
        stopProactiveRefresh();
        clearTokens();

        String msg;
        if (mensagem != null && !mensagem.isEmpty()) {
            msg = mensagem;
        } else if (translator != null) {
            msg = translator.getTranslation(
                "token.refresh.session.expired",
                java.util.Locale.getDefault());
        } else {
            msg = "Sessão expirada. Faça login novamente.";
        }
        log.warn(msg);

        if (ui != null) {
            com.vaadin.flow.component.notification.Notification.show(
                msg,
                5000,
                com.vaadin.flow.component.notification.Notification.Position.TOP_CENTER
            );
            ui.getPage().setLocation("login");
        }
    }

    /**
     * Retorna a data de expiração do token atual.
     *
     * @return timestamp de expiração em milissegundos, ou -1 se não houver token
     */
    public long getAccessTokenExpirationMillis() {
        return accessTokenExpirationMillis;
    }
}
