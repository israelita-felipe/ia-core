package com.ia.core.security.service.authentication.event;

import java.time.Instant;
import lombok.Getter;

/**
 * Evento de domínio emitido quando um token JWT é rotacionado (substituído por
 * um novo token), seja por renovação com mesmo {@code jti} ou emissão de um
 * novo {@code jti} com revogação do anterior.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRotationService
 */
@Getter
public class TokenRotatedEvent extends org.springframework.context.ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final String oldJti;
    private final String newJti;
    private final String sub;
    private final String tipo;
    private final String reason;
    private final Instant oldExpiresAt;
    private final Instant newExpiresAt;
    private final Instant rotatedAt;

    public TokenRotatedEvent(Object source, String oldJti, String newJti, String sub,
                             String tipo, String reason, Instant oldExpiresAt,
                             Instant newExpiresAt, Instant rotatedAt) {
        super(source);
        this.oldJti = oldJti;
        this.newJti = newJti;
        this.sub = sub;
        this.tipo = tipo;
        this.reason = reason;
        this.oldExpiresAt = oldExpiresAt;
        this.newExpiresAt = newExpiresAt;
        this.rotatedAt = rotatedAt;
    }

    @Override
    public String toString() {
        return String.format("TokenRotatedEvent[oldJti=%s, newJti=%s, sub=%s, tipo=%s, reason=%s, rotatedAt=%s]",
            oldJti, newJti, sub, tipo, reason, rotatedAt);
    }
}
