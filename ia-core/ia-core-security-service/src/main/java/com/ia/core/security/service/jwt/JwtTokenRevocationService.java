package com.ia.core.security.service.jwt;

import com.ia.core.security.service.authentication.event.TokenRevokedEvent;
import com.ia.core.service.annotations.TransactionalWrite;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Serviço de revogação de tokens JWT.
 * <p>
 * Executa revogação suave (soft delete) por {@code jti} e por {@code sub},
 * de forma idempotente, e publica {@link TokenRevokedEvent} para que
 * listeners invalidem o cache e gravem auditoria LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRegistry
 * @see TokenRevokedEvent
 */
@Service
public class JwtTokenRevocationService {

    private final JwtTokenRegistry registry;
    private final ApplicationEventPublisher eventPublisher;

    public JwtTokenRevocationService(JwtTokenRegistry registry,
                                     ApplicationEventPublisher eventPublisher) {
        this.registry = registry;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Revoga um token por JWT ID (jti), de forma idempotente.
     *
     * @param jti    JWT ID do token
     * @param reason motivo da revogação
     * @param by     quem revogou
     * @return {@code true} se revogou, {@code false} se não encontrado ou já revogado/expirado
     */
    @TransactionalWrite
    public boolean revokeByJti(String jti, String reason, String by) {
        if (!registry.revokeByJti(jti, reason, by)) {
            return false;
        }
        publishRevoked(jti, reason, by);
        return true;
    }

    /**
     * Revoga todos os tokens ativos de um subject, de forma idempotente.
     *
     * @param sub   subject dos tokens
     * @param reason motivo da revogação
     * @param by     quem revogou
     * @return quantidade de tokens revogados
     */
    @TransactionalWrite
    public int revokeBySub(String sub, String reason, String by) {
        int revogados = registry.revokeBySub(sub, reason, by);
        if (revogados > 0 && eventPublisher != null) {
            eventPublisher.publishEvent(new TokenRevokedEvent(this, null, sub, null, reason, by, Instant.now()));
        }
        return revogados;
    }

    private void publishRevoked(String jti, String reason, String by) {
        if (eventPublisher == null) {
            return;
        }
        eventPublisher.publishEvent(
            new TokenRevokedEvent(this, jti, null, null, reason, by, Instant.now()));
    }
}
