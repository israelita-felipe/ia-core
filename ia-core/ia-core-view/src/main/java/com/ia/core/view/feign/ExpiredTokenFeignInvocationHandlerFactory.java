package com.ia.core.view.feign;

import feign.InvocationHandlerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * Factory de {@link InvocationHandler} do Feign que adiciona suporte a tratamento
 * de token expirado quando o refresh não é possível.
 *
 * <p>Esta factory encapsula o handler padrão do Feign e o envolve com
 * {@link ExpiredTokenFeignInvocationHandler}, permitindo que requisições que
 * falhem por token expirado e não possam ser refreshadas sejam automaticamente
 * deslogadas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see ExpiredTokenFeignInvocationHandler
 */
public class ExpiredTokenFeignInvocationHandlerFactory implements InvocationHandlerFactory {

    private final InvocationHandlerFactory delegate;
    private final List<TokenExpiredHandler> tokenExpiredHandlers;

    /**
     * Constrói a factory com delegado e a lista de handlers de token expirado.
     *
     * @param delegate                    factory original de handlers do Feign
     * @param tokenExpiredHandlers        lista de {@link TokenExpiredHandler} (vazia se nenhum)
     */
    public ExpiredTokenFeignInvocationHandlerFactory(InvocationHandlerFactory delegate,
                                                     List<TokenExpiredHandler> tokenExpiredHandlers) {
        this.delegate = delegate;
        this.tokenExpiredHandlers = tokenExpiredHandlers != null ? List.copyOf(tokenExpiredHandlers) : List.of();
    }

    @Override
    public InvocationHandler create(feign.Target target, Map<Method, InvocationHandlerFactory.MethodHandler> options) {
        InvocationHandler defaultHandler = delegate.create(target, options);
        return new ExpiredTokenFeignInvocationHandler(
                defaultHandler,
                tokenExpiredHandlers
        );
    }
}
