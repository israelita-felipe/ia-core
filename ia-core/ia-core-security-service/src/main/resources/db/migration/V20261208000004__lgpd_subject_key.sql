-- Flyway Migration: Tabela LGPD Subject Key
-- Chaves de criptografia para cripto-shredding conforme LGPD

CREATE TABLE IF NOT EXISTS lgpd_subject_key (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    data_subject_id VARCHAR(255) NOT NULL,
    source_entity VARCHAR(255) NOT NULL,
    source_entity_id BIGINT NOT NULL,
    encryption_algorithm VARCHAR(50) NOT NULL,
    key_id VARCHAR(255) NOT NULL,
    key_destroyed BOOLEAN NOT NULL DEFAULT FALSE,
    key_destroyed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lgpd_subject_key PRIMARY KEY (id),
    CONSTRAINT uk_lgpd_subject_key_key_id UNIQUE (key_id)
);

CREATE INDEX IF NOT EXISTS idx_lgpd_subject_key_subject_id ON lgpd_subject_key(data_subject_id);
CREATE INDEX IF NOT EXISTS idx_lgpd_subject_key_key_destroyed ON lgpd_subject_key(key_destroyed);

COMMENT ON TABLE lgpd_subject_key IS 'Chaves de criptografia para cripto-shredding conforme LGPD';
COMMENT ON COLUMN lgpd_subject_key.key_destroyed IS 'Indica se a chave foi destruída (dados irrecuperáveis)';
