# Design: Refatoração de LogOperationService (implementado em 88852f06)

## Visão Geral

O refactor separa duas responsabilidades que antes coexistiam em `LogOperationService` (241 linhas):

| Responsabilidade | Antes | Depois |
|------------------|-------|--------|
| Construção de `LogOperationDTO` a partir de `AuditContext` | `LogOperationService.log(AuditContext)` / `logRead(AuditContext)` | Handlers concretos + `AbstractLogOperationHandler` |
| Serialização `oldValue`/`newValue` com máscara LGPD | `MASKING_GSON`, `toJson`, `toJsonIfNotString` no service | `AbstractLogOperationHandler` L52, L154, L168 |
| Mapeamento de operação | `mapOperationType` no service | `AbstractLogOperationHandler` L184 |
| Persistência e transação | `log(LogOperationDTO)`, `@TransactionalWriteIndependent logRead(...)` | Permanece em `LogOperationService` (96 linhas, L58-95) |

`LogOperationService` não referencia mais `AuditContext`; a injeção continua via `LogOperationServiceConfig` (ADR-004), preservando ~20 `*ServiceConfig` consumidores.

## Arquitetura dos Handlers

- `AbstractLogOperationHandler` (196 linhas): `handle` L80, `supports` L103, `buildLogOperation` L113, `persist` L126, `persistRead` L140, `toJson` L154, `toJsonIfNotString` L168, `mapOperationType` L184.
- `LogOperationSaveHandler` (81), `LogOperationDeleteHandler` (80), `LogOperationReadHandler` (94), `LogOperationListHandler` (98): cada um define `supports` e monta o DTO, preenchendo `sourceIp` de `AuditContext.getSourceIp()`.
- `CoreSecurityServiceConfiguration` L84-105 registra os 4 handlers como beans na `AuditHandlerChain`.
- `LogOperationHandler` (127) é **removido integralmente** (T-060); nenhuma classe ou método `@Deprecated` é retido.

## Mudanças Paralelas

- `LogOperationDTO` L114: novo campo `sourceIp`, propagado para a view de auditoria.
- `LgpdAuditService`: `log(LgpdAuditAccessDTO)` como único ponto de escrita; `log(AuditContext)` e `buildRecord(AuditContext)` são **removidos** (T-052).

## Extensão: refatoração de `LgpdAuditHandler` (T-050..T-059)

O mesmo padrão será aplicado ao handler LGPD (não existe classe `LgpdAccessHandler`; o componente que processa `LgpdAuditAccessDTO` é `LgpdAuditHandler`):

| Responsabilidade | Antes | Depois (T-050..T-059) |
|------------------|-------|-----------------------|
| Detecção `@LgpdPersonalData`/`@LgpdLegalBasis`, `inferLegalBasis`, `mapOperationType`, `resolveUserId`, defaults e construção de `LgpdAuditAccessDTO` | `LgpdAuditService.buildRecord(AuditContext)` L148-210 | `AbstractLgpdAuditHandler` |
| Despacho por operação e guarda de duplicação READ (`newValue != null`) | `LgpdAuditHandler.handle` L109-129 (monolítico) | `LgpdAuditSaveHandler` (CREATE/UPDATE/DELETE) e `LgpdAuditReadHandler` (READ) |
| Persistência | `LgpdAuditService.log(AuditContext)` → `log(dto)` e `LgpdReadAuditService.logRead(AuditContext)` → `log(context)` | `LgpdAuditService.log(LgpdAuditAccessDTO)` e `LgpdReadAuditService.logRead(LgpdAuditAccessDTO)` (sem `AuditContext` no caminho principal) |
| Legado | `LgpdAuditHandler` ativo no chain com `handleIfPersonalData` | **`LgpdAuditHandler` e `handleIfPersonalData` removidos**; nenhum `@Deprecated` retido |

Invariantes: `AuditContext.resolveAuditClass()`, correlação por `logOperationId`, `@Transactional(propagation = REQUIRES_NEW, readOnly = false)` em `LgpdReadAuditService`, métricas `ia.core.lgpd.audit.read.duration`/`.failures` e política `LOG`/`FAIL` aplicada por `LgpdReadAuditSupport` fora da transação.

## Remoção Integral de Legado (T-060, T-090)

Diretriz do usuário: **não manter código legado**; atualizar tudo o que for necessário e remover o legado.

- Excluir `LogOperationHandler.java`, `LgpdAuditHandler.java` e `handleIfPersonalData`.
- Remover `log(AuditContext)`, `logRead(AuditContext)` e `buildRecord(AuditContext)` dos services; nenhum método ou classe `@Deprecated` de compatibilidade.
- Atualizar todas as referências em `*ServiceConfig`, `CoreSecurityServiceConfiguration`, `ListSecuredBaseService`, `FindSecuredBaseService`, `UserDetailsConsumer`, Javadoc `@link`/`@see` e testes (`LogOperationHandlerTest`, `LogOperationHandlerReadTest`, `LgpdAuditHandlerTest`, `LgpdAuditServiceTest`, `LgpdReadAuditIntegrationTest`, `SecuredBaseServiceReadAuditTest`, `AuditChainRollbackIntegrationTest`).
- Reconciliar artefatos AIUP legados (`UC-090`, `RN-AUDIT-001`, `TC-AUDIT-001`, `TC-LOGOP-READ-001`) para descrever apenas a arquitetura resultante, sem menção a APIs removidas.

## Validação e Evidências

- `mvn test -pl ia-core-security-service`: 586 testes passando; testes de view também passam (conforme mensagem do commit `88852f06`).
- Cobertura de máscara LGPD preservada em `LogOperationMaskingTest` e `LogOperationServiceTest`.

## Divergências Conhecidas (follow-up T-090)

O refactor removeu `log(AuditContext)`/`logRead(AuditContext)` e alterou a participação do `LogOperation` em `READ`, mas artefatos e comentários anteriores ainda descrevem a API antiga:

- `docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md` L39 e L6 do fluxo READ
- `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md` L32 e critérios de READ
- `docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md` e `TC-LOGOP-READ-001.md` L36/L43/L70
- `@link`/`@see` órfãos: `ListSecuredBaseService.java` L93, `FindSecuredBaseService.java` L115, `LogOperationHandler.java` L63, `UserDetailsConsumer.java` L19

## Referências

- ADR-003 (Translator), ADR-004 (`ServiceConfig` para DI), ADR-014 (Javadoc)
- **Blast radius**: avaliado por `scripts/blast_radius.py`; remoção de métodos públicos de `LogOperationService` caracteriza contrato quebrado (HARD), com registro e aprovação em `state.json.change_tracking.ia-core-logoperation-service-refactor.blast_radius_gates`.
