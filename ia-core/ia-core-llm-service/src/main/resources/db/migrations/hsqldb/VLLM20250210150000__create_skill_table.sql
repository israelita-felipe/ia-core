-- VLLM20250210150000__create_skill_table.sql (ia-core-llm-service)
-- Creates LLM_SKILL table (updated structure with identificador)
-- Author: IA
-- Dependencies: VLLM20250210103000__create_schema.sql, VLLM20250210110000__create_prompt_ferramenta_skill_tables.sql

-- Drop dependent tables and then skill table to ensure clean structure
-- (previous migration may have created it without identificador)
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_AGENTE_SKILL;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_SKILL_FERRAMENTA;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_SKILL;

CREATE TABLE LARGE_LANGUAGE_MODEL.LLM_SKILL (
    id BIGINT NOT NULL PRIMARY KEY,
    version BIGINT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    identificador VARCHAR(100) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descricao VARCHAR(1000),
    tipo VARCHAR(50) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    modulo_origem VARCHAR(200)
);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_SKILL ALTER COLUMN ativo SET NOT NULL;

-- Recreate LLM_SKILL_FERRAMENTA with FK to LLM_SKILL
CREATE TABLE LARGE_LANGUAGE_MODEL.LLM_SKILL_FERRAMENTA (
    skill_id BIGINT NOT NULL,
    ferramenta_id BIGINT NOT NULL,
    PRIMARY KEY (skill_id, ferramenta_id),
    CONSTRAINT fk_skill_ferramenta_skill FOREIGN KEY (skill_id) REFERENCES LARGE_LANGUAGE_MODEL.LLM_SKILL(id),
    CONSTRAINT fk_skill_ferramenta_ferramenta FOREIGN KEY (ferramenta_id) REFERENCES LARGE_LANGUAGE_MODEL.LLM_FERRAMENTA(id)
);

-- Recreate LLM_AGENTE_SKILL with FK to LLM_SKILL
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_AGENTE_SKILL;
CREATE TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE_SKILL (
    agente_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (agente_id, skill_id),
    CONSTRAINT fk_agente_skill_agente FOREIGN KEY (agente_id) REFERENCES LARGE_LANGUAGE_MODEL.LLM_AGENTE(id),
    CONSTRAINT fk_agente_skill_skill FOREIGN KEY (skill_id) REFERENCES LARGE_LANGUAGE_MODEL.LLM_SKILL(id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_llm_skill_identificador ON LARGE_LANGUAGE_MODEL.LLM_SKILL(identificador);
CREATE UNIQUE INDEX IF NOT EXISTS uq_llm_skill_titulo ON LARGE_LANGUAGE_MODEL.LLM_SKILL(titulo);