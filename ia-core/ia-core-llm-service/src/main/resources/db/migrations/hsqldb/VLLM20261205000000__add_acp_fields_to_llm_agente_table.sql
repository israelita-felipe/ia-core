-- VLLM20261205000000__add_acp_fields_to_llm_agente_table.sql (ia-core-llm-service)
-- Adds ACP configuration fields to LLM_AGENTE table
-- Author: IA
-- Dependencies: VLLM20250210130000__create_agente_table.sql

-- Migration para adicionar campos de configuracao ACP na tabela LLM_AGENTE
-- Implementa a change 2026-12-05-agente-configuracao-acp

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_model VARCHAR(100);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_session_mode VARCHAR(50);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_provider VARCHAR(100);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_api_type VARCHAR(50);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_base_url VARCHAR(500);

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN acp_api_key VARCHAR(1000);
