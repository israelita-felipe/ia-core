package com.ia.core.view.feign;

import feign.InvocationHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Factory de {@link InvocationHandler} do Feign que adiciona suporte a refresh
 * automático de token JWT em caso de expiração.
 *
 * <p>Esta factory encapsula o handler padrão do Feign e o envolve com
 * {@link RefreshTokenFeignInvocationHandler}, permitindo que requisições que
 * falhem por token expirado sejam automaticamente retentadas após um refresh
 * bem-sucedido.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see InvocationHandlerFactory
 * @see RefreshTokenFeignInvocationHandler
 */
public class RefreshTokenFeignInvocationHandlerFactory implements InvocationHandlerFactory {

    private final InvocationHandlerFactory delegate;
    private final ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider;

    /**
     * Constrói a factory com delegado e provedor de handler de refresh.
     *
     * @param delegate                factory original de handlers do Feign
     * @param refreshTokenHandlerProvider provedor de {@link RefreshTokenHandler}
     */
    public RefreshTokenFeignInvocationHandlerFactory(InvocationHandlerFactory delegate,
                                                     ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider) {
        this.delegate = delegate;
        this.refreshTokenHandlerProvider = refreshTokenHandlerProvider;
    }

    @Override
    public InvocationHandler create(feign.Target target, Map<Method, InvocationHandlerFactory.MethodHandler> options) {
        InvocationHandler defaultHandler = delegate.create(target, options);
        return new RefreshTokenFeignInvocationHandler(
                defaultHandler,
                refreshTokenHandlerProvider
        );
    }
}
