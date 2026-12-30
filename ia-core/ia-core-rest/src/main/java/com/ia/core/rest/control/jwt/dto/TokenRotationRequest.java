package com.ia.core.rest.control.jwt.dto;

import java.time.Instant;

/**
 * Requerva de rotação de token JWT.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record TokenRotationRequest(
        String jti,
        Instant newExp
) {
}
