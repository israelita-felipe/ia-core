package com.ia.core.view.feign;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.view.feign.RefreshTokenHandler;
import feign.InvocationHandlerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * InvocationHandler do Feign que realiza refresh automático de token quando
 * uma requisição falha com token expirado.
 *
 * <p>Fluxo:
 * <ol>
 *   <li>Executa a chamada Feign original.</li>
 *   <li>Se ocorrer {@link ExpiredJwtException} ou exceção de token inválido,
 *       tenta refresh usando o refresh token.</li>
 *   <li>Se o refresh for bem-sucedido, atualiza o token e retenta a chamada original uma única vez.</li>
 *   <li>Se o refresh falhar ou se a retentativa também falhar, propaga a exceção original.</li>
 * </ol>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see RefreshTokenService
 */
public class RefreshTokenFeignInvocationHandler implements InvocationHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RefreshTokenFeignInvocationHandler.class);


    private static final String INVALID_TOKEN_INDICATOR = "invalid token";

    private final InvocationHandler delegate;
    private final ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider;

    /**
     * Constrói o handler com delegado e provedor de handler de refresh.
     *
     * @param delegate                handler original do Feign
     * @param refreshTokenHandlerProvider provedor de {@link RefreshTokenHandler}
     */
    public RefreshTokenFeignInvocationHandler(InvocationHandler delegate,
                                              ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider) {
        this.delegate = delegate;
        this.refreshTokenHandlerProvider = refreshTokenHandlerProvider;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        try {
            return delegate.invoke(proxy, method, args);
        } catch (ExpiredJwtException e) {
            log.warn("Token JWT expirado. Tentando refresh automático...");
            return retryWithRefresh(proxy, method, args, e);
        } catch (RuntimeException e) {
            if (isInvalidTokenError(e)) {
                log.warn("Token inválido detectado. Tentando refresh automático...");
                return retryWithRefresh(proxy, method, args, e);
            }
            throw e;
        }
    }

    private Object retryWithRefresh(Object proxy, Method method, Object[] args, Exception originalException) throws Throwable {
        RefreshTokenHandler refreshTokenHandler = refreshTokenHandlerProvider.getIfAvailable();

        if (refreshTokenHandler == null || !refreshTokenHandler.isAuthenticated() || !refreshTokenHandler.hasRefreshToken()) {
            log.error("Refresh token não disponível. Propaga exceção de token expirado.");
            throw originalException;
        }

        try {
            AuthenticationRequest refreshRequest = new AuthenticationRequest(
                    refreshTokenHandler.hasRefreshToken() ? "" : null
            );
            refreshTokenHandler.refreshAccessToken(refreshRequest);
            log.info("Refresh token executado com sucesso. Nova access token obtida.");
        } catch (Exception refreshException) {
            log.error("Falha ao executar refresh token. Propaga exceção original.", refreshException);
            throw originalException;
        }

        try {
            return delegate.invoke(proxy, method, args);
        } catch (ExpiredJwtException retryException) {
            log.error("Token ainda inválido após refresh. Propaga exceção.", retryException);
            throw retryException;
        } catch (RuntimeException retryException) {
            if (isInvalidTokenError(retryException)) {
                log.error("Token ainda inválido após refresh. Propaga exceção.", retryException);
                throw retryException;
            }
            throw retryException;
        }
    }

    private boolean isInvalidTokenError(Exception e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains(INVALID_TOKEN_INDICATOR);
    }
}
