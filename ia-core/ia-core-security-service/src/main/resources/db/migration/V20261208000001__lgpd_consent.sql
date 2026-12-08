-- Flyway Migration: Tabela LGPD Consent
-- Conforme Artigo 7º, inciso I da LGPD (consentimento do titular)
-- ISO/IEC TS 27560:2023 - Consent Records and Receipts

CREATE TABLE IF NOT EXISTS lgpd_consent (
    id BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    data_subject_id VARCHAR(255) NOT NULL,
    data_controller VARCHAR(255) NOT NULL,
    data_processor VARCHAR(255),
    jurisdiction VARCHAR(100),
    legal_basis VARCHAR(50) NOT NULL,
    special_category_basis VARCHAR(50),
    process VARCHAR(500) NOT NULL,
    purpose VARCHAR(500) NOT NULL,
    personal_data VARCHAR(1000),
    consent_status VARCHAR(20) NOT NULL DEFAULT 'GRANTED',
    indication_method VARCHAR(50) NOT NULL,
    indication_at_time TIMESTAMP NOT NULL,
    terms_version VARCHAR(20) NOT NULL DEFAULT '1.0',
    storage_condition VARCHAR(500),
    storage_duration_days INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lgpd_consent PRIMARY KEY (id),
    CONSTRAINT uk_lgpd_consent_subject UNIQUE (data_subject_id, purpose, terms_version)
);

CREATE INDEX IF NOT EXISTS idx_lgpd_consent_subject_id ON lgpd_consent(data_subject_id);
CREATE INDEX IF NOT EXISTS idx_lgpd_consent_status ON lgpd_consent(consent_status);
CREATE INDEX IF NOT EXISTS idx_lgpd_consent_legal_basis ON lgpd_consent(legal_basis);
CREATE INDEX IF NOT EXISTS idx_lgpd_consent_indication_time ON lgpd_consent(indication_at_time);

-- Comentários para documentação
COMMENT ON TABLE lgpd_consent IS 'Registro de consentimento do titular conforme LGPD Art. 7º I e ISO/IEC TS 27560:2023';
COMMENT ON COLUMN lgpd_consent.data_subject_id IS 'Identificador do titular de dados';
COMMENT ON COLUMN lgpd_consent.legal_basis IS 'Base legal conforme Artigo 7º da LGPD';
COMMENT ON COLUMN lgpd_consent.consent_status IS 'Status do consentimento: GRANTED, WITHDRAWN, EXPIRED';
COMMENT ON COLUMN lgpd_consent.indication_at_time IS 'Timestamp da manifestação do consentimento';
