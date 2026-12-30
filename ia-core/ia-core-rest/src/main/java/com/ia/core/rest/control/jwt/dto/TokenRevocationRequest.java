package com.ia.core.rest.control.jwt.dto;

/**
 * Requerva de revogação de token JWT.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record TokenRevocationRequest(
        String jti,
        String sub,
        String reason
) {
}
