package com.ia.core.security.service.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import com.github.benmanes.caffeine.cache.Cache;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuração do cache local (Caffeine) para validação offline de tokens JWT.
 * <p>
 * Cada entrada expira em {@code min(exp - now, ttl)}, respeitando o teto de
 * {@code maxTtl}, de modo que tokens próximos da expiração natural saem do
 * cache antes de expirar e tokens de longa vida são revalidados periodicamente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtCacheProperties
 */
@Configuration
@EnableConfigurationProperties(JwtCacheProperties.class)
public class JwtTokenCacheConfig {

    /**
     * Cache de registros de token indexado por {@code jti}.
     * <p>
     * Usa {@link Expiry} customizado (não {@code expireAfterWrite} global) para
     * definir o TTL de cada entrada com base no {@code exp} do token.
     */
    @Bean(name = "jwtTokenRecordCache")
    public Cache<String, JwtTokenRecord> jwtTokenRecordCache(JwtCacheProperties properties) {
        Duration ttl = properties.getTtl() != null ? properties.getTtl() : Duration.ofMinutes(5);
        Duration maxTtl = properties.getMaxTtl() != null ? properties.getMaxTtl() : Duration.ofHours(24);

        Expiry<String, JwtTokenRecord> expiry = new Expiry<String, JwtTokenRecord>() {
            @Override
            public long expireAfterCreate(String key, JwtTokenRecord value, long currentTime) {
                return ttlPara(value, currentTime, ttl, maxTtl);
            }

            @Override
            public long expireAfterUpdate(String key, JwtTokenRecord value, long currentTime,
                                          long currentDuration) {
                return ttlPara(value, currentTime, ttl, maxTtl);
            }

            @Override
            public long expireAfterRead(String key, JwtTokenRecord value, long currentTime,
                                        long currentDuration) {
                return currentDuration;
            }
        };

        return Caffeine.newBuilder()
            .expireAfter(expiry)
            .build();
    }

    private long ttlPara(JwtTokenRecord value, long currentTime, Duration ttl, Duration maxTtl) {
        if (value == null || value.getExp() == null) {
            return ttl.toMillis();
        }
        long remaining = value.getExp().toEpochMilli() - currentTime;
        long ttlMs = Math.min(remaining, ttl.toMillis());
        ttlMs = Math.min(ttlMs, maxTtl.toMillis());
        return Math.max(ttlMs, 0L);
    }
}
