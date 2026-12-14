-- Flyway Migration: Adicionar log_operation_id em LGPD_AUDIT_ACCESS
-- Correlação fraca opcional com LOG_OPERATION (trilha técnica genérica)
-- Nullable: nem todo tratamento LGPD nasce de um CRUD logado (ex.: exportação avulsa)

ALTER TABLE lgpd_audit_access
    ADD COLUMN IF NOT EXISTS log_operation_id BIGINT;

CREATE INDEX IF NOT EXISTS idx_lgpd_audit_log_operation_id
    ON lgpd_audit_access(log_operation_id);

COMMENT ON COLUMN lgpd_audit_access.log_operation_id IS 'Correlação fraca opcional com LOG_OPERATION (trilha técnica genérica). Nullable: tratamentos avulsos não têm CRUD correspondente.';