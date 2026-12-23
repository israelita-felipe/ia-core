-- VLLM20261221000300__drop_prompt_template_ferramenta_tables.sql (ia-core-llm-service)
-- Remove a modelagem de Prompt, Template, TemplateParameter e Ferramenta.
-- Plano de dados e rollback: ia-core-harness/openspec/changes/llm-dialogue-ontology-flows/data-plan-prompt-template-ferramenta.md
-- Backup obrigatório antes do deploy (HSQLDB: SCRIPT TO; PostgreSQL: pg_dump -t).
-- Ordem: tabelas de junção/filhas antes das pais.

DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_SKILL_FERRAMENTA;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_AGENTE_FERRAMENTA;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_TEMPLATE_PARAMETER;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_PROMPT;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_FERRAMENTA;
DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.LLM_TEMPLATE;
