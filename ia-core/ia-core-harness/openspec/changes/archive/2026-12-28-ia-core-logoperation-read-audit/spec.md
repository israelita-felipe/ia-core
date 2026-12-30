# Spec: Gravar operacoes de leitura (READ) no LogOperation

## Resumo Executivo

Modificar o `LogOperationHandler` para gravar `LogOperation` tambem para operacoes de leitura (find/findAll), e ajustar os services `find`/`findAll` para montar o `AuditContext` de leitura, permitindo que a view de auditoria do usuario exiba todas as operacoes (incluindo leituras) a partir de `LogOperation`.

## Escopo

### Incluido
- Modificar `LogOperationHandler.handle()` para tratar `READ` gravando `LogOperation` (sem `oldValue`, com `newValue` quando disponível)
- Modificar `LogOperationService.log()` para lidar com `operation=READ` sem `oldValue`
- Modificar `FindSecuredBaseService.find()` para montar `AuditContext` com `operationType=READ`
- Modificar `ListSecuredBaseService.findAll()` para montar `AuditContext` com `operationType=READ`
- Testes unitários e de integração para o novo comportamento

### Nao Incluido
- Modificacao da view de auditoria (ja consulta `LogOperation`)
- Mudanca na auditoria de conformidade LGPD (`LgpdAuditAccess` continua inalterado)
- Criacao de novo endpoint REST

## Arquitetura

```
Usuario executa find(id) ou findAll(request)
    │
    ▼
Service monta AuditContext com operationType=READ
    │
    ▼
AuditHandlerChain executa LogOperationHandler
    │
    ├─► LogOperationHandler grava LogOperation (operation=READ, newValue=DTO lido)
    │       → seta logOperationId no contexto
    │
    └─► LgpdAuditHandler continua processando (auditoria LGPD inalterada)
    │
    ▼
View de auditoria consulta LogOperation por userCode → exibe leituras + gravacoes
```

## Regras de Negocio

| ID | Descricao |
|----|-----------|
| LOGOP-READ-001 | LogOperation grava operacoes de leitura (READ) |

## Componentes

| Componente | Responsabilidade |
|------------|------------------|
| `LogOperationHandler` | Grava `LogOperation` para operacoes de leitura |
| `LogOperationService` | Persiste `LogOperation` para READ sem `oldValue` |
| `FindSecuredBaseService` | Monta `AuditContext` READ para `find()` |
| `ListSecuredBaseService` | Monta `AuditContext` READ para `findAll()` |

## Dependencias
- `AuditHandlerChain` (ja existente)
- `AuditContext` (ja existente, com `operationType`, `entityType`, `entityId`, `newValue`, `oldValue`)
- `LogOperationRepositoryPort` (ja existente)

## Recursos
- `LogOperationHandler.java`: modificar tratamento de READ
- `LogOperationService.java`: modificar `log()` para lidar com READ
- `FindSecuredBaseService.java`: montar AuditContext READ
- `ListSecuredBaseService.java`: montar AuditContext READ

## Referencias
- UC-111: Auditar Operacoes de Leitura no LogOperation
- RN-LOGOP-READ-001: LogOperation grava operacoes de leitura
- TC-LOGOP-READ-001: LogOperation grava operacoes de leitura
- Change arquivada `2026-12-22-lgpd-read-access-audit` (decisao D-03 a ser reavaliada)
