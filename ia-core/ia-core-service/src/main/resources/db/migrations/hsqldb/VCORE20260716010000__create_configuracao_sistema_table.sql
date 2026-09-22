-- Create schema for core configuration
CREATE SCHEMA IF NOT EXISTS core;

-- Create configuracao_sistema table
CREATE TABLE BIBLIA.BBL_CONFIGURACAO (
    id BIGINT NOT NULL,
    version BIGINT DEFAULT 1,
    chave VARCHAR(255) NOT NULL UNIQUE,
    valor CLOB NOT NULL,
    modulo VARCHAR(100) NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    descricao CLOB,
    tipo VARCHAR(50) NOT NULL,
    CONSTRAINT pk_configuracao_sistema PRIMARY KEY (id)
);

ALTER TABLE BIBLIA.BBL_CONFIGURACAO ALTER COLUMN version SET NOT NULL;

-- Create indexes for performance
CREATE INDEX idx_configuracao_sistema_modulo ON BIBLIA.BBL_CONFIGURACAO (modulo);
CREATE INDEX idx_configuracao_sistema_categoria ON BIBLIA.BBL_CONFIGURACAO (categoria);
CREATE INDEX idx_configuracao_sistema_tipo ON BIBLIA.BBL_CONFIGURACAO (tipo);