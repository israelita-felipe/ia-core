-- VQTZ20261022000000__create_ia_core_lock_table.sql (ia-core-quartz-service)
-- Tabela de lock de linha para seed idempotente de jobs em cluster (RN QRT_005, design D5).
-- SELECT ... FOR UPDATE padrao, suportado por HSQLDB e PostgreSQL.

CREATE TABLE IF NOT EXISTS QUARTZ.IA_CORE_LOCK (
    LOCK_NAME VARCHAR(40) NOT NULL,
    LOCKED_BY VARCHAR(200) NULL,
    ACQUIRED_AT TIMESTAMP NULL,
    CONSTRAINT IA_CORE_LOCK_PK PRIMARY KEY (LOCK_NAME)
);

-- Linha de seed utilizada pelo lock de bootstrap de jobs (lock de linha).
INSERT INTO QUARTZ.IA_CORE_LOCK (LOCK_NAME)
    SELECT 'QUARTZ_BOOTSTRAP' FROM (VALUES (1)) AS t(x)
    WHERE NOT EXISTS (SELECT 1 FROM QUARTZ.IA_CORE_LOCK WHERE LOCK_NAME = 'QUARTZ_BOOTSTRAP');