package com.ia.core.rest.control.jwt.dto;

import java.time.Instant;

/**
 * Representação de um registro de token JWT para resposta da API.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record TokenResponse(
        String jti,
        String sub,
        String clientId,
        String tipo,
        Instant iat,
        Instant exp,
        String status,
        Instant revokedAt,
        String revokedReason,
        String revokedBy
) {
}
