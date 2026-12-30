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
 * A validação consulta sempre o registro persistido via {@link JwtTokenRegistry}
 * (porta de persistência), revalida entradas positivas do cache e só aceita
 * registros {@code ACTIVE}, com {@code exp} persistido não expirado e {@code tipo}
 * compatível com o tipo esperado ({@code ACCESS} ou {@code REFRESH}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see JwtTokenRecord
 */
@Service
public class JwtTokenValidationService {

    /**
     * Tipo de token de acesso.
     */
    public static final String TIPO_ACCESS = "ACCESS";

    /**
     * Tipo de token de refresh.
     */
    public static final String TIPO_REFRESH = "REFRESH";

    private final JwtTokenRegistry registry;
    private final Cache<String, JwtTokenRecord> cache;

    public JwtTokenValidationService(JwtTokenRegistry registry,
                                     @Qualifier("jwtTokenRecordCache") Cache<String, JwtTokenRecord> cache) {
        this.registry = registry;
        this.cache = cache;
    }

    /**
     * Valida se um token JWT (identificado pelo {@code jti}) está ativo, não
     * expirado e pertence ao tipo esperado.
     *
     * @param jti           JWT ID (claim "jti") do token
     * @param tipoEsperado  tipo esperado ({@link #TIPO_ACCESS} ou {@link #TIPO_REFRESH})
     * @return {@code true} se o token estiver ativo, não expirado e do tipo esperado
     */
    @Transactional(readOnly = true)
    public boolean isValid(String jti, String tipoEsperado) {
        if (jti == null || jti.isBlank() || tipoEsperado == null || tipoEsperado.isBlank()) {
            return false;
        }

        // 1. Revalida entrada positiva do cache (pode estar desatualizada)
        JwtTokenRecord cached = cache.getIfPresent(jti);
        if (cached != null && !ativoENaoExpirado(cached, tipoEsperado)) {
            cache.invalidate(jti);
        }

        // 2. Consulta o registro persistido via port/adapter
        Optional<JwtTokenRecord> registro = registry.findByJti(jti);
        if (registro.isPresent() && ativoENaoExpirado(registro.get(), tipoEsperado)) {
            // 3. Atualiza o cache com o registro persistido válido
            cache.put(jti, registro.get());
            return true;
        }
        cache.invalidate(jti);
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

    private boolean ativoENaoExpirado(JwtTokenRecord record, String tipoEsperado) {
        return record != null
            && record.getStatus() == JwtTokenStatus.ACTIVE
            && record.getExp() != null
            && !record.getExp().isBefore(Instant.now())
            && record.getTipo() != null
            && record.getTipo().equals(tipoEsperado);
    }
}
