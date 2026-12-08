-- Add somente_leitura column to configuracao_sistema table
ALTER TABLE BIBLIA.BBL_CONFIGURACAO
    ADD COLUMN somente_leitura BOOLEAN DEFAULT TRUE;
ALTER TABLE BIBLIA.BBL_CONFIGURACAO ALTER COLUMN somente_leitura SET NOT NULL;

-- Add index for performance on read-only queries
CREATE INDEX idx_configuracao_sistema_somente_leitura ON BIBLIA.BBL_CONFIGURACAO (somente_leitura);