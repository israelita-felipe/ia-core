package com.ia.core.security.model.jwt;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.Instant;

/**
 * Registro persistente de token JWT emitido.
 * <p>
 * Armazena metadados do token JWT para suporte a revogação, renovação,
 * validação offline e auditoria de conformidade LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenStatus
 * @see JwtTokenRecordRepository
 */
@Entity
@Table(name = JwtTokenRecord.TABLE_NAME, schema = JwtTokenRecord.SCHEMA_NAME,
    indexes = {
        @Index(name = "idx_jwt_token_record_jti", columnList = "jti", unique = true),
        @Index(name = "idx_jwt_token_record_sub", columnList = "sub"),
        @Index(name = "idx_jwt_token_record_client_id", columnList = "client_id"),
        @Index(name = "idx_jwt_token_record_exp", columnList = "exp"),
        @Index(name = "idx_jwt_token_record_status", columnList = "status"),
        @Index(name = "idx_jwt_token_record_sub_status", columnList = "sub, status"),
        @Index(name = "idx_jwt_token_record_client_id_status", columnList = "client_id, status")
    })
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class JwtTokenRecord extends BaseEntity implements Serializable {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX + "JWT_TOKEN_RECORD";

    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

    /**
     * JWT ID único (claim "jti").
     */
    @Column(name = "jti", nullable = false, length = 36, updatable = false, unique = true)
    private String jti;

    /**
     * Subject do token (claim "sub" - geralmente userId).
     */
    @Column(name = "sub", nullable = false, length = 255)
    private String sub;

    /**
     * ID do cliente OAuth2 (claim "client_id").
     */
    @Column(name = "client_id", length = 36)
    private String clientId;

    /**
     * Tipo do token (ACCESS ou REFRESH).
     */
    @Column(name = "tipo", length = 20)
    private String tipo;

    /**
     * Issued At (claim "iat").
     */
    @Column(name = "iat", nullable = false)
    private Instant iat;

    /**
     * Expiration Time (claim "exp").
     */
    @Column(name = "exp", nullable = false)
    private Instant exp;

    /**
     * Scopes/authorities do token (JSON array de strings).
     */
    @Column(name = "scopes", columnDefinition = "TEXT")
    private String scopes;

    /**
     * Status do token no registro.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private JwtTokenStatus status;

    /**
     * Timestamp da revogação (se revogado).
     */
    @Column(name = "revoked_at")
    private Instant revokedAt;

    /**
     * Motivo da revogação.
     */
    @Column(name = "revoked_reason", length = 500)
    private String revokedReason;

    /**
     * Quem revogou (userId ou system).
     */
    @Column(name = "revoked_by", length = 255)
    private String revokedBy;

    /**
     * Hash do token para detecção de replay (opcional).
     */
    @Column(name = "token_hash", length = 64)
    private String tokenHash;

    /**
     * Metadados extras (JSON) - userAgent, IP, deviceId, etc.
     */
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @Override
    public String toString() {
        return String.format("JwtTokenRecord[id=%s, jti=%s, sub=%s, status=%s, exp=%s]", getId(), jti, sub, status, exp);
    }
}