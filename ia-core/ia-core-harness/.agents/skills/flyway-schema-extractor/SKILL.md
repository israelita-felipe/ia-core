---
name: flyway-schema-extractor
description: >
  Extrai specs de banco de dados (migrations Flyway, esquema, ERD, triggers e procedures)
  para documentar a camada de persistência. Vincula cada spec ao UC de persistência
  correspondente.
category: governance
when_to_use: Ative quando houver entidades JPA sem tabela correspondente no banco de dados
ou quando precisar documentar o esquema de banco de dados existente.
tools:
  - Read
  - Grep
  - Glob
  - List
schema_version: "1"
protocol: rules
readonly: true
metadata:
  version: "1.0.0"
  persona: "flyway-schema-extractor"
  argument-hint: "[módulo jpa] | [uc de persistência]"
  fase: "governanca"
  rede: "ia-core-harness"
  permissions:
    read: allow
    glob: allow
    grep: allow
    list: allow
---

# Skill: Extrator de Esquema de Banco de Dados (Flyway Schema)

## Objetivo

Extrair specs de banco de dados (migrations Flyway, esquema, ERD, triggers e procedures)
para documentar a camada de persistência. Vincula cada spec ao UC de persistência
correspondente.

## Quando usar

Ative esta skill quando:
- Existem entidades JPA sem tabela correspondente no banco de dados
- Precisa documentar o esquema de banco de dados existente
- Precisa criar ERD (diagrama Entidade-Relacionamento) para documentação
- Precisa documentar triggers e procedures do banco de dados

## Fluxo de Execução

1. **Identificar entidades sem tabela:** Analisar entidades JPA em módulos de serviço
   e identificar aquelas que não têm tabela correspondente no banco de dados.
2. **Executar skill flyway-schema:** Para cada entidade sem tabela, executar a skill
   flyway-schema para criar migrations versionadas.
3. **Extrair esquema do banco:** Extrair o esquema atual do banco de dados (tabelas,
   colunas, constraints, índices).
4. **Criar ERD:** Criar diagrama Entidade-Relacionamento em docs/database/.
5. **Documentar triggers e procedures:** Documentar triggers e procedures do banco
   de dados.
6. **Vincular specs aos UC:** Vincular cada spec ao UC de persistência correspondente.

## Estrutura de Especificação de Banco de Dados

Cada spec de banco de dados deve conter:

```markdown
# Especificação de Banco de Dados - <Nome da Entidade>

## Identificador
UC-XXX-<Nome da Entidade>

## Descrição
Descrição da entidade e seu propósito no sistema.

## Rastreabilidade
- CDU vinculado: UC-XXX
- Tabela: nome da tabela no banco de dados
- Migração Flyway: arquivo de migração

## Esquema da Tabela
| Coluna | Tipo | Constraints | Descrição |
|--------|------|-------------|-----------|
| <nome> | <tipo> | <constraints> | <descrição> |

## Relacionamentos
| Relacionamento | Tipo | Entidade Destino | Descrição |
|----------------|------|------------------|-----------|
| <nome> | <tipo> | <entidade> | <descrição> |

## Triggers e Procedures
| Nome | Tipo | Descrição |
|------|------|-----------|
| <nome> | <tipo> | <descrição> |

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Versão | 1.0 |
| Data | <data> |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
```

## Exemplo de Uso

```python
# Exemplo de uso do extrator de specs de banco de dados
extractor = FlywaySchemaExtractor()
entidades_sem_tabela = extractor.identificar_entidades_sem_tabela()
for entidade in entidades_sem_tabela:
    migration = extractor.criar_migration(entidade)
    schema = extractor.extrair_esquema(entidade)
    erd = extractor.criar_erd([entidade])
    triggers = extractor.documentar_triggers()
    spec = extractor.criar_spec_banco(entidade, migration, schema, erd, triggers)
    spec.salvar('docs/database/')
```

## Referências

- Skill: flyway-schema (extração de schema do Flyway)
- Diretório: docs/database/
- CDU vinculado: docs/use_cases/

## Metadados

| Campo | Valor |
|-------|-------|
| Status | Proposed |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
