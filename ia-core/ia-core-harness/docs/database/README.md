# Especificações de Banco de Dados

## Objetivo

Este diretório armazena especificações de banco de dados extraídas do estado real do esquema: DDL, migrations Flyway, ERD, triggers e procedures.

## Convenções

- Cada arquivo especifica uma entidade ou objeto de banco
- Formato: `docs/database/<entidade>.md`
- Conteúdo: DDL, índices, chaves estrangeiras, constraints, triggers, procedures vinculados
- Rastreabilidade: vinculado aos UC de persistência em `docs/use_cases/` e às migrations Flyway

## Quando aplicar

Aplique a extração de specs de banco quando:
- Houver migrations Flyway sem especificação correspondente
- For necessário verificar divergência entre esquema real e specs
- Mudanças no esquema precisem de baseline de especificação

## Habilidade relacionada

Use a skill `reverse-engineer` para derivar o entity model e ERD a partir do código e schema existente.

STATUS: DONE

## SUMMARY: Pasta docs/database criada para especificações de banco de dados (G-010).
