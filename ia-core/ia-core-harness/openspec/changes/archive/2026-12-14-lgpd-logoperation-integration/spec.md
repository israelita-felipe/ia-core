# Spec: Integração LGPD×LogOperation via Chain of Responsibility no Fluxo de CRUD Seguro

## 1. Objetivo

Implementar a integração real entre LGPD e LogOperation no fluxo de CRUD seguro, usando o padrão Chain of Responsibility. A change anterior `reconciliacao-lgpd-logoperation` (v5) estabeleceu a arquitetura teórica, mas não implementou o código Java.

## 2. Escopo

### Incluído
- Criação dos componentes de Chain of Responsibility: `AuditContext`, `AuditHandler`, `AuditHandlerChain`, `LogOperationHandler`, `LgpdAuditHandler` (refatorado), `ContextBuilder` + `ContextBuilderImpl`.
- Injeção de `ContextBuilder` na hierarquia de configurações (`AbstractSecuredBaseServiceConfig`, `CrudSecuredBaseServiceConfig`, `DefaultCrudSecuredBaseServiceConfig`, `PrivilegeServiceConfig`, `RoleServiceConfig`, `UserServiceConfig`).
- Integração no fluxo CRUD: `SaveSecuredBaseService.performSave()` e `DeleteSecuredBaseService.delete()` executam `AuditHandlerChain.execute(AuditContext)`.
- Beans Spring em `CoreSecurityServiceConfiguration`: `LogOperationHandler`, `AuditHandlerChain`, `ContextBuilder`.
- Migração Flyway `V20261210000001__add_log_operation_id_to_lgpd_audit_access.sql` (coluna `logOperationId` em `LGPD_AUDIT_ACCESS`).

### Não incluído
- Renomear coluna `operataion` → `operation` (follow-up separado).
- Unificar enums `OperationEnum`/`OperationType`.
- Tocar service/mapper/DTO/view/REST genéricos.
- Implementar anotações LGPD em entidades/DTOs (documentação apenas no design.md).

## 3. Fluxo de Execução

```
PessoaController.salvar(pessoaDTO)
  └─ PessoaService.salvar(pessoaDTO)
       └─ CrudSecuredBaseService.afterSave(entity, dto)
            └─ AuditHandlerChain.execute(AuditContext)
                 ├─ LogOperationHandler.handle(context)
                 │     └─ Grava LogOperation via LogOperationRepositoryPort
                 │     └─ context.setLogOperationId(logOperationId)
                 ├─ LgpdAuditHandler.handle(context)
                 │     ├─ Verifica anotações @LgpdPersonalData/@LgpdLegalBasis no DTO
                 │     ├─ Se positivo: context.setPersonalDataProcessing(true)
                 │     ├─ Cria AuditRecord com OperationType LGPD
                 │     ├─ AuditSink.record() → JdbcLogOperationAuditSink + LgpdAuditSinkDecorator
                 │     └─ LgpdAuditAccess salvo com logOperationId correlacionado
                 └─ context.markLgpdProcessed()
```

## 4. Artefatos AIUP Referenciados

| Artefato | Caminho | Papel |
|----------|---------|-------|
| UC-077 | `docs/use_cases/UC-077-gerenciar-auditoria-acesso.md` | Caso de uso: Gerenciar Auditoria de Acesso a Dados Pessoais |
| RN-LGPD-002 | `docs/business-rules/RN-LGPD-002-auditoria-acesso.md` | Regra: Auditoria de Acesso (CREATE/READ/UPDATE/DELETE sobre dados pessoais gera LgpdAuditAccess) |
| TC-LGPD-002 | `docs/test_cases/TC-LGPD-002-auditoria-acesso.md` | Caso de teste: Auditoria de Acesso LGPD |

## 5. Módulos e Arquivos Afetados

- `ia-core-security-service` (13 arquivos modificados/novos)
- Não afetado: `ia-core-security-model`, `ia-core-rest`, `ia-core-security-view`

## 6. Riscos

| Risco | Mitigação |
|-------|-----------|
| Duas escritas não-atômicas (genérico + LGPD) | `@Transactional` no decorator; mesma transação |
| `logOperationId` nullable gera lacunas nos relatórios | ROPA trata null explicitamente |

## 7. Critérios de Aceite

- `AuditContext`, `AuditHandler`, `AuditHandlerChain`, `LogOperationHandler`, `ContextBuilder` implementados e compilando.
- `SaveSecuredBaseService.performSave()` chama `config.getContextBuilder().newContext()` e `auditHandlerChain.execute(context)`.
- `DeleteSecuredBaseService.delete()` chama `config.getContextBuilder().newContext()` e `auditHandlerChain.execute(context)`.
- `ContextBuilder.newContext()` resolve `userName`/`userCode` do contexto de segurança (Spring Security + JWT), desacoplando a forma de segurança.
- Beans Spring registrados em `CoreSecurityServiceConfiguration`.
- Migração Flyway aplicada (coluna `logOperationId` em `LGPD_AUDIT_ACCESS`).
- Testes unitários passando para handlers e cadeia.

## 8. Rastreabilidade

- Task OpenSpec: `lgpd-logoperation-integration` → `T-001`..`T-NNN`
- UC: UC-077
- RN: RN-LGPD-002
- TC: TC-LGPD-002
- Change base: `reconciliacao-lgpd-logoperation` (arquivada)
