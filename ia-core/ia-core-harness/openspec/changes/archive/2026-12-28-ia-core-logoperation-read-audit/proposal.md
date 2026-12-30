# Proposal: Gravar operacoes de leitura (READ) no LogOperation

## Why

### Problema Atual

O `LogOperationHandler` deliberadamente **nao grava** `LogOperation` para operacoes de leitura (`OperationType.READ`) — veja `LogOperationHandler.java` linhas 82-85. Como consequencia, a pagina de auditoria do usuario (menu de seguranca), que consulta apenas `LogOperation` via `AuditOperationListViewModel` → `LogOperationManager` → `LogOperationRepositoryPort.findByUserCode()`, **nao exibe operacoes de leitura** (find/findAll).

As leituras sao gravadas como `LgpdAuditAccess` com `operacao=READ`, mas:
1. `LgpdAuditAccess` so registra operações que envolvem **dados pessoais** (campos anotados com `@LgpdPersonalData`/`@LgpdLegalBasis`)
2. Operacoes de leitura que nao tocam dados pessoais nao ficam registradas em nenhum lugar
3. A view precisa consultar duas fontes diferentes (`LogOperation` + `LgpdAuditAccess`) para exibir o historico completo do usuario

### Oportunidade

Reavaliar a decisão D-03 da change arquivada `2026-12-22-lgpd-read-access-audit`, que rejeitou gravar `LogOperation` mínimo para READ por duplicacao de registro e por `oldValue`/`newValue` nao fazerem sentido em leitura.

Com a abordagem proposta, `LogOperation` grava READ com `newValue` (o DTO lido, quando disponível) e sem `oldValue`. Isso permite que a view de auditoria exiba **todas** as operações (incluindo leituras) a partir de uma única fonte (`LogOperation`), simplificando a consulta e cobrindo leituras de DTOs que nao sao dados pessoais.

### Solução

Modificar:
1. `LogOperationHandler`: remover o early-return para READ; gravar `LogOperation` para operacoes de leitura
2. `FindSecuredBaseService.find()`: montar `AuditContext` com `operationType=READ`
3. `ListSecuredBaseService.findAll()`: montar `AuditContext` com `operationType=READ`
4. `LogOperationService.log()`: lidar com `operation=READ` sem `oldValue`

A auditoria de conformidade LGPD (`LgpdAuditHandler` → `LgpdAuditAccess`) continua inalterada.

## What Changes

### Componentes Modificados

| Componente | Mudança |
|------------|---------|
| `LogOperationHandler` | Grava `LogOperation` para READ (remove early-return) |
| `LogOperationService` | Lida com `operation=READ` sem `oldValue` |
| `FindSecuredBaseService` | Monta `AuditContext` com `operationType=READ` |
| `ListSecuredBaseService` | Monta `AuditContext` com `operationType=READ` |

### Nao Incluido
- Modificacao da view para consultar `LgpdAuditAccess` (a view continua consultando apenas `LogOperation`)
- Mudanca na auditoria de conformidade LGPD (`LgpdAuditAccess` continua sendo gravado para READ quando houver dado pessoal)

## Impact

| Modulo | Impacto |
|--------|---------|
| `ia-core-security-service` | LogOperationHandler, LogOperationService, FindSecuredBaseService, ListSecuredBaseService |
| `ia-core-security-service-model` | Nenhuma mudanca de entidade |
| `ia-core-security-view` | Nenhuma mudanca (view ja consulta LogOperation) |

## Referencias
- Change arquivada `2026-12-22-lgpd-read-access-audit` (decisao D-03 rejeitada)
- UC-090: Consolidacao da Auditoria LGPD na Cadeia de Handlers
- RN-AUDIT-001: Consolidacao da escrita de auditoria LGPD
- LogOperationHandler.java linhas 82-85 (early return para READ)
