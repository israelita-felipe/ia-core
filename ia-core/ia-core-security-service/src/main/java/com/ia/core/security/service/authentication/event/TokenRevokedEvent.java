package com.ia.core.security.service.authentication.event;

import java.time.Instant;

/**
 * Evento de domínio emitido quando um token JWT (ou conjunto de tokens) é
 * revogado.
 * <p>
 * Aciona a invalidação de cache e a auditoria LGPD via listeners
 * ({@code TokenRevokedEventListener}).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TokenRevokedEventListener
 * @see JwtTokenRevocationService
 */
public class TokenRevokedEvent extends org.springframework.context.ApplicationEvent {

    private static final long serialVersionUID = 1L;

    /**
     * JWT ID (claim "jti") do token revogado.
     */
    private final String jti;

    /**
     * Subject (claim "sub") do token revogado.
     */
    private final String sub;

    /**
     * Tipo do token (ACCESS/REFRESH).
     */
    private final String tipo;

    /**
     * Motivo da revogação.
     */
    private final String reason;

    /**
     * Quem realizou a revogação.
     */
    private final String revokedBy;

    /**
     * Instante da revogação.
     */
    private final Instant revokedAt;

    public TokenRevokedEvent(Object source, String jti, String sub, String tipo,
                             String reason, String revokedBy, Instant revokedAt) {
        super(source);
        this.jti = jti;
        this.sub = sub;
        this.tipo = tipo;
        this.reason = reason;
        this.revokedBy = revokedBy;
        this.revokedAt = revokedAt;
    }

    public String getJti() {
        return jti;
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

    public String getRevokedBy() {
        return revokedBy;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    @Override
    public String toString() {
        return String.format("TokenRevokedEvent[jti=%s, sub=%s, tipo=%s, reason=%s, revokedBy=%s, revokedAt=%s]",
            jti, sub, tipo, reason, revokedBy, revokedAt);
    }
}
