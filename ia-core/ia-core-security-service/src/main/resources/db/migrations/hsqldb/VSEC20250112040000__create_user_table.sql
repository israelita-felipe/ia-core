-- VSEC2025011204__create_user_table.sql (ia-core-security-service)
-- Creates the user table with authentication fields
-- Author: IA
-- Dependencies: VSEC2025011200__create_security_schema.sql

CREATE TABLE IF NOT EXISTS SECURITY.SEC_USER (
    id BIGINT NOT NULL,
    user_name VARCHAR(500) NOT NULL,
    user_code VARCHAR(500) NOT NULL,
    password VARCHAR(500),
    enabled BOOLEAN NOT NULL,
    account_not_expired BOOLEAN DEFAULT TRUE,
    account_not_locked BOOLEAN DEFAULT FALSE,
    credentials_not_expired BOOLEAN DEFAULT TRUE,
    version BIGINT DEFAULT 1,
    CONSTRAINT pk_sec_user PRIMARY KEY (id)
);

ALTER TABLE SECURITY.SEC_USER ALTER COLUMN account_not_expired SET NOT NULL;
ALTER TABLE SECURITY.SEC_USER ALTER COLUMN account_not_locked SET NOT NULL;
ALTER TABLE SECURITY.SEC_USER ALTER COLUMN credentials_not_expired SET NOT NULL;

ALTER TABLE SECURITY.SEC_USER ALTER COLUMN version SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_sec_user_code ON SECURITY.SEC_USER(user_code);
