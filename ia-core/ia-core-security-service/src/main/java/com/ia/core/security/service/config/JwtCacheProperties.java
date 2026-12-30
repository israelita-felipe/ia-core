package com.ia.core.security.service.config;

import java.time.Duration;

/**
 * Propriedades de cache de tokens JWT.
 * <p>
 * Configura o cache local (Caffeine) usado na validação offline de tokens.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@org.springframework.boot.context.properties.ConfigurationProperties("ia-core.security.jwt.cache")
public class JwtCacheProperties {

    /**
     * TTL padrão de entrada no cache (default 5 minutos).
     */
    private Duration ttl = Duration.ofMinutes(5);

    /**
     * Teto (maximum) de TTL por entrada (default 24 horas).
     */
    private Duration maxTtl = Duration.ofHours(24);

    public Duration getTtl() {
        return ttl;
    }

    public void setTtl(Duration ttl) {
        this.ttl = ttl;
    }

    public Duration getMaxTtl() {
        return maxTtl;
    }

    public void setMaxTtl(Duration maxTtl) {
        this.maxTtl = maxTtl;
    }
}
