# Plano de Dados - Prompt, Template e Ferramenta (T-071)

## Contexto
Decisão do usuário (2026-12-21): remover a modelagem JPA de `Prompt`, `Template`, `TemplateParameter` e `Ferramenta`. O texto de configuração dos agentes passa a vir somente do cadastro do `Agente`.

Tabelas afetadas (migrations do `ia-core-llm-service`):
- `LLM_PROMPT` (FK lógica `template_id` → `LLM_TEMPLATE`)
- `LLM_TEMPLATE`
- `LLM_TEMPLATE_PARAMETER` (FK → `LLM_TEMPLATE`)
- `LLM_FERRAMENTA`
- `LLM_SKILL_FERRAMENTA` (FK → `LLM_FERRAMENTA`, `LLM_SKILL`)
- `LLM_AGENTE_FERRAMENTA` (FK → `LLM_FERRAMENTA`, `LLM_AGENTE`)

## Backup obrigatório antes do DROP
- HSQLDB: `SCRIPT TO 'llm_prompt_template_ferramenta_backup.sql';`
  ou exportar somente as tabelas via ferramenta SQL.
- PostgreSQL: `pg_dump -h <host> -d <db> -t 'LARGE_LANGUAGE_MODEL.LLM_PROMPT' -t 'LARGE_LANGUAGE_MODEL.LLM_TEMPLATE' -t 'LARGE_LANGUAGE_MODEL.LLM_TEMPLATE_PARAMETER' -t 'LARGE_LANGUAGE_MODEL.LLM_FERRAMENTA' -t 'LARGE_LANGUAGE_MODEL.LLM_SKILL_FERRAMENTA' -t 'LARGE_LANGUAGE_MODEL.LLM_AGENTE_FERRAMENTA' -f backup.sql`

## Ordem de execução
Migration `VLLM20261221000300__drop_prompt_template_ferramenta_tables.sql`:

1. `LLM_SKILL_FERRAMENTA`
2. `LLM_AGENTE_FERRAMENTA`
3. `LLM_TEMPLATE_PARAMETER`
4. `LLM_PROMPT`
5. `LLM_FERRAMENTA`
6. `LLM_TEMPLATE`

## Verificações antes do deploy
- Nenhum consumidor no código (verificado: classes e derivadas removidas nesta change).
- Nenhuma integração externa lendo essas tabelas diretamente (confirmar com o time).
- Working tree limpo e tag de segurança.

## Rollback
Restaurar o backup: HSQLDB `RUNSCRIPT FROM '...'`; PostgreSQL `psql -f backup.sql`. As tabelas são recriadas com os dados anteriores (as migrations de criação continuam no histórico).
