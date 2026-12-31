package com.ia.core.view.feign;

import feign.InvocationHandlerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import com.vaadin.flow.component.UI;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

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
 * <p>Requisições de autenticação ({@code /refresh}, {@code /authenticate} e
 * {@code /firstuser}) não são interceptadas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see TokenExpiredHandler
 */
public class ExpiredTokenFeignInvocationHandler implements InvocationHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpiredTokenFeignInvocationHandler.class);

    private static final String INVALID_TOKEN_INDICATOR = "invalid token";
    private static final Set<String> AUTH_METHOD_NAMES = Set.of(
        "refreshToken", "authenticate", "createFirstUser");
    private static final Set<String> AUTH_PATHS = Set.of(
        "/refresh", "/authenticate", "/firstuser");

    private final InvocationHandler delegate;
    private final List<TokenExpiredHandler> tokenExpiredHandlers;

    /**
     * Constrói o handler com delegado e a lista de handlers de token expirado.
     * <p>
     * Aceita zero, um ou v\u00e1rios {@link TokenExpiredHandler}. Com v\u00e1rios beans
     * registrados no contexto, todos s\u00e3o acionados (cada um em seu pr\u00f3prio
     * try/catch), evitando o {@code NoUniqueBeanDefinitionException} que
     * {@link org.springframework.beans.factory.ObjectProvider#getIfAvailable()}
     * lançaria quando mais de um bean estivesse disponível.
     *
     * @param delegate             handler original do Feign
     * @param tokenExpiredHandlers handlers de {@link TokenExpiredHandler} (vazio se nenhum)
     */
    public ExpiredTokenFeignInvocationHandler(InvocationHandler delegate,
                                              List<TokenExpiredHandler> tokenExpiredHandlers) {
        this.delegate = delegate;
        this.tokenExpiredHandlers = tokenExpiredHandlers != null ? List.copyOf(tokenExpiredHandlers) : List.of();
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (isAuthEndpoint(method)) {
            return delegate.invoke(proxy, method, args);
        }
        // Captura a UI corrente antes da chamada Feign assíncrona, para que
        // o SecurityTokenExpiredHandler possa redirecionar para o login mesmo
        // quando UI.getCurrent() for null na thread do CompletableFuture.
        // Preserva uma UI já propagada pelo contexto de resiliência: quando a
        // chamada roda em thread de executor, UI.getCurrent() é null e não deve
        // sobrescrever (nem limpar) a UI definida pelo
        // SecurityContextPropagatingResilienceAspectContext.
        UI previousUI = UIContextHolder.getCurrentUI();
        UI currentUI = UI.getCurrent();
        boolean replaced = false;
        if (currentUI != null && currentUI != previousUI) {
            UIContextHolder.setCurrentUI(currentUI);
            replaced = true;
        }
        try {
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
        } finally {
            if (replaced) {
                if (previousUI != null) {
                    UIContextHolder.setCurrentUI(previousUI);
                } else {
                    UIContextHolder.clear();
                }
            }
        }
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

    private void handleTokenExpired(Exception exception) {
        if (tokenExpiredHandlers.isEmpty()) {
            log.warn("Nenhum TokenExpiredHandler disponível. Apenas propagando exceção.");
            return;
        }
        log.info("{} TokenExpiredHandler(s) registrado(s) para tratar token expirado.", tokenExpiredHandlers.size());
        for (TokenExpiredHandler handler : tokenExpiredHandlers) {
            try {
                handler.handleTokenExpired();
            } catch (Exception e) {
                log.error("Falha ao executar TokenExpiredHandler {}. Propagando exceção original.",
                        handler.getClass().getName(), e);
            }
        }
    }

    private boolean isInvalidTokenError(Exception e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains(INVALID_TOKEN_INDICATOR);
    }
}
