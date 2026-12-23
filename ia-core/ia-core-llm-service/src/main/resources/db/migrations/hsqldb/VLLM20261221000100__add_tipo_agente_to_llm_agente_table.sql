-- VLLM20261221000100__add_tipo_agente_to_llm_agente_table.sql (ia-core-llm-service)
-- Adiciona o tipo do agente (fluxo de diálogo aplicado) à tabela da entidade Agente.
-- Dependencies: tabela LARGE_LANGUAGE_MODEL.LLM_AGENTE (entidade Agente)

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_AGENTE
    ADD COLUMN IF NOT EXISTS tipo_agente VARCHAR(30) DEFAULT 'CONVERSACIONAL';
