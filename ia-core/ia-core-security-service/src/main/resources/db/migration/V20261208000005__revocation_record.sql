-- Flyway Migration: Tabela Revocation Record
-- Propagação de revogação de consentimento a terceiros conforme LGPD

CREATE TABLE IF NOT EXISTS revocation_record (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    consent_id BIGINT NOT NULL,
    data_subject_id VARCHAR(255) NOT NULL,
    third_party_name VARCHAR(255) NOT NULL,
    third_party_type VARCHAR(100) NOT NULL,
    notification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    notification_timestamp TIMESTAMP NOT NULL,
    acknowledgment_timestamp TIMESTAMP,
    retry_count INTEGER NOT NULL DEFAULT 0,
    max_retries INTEGER NOT NULL DEFAULT 3,
    last_error VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_revocation_record PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_revocation_consent_id ON revocation_record(consent_id);
CREATE INDEX IF NOT EXISTS idx_revocation_subject_id ON revocation_record(data_subject_id);
CREATE INDEX IF NOT EXISTS idx_revocation_notification_status ON revocation_record(notification_status);
CREATE INDEX IF NOT EXISTS idx_revocation_notification_time ON revocation_record(notification_timestamp);

COMMENT ON TABLE revocation_record IS 'Registro de propagação de revogação de consentimento a terceiros';
COMMENT ON COLUMN revocation_record.notification_status IS 'Status: PENDING, SENT, ACKNOWLEDGED, FAILED';
COMMENT ON COLUMN revocation_record.retry_count IS 'Número de tentativas de notificação';
