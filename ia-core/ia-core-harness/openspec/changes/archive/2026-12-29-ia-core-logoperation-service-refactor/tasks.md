# Tasks: Refatoração de LogOperationService (reconstrução retroativa de 88852f06)

Tasks atômicas com hierarquia de dependências. As tasks T-001..T-041 registram trabalho **já integrado** no commit `88852f06` (checkbox marcada e evidência em `state.json.change_tracking`); T-050..T-060 e T-090 são pendentes e seguem a diretriz do usuário de **remoção integral de código legado** (sem `@Deprecated`, sem shims de compatibilidade): refatoração do handler LGPD (`LgpdAuditHandler`) com o mesmo padrão de separação service/handler, remoção de `LogOperationHandler` e atualização de todos os chamadores, testes e documentação.

## Fase 0 — Pré-requisitos e baseline

- [x] T-001 Confirmar artefatos AIUP aprovados (UC-114 / RN-LOGOP-REFACTOR-001 / TC-LOGOP-REFACTOR-001) e registrar classificação de blast radius em `state.json.change_tracking.ia-core-logoperation-service-refactor.blast_radius_gates` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: nenhuma
  - Evidência: AIUP aprovado e classificação registrada na normalização da change
- [x] T-002 Caracterizar baseline: `LogOperationService` com 241 linhas, `log(AuditContext)` L126-179 e `logRead(AuditContext)` L180-228 [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-001
  - Evidência: `git show HEAD~1:.../LogOperationService.java` (241 linhas)

## Fase 1 — Contrato de `LogOperationDTO` e `LogOperationService`

- [x] T-010 Adicionar campo `sourceIp` a `LogOperationDTO` para exposição da origem IP na view de auditoria [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-002
  - Evidência: `LogOperationDTO.java` L114 (`88852f06`)
- [x] T-011 Reduzir `LogOperationService` a `log(LogOperationDTO)` e `logRead(LogOperationDTO)`, removendo conhecimento de `AuditContext`, `MASKING_GSON`, `toJson` e `mapOperationType` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-002, T-010
  - Evidência: `LogOperationService.java` 241 → 96 linhas; `log(dto)` L58-67, `logRead(dto)` L86-95 (`88852f06`)
- [x] T-012 Preservar `@TransactionalWriteIndependent` em `logRead` e a injeção via `LogOperationServiceConfig` (ADR-004) [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-011
  - Evidência: `LogOperationService.java` L86 e `LogOperationServiceConfig.java` (`88852f06`)
- [x] T-013 Atualizar `LogOperationServiceTest` e `LogOperationMaskingTest` para o contrato baseado em `LogOperationDTO` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-012
  - Evidência: `LogOperationServiceTest.java` e `LogOperationMaskingTest.java` atualizados em `88852f06`

**Gate 1:** `LogOperationService` sem `AuditContext`; testes do service passam.

## Fase 2 — `AbstractLogOperationHandler` e handlers concretos

- [x] T-020 Criar `AbstractLogOperationHandler` centralizando `handle`, `supports`, `buildLogOperation`, `persist`, `persistRead`, `toJson`, `toJsonIfNotString`, `mapOperationType` e `MASKING_GSON` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-012
  - Evidência: `AbstractLogOperationHandler.java` (196 linhas, L52-196, `88852f06`)
- [x] T-021 Migrar `LogOperationSaveHandler` para construir `LogOperationDTO` com `sourceIp` e delegar ao service [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-020
  - Evidência: `LogOperationSaveHandler.java` (81 linhas, `88852f06`)
- [x] T-022 Migrar `LogOperationDeleteHandler` para construir `LogOperationDTO` com `sourceIp` e delegar ao service [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-020
  - Evidência: `LogOperationDeleteHandler.java` (80 linhas, `88852f06`)
- [x] T-023 Migrar `LogOperationReadHandler` para `persistRead`, suportando READ sem `oldValue` e propagando `sourceIp` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-020
  - Evidência: `LogOperationReadHandler.java` (94 linhas, `88852f06`)
- [x] T-024 Migrar `LogOperationListHandler` para construir `LogOperationDTO` de listagem com `sourceIp` e delegar ao service [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-020
  - Evidência: `LogOperationListHandler.java` (98 linhas, `88852f06`)
- [x] T-025 Manter `LogOperationHandler` `@Deprecated` sem `@Component` e registrar os 4 handlers em `CoreSecurityServiceConfiguration` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-021, T-022, T-023, T-024
  - Evidência: `CoreSecurityServiceConfiguration.java` L84-105 e `LogOperationHandler.java` (`88852f06`)
  - Observação: state de `88852f06` mantinha `LogOperationHandler` `@Deprecated`; **supersedido por T-060**, que determina remoção integral sem legado
- [x] T-026 Atualizar `LogOperationHandlerTest` e `LogOperationHandlerReadTest` para a nova cadeia de handlers [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-025
  - Evidência: `LogOperationHandlerTest.java` e `LogOperationHandlerReadTest.java` (`88852f06`)

**Gate 2:** Cadeia de handlers registrada; `sourceIp` e máscara LGPD preservados em todas as operações.

## Fase 3 — `LgpdAuditService` e integração

- [x] T-030 Adicionar `log(LgpdAuditAccessDTO)` e `buildRecord(AuditContext)` a `LgpdAuditService`, mantendo `log(AuditContext)` para compatibilidade [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-011
  - Evidência: `LgpdAuditService.java` (`88852f06`, +41 linhas)
- [x] T-031 Atualizar `LgpdAuditServiceTest`, `LgpdAuditHandlerTest`, `SecuredBaseServiceReadAuditTest` e `LgpdReadAuditIntegrationTest` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-026, T-030
  - Evidência: 4 arquivos de teste atualizados em `88852f06`

**Gate 3:** Trilha LGPD e trilha técnica correlacionadas sem regressão.

## Fase 4 — Validação final

- [x] T-040 Executar `mvn test -pl ia-core-security-service` e testes de view [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-031
  - Evidência: 586 testes de `ia-core-security-service` passando, 0 falhas; testes de view passando (`88852f06`)
- [x] T-041 Registrar rastreabilidade SPEC ↔ CODE ↔ TEST e sincronizar `state.json.change_tracking` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-040
  - Evidência: `docs/use_cases/UC-114-...`, `docs/business-rules/RN-LOGOP-REFACTOR-001-...`, `docs/test_cases/TC-LOGOP-REFACTOR-001-...` e tracking sincronizado

## Fase 5 — Follow-up pendente

- [x] T-090 Reconciliar artefatos AIUP legados de auditoria LGPD/leitura e `@link`/`@see` órfãos após remoção integral do legado (`ListSecuredBaseService.java`, `FindSecuredBaseService.java`, `UserDetailsConsumer.java` e specs anteriores de consolidação/leitura) [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-059, T-060
  - Critério: nenhuma referência a classes/métodos removidos permaneça em specs, Javadoc ou testes; documentação descreve apenas a arquitetura resultante

## Fase 6 — Extensão: refatoração de `LgpdAuditHandler` (mesmo padrão)

> Nota de reconhecimento: não existe classe `LgpdAccessHandler` no repositório. O componente correspondente é `LgpdAuditHandler` (`com.ia.core.security.service.lgpd`), que opera sobre `LgpdAuditAccessDTO` e delega a `LgpdAuditService`/`LgpdReadAuditService`; é este handler que será refatorado com o mesmo padrão de `AbstractLogOperationHandler` + service limitado à persistência do DTO.

- [x] T-050 Caracterizar baseline de `LgpdAuditHandler.handle`, `LgpdAuditService.log(AuditContext)`/`buildRecord` e `LgpdReadAuditService.logRead(AuditContext)`, confirmando ausência de `LgpdAccessHandler` e preservando as regras de duplicação de leitura e correlação por `logOperationId` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-041
- [x] T-051 Criar `AbstractLgpdAuditHandler` (`implements AuditHandler`) centralizando `supports`, `buildRecord`, detecção de `@LgpdPersonalData`/`@LgpdLegalBasis` via `LgpdAnnotationScanner`, `mapOperationType`, `inferLegalBasis`, `resolveUserId`, defaults de `dataAffected`/`executionContext`/`sourceIp` e marcação do `AuditContext` (`setPersonalDataProcessing`, `markLgpdProcessed`) [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-050
- [x] T-052 Refatorar `LgpdAuditService` para expor apenas `log(LgpdAuditAccessDTO)` como ponto de escrita (sem `AuditContext`), movendo `buildRecord`, `mapOperationType`, `inferLegalBasis` e `resolveUserId` para `AbstractLgpdAuditHandler` e **removendo `log(AuditContext)` e `buildRecord(AuditContext)` sem retenção `@Deprecated`** [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-051
- [x] T-053 Criar `LgpdAuditSaveHandler` (CREATE/UPDATE/DELETE) extendendo `AbstractLgpdAuditHandler`, construindo `LgpdAuditAccessDTO` e delegando a `LgpdAuditService.log(dto)` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-051, T-052
- [x] T-054 Criar `LgpdAuditReadHandler` (READ) extendendo `AbstractLgpdAuditHandler`, preservando a guarda que ignora contextos de leitura com `newValue != null` (evita duplicação com `LgpdReadAuditSupport`) e delegando a gravação em transação própria [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-051, T-052
- [x] T-055 Refatorar `LgpdReadAuditService.logRead` para receber `LgpdAuditAccessDTO` já construído (sem `AuditContext`), mantendo `@Transactional(propagation = REQUIRES_NEW, readOnly = false)` e as métricas `DURATION_METRIC`/`FAILURE_METRIC` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-052, T-054
- [x] T-056 Remover integralmente `LgpdAuditHandler` e `handleIfPersonalData` (sem `@Deprecated`) e registrar `LgpdAuditSaveHandler`/`LgpdAuditReadHandler` com `@Order` em `CoreSecurityServiceConfiguration`, atualizando injeções em `*ServiceConfig` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-053, T-054, T-055
- [x] T-057 Atualizar testes `LgpdAuditHandlerTest`, `LgpdAuditServiceTest`, `LgpdReadAuditServiceTest`, `LgpdReadAuditIntegrationTest`, `SecuredBaseServiceReadAuditTest` e `AuditChainRollbackIntegrationTest` para a nova cadeia [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-055, T-056
- [x] T-058 Executar `mvn test -pl ia-core-security-service` e validar ausência de regressão na correlação `logOperationId`, detecção LGPD, `REQUIRES_NEW` e modo de falha `LOG`/`FAIL` [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-057
- [x] T-059 Atualizar documentação AIUP (UC-114/RN-LOGOP-REFACTOR-001/TC-LOGOP-REFACTOR-001), `design.md` e `state.json.change_tracking` com evidências da refatoração do handler LGPD [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-058, T-060
- [x] T-060 Remover `LogOperationHandler` e todo código legado de compatibilidade (sem `@Deprecated`), atualizando chamadores, `*ServiceConfig`, `CoreSecurityServiceConfiguration`, Javadoc `@link`/`@see` e testes que ainda referenciam a API antiga [UC-114] [RN-LOGOP-REFACTOR-001] [TC-LOGOP-REFACTOR-001] docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md docs/business-rules/RN-LOGOP-REFACTOR-001.md docs/test_cases/TC-LOGOP-REFACTOR-001.md
  - Depende de: T-041
  - Critério: nenhuma classe ou método `@Deprecated` de auditoria permanece; `mvn test -pl ia-core-security-service` passa

**Gate 4:** `LgpdAuditService` e `LgpdReadAuditService` sem conhecimento de `AuditContext`; cadeia LGPD por operação registrada; zero código legado/`@Deprecated`; métricas, `REQUIRES_NEW` e correlação preservadas.

## Grafo de dependências

```mermaid
flowchart TD
  T001 --> T002
  T002 --> T010
  T010 & T002 --> T011 --> T012 --> T013
  T012 --> T020
  T020 --> T021 & T022 & T023 & T024
  T021 & T022 & T023 & T024 --> T025 --> T026
  T011 --> T030
  T026 & T030 --> T031 --> T040 --> T041
  T041 --> T060 & T050
  T050 --> T051 --> T052
  T051 & T052 --> T053 & T054
  T052 & T054 --> T055
  T053 & T054 & T055 --> T056 --> T057 --> T058
  T058 & T060 --> T059 --> T090
```

## Referências AIUP

- CDU: `docs/use_cases/UC-114-Refatoracao-De-LogOperationService.md`
- RN: `docs/business-rules/RN-LOGOP-REFACTOR-001.md`
- TC: `docs/test_cases/TC-LOGOP-REFACTOR-001.md`
