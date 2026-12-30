package com.ia.core.security.service.authentication.event;

import java.time.Instant;

/**
 * Evento de domínio emitido quando um token JWT é rotacionado (substituído por
 * um novo token), seja por renovação com mesmo {@code jti} ou emissão de um
 * novo {@code jti} com revogação do anterior.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRotationService
 */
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

    public String getOldJti() {
        return oldJti;
    }

    public String getNewJti() {
        return newJti;
    }

    public String getSub() {
        return sub;
    }

    public String getTipo() {
        return tipo;
    }

    public String getReason() {
        return reason;
    }

    public Instant getOldExpiresAt() {
        return oldExpiresAt;
    }

    public Instant getNewExpiresAt() {
        return newExpiresAt;
    }

    public Instant getRotatedAt() {
        return rotatedAt;
    }

    @Override
    public String toString() {
        return String.format("TokenRotatedEvent[oldJti=%s, newJti=%s, sub=%s, tipo=%s, reason=%s, rotatedAt=%s]",
            oldJti, newJti, sub, tipo, reason, rotatedAt);
    }
}
