-- VQTZ20261013130000__add_parameters_to_scheduler_config.sql (ia-core-quartz-service)
-- Adds parameters column to scheduler_config table for job parameters (HSQLDB)
-- Author: IA
-- Dependencies: VQTZ20250112010000__create_scheduler_config_table.sql

ALTER TABLE QUARTZ.QRTZ_SCHEDULER_CONFIG
    ADD COLUMN IF NOT EXISTS parameters VARCHAR(4000) DEFAULT '{}';

COMMENT ON COLUMN QUARTZ.QRTZ_SCHEDULER_CONFIG.parameters IS 'User-defined job parameters as key-value pairs (JSON string)';