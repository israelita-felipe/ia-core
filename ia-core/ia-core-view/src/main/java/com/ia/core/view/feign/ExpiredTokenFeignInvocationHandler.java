package com.ia.core.view.feign;

import feign.InvocationHandlerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * InvocationHandler do Feign que trata exceções de token expirado quando o refresh
 * não é possível ou não foi tentado.
 *
 * <p>Fluxo:
 * <ol>
 *   <li>Executa a chamada Feign original.</li>
 *   <li>Se ocorrer {@link ExpiredJwtException} ou exceção de token inválido,
 *       aciona o {@link TokenExpiredHandler} para realizar logout/limpeza.</li>
 *   <li>Propaga a exceção original para que a camada superior possa tratar se necessário.</li>
 * </ol>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see TokenExpiredHandler
 */
public class ExpiredTokenFeignInvocationHandler implements InvocationHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpiredTokenFeignInvocationHandler.class);


    private static final String INVALID_TOKEN_INDICATOR = "invalid token";

    private final InvocationHandler delegate;
    private final ObjectProvider<TokenExpiredHandler> tokenExpiredHandlerProvider;

    /**
     * Constrói o handler com delegado e provedor de handler de token expirado.
     *
     * @param delegate                handler original do Feign
     * @param tokenExpiredHandlerProvider provedor de {@link TokenExpiredHandler}
     */
    public ExpiredTokenFeignInvocationHandler(InvocationHandler delegate,
                                              ObjectProvider<TokenExpiredHandler> tokenExpiredHandlerProvider) {
        this.delegate = delegate;
        this.tokenExpiredHandlerProvider = tokenExpiredHandlerProvider;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        try {
            return delegate.invoke(proxy, method, args);
        } catch (ExpiredJwtException e) {
            log.warn("Token JWT expirado e não foi possível fazer refresh. Acionando TokenExpiredHandler...");
            handleTokenExpired(e);
            throw e;
        } catch (RuntimeException e) {
            if (isInvalidTokenError(e)) {
                log.warn("Token inválido detectado e não foi possível fazer refresh. Acionando TokenExpiredHandler...");
                handleTokenExpired(e);
                throw e;
            }
            throw e;
        }
    }

    private void handleTokenExpired(Exception exception) {
        try {
            TokenExpiredHandler handler = tokenExpiredHandlerProvider.getIfAvailable();
            if (handler != null) {
                handler.handleTokenExpired();
            } else {
                log.warn("TokenExpiredHandler não disponível. Apenas propagando exceção.");
            }
        } catch (Exception e) {
            log.error("Erro ao tratar token expirado. Propaga exceção original.", e);
        }
    }

    private boolean isInvalidTokenError(Exception e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains(INVALID_TOKEN_INDICATOR);
    }
}
