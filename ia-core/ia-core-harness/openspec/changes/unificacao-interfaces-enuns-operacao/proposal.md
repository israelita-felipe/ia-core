# Proposal

## Why

O projeto mantém duas interfaces e dois enuns que modelam conceitualmente a mesma coisa (tipos de operação CRUD), de forma redundante e desacoplada: `Operation`/`OperationEnum` (em `ia-core-security-model`) e `EventType`/`CrudOperationType` (em `ia-core-service`). Essa duplicação resulta em:
- Dois contratos distintos para o mesmo domínio de operação (create/read/update/delete), forçando conversões e mapeamentos desnecessários entre camadas de serviço e segurança.
- `AuditHandler`, `AuditContext`, `ContextBuilder` e classes relacionadas dependem de tipos concretos (`OperationEnum` ou `CrudOperationType`) em vez de uma interface comum, dificultando a criação de novos `AuditHandler` por outros módulos.
- Inconsistência de valores string (`"CREATE"` vs `"CREATED"`, português vs inglês) e de métodos helpers (`isCreated()`/`isUpdated()`/`isDeleted()` existem em um e não no outro).

## What Changes

- Criar interface comum `OperationType` em `ia-core-model` (`com.ia.core.model.operation.OperationType`) com método `String value()`.
- Definir operações padronizadas: `READ`, `INSERT`, `DELETE`, `UPDATE`.
- Fazer `AuditHandler`, `AuditContext`, `ContextBuilder`, `DefaultContextBuilder` e `LogOperationHandler` dependerem da interface `OperationType` em vez de tipos concretos (`OperationEnum` ou `CrudOperationType`).
- Manter `OperationEnum` e `CrudOperationType` implementando a interface comum para retrocompatibilidade, permitindo migração gradual.

## Capabilities

### New Capabilities

- `ia-core/operation/unified-operation-type`: Define a interface comum `OperationType` e as operações padronizadas (READ, INSERT, DELETE, UPDATE) que podem ser implementadas por qualquer enum ou classe, permitindo que `AuditHandler`, `AuditContext`, `ContextBuilder` e classes relacionadas dependam da interface em vez de tipos concretos.

### Modified Capabilities

- (nenhum)

## Impact

- `ia-core-model`: nova interface `OperationType`.
- `ia-core-security-service`: `AuditContext`, `DefaultContextBuilder`, `ContextBuilder`, `LogOperationHandler`, `LgpdAuditHandler` — alteração de tipo de dependência (concreto → interface).
- `ia-core-security-model`: `OperationEnum` passa a implementar a interface comum (se ainda não o fizer de forma direta à interface de `ia-core-model`).
- `ia-core-service`: `CrudOperationType` passa a implementar a interface comum.
- Testes de unidade e integração que usam `OperationEnum` ou `CrudOperationType` diretamente podem precisar de ajustes para usar a interface comum.
