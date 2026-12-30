# RN-LOGOP-REFACTOR-001

## Visão Geral
`LogOperationService` MUST limitar-se à persistência de `LogOperationDTO`, enquanto a construção do DTO a partir de `AuditContext`, a serialização com máscara LGPD, o mapeamento de operação e a propagação de `sourceIp` pertencem aos handlers de `LogOperation`.

## Referência
- **CDU**: UC-114 (Refatoração de LogOperationService e Handlers de Auditoria)
- **Módulo**: ia-core-security-service, ia-core-security-service-model
- **Regra**: LOGOP-REFACTOR-001

## Regra

### LOGOP-REFACTOR-001 - Separação de responsabilidades entre service e handlers
- **Nome**: Separação de responsabilidades entre `LogOperationService` e handlers
- **Descrição**: `LogOperationService` expõe apenas `log(LogOperationDTO)` e `logRead(LogOperationDTO)` e não referencia `AuditContext`, `Gson` de máscara nem `OperationEnum` em sua lógica. `AbstractLogOperationHandler` centraliza `buildLogOperation`, `toJson` com `MASKING_GSON`, `mapOperationType` e `persist`/`persistRead`; cada handler concreto apenas constrói o DTO a partir de `AuditContext` e delega ao service. `logRead` mantém `@TransactionalWriteIndependent`.
- **Severidade**: MEDIA
- **Referência CDU**: UC-114-Refatoracao-De-LogOperationService

## Critérios
- `LogOperationService` não possui método `log(AuditContext)` nem `logRead(AuditContext)`
- `AbstractLogOperationHandler` implementa `AuditHandler` e fornece `handle`, `supports`, `buildLogOperation`, `persist`, `persistRead`, `toJson`, `toJsonIfNotString` e `mapOperationType`
- `LogOperationSaveHandler`, `LogOperationDeleteHandler`, `LogOperationReadHandler` e `LogOperationListHandler` extendem `AbstractLogOperationHandler` e são registrados como beans em `CoreSecurityServiceConfiguration`
- `LogOperationDTO.sourceIp` é preenchido a partir de `AuditContext.getSourceIp()` por todos os handlers
- `LogOperationHandler` é removido integralmente (sem `@Deprecated`, sem shim de compatibilidade); todos os chamadores, configurações e testes são atualizados
- `LgpdAuditService` expõe apenas `log(LgpdAuditAccessDTO)` como ponto de escrita
- `mvn test -pl ia-core-security-service` passa (586 testes)
- Extensão (T-050..T-059): `AbstractLgpdAuditHandler` centraliza detecção `@LgpdPersonalData`/`@LgpdLegalBasis`, `inferLegalBasis`, `mapOperationType`, `resolveUserId`, defaults e construção de `LgpdAuditAccessDTO`; `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` substituem `LgpdAuditHandler` na cadeia; `LgpdAuditService.log(LgpdAuditAccessDTO)` e `LgpdReadAuditService.logRead(LgpdAuditAccessDTO)` não conhecem `AuditContext`; `LgpdAuditHandler`, `handleIfPersonalData`, `log(AuditContext)`, `logRead(AuditContext)` e `buildRecord(AuditContext)` são removidos sem compatibilidade legada; `REQUIRES_NEW`, métricas, guarda anti-duplicação de READ (`newValue != null`) e correlação `logOperationId` são preservados
- Nenhuma classe ou método `@Deprecated` de auditoria é retido; documentação, Javadoc e testes são atualizados para a arquitetura resultante

## Padrão de implementação
Composition over inheritance no service (ADR-004 via `LogOperationServiceConfig`) + classe base abstrata para os handlers, sem mudar assinaturas dos puntos de entrada injetados consumidoras.

## Referências
- `ia-core-security-service/src/main/java/com/ia/core/security/service/log/operation/LogOperationService.java` L10-35, L58-95
- `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AbstractLogOperationHandler.java` L52-196
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/log/operation/LogOperationDTO.java` L114
- `ia-core-security-service/src/main/java/com/ia/core/security/service/config/CoreSecurityServiceConfiguration.java` L84-105
- Nível de confiança: 🟢 CONFIRMED (commit `88852f06`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | ia-core-logoperation-service-refactor |
