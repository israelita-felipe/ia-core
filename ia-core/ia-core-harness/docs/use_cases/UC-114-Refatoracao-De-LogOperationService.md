# UC-114 - Refatoração de LogOperationService e Handlers de Auditoria

## Identificador
UC-114

## Título
Refatoração de LogOperationService e Handlers de Auditoria

## Objetivo

Separar responsabilidades entre `LogOperationService` (persistência de `LogOperationDTO`) e a família de handlers de `LogOperation` (construção do DTO a partir de `AuditContext`, serialização com máscara LGPD, mapeamento de operação e propagação de `sourceIp`), reduzindo o acoplamento do serviço ao contexto de auditoria e preservando o comportamento observável da trilha técnica.

## Rastreabilidade
- Artefato OpenSpec: change `ia-core-logoperation-service-refactor` (reconstrução retroativa do commit `88852f06`)
- RN vinculados: RN-LOGOP-REFACTOR-001
- TC vinculados: TC-LOGOP-REFACTOR-001
- Relacionado: UC-090, UC-111, RN-AUDIT-001, RN-LOGOP-READ-001, TC-AUDIT-001, TC-LOGOP-READ-001

## Atores
- Engenheiro de Software (mantém a cadeia de auditoria e o serviço de LogOperation)
- Arquiteto (valida limites de módulo e contratos transacionais)

## Pré-condições
- `AuditHandlerChain` com handlers `LogOperation*Handler` registrados em `CoreSecurityServiceConfiguration`
- `AuditContext` contém `operationType`, `entityType`, `entityId`, `sourceIp`, `oldValue`/`newValue` e dados de usuário
- `LogOperationServiceConfig` injeta `LogOperationService` nos consumidores via ADR-004

## Pós-condições
- `LogOperationService` expõe `log(LogOperationDTO)` e `logRead(LogOperationDTO)` sem conhecer `AuditContext`; `LogOperationHandler` é removido integralmente, sem `@Deprecated`
- `AbstractLogOperationHandler` centraliza serialização com máscara LGPD, mapeamento de operação e persistência
- `LogOperationSaveHandler`, `LogOperationDeleteHandler`, `LogOperationReadHandler` e `LogOperationListHandler` constroem `LogOperationDTO` a partir de `AuditContext`
- `LogOperationDTO.sourceIp` é populado pelos handlers a partir de `AuditContext.getSourceIp()`
- `LgpdAuditService` expõe apenas `log(LgpdAuditAccessDTO)`; `log(AuditContext)` e `buildRecord(AuditContext)` são removidos
- Extensão (T-050..T-059): `AbstractLgpdAuditHandler`, `LgpdAuditSaveHandler` e `LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir de `AuditContext`, e `LgpdAuditService`/`LgpdReadAuditService` limitam-se à persistência do DTO, preservando `REQUIRES_NEW`, métricas e correlação por `logOperationId`; `LgpdAuditHandler` e `handleIfPersonalData` são removidos, sem código legado ou `@Deprecated`
- Suíte de segurança (`mvn test -pl ia-core-security-service`) passa sem regressão

## Fluxo principal
1. Um serviço seguro monta `AuditContext` e executa `AuditHandlerChain.execute(context)`
2. O handler correspondente à operação (`Save`, `Delete`, `Read` ou `List`) herda `AbstractLogOperationHandler`
3. O handler monta `LogOperationDTO` com `type`, `operation`, `oldValue`/`newValue` serializados com máscara LGPD e `sourceIp`
4. O handler delega a persistência a `LogOperationService.log(dto)` ou `LogOperationService.logRead(dto)` (este último com `@TransactionalWriteIndependent`)
5. `LogOperationService` executa `save(dto)` e registra/relança falhas de persistência sem conhecer `AuditContext`
6. Na trilha LGPD (extensão), `AbstractLgpdAuditHandler` monta `LgpdAuditAccessDTO` a partir de `AuditContext` e o handler de escrita ou leitura delega a `LgpdAuditService.log(dto)` ou `LgpdReadAuditService.logRead(dto)`

## Fluxos alternativos
- AF-1: `AuditContext` sem `sourceIp` — `LogOperationDTO.sourceIp` permanece nulo
- AF-2: `READ` sem `oldValue` — `mapOperationType` mapeia para `OperationEnum.READ` e serializa apenas `newValue`
- AF-3: território LGPD — `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` constroem `LgpdAuditAccessDTO` a partir de `AuditContext` e `LgpdAuditService.log(LgpdAuditAccessDTO)` é o único ponto de escrita

## Fluxos de exceção
- EX-1: falha na persistência do `LogOperation` — `LogOperationService` loga e relança a exceção

## Regras de negócio
- RN-LOGOP-REFACTOR-001: Separação de responsabilidades entre LogOperationService e handlers

## Casos de teste
- TC-LOGOP-REFACTOR-001: Refatoração de LogOperationService e handlers

## Nível de confiança
🟢 CONFIRMED (implementado em `88852f06`; ver `LogOperationService.java` L10-35, L58-95 e `AbstractLogOperationHandler.java` L80-196)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-security-service-model |
| Linked OpenSpec change | ia-core-logoperation-service-refactor |
