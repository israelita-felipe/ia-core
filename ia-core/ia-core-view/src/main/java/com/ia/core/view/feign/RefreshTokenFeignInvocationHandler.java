package com.ia.core.view.feign;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import feign.InvocationHandlerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;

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
 * <p>Requisições de autenticação ({@code /refresh}, {@code /authenticate} e
 * {@code /firstuser}) não são interceptadas, evitando reentrância no refresh.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see RefreshTokenHandler
 */
public class RefreshTokenFeignInvocationHandler implements InvocationHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RefreshTokenFeignInvocationHandler.class);

    private static final String INVALID_TOKEN_INDICATOR = "invalid token";
    private static final Set<String> AUTH_METHOD_NAMES = Set.of(
        "refreshToken", "authenticate", "createFirstUser");
    private static final Set<String> AUTH_PATHS = Set.of(
        "/refresh", "/authenticate", "/firstuser");
    private static final ThreadLocal<Boolean> REFRESH_IN_PROGRESS = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private final InvocationHandler delegate;
    private final ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider;

    /**
     * Constrói o handler com delegado e provedor de handler de refresh.
     *
     * @param delegate                     handler original do Feign
     * @param refreshTokenHandlerProvider  provedor de {@link RefreshTokenHandler}
     */
    public RefreshTokenFeignInvocationHandler(InvocationHandler delegate,
                                              ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider) {
        this.delegate = delegate;
        this.refreshTokenHandlerProvider = refreshTokenHandlerProvider;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (isRefreshInProgress() || isAuthEndpoint(method)) {
            return delegate.invoke(proxy, method, args);
        }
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

        String refreshToken = refreshTokenHandler.getRefreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            log.error("Refresh token vazio. Propaga exceção de token expirado.");
            throw originalException;
        }

        try {
            AuthenticationRequest refreshRequest = new AuthenticationRequest(refreshToken);
            REFRESH_IN_PROGRESS.set(Boolean.TRUE);
            refreshTokenHandler.refreshAccessToken(refreshRequest);
            log.info("Refresh token executado com sucesso. Nova access token obtida.");
        } catch (Exception refreshException) {
            log.error("Falha ao executar refresh token. Propaga exceção original.", refreshException);
            throw originalException;
        } finally {
            REFRESH_IN_PROGRESS.remove();
        }

        try {
            return delegate.invoke(proxy, method, args);
        } catch (ExpiredJwtException retryException) {
            log.error("Token ainda inválido após refresh. Propaga exceção.", retryException);
            throw retryException;
        } catch (RuntimeException retryException) {
            if (isInvalidTokenError(retryException)) {
                log.error("Token ainda inválido após refresh. Propaga exceção.", retryException);
            }
            throw retryException;
        }
    }

    private boolean isRefreshInProgress() {
        return Boolean.TRUE.equals(REFRESH_IN_PROGRESS.get());
    }

    private boolean isAuthEndpoint(Method method) {
        if (method == null) {
            return false;
        }
        if (AUTH_METHOD_NAMES.contains(method.getName())) {
            return true;
        }
        RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
        if (mapping == null) {
            return false;
        }
        return matchesAuthPath(mapping.value()) || matchesAuthPath(mapping.path());
    }

    private boolean matchesAuthPath(String[] paths) {
        if (paths == null) {
            return false;
        }
        return Arrays.stream(paths)
            .filter(path -> path != null && !path.isBlank())
            .anyMatch(path -> AUTH_PATHS.stream().anyMatch(path::contains));
    }

    private boolean isInvalidTokenError(Exception e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains(INVALID_TOKEN_INDICATOR);
    }
}
