# Proposal: Integração LGPD×LogOperation via Chain of Responsibility no Fluxo de CRUD Seguro

## Why

A change `reconciliacao-lgpd-logoperation` (v5) estabeleceu a arquitetura teórica para a integração LGPD×LogOperation via composição + decorator, mas **não implementou o código Java**. O objetivo desta change é **implementar** a integração real no fluxo de CRUD seguro.

### Problema Atual
- `CrudSecuredBaseService` → `LogOperationService` grava `LogOperation` (trilha técnica genérica)
- `LgpdAuditService` existe mas **não é chamado** no fluxo de CRUD seguro
- `LgpdAuditHandler`/`LgpdAuditSinkDecorator` existem mas **não são integrados** ao fluxo de CRUD
- `ContextBuilder`/`AuditHandlerChain`/`LogOperationHandler`/`LgpdAuditHandler` existem mas **não estão conectados** ao fluxo

### Solução: Chain of Responsibility
Implementar um pipeline de handlers (`AuditHandlerChain`) onde:
1. `LogOperationHandler` grava `LogOperation` (trilha técnica genérica)
2. `LgpdAuditHandler` detecta anotações LGPD no DTO e grava `LgpdAuditAccess` correlacionado via `logOperationId`

## What Changes

### Novos Arquivos (Implementação Chain of Responsibility)
- `AuditContext.java` - Contexto compartilhado entre handlers
- `AuditHandler.java` - Interface base dos handlers
- `AuditHandlerChain.java` - Orquestrador da cadeia
- `LogOperationHandler.java` - Handler da trilha técnica (delega para `LogOperationService`)
- `LgpdAuditHandler` (refatorado) - Implementa `AuditHandler` para detectar anotações LGPD e gravar `LgpdAuditAccess`

### Modificações em Arquivos Existentes
| Arquivo | Alteração |
|---------|-----------|
| `AbstractSecuredBaseServiceConfig` | Adicionar `ContextBuilder`, `AuditHandlerChain` |
| `AbstractSecuredBaseService` | Getters para `ContextBuilder`, `AuditHandlerChain` |
| `CrudSecuredBaseServiceConfig` | Adicionar `ContextBuilder` ao construtor |
| `CrudSecuredBaseService` | Getter para `ContextBuilder` |
| `DefaultCrudSecuredBaseServiceConfig` | Passar `ContextBuilder` ao construtor pai |
| `PrivilegeServiceConfig`, `RoleServiceConfig`, `UserServiceConfig` | Passar `ContextBuilder` ao construtor pai |
| `SaveSecuredBaseService` | Chamar `AuditHandlerChain.execute()` no `performSave()` |
| `DeleteSecuredBaseService` | Chamar `AuditHandlerChain.execute()` no `delete()` |
| `CoreSecurityServiceConfiguration` | Beans: `ContextBuilder`, `LogOperationHandler`, `AuditHandlerChain` |

### Integração no Fluxo CRUD
```
PessoaController.salvar(pessoaDTO)
  └─ PessoaService.salvar(pessoaDTO)
       └─ CrudSecuredBaseService.afterSave(entity, dto)
            └─ AuditHandlerChain.execute(AuditContext)
                 ├─ LogOperationHandler.handle(context)
                 │     └─ Grava LogOperation via LogOperationService
                 │     └─ context.setLogOperationId(logOperationId)
                 ├─ LgpdAuditHandler.handle(context)
                 │     ├─ Verifica anotações @LgpdPersonalData/@LgpdLegalBasis no DTO
                 │     ├─ Se positivo: context.setPersonalDataProcessing(true)
                 │     ├─ Cria AuditRecord com OperationType LGPD
                 │     ├─ AuditSink.record() → LgpdAuditSinkDecorator → salva LgpdAuditAccess
                 │     └─ context.setLogOperationId(logOperationId)
                 └─ context.markLgpdProcessed()
```

## Capabilities

### New Capabilities
- `security/lgpd-logoperation-integration`: implementação da integração LGPD×LogOperation via Chain of Responsibility no fluxo de CRUD seguro
- `security/context-builder`: builder para criar `AuditContext` com informações de usuário do contexto de segurança

### Modified Capabilities
- `security/lgpd-logoperation-reconciliacao`: completada (documentação) → implementada (código)

## Impact
- **Código afetado:** `ia-core-security-service` (13 arquivos modificados/novos)
- **Não afetado:** `ia-core-security-model`, `ia-core-rest`, `ia-core-security-view` (integração ocorre apenas no serviço)
- **Banco de dados:** nenhuma migration nova (tabelas já existem pela change `reconciliacao-lgpd-logoperation`)
- **Risco:** baixo — padrão Chain of Responsibility desacoplado, fácil de testar unitariamente

## Referências UC/RN/TC
- UC-077 (Gerenciar Auditoria Acesso) / RN-LGPD-002 (Auditoria Acesso) / TC-LGPD-002 (Auditoria Acesso)
- `docs/use_cases/UC-077-gerenciar-auditoria-acesso.md`
- `docs/business-rules/RN-LGPD-002-auditoria-acesso.md`
- `docs/test_cases/TC-LGPD-002-auditoria-acesso.md`

---

## Estratégia de Implementação (Step-by-Step)

### Fase 1: Novos Arquivos Core (Chain of Responsibility)
1. `AuditContext.java` - Contexto tipado com generics
2. `AuditHandler.java` - Interface
3. `AuditHandlerChain.java` - Orquestrador
4. `LogOperationHandler.java` - Handler genérico
5. `LgpdAuditHandler` (refatorado para implementar `AuditHandler`)

### Fase 2: ContextBuilder
1. `ContextBuilder.java` - Interface
2. `ContextBuilderImpl.java` - Implementação padrão (resolve userName/userCode do SecurityContextHolder)

### Fase 3: Integração no AbstractSecuredBaseService
1. Adicionar `ContextBuilder` e `AuditHandlerChain` ao `AbstractSecuredBaseServiceConfig`
2. Getters em `AbstractSecuredBaseService`

### Fase 4: Configuração Spring (CoreSecurityServiceConfiguration)
1. Beans: `LogOperationHandler`, `LgpdAuditHandler`, `AuditHandlerChain`, `ContextBuilderImpl`

### Fase 5: Configuração dos Configs
1. `CrudSecuredBaseServiceConfig`, `DefaultCrudSecuredBaseServiceConfig`
2. `PrivilegeServiceConfig`, `RoleServiceConfig`, `UserServiceConfig`

### Fase 5: Integração no Fluxo CRUD
1. `SaveSecuredBaseService.performSave()` → `AuditHandlerChain.execute()`
2. `DeleteSecuredBaseService.delete()` → `AuditHandlerChain.execute()`

### Fase 6: ContextBuilderImpl
1. Implementação que resolve `userName`/`userCode` do `SecurityContextHolder`
2. Detecção de anotações LGPD via reflexão

---

## Referências
- Change base: `reconciliacao-lgpd-logoperation` (arquivada em `ia-core-harness/openspec/changes/archive/2026-12-10-reconciliacao-lgpd-logoperation/`)
- UC-077 / RN-LGPD-002 / TC-LGPD-002 (Auditoria Acesso LGPD)
- `docs/use_cases/UC-077-gerenciar-auditoria-acesso.md`
- `docs/business-rules/RN-LGPD-002-auditoria-acesso.md`
- `docs/test_cases/TC-LGPD-002-auditoria-acesso.md`