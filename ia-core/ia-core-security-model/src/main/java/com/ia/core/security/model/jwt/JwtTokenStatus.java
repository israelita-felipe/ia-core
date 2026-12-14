package com.ia.core.security.model.jwt;

/**
 * Status do token JWT no registro.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum JwtTokenStatus {
    /**
     * Token ativo e válido.
     */
    ACTIVE,

    /**
     * Token revogado antes da expiração natural.
     */
    REVOKED,

    /**
     * Token expirado naturalmente (exp < now).
     */
    EXPIRED
}
