package com.ia.core.rest.control.jwt.dto;

import java.time.Instant;

/**
 * Requerva de rotação/refresh de token JWT.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record TokenRefreshRequest(
        String jti,
        Instant newExp
) {
}
