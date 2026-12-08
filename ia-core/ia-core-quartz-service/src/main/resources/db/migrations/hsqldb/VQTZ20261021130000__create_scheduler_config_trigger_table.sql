-- VQTZ20261021130000__create_scheduler_config_trigger_table.sql (ia-core-quartz-service)
-- Cria a tabela de triggers gerenciada pelo framework.
-- As tabelas QRTZ_* do job store do Quartz (QRTZ_TRIGGERS, QRTZ_SIMPLE_TRIGGERS, ...) são
-- mantidas exclusivamente pelo Quartz; esta tabela é a投影/logística do framework e possui
-- tipos de coluna próprios, evitando conflito de esquema com o Quartz.
-- Author: IA
-- Dependencies: VQTZ20250112000000__create_schema.sql

CREATE TABLE IF NOT EXISTS QUARTZ.QRTZ_SCHEDULER_TRIGGER (
    TRIGGER_NAME UUID NOT NULL,
    SCHED_NAME VARCHAR(120) NULL,
    TRIGGER_GROUP VARCHAR(200) NULL,
    JOB_NAME VARCHAR(200) NULL,
    JOB_GROUP VARCHAR(200) NULL,
    DESCRIPTION VARCHAR(250) NULL,
    NEXT_FIRE_TIME VARCHAR(64) NULL,
    PREV_FIRE_TIME VARCHAR(64) NULL,
    PRIORITY VARCHAR(16) NULL,
    TRIGGER_STATE VARCHAR(16) NULL,
    TRIGGER_TYPE VARCHAR(16) NULL,
    START_TIME VARCHAR(64) NULL,
    END_TIME VARCHAR(64) NULL,
    CALENDAR_NAME VARCHAR(200) NULL,
    MISFIRE_INSTR VARCHAR(2000) NULL,
    JOB_DATA VARCHAR(4000) NULL,
    CONSTRAINT QRTZ_SCHEDULER_TRIGGER_PK PRIMARY KEY (TRIGGER_NAME)
);
