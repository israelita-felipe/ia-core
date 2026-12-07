-- VLLM20261207210000__add_ontology_fields_to_llm_session.sql (ia-core-llm-service)
-- Adds ontology fields to LLM_SESSION table for CONVERSA_ONTOLOGIA session type
-- Author: IA
-- Dependencies: VLLM20250210140000__create_contexto_conversacao_table.sql

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_SESSION
    ADD COLUMN IF NOT EXISTS total_axiomas_extraidos INTEGER DEFAULT 0;

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_SESSION
    ADD COLUMN IF NOT EXISTS ontologia_consistente BOOLEAN DEFAULT TRUE;

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_SESSION
    ADD COLUMN IF NOT EXISTS inconsistencias_corrigidas INTEGER DEFAULT 0;
