# Proposal: Redesenho do ContextBuilder e remoção de lógica de auditoria dos serviços

## Why

`FindSecuredBaseService` e `ListSecuredBaseService` ainda carregavam responsabilidades de auditoria que não pertencem ao serviço (decidir o que auditar, deduplicar leituras, montar payloads de LGPD e de LogOperation). Além disso:

- `ContextBuilder` mantinha métodos de resolução de usuário via `SecurityContextHolder` (`resolveUserName`/`resolveUserCode`) e fábricas antigas (`newContext`), duplicando o contrato do `UserDetailsConsumer`.
- Um único `ContextBuilder` configurado era compartilhado entre chamadas, acumulando estado de construção entre contextos e vazando valores de uma operação para outra.
- O fluxo de leitura misturava o contexto técnico (`LogOperation`, com payload) e o contexto de conformidade LGPD (`LgpdAuditAccess`, que não pode carregar o DTO), deixando `ReadAuditScope`, `readScope`, `affectedIds` e `dataAffected` como resíduos de uma abordagem anterior.
- Guardas de anotação LGPD e de tipo ficavam espalhadas entre builder e serviços em vez de ficarem nos handlers da cadeia.

## What Changes

- **`ContextBuilder` fluente e genérico** `<D extends Serializable>`:
  - Fábrica estática `ContextBuilder.create()`.
  - `copy()` cria um builder novo e limpo preservando apenas a configuração (ex.: `UserDetailsConsumer`).
  - Métodos encadeáveis: `oldValue`, `newValue`, `entityType`, `entityId`, `operation`, `legalBasis`, `executionContext`, `sourceIp`, `build`.
  - Mantém `setUserDetails(UserDetailsConsumer)` e `hasPersonalDataAnnotations(Object)`.
  - Removidos: `newContext(...)`, `resolveUserName()`, `resolveUserCode()`, `readScope(...)`, `dataAffected(...)`, `affectedIds(...)`.
- **`DefaultContextBuilder`** apenas preenche o `AuditContext` e resolve usuário exclusivamente via `UserDetailsConsumer`; não aplica guardas de domínio, exclusões ou deduplicação. Sem consumidor, `userName`/`userCode` ficam nulos. O estado de construção não é reaproveitado entre contextos: cada contexto usa um builder novo obtido por `copy()` (ou `create()`).
- **Serviços seguros**:
  - `BaseSecuredService` expõe `getContextBuilder()` (protótipo configurado), `newContextBuilder()` (novo builder via `copy()`, ou `create()` sem configuração) e `audit(AuditContext)` (falha logada, operação prossegue).
  - `FindSecuredBaseService`, `ListSecuredBaseService`, `SaveSecuredBaseService` e `DeleteSecuredBaseService` montam apenas os contextos necessários com builders novos e acionam a cadeia; não há lógica de guarda, deduplicação, formatação de ids ou tipo excluído no serviço.
  - Leituras (`find`/`findAll`) executam a cadeia **duas vezes**: um contexto técnico `LogOperation` (`newValue` = DTO/página) e um contexto LGPD (`newValue = null`, `entityType` = canonical name do DTO). O `logOperationId` produzido no primeiro é propagado ao segundo.
  - `ListSecuredBaseService` resolve o DTO da página pelo primeiro item ou pelo argumento genérico do serviço (página vazia), usando o canonical name em ambos os contextos.
- **Handlers**:
  - `LogOperationReadHandler`/`LogOperationListHandler` gravam `READ` somente quando há payload (`newValue != null`) e o tipo resolvido corresponde a DTO/página.
  - `LgpdAuditReadHandler` processa apenas `READ` com `newValue == null` e persiste via `LgpdReadAuditService.logRead`.
  - `LgpdAuditSaveHandler` processa escrita (`!isRead`).
  - `AbstractLgpdAuditHandler.buildRecord` concentra a guarda de anotações LGPD (`LgpdAnnotationScanner`), infere base legal, resolve `userId` (`userCode` ou mapa de detalhes), define `dataAffected` a partir de `context.getEntityType()` (fallback `getSimpleName()` da classe auditável) e `executionContext` com fallback `CrudSecuredBaseService`.
- **Remoção de resíduos**: `ReadAuditScope` e `ReadAuditScopeTest` removidos; `AuditContext` não possui `readScope`, `affectedIds` nem `dataAffected`.
- **Testes e documentação AIUP** alinhados à implementação (UC-090, UC-111, RN-AUDIT-001, RN-LOGOP-READ-001, RN-READ-AUDIT-EXIBICAO, TC-AUDIT-001, TC-LOGOP-READ-001).

## Capabilities

Nenhuma mudança de capacidade observável. Leituras de DTOs anotados continuam gerando `LgpdAuditAccess` com `operacao=READ` em transação própria (`REQUIRES_NEW`), e a trilha técnica `LogOperation` continua registrando leituras com payload. A diferença é arquitetural: os contextos são separados e os serviços apenas disparam a cadeia.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service` | `ContextBuilder`/`DefaultContextBuilder` com `create()`/`copy()`; `BaseSecuredService.newContextBuilder()`/`audit()`; serviços seguros montam contextos novos sem guardas; dois contextos em leituras; handlers concentram guardas; remoção de `ReadAuditScope` e testes |
| `ia-core-security-service-model` | `LgpdAuditAccessDTO.dataAffected` recebe o `entityType` (canonical name) |
| `ia-core-harness` | Change OpenSpec, artefatos AIUP (UC/RN/TC) e `state.json.change_tracking` sincronizados |

## Blast Radius

HARD: altera interface pública `ContextBuilder`, remove métodos/classes públicos (`ReadAuditScope`, `getContextBuilder().newContext(...)` etc.), modifica classes base de serviço herdadas por todos os serviços seguros e muda o fluxo de execução da cadeia em leituras.
