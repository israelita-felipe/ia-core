package com.ia.core.security.view.authentication;

import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.service.translator.Translator;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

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
 * {@code AuthenticationDetails} tem escopo de sessão Vaadin.
 * <p>
 * O timer de verificação periódica é recriável: após um logout (que para o
 * monitoramento) um novo login reagenda o timer sem {@code IllegalStateException}.
 * <p>
 * A expiração é extraída do claim {@code exp} real do JWT via
 * {@link JwtUtil#extractExpiration(String, javax.crypto.SecretKey)}.
 *
 * @author Israel Araújo
 */
@Component
@VaadinSessionScope
public class TokenRefreshManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenRefreshManager.class);

    private static final long REFRESH_THRESHOLD_MINUTES = 5;
    private static final long REFRESH_CHECK_INTERVAL_MINUTES = 1;
    private static final String LOGIN_LOCATION = "/login";

    private final ObjectProvider<AuthenticationDetails> authenticationDetailsProvider;
    private final Translator translator;
    private final ReentrantLock refreshLock = new ReentrantLock();
    private final Object timerLock = new Object();

    private volatile Timer refreshTimer;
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
    }

    private AuthenticationDetails getAuthenticationDetails() {
        return authenticationDetailsProvider.getIfAvailable();
    }

    /**
     * Inicia o monitoramento proativo de refresh token de forma idempotente.
     * <p>
     * Se o monitoramento já estiver ativo, não cria uma nova tarefa. Após uma
     * parada ({@link #stopProactiveRefresh()} / {@link #clearTokens()}), cria um
     * novo {@link Timer} permitindo novo login.
     */
    public void startProactiveRefresh() {
        AuthenticationDetails authenticationDetails = getAuthenticationDetails();
        if (authenticationDetails == null || !authenticationDetails.hasRefreshToken()) {
            log.warn("Refresh token não disponível, monitoramento proativo não iniciado");
            return;
        }

        synchronized (timerLock) {
            if (refreshTimer != null) {
                log.debug("Monitoramento proativo de refresh token já está ativo");
                return;
            }

            Timer timer = new Timer("TokenRefreshTimer", true);
            long checkInterval = TimeUnit.MINUTES.toMillis(REFRESH_CHECK_INTERVAL_MINUTES);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    runScheduledRefresh();
                }
            }, checkInterval, checkInterval);
            refreshTimer = timer;
        }

        log.info("Monitoramento proativo de refresh token iniciado");
    }

    /**
     * Executa uma verificação periódica do refresh proativo.
     * <p>
     * Renova o access token quando dentro do threshold e aciona o logout
     * automático limpo em caso de falha.
     */
    void runScheduledRefresh() {
        try {
            if (shouldRefreshToken()) {
                log.info("Iniciando refresh proativo do access token");
                refreshAccessTokenWithLock();
                log.info("Access token renovado com sucesso");
            }
        } catch (Exception e) {
            log.error("Erro ao renovar access token proativamente: {}", e.getLocalizedMessage(), e);
            handleRefreshFailure(currentUiOrNull(), null);
        }
    }

    /**
     * Para o monitoramento proativo de refresh token, liberando o timer para
     * ser recriado em um próximo login.
     */
    public void stopProactiveRefresh() {
        Timer timer;
        synchronized (timerLock) {
            timer = refreshTimer;
            refreshTimer = null;
        }
        if (timer != null) {
            timer.cancel();
        }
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
            handleRefreshFailure(currentUiOrNull(), null);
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
     * Trata a falha de renovação de token, executando logout automático limpo.
     * <p>
     * Limpa o {@link AuthenticationDetails} (via provedor) quando disponível,
     * removendo {@code SecurityContextHolder}, invalidando a {@code HttpSession}
     * existente e parando o monitoramento. Fora da thread/contexto da UI não
     * lança exceção; quando há UI, notifica o usuário e redireciona para
     * {@code /login}.
     *
     * @param ui       interface do usuário para notificação e redirecionamento
     * @param mensagem mensagem opcional para exibir ao usuário
     */
    public void handleRefreshFailure(UI ui, String mensagem) {
        stopProactiveRefresh();
        accessTokenExpirationMillis = -1;

        clearAuthenticationState();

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
            try {
                com.vaadin.flow.component.notification.Notification.show(
                    msg,
                    5000,
                    com.vaadin.flow.component.notification.Notification.Position.TOP_CENTER
                );
                ui.getPage().setLocation(LOGIN_LOCATION);
            } catch (Exception e) {
                log.warn("Não foi possível notificar ou redirecionar a UI: {}", e.getLocalizedMessage());
            }
        }
    }

    private void clearAuthenticationState() {
        try {
            AuthenticationDetails authenticationDetails = getAuthenticationDetails();
            if (authenticationDetails != null) {
                authenticationDetails.clearAuthentication();
            }
        } catch (Exception e) {
            log.warn("Não foi possível limpar AuthenticationDetails: {}",
                e.getLocalizedMessage());
        } finally {
            // Garante a limpeza do contexto mesmo sem AuthenticationDetails ou em falha.
            SecurityContextHolder.clearContext();
        }
    }

    private UI currentUiOrNull() {
        try {
            return UI.getCurrent();
        } catch (Exception e) {
            return null;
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
