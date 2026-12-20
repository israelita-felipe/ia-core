# Design

## Context

O projeto mantém duas interfaces e dois enuns que modelam a mesma coisa (tipos de operação CRUD):

- `Operation` / `OperationEnum` em `ia-core-security-model` (`com.ia.core.security.model.functionality`), com valores `CREATE`, `READ`, `UPDATE`, `DELETE`.
- `EventType` / `CrudOperationType` em `ia-core-service` (`com.ia.core.service.event`), com valores `CREATED`, `UPDATED`, `DELETED`.

Classes de auditoria (`AuditContext`, `DefaultContextBuilder`, `ContextBuilder`, `LogOperationHandler`, `LgpdAuditHandler`) dependem diretamente de `CrudOperationType` ou `OperationEnum`, impedindo que novos `AuditHandler` sejam criados por outros módulos sem depender de tipos concretos de segurança ou serviço.

A interface comum deve ficar em `ia-core-model` (`com.ia.core.model.operation.OperationType`) para evitar que `ia-core-security-model` dependa de `ia-core-service-model`, pois nenhum módulo de entidade (JPA) deve ter dependência de um módulo de service.

## Goals / Non-Goals

**Goals:**
- Criar interface comum `OperationType` em `ia-core-model` com método `String value()`.
- Definir operações padronizadas: `READ`, `INSERT`, `DELETE`, `UPDATE`.
- Fazer `AuditHandler`, `AuditContext`, `ContextBuilder`, `DefaultContextBuilder` e `LogOperationHandler` dependerem de `OperationType` em vez de tipos concretos.
- Manter `OperationEnum` e `CrudOperationType` implementando a interface comum para retrocompatibilidade e migração gradual.

**Non-Goals:**
- Remover `OperationEnum` ou `CrudOperationType` do código (eles continuam existindo, apenas implementando a interface comum).
- Alterar a persistência de `LogOperation.operation` (coluna do banco) nesta change.
- Alterar valores string existentes (`"CREATE"`, `"CREATED"`, etc.) nesta change.

## Decisions

### Interface em ia-core-model

A interface `OperationType` fica em `ia-core-model` (`com.ia.core.model.operation.OperationType`) por ser o módulo de entidade de nível mais baixo, sem dependência de `ia-core-service-model` ou `ia-core-security-model`. Isso permite que qualquer módulo (incluindo segurança) dependa dela sem criar dependências circulares.

Alternativa considerada: `ia-core-service`. Rejeitada porque `ia-core-security-model` (que tem `OperationEnum`) não deveria depender de `ia-core-service-model`, conforme princípio de que módulos de entidade não dependem de módulos de service.

### Operações padronizadas: READ, INSERT, DELETE, UPDATE

Conjunto coerente com semântica de CRUD/banco de dados. Difere dos valores atuais (`CREATE/READ/UPDATE/DELETE` e `CREATED/UPDATED/DELETED`) para padronizar em verbos de DDL/DML.

Alternativa considerada: reutilizar `CREATE/READ/UPDATE/DELETE` do `OperationEnum`. Rejeitada porque o objetivo é criar um conjunto unificado e neutro, não imitar um dos enuns existentes.

### Dependência da interface em handlers

`AuditHandler`, `AuditContext`, `ContextBuilder`, `DefaultContextBuilder` e `LogOperationHandler` passam a depender de `OperationType` (interface) em vez de `CrudOperationType` ou `OperationEnum` (concreto). Isso permite que qualquer enum ou classe que implemente `OperationType` seja usada por esses handlers.

Alternativa considerada: manter sobrecarga de métodos aceitando tanto interface quanto concreto. Rejeitada porque aumenta complexidade sem necessidade; a interface é suficiente.

## Risks / Trade-offs

[Quebra de mudança nos imports] → Classes que importam `CrudOperationType` ou `OperationEnum` diretamente precisarão atualizar para importar `OperationType` ou manter ambos durante a migração.

[Valores string diferentes] → `OperationEnum` usa `"CREATE"`, `"READ"`, etc.; `CrudOperationType` usa `name()` (`"CREATED"`, etc.). A nova interface não impõe valores; cada implementação define seu `value()`. Isso pode causar inconsistência se não houver convenção. Mitigação: documentar que novos enuns devem usar `READ`, `INSERT`, `DELETE`, `UPDATE`.

[Testes dependem de tipos concretos] → Testes que usam `OperationEnum.CREATE` ou `CrudOperationType.CREATED` precisam ser ajustados para usar a interface ou manter ambos durante a transição.

## Migration Plan

1. Criar interface `OperationType` em `ia-core-model`.
2. Fazer `OperationEnum` (em `ia-core-security-model`) implementar `OperationType`.
3. Fazer `CrudOperationType` (em `ia-core-service`) implementar `OperationType`.
4. Alterar `AuditContext`: campo `operationType` de `CrudOperationType` para `OperationType`; getter/setter atualizados.
5. Alterar `ContextBuilder`: parâmetros `operation`/`crudOperation` de `CrudOperationType` para `OperationType`.
6. Alterar `DefaultContextBuilder`: parâmetros e uso interno atualizados para `OperationType`.
7. Alterar `LogOperationHandler`: uso de `CrudOperationType` e métodos `isCreated()`/`isUpdated()`/`isDeleted()` substituídos por verificação via `OperationType.value()` ou métodos default na interface.
8. Alterar `LgpdAuditHandler` se usar `CrudOperationType` (verificar uso direto).
9. Atualizar `SaveSecuredBaseService`, `DeleteSecuredBaseService`, `CrudSecuredBaseService` que passam `CrudOperationType` para o contexto.
10. Atualizar testes que usam `CrudOperationType` ou `OperationEnum` diretamente.

## Open Questions

- A interface `OperationType` deve incluir métodos default `isCreated()`, `isUpdated()`, `isDeleted()` (herdados do `CrudOperationType`) para facilitar migração?
- `OperationEnum` deve manter seus valores atuais (`"CREATE"`, etc.) ou adotar os novos (`"INSERT"`, etc.)?
