# Plano de Dados - `LLM_CONTEXTO_CONVERSAO` (T-043)

## Contexto
- A entidade `ContextoConversacao` foi removida do código (substituída por `LlmSession` / tabela `LLM_SESSION`).
- A tabela `LARGE_LANGUAGE_MODEL.LLM_CONTEXTO_CONVERSAO` foi criada por `VLLM20250210140000__create_contexto_conversacao_table.sql` e não tem mais leitor/escritor no código.
- Verificação: `grep -R "ContextoConversacao" ia-core-*/src` não retorna usos de persistência.

## Achado adicional
Nenhuma migration cria `LLM_SESSION`; o schema versionado só contém `LLM_CONTEXTO_CONVERSAO`.
A entidade `LlmSession` mapeia `LLM_SESSION`, portanto ambientes gerenciados por Flyway precisam de
atenção: a tabela da entidade pode não existir até que uma migration dedicada a crie/migre
(tratado fora desta change; registrado para não misturar com o DROP).

## Plano antes do DROP
1. **Backup obrigatório** da tabela no ambiente alvo:
   - HSQLDB: `SCRIPT TO 'llm_contexto_conversacao_backup.sql';`
     ou exportar somente a tabela via `SELECT * INTO TEXT FILE ...`/ferramenta SQL.
   - PostgreSQL: `pg_dump -h <host> -d <db> -t 'LARGE_LANGUAGE_MODEL.LLM_CONTEXTO_CONVERSAO' -f llm_contexto_conversacao_backup.sql`
2. **Verificar ausência de consumidores**: nenhuma referência em código (feito) e nenhuma integração externa que leia a tabela diretamente (conferir com o time antes do deploy).
3. **Janela de deploy**: executar a migration `VLLM20261221000200__drop_contexto_conversacao_table.sql` com backup acessível.
4. **Rollback**: restaurar o backup (`RUNSCRIPT FROM '...'` no HSQLDB ou `psql -f` no PostgreSQL).

## Registro da decisão
Aprovado pelo usuário em 2026-12-21 ("Drop com plano de dados nesta change"), com backup e rollback documentados acima.
