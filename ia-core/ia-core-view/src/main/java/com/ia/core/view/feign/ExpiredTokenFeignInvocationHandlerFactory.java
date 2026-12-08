package com.ia.core.view.feign;

import feign.InvocationHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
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
    private final ObjectProvider<TokenExpiredHandler> tokenExpiredHandlerProvider;

    /**
     * Constrói a factory com delegado e provedor de handler de token expirado.
     *
     * @param delegate                    factory original de handlers do Feign
     * @param tokenExpiredHandlerProvider provedor de {@link TokenExpiredHandler}
     */
    public ExpiredTokenFeignInvocationHandlerFactory(InvocationHandlerFactory delegate,
                                                     ObjectProvider<TokenExpiredHandler> tokenExpiredHandlerProvider) {
        this.delegate = delegate;
        this.tokenExpiredHandlerProvider = tokenExpiredHandlerProvider;
    }

    @Override
    public InvocationHandler create(feign.Target target, Map<Method, InvocationHandlerFactory.MethodHandler> options) {
        InvocationHandler defaultHandler = delegate.create(target, options);
        return new ExpiredTokenFeignInvocationHandler(
                defaultHandler,
                tokenExpiredHandlerProvider
        );
    }
}
