-- VQTZ2025011201__create_scheduler_config_table.sql (ia-core-quartz-service)
-- Creates the scheduler_config table for job scheduling configuration
-- Author: IA
-- Dependencies: VQTZ2025011200__create_schema.sql

CREATE TABLE IF NOT EXISTS QUARTZ.QRTZ_SCHEDULER_CONFIG (
    id BIGINT NOT NULL,
    version BIGINT DEFAULT 1,
    job_class_name VARCHAR(250) NOT NULL,
    periodicidade BIGINT NOT NULL,
    CONSTRAINT pk_qrtz_scheduler_config PRIMARY KEY (id)
);

ALTER TABLE QUARTZ.QRTZ_SCHEDULER_CONFIG ALTER COLUMN version SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_qrtz_scheduler_config_job_class ON QUARTZ.QRTZ_SCHEDULER_CONFIG(job_class_name);