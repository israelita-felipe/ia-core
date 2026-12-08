-- Flyway Migration: Tabela LGPD Forgettable Payload
-- Conforme Artigo 18, inciso IV da LGPD (eliminação de dados)

CREATE TABLE IF NOT EXISTS lgpd_forgettable_payload (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    data_subject_id VARCHAR(255) NOT NULL,
    source_entity VARCHAR(255) NOT NULL,
    source_entity_id BIGINT NOT NULL,
    personal_data_json TEXT,
    erasure_strategy VARCHAR(30) NOT NULL,
    processing_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    request_timestamp TIMESTAMP NOT NULL,
    completion_timestamp TIMESTAMP,
    legal_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lgpd_forgettable_payload PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_lgpd_forgettable_subject_id ON lgpd_forgettable_payload(data_subject_id);
CREATE INDEX IF NOT EXISTS idx_lgpd_forgettable_strategy ON lgpd_forgettable_payload(erasure_strategy);
CREATE INDEX IF NOT EXISTS idx_lgpd_forgettable_status ON lgpd_forgettable_payload(processing_status);
CREATE INDEX IF NOT EXISTS idx_lgpd_forgettable_request_time ON lgpd_forgettable_payload(request_timestamp);

COMMENT ON TABLE lgpd_forgettable_payload IS 'Dados pessoais esquecíveis para eliminação conforme LGPD Artigo 18 IV';
COMMENT ON COLUMN lgpd_forgettable_payload.erasure_strategy IS 'Estratégia: DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED';
COMMENT ON COLUMN lgpd_forgettable_payload.processing_status IS 'Status: PENDING, IN_PROGRESS, COMPLETED, FAILED';
