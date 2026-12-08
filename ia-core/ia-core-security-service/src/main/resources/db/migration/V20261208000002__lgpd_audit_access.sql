-- Flyway Migration: Tabela LGPD Audit Access
-- Conforme Artigo 37 da LGPD (registro de operações de tratamento)

CREATE TABLE IF NOT EXISTS lgpd_audit_access (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    user_id VARCHAR(255) NOT NULL,
    operation VARCHAR(20) NOT NULL,
    data_affected VARCHAR(2000),
    legal_basis VARCHAR(50) NOT NULL,
    execution_context VARCHAR(500),
    source_ip VARCHAR(45),
    operation_timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lgpd_audit_access PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_lgpd_audit_user_id ON lgpd_audit_access(user_id);
CREATE INDEX IF NOT EXISTS idx_lgpd_audit_operation ON lgpd_audit_access(operation);
CREATE INDEX IF NOT EXISTS idx_lgpd_audit_timestamp ON lgpd_audit_access(operation_timestamp);
CREATE INDEX IF NOT EXISTS idx_lgpd_audit_legal_basis ON lgpd_audit_access(legal_basis);

COMMENT ON TABLE lgpd_audit_access IS 'Auditoria de operações de tratamento de dados pessoais conforme LGPD Artigo 37';
COMMENT ON COLUMN lgpd_audit_access.user_id IS 'Identificador do usuário que realizou a operação';
COMMENT ON COLUMN lgpd_audit_access.operation IS 'Tipo de operação: CREATE, READ, UPDATE, DELETE, EXPORT, ANONYMIZE';
COMMENT ON COLUMN lgpd_audit_access.legal_basis IS 'Base legal para a operação conforme Artigo 7º da LGPD';
