package com.ia.core.security.view.config;

import com.ia.core.view.config.feign.FeignConfig;
import com.ia.core.view.feign.RefreshTokenHandler;
import com.ia.core.view.feign.TokenExpiredHandler;
import feign.Contract;
import feign.Feign;
import feign.codec.Decoder;
import feign.codec.Encoder;
import feign.codec.ErrorDecoder;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração Feign padrão do reactor de segurança.
 * <p>
 * Estende {@link FeignConfig} e liga os handlers de refresh automático
 * ({@link RefreshTokenHandler} / {@code RefreshTokenFeignInvocationHandler}) e de
 * logout automático ({@link TokenExpiredHandler} /
 * {@code ExpiredTokenFeignInvocationHandler}) por padrão, sem exigir que cada
 * aplicação consumidora sobrescreva os métodos de provedor.
 * <p>
 * O {@link Feign.Builder} é prototype porque o Spring Cloud OpenFeign o muta
 * por cliente (logger, encoder, decoder, contract, interceptors); os providers
 * são resolvidos de forma lazy durante a criação/invocação dos handlers.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see FeignConfig
 * @see com.ia.core.view.feign.RefreshTokenFeignInvocationHandler
 * @see com.ia.core.view.feign.ExpiredTokenFeignInvocationHandler
 */
@Configuration(proxyBeanMethods = false)
public class SecurityFeignConfig extends FeignConfig {

    private final ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider;
    private final List<TokenExpiredHandler> tokenExpiredHandlerProvider;

    /**
     * Constrói a configuração com os provedores dos handlers de autenticação.
     *
     * @param refreshTokenHandlerProvider  provedor de {@link RefreshTokenHandler}
     * @param tokenExpiredHandlerProvider  lista de {@link TokenExpiredHandler} (vazia se nenhum)
     */
    public SecurityFeignConfig(ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider,
                               List<TokenExpiredHandler> tokenExpiredHandlerProvider) {
        this.refreshTokenHandlerProvider = refreshTokenHandlerProvider;
        this.tokenExpiredHandlerProvider = tokenExpiredHandlerProvider != null ? List.copyOf(tokenExpiredHandlerProvider) : List.of();
    }

    @Override
    protected ObjectProvider<RefreshTokenHandler> refreshTokenHandlerProvider() {
        return refreshTokenHandlerProvider;
    }

    @Override
    protected List<TokenExpiredHandler> tokenExpiredHandlerProvider() {
        return tokenExpiredHandlerProvider;
    }

    /**
     * Builder Feign com os handlers de refresh/token expirado ligados.
     *
     * @return novo {@link Feign.Builder} por injeção (prototype)
     */
    @Override
    @Bean
    @org.springframework.context.annotation.Scope("prototype")
    @ConditionalOnMissingBean(Feign.Builder.class)
    public Feign.Builder feignBuilder() {
        return super.feignBuilder();
    }

    @Override
    @Bean
    @ConditionalOnMissingBean(Encoder.class)
    public Encoder encoder() {
        return super.encoder();
    }

    @Override
    @Bean
    @ConditionalOnMissingBean(Decoder.class)
    public Decoder decoder() {
        return super.decoder();
    }

    @Override
    @Bean
    @ConditionalOnMissingBean(ErrorDecoder.class)
    public ErrorDecoder errorDecoder() {
        return super.errorDecoder();
    }

    @Override
    @Bean
    @ConditionalOnMissingBean(Contract.class)
    public Contract feignContract() {
        return super.feignContract();
    }
}
