package com.ia.core.security.service.jwt;

import com.github.benmanes.caffeine.cache.Cache;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Serviço de validação (offline) de tokens JWT.
 * <p>
 * A validação segue a ordem: {@code cache} → {@code fallback ao banco} →
 * {@code popula o cache}. Apenas registros {@code ACTIVE} e ainda não expirados
 * são considerados válidos.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see JwtTokenRecord
 */
@Service
public class JwtTokenValidationService {

    private final JwtTokenRegistry registry;
    private final Cache<String, JwtTokenRecord> cache;

    public JwtTokenValidationService(JwtTokenRegistry registry,
                                     @Qualifier("jwtTokenRecordCache") Cache<String, JwtTokenRecord> cache) {
        this.registry = registry;
        this.cache = cache;
    }

    /**
     * Valida se um token JWT (identificado pelo {@code jti}) está ativo e não
     * expirado.
     *
     * @param jti JWT ID (claim "jti") do token
     * @return {@code true} se o token estiver ativo e não expirado
     */
    @Transactional(readOnly = true)
    public boolean isValid(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }

        // 1. Cache
        JwtTokenRecord cached = cache.getIfPresent(jti);
        if (cached != null) {
            return ativoENaoExpirado(cached);
        }

        // 2. Fallback ao banco
        Optional<JwtTokenRecord> registro = registry.findByJti(jti);
        if (registro.isPresent() && ativoENaoExpirado(registro.get())) {
            // 3. Popula o cache
            cache.put(jti, registro.get());
            return true;
        }
        return false;
    }

    /**
     * Invalida (remove do cache) um token após revogação, para que a revogação
     * seja propagada imediatamente na validação offline.
     *
     * @param jti JWT ID do token revogado
     */
    public void invalidar(String jti) {
        if (jti != null) {
            cache.invalidate(jti);
        }
    }

    private boolean ativoENaoExpirado(JwtTokenRecord record) {
        return record != null
            && record.getStatus() == JwtTokenStatus.ACTIVE
            && record.getExp() != null
            && !record.getExp().isBefore(Instant.now());
    }
}
