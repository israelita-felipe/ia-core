# Spec: Refatoração de LogOperationService (baseline implementado)

## Objetivo

Registrar o comportamento observável do refactor de `LogOperationService` e dos handlers de `LogOperation` implementado em `88852f06`, sem alterar a trilha técnica de auditoria nem a conformidade LGPD.

## Contrato Atual

- `LogOperationService.log(LogOperationDTO)` persiste via `save(dto)`, logando e relançando falhas; `LogOperationService.logRead(LogOperationDTO)` adiciona `@TransactionalWriteIndependent`.
- `AbstractLogOperationHandler` implementa `handle`, `supports`, `buildLogOperation`, `persist`, `persistRead`, `toJson`, `toJsonIfNotString` e `mapOperationType`.
- `LogOperationSaveHandler`, `LogOperationDeleteHandler`, `LogOperationReadHandler` e `LogOperationListHandler` constroem o DTO a partir de `AuditContext` e delegam ao service.
- `LogOperationDTO.sourceIp` é preenchido a partir de `AuditContext.getSourceIp()`.
- `LgpdAuditService` expõe `log(LgpdAuditAccessDTO)` e `buildRecord(AuditContext)`, mantendo `log(AuditContext)`.
- `LogOperationHandler` é removido integralmente (T-060), sem retenção de código `@Deprecated`.
- Extensão pendente (T-050..T-059): `AbstractLgpdAuditHandler`, `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir de `AuditContext`; `LgpdAuditService` e `LgpdReadAuditService` limitam-se à persistência do DTO, preservando `REQUIRES_NEW`, métricas, guarda anti-duplicação e correlação por `logOperationId`; `LgpdAuditHandler`, `handleIfPersonalData`, `log(AuditContext)`, `logRead(AuditContext)` e `buildRecord(AuditContext)` são removidos sem compatibilidade legada.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md`
- RN: `docs/business-rules/RN-LOGOP-REFACTOR-001.md`
- TC: `docs/test_cases/TC-LOGOP-REFACTOR-001.md`

## Referências

- `ia-core-security-service/src/main/java/com/ia/core/security/service/log/operation/LogOperationService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AbstractLogOperationHandler.java`
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDTO.java`
