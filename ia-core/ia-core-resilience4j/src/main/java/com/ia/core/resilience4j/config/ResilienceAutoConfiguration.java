package com.ia.core.resilience4j.config;

import com.ia.core.resilience4j.aspect.ResilienceAspect;
import com.ia.core.resilience4j.aspect.ResilienceExecutionChainBuilder;
import com.ia.core.resilience4j.aspect.ResilienceFallbackHandler;
import com.ia.core.resilience4j.fallback.FallbackStrategyRegistry;
import com.ia.core.resilience4j.metrics.ResilienceMetrics;
import com.ia.core.resilience4j.registry.ResilienceRegistry;
import com.ia.core.resilience4j.template.ResilienceTemplate;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Auto-configuration of the Resilience4j skill.
 *
 * <p>Registers all necessary beans for the resilience functionality,
 * including registries, aspect, template and metrics.</p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Configuration
@EnableAspectJAutoProxy
@EnableConfigurationProperties(ResilienceProperties.class)
public class ResilienceAutoConfiguration {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ResilienceAutoConfiguration.class);


    /**
     * Executa resiliência registro.
     *
     * @param properties propriedades
     * @return resiliência registro
     */
    @Bean
    @ConditionalOnMissingBean
    public ResilienceRegistry resilienceRegistry(ResilienceProperties properties) {
        log.info("Creating ResilienceRegistry");
        return new ResilienceRegistry(properties);
    }

    /**
     * Executa fallback estratégia registro.
     *
     * @return fallback estratégia registro
     */
    @Bean
    @ConditionalOnMissingBean
    public FallbackStrategyRegistry fallbackStrategyRegistry() {
        log.info("Creating FallbackStrategyRegistry");
        return new FallbackStrategyRegistry();
    }

    /**
     * Executa resiliência métricas.
     *
     * @param meterRegistry registro de métricas
     * @return resiliência métricas
     */
    @Bean
    @ConditionalOnMissingBean
    public ResilienceMetrics resilienceMetrics(MeterRegistry meterRegistry) {
        log.info("Creating ResilienceMetrics with MeterRegistry: {}",
                meterRegistry != null ? meterRegistry.getClass().getSimpleName() : "null");
        return new ResilienceMetrics(meterRegistry);
    }

    /**
     * Executa resiliência template.
     *
     * @param fallbackHandler tratador de fallback
     * @return resiliência template
     */
    @Bean
    @ConditionalOnMissingBean
    public ResilienceTemplate resilienceTemplate(ResilienceFallbackHandler fallbackHandler) {
        log.info("Creating ResilienceTemplate with ResilienceFallbackHandler: {}",
                fallbackHandler != null ? fallbackHandler.getClass().getSimpleName() : "null");
        return new ResilienceTemplate(fallbackHandler);
    }

    /**
     * Cria o aspecto de resiliência.
     *
     * @param registry              registro de resiliência
     * @param template              template de resiliência
     * @param executionChainBuilder construtor da cadeia de execução
     * @return aspecto de resiliência
     */
    @Bean
    @ConditionalOnMissingBean
    public ResilienceAspect resilienceAspect(
            ResilienceRegistry registry,
            ResilienceTemplate template,
            ResilienceExecutionChainBuilder executionChainBuilder) {
        log.info("Creating ResilienceAspect");
        return new ResilienceAspect(registry, template,
                 executionChainBuilder);
    }

    /**
     * Executa circuito circuit breaker registro.
     *
     * @return circuito circuit breaker registro
     */
    @Bean
    @ConditionalOnMissingBean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.ofDefaults();
    }

    /**
     * Executa retry registro.
     *
     * @return retry registro
     */
    @Bean
    @ConditionalOnMissingBean
    public RetryRegistry retryRegistry() {
        return RetryRegistry.ofDefaults();
    }

    /**
     * Executa bulkhead registro.
     *
     * @return bulkhead registro
     */
    @Bean
    @ConditionalOnMissingBean
    public BulkheadRegistry bulkheadRegistry() {
        return BulkheadRegistry.ofDefaults();
    }

    /**
     * Executa taxa limitador registro.
     *
     * @return taxa limitador registro
     */
    @Bean
    @ConditionalOnMissingBean
    public RateLimiterRegistry rateLimiterRegistry() {
        return RateLimiterRegistry.ofDefaults();
    }

    /**
     * Executa tempo limitador registro.
     *
     * @return tempo limitador registro
     */
    @Bean
    @ConditionalOnMissingBean
    public TimeLimiterRegistry timeLimiterRegistry() {
        return TimeLimiterRegistry.ofDefaults();
    }
}
