-- VLLM20261221000000__add_entendimento_field_to_llm_session.sql (ia-core-llm-service)
-- Adiciona a ontologia de entendimento à tabela da entidade LlmSession.
-- A ontologia de entendimento é contexto interno: nunca é devolvida como produto do diálogo.
-- Dependencies: tabela LARGE_LANGUAGE_MODEL.LLM_SESSION (entidade LlmSession)

ALTER TABLE LARGE_LANGUAGE_MODEL.LLM_SESSION
    ADD COLUMN IF NOT EXISTS contexto_entendimento CLOB;
