-- VLLM20261221000200__drop_contexto_conversacao_table.sql (ia-core-llm-service)
-- Remove a tabela órfã CONTEXTO_CONVERSAO (substituída por LLM_SESSION).
-- Plano de dados e rollback: ia-core-harness/openspec/changes/llm-dialogue-ontology-flows/data-plan-contexto-conversacao.md
-- Backup obrigatório antes do deploy (HSQLDB: SCRIPT TO; PostgreSQL: pg_dump -t).
-- Dependencies: VLLM20250210140000__create_contexto_conversacao_table.sql

DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_CONTEXTO_CONVERSAO;
