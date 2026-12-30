-- Flyway Migration: Tabela de registro de tokens JWT
-- Suporte a revogação, rotação e validação offline (change token-storage-management)
-- Tabela: SECURITY.SEC_JWT_TOKEN_RECORD (mapeada por JwtTokenRecord)

CREATE TABLE IF NOT EXISTS SECURITY.SEC_JWT_TOKEN_RECORD (
    id         BIGINT       NOT NULL,
    version    BIGINT       NOT NULL DEFAULT 1,
    jti        VARCHAR(36)  NOT NULL,
    sub        VARCHAR(255) NOT NULL,
    client_id  VARCHAR(36),
    tipo       VARCHAR(20),
    iat        TIMESTAMP    NOT NULL,
    exp        TIMESTAMP    NOT NULL,
    scopes     TEXT,
    status     VARCHAR(20)  NOT NULL,
    revoked_at TIMESTAMP,
    revoked_reason VARCHAR(500),
    revoked_by  VARCHAR(255),
    token_hash VARCHAR(64),
    metadata   TEXT,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_sec_jwt_token_record PRIMARY KEY (id),
    CONSTRAINT uk_sec_jwt_token_record_jti UNIQUE (jti)
);

CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_jti ON SECURITY.SEC_JWT_TOKEN_RECORD(jti);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_sub ON SECURITY.SEC_JWT_TOKEN_RECORD(sub);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_client_id ON SECURITY.SEC_JWT_TOKEN_RECORD(client_id);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_exp ON SECURITY.SEC_JWT_TOKEN_RECORD(exp);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_status ON SECURITY.SEC_JWT_TOKEN_RECORD(status);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_sub_status ON SECURITY.SEC_JWT_TOKEN_RECORD(sub, status);
CREATE INDEX IF NOT EXISTS idx_sec_jwt_token_record_client_id_status ON SECURITY.SEC_JWT_TOKEN_RECORD(client_id, status);

COMMENT ON TABLE SECURITY.SEC_JWT_TOKEN_RECORD IS 'Registro persistente de tokens JWT emitidos (revogação, rotação, validação offline)';
COMMENT ON COLUMN SECURITY.SEC_JWT_TOKEN_RECORD.jti IS 'JWT ID (claim "jti") - único';
COMMENT ON COLUMN SECURITY.SEC_JWT_TOKEN_RECORD.sub IS 'Subject (claim "sub")';
COMMENT ON COLUMN SECURITY.SEC_JWT_TOKEN_RECORD.status IS 'Status: ACTIVE, REVOKED, EXPIRED';
COMMENT ON COLUMN SECURITY.SEC_JWT_TOKEN_RECORD.token_hash IS 'Hash SHA-256 do token para detecção de replay (opcional)';
