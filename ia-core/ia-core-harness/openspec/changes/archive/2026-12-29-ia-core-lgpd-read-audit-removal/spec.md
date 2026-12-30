# Spec: Remoção de LgpdReadAuditSupport

## Objetivo

Registrar o comportamento resultante após a remoção de `LgpdReadAuditSupport`: o contexto de auditoria de leitura (READ) é montado diretamente pelos hooks `find`/`findAll` dos serviços seguros usando `ContextBuilder` + `ReadAuditScope`, sem a classe intermediária; o `AuditContext` é suficiente para carregar `readScope`, `affectedIds`, `dataAffected`, `executionContext`, `userId`, `sourceIp` e demais campos de auditoria LGPD.

## Contrato Resultante

- `FindSecuredBaseService.find(id)` e `ListSecuredBaseService.findAll(request)` montam o `AuditContext` de READ (`newValue == null`) com `readScope` ITEM/LIST, `affectedIds`, `dataAffected` truncado, `executionContext` (`<Servico>#find|findAll`) e executam a `AuditHandlerChain` com guardas de profundidade (`ReadAuditScope.enter()`) e deduplicação (`ReadAuditScope.markIfAbsent`).
- `AbstractLgpdAuditHandler` / `LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir do `AuditContext` e delegam a `LgpdReadAuditService.logRead(dto)` em transação própria (`REQUIRES_NEW`, `readOnly=false`).
- `LogOperationReadHandler` / `LogOperationListHandler` gravam a trilha técnica `LogOperation` quando há `newValue != null` (contextos do service); contextos com `newValue == null` (auditoria LGPD pura) são ignorados por esses handlers.
- `LgpdReadAuditService` expõe `logRead(LgpdAuditAccessDTO)` (sem `AuditContext`), preservando `REQUIRES_NEW`, métricas `DURATION_METRIC`/`FAILURE_METRIC` e modo de falha `LOG`/`FAIL` aplicado pelo chamador.
- Não existe `LgpdReadAuditSupport`, `LgpdReadAuditProperties` nem `LgpdReadAuditConfiguration`.
- `BaseSecuredService` não expõe `getLgpdReadAuditSupport()`; `AbstractSecuredBaseService` não tem o campo `lgpdReadAuditSupport`.
- O `sourceIp` não é mais resolvido via `RequestContextHolder` dentro do módulo service.

## Rastreabilidade AIUP

- UC: `docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md`
- RN: `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md`
- TC: `docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md`
- UC: `docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md`
- RN: `docs/business-rules/RN-LOGOP-READ-001.md`
- TC: `docs/test_cases/TC-LOGOP-READ-001.md`

## Referências

- `ia-core-security-service/src/main/java/com/ia/core/security/service/FindSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/ListSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/AbstractSecuredBaseService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/BaseSecuredService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/ContextBuilder.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/DefaultContextBuilder.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/ReadAuditScope.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdAuditReadHandler.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LgpdReadAuditService.java`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AbstractLgpdAuditHandler.java`
