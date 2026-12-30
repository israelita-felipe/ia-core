package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.authentication.event.TokenRotatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Serviço de rotacao de tokens JWT.
 * <p>
 * Suporta duas estrategias:
 * <ul>
 *   <li>{@link #rotateSameJti(String, Instant)}: estende a expiracao do mesmo
 *       token (mesmo {@code jti}), limitada por {@code maxExtensionMinutes}.</li>
 *   <li>{@link #rotateNewJti(String, String, String, Instant, String, String,
 *       String)}: revoga o token anterior e emite um novo com novo {@code jti}.</li>
 * </ul>
 * Publica {@link TokenRotatedEvent} apos cada rotacao.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see TokenRotatedEvent
 */
@Service
public class JwtTokenRotationService {

    private static final int DEFAULT_MAX_EXTENSION_MINUTES = 120;

    private final JwtTokenRegistry registry;
    private final ApplicationEventPublisher eventPublisher;
    private final long maxExtensionMinutes;

    public JwtTokenRotationService(JwtTokenRegistry registry,
                                   ApplicationEventPublisher eventPublisher) {
        this(registry, eventPublisher, DEFAULT_MAX_EXTENSION_MINUTES);
    }

    public JwtTokenRotationService(JwtTokenRegistry registry,
                                   ApplicationEventPublisher eventPublisher,
                                   int maxExtensionMinutes) {
        this.registry = registry;
        this.eventPublisher = eventPublisher;
        this.maxExtensionMinutes = maxExtensionMinutes;
    }

    /**
     * Renova o mesmo token (mesmo {@code jti}) estendendo sua expiracao.
     * <p>
     * A nova expiracao e limitada a {@code iat + maxExtensionMinutes}. Tokens
     * ja revogados ou expirados nao podem ser renovados por esta via.
     *
     * @param jti    JWT ID do token a ser renovado
     * @param newExp nova expiracao desejada
     * @return registro atualizado
     * @throws IllegalStateException se o token nao existir, nao estiver ativo
     *                               ou ja estiver expirado
     */
    @Transactional
    public JwtTokenRecord rotateSameJti(String jti, Instant newExp) {
        JwtTokenRecord record =
            registry.findByJti(jti)
                .orElseThrow(() -> new IllegalStateException("Token nao encontrado: " + jti));

        if (record.getStatus() != JwtTokenStatus.ACTIVE) {
            throw new IllegalStateException("Token nao esta ativo: " + jti);
        }
        if (record.getExp() != null && !record.getExp().isAfter(Instant.now())) {
            throw new IllegalStateException("Token ja expirado: " + jti);
        }
        if (newExp == null || !newExp.isAfter(record.getExp())) {
            throw new IllegalStateException("Nova expiracao deve ser posterior à atual: " + jti);
        }

        Instant maxAllowed = record.getIat().plus(maxExtensionMinutes, ChronoUnit.MINUTES);
        Instant cappedExp = newExp.isAfter(maxAllowed) ? maxAllowed : newExp;

        registry.updateExpiration(jti, cappedExp);
        return record;
    }

    /**
     * Rotaciona emitindo um novo token com novo {@code jti} e revogando o
     * anterior.
     *
     * @param oldJti   JWT ID do token a ser revogado
     * @param newJti   JWT ID do novo token
     * @param sub      subject do novo token
     * @param newExp   expiracao do novo token
     * @param reason   motivo da rotacao
     * @param tipo     tipo do novo token (ACCESS/REFRESH)
     * @param clientId ID do cliente (opcional)
     * @return registro do novo token
     */
    @Transactional
    public JwtTokenRecord rotateNewJti(String oldJti, String newJti, String sub,
                                       Instant newExp, String reason, String tipo, String clientId) {
        JwtTokenRecord oldRecord =
            registry.findByJti(oldJti).orElse(null);
        Instant oldExpiresAt = oldRecord != null ? oldRecord.getExp() : null;

        boolean revogado = registry.revokeByJti(oldJti, reason, "rotation");

        Instant now = Instant.now();
        JwtTokenRecord novo = registry.register(
            newJti, sub, clientId, tipo, now, newExp, null, null, null);

        if (eventPublisher != null) {
            eventPublisher.publishEvent(new TokenRotatedEvent(
                this, oldJti, newJti, sub, tipo, reason, oldExpiresAt, newExp, now));
        }

        // revogado eh true apenas se o antigo existia e estava ativo; ainda assim
        // emitimos o evento de rotacao para rastreabilidade.
        return novo;
    }
}
