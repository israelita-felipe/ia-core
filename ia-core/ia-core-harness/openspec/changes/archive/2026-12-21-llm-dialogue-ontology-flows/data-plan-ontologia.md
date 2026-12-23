# Plano de Dados - Tabela `ONTOLOGIA`

## Contexto
A entidade `Ontologia` usava `@Table(name = "ONTOLOGIA")`, fora da convenção de prefixo `LLM_` das demais tabelas do módulo. Ela foi padronizada para `LLM_ONTOLOGIA` (migration `VLLM20261221000400__rename_ontologia_to_llm_ontologia.sql`).

## Estado atual
- Não existe repositório, use case nem controller de `Ontologia`: o runtime persiste o conteúdo ontológico em `LLM_SESSION.contexto_ontologia`/`contexto_entendimento`.
- A tabela antiga pode conter dados de versões anteriores, mesmo sem uso atual.

## Backup obrigatório antes do deploy
- HSQLDB: `SCRIPT TO 'ontologia_backup.sql';` ou `SELECT * FROM LARGE_LANGUAGE_MODEL.ONTOLOGIA`.
- PostgreSQL: `pg_dump -h <host> -d <db> -t 'LARGE_LANGUAGE_MODEL.ONTOLOGIA' -f ontologia_backup.sql`.
  (Se o schema não existir no ambiente, nada a fazer.)

## Execução
A migration cria `LLM_ONTOLOGIA` (schema da entidade) e executa `DROP TABLE IF EXISTS ONTOLOGIA`. Portanto:
1. Exportar os dados da tabela antiga.
2. Aplicar a migration.
3. Conferir `LLM_ONTOLOGIA` no schema final.

## Rollback
Restaurar o backup (`RUNSCRIPT FROM '...'` no HSQLDB ou `psql -f` no PostgreSQL) e reverter a migration no histórico se necessário.
