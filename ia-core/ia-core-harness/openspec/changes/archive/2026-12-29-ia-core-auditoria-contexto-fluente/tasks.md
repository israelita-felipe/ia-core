# Tasks: ContextBuilder fluente, builder novo por contexto e auditoria em handlers

Tasks atômicas com hierarquia de dependências. Cada task referencia os artefatos AIUP aplicáveis (UC-090, RN-AUDIT-001, TC-AUDIT-001; UC-111, RN-LOGOP-READ-001, TC-LOGOP-READ-001; RN-READ-AUDIT-EXIBICAO quando aplicável).

## Fase 0 — Pré-requisitos e baseline

- [x] T-001 Confirmar artefatos AIUP aprovados e registrar classificação de blast radius em `state.json.change_tracking.ia-core-auditoria-contexto-fluente.blast_radius_gates` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: nenhuma
  - Critério: classificação HARD registrada com reasons, affected_components, confidence e timestamp

- [x] T-002 Caracterizar baseline atual: `ContextBuilder` (com `resolveUserName`/`resolveUserCode`/`newContext`), `DefaultContextBuilder` compartilhado, lógica de auditoria em `FindSecuredBaseService`/`ListSecuredBaseService`, `ReadAuditScope` e testes dependentes [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-001
  - Critério: baseline documentado no design/proposal (arquivos e comportamento atual) e decisões do usuário registradas

## Fase 1 — Redesenhar ContextBuilder como interface fluente

- [x] T-010 Reescrever `ContextBuilder.java` como interface genérica fluente `<D extends Serializable>`: `create()`, `copy()`, `.oldValue()`, `.newValue()`, `.entityType()`, `.entityId()`, `.operation()`, `.legalBasis()`, `.executionContext()`, `.sourceIp()`, `.build()`, `setUserDetails()`, `hasPersonalDataAnnotations()`; remover `newContext(...)`, `resolveUserName()`, `resolveUserCode()`, `readScope`, `dataAffected` e `affectedIds` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-002
  - Critério: `ContextBuilder` compila como interface fluente com `create()`/`copy()`, sem `resolveUserName`/`resolveUserCode`/`newContext`

- [x] T-011 Reescrever `DefaultContextBuilder.java` implementando `ContextBuilder<D>`: campos privados do builder, `build()` preenche `AuditContext`, resolve usuário exclusivamente via `UserDetailsConsumer`, define `timestamp` e não aplica guardas/deduplicação; `copy()` devolve builder limpo preservando o `UserDetailsConsumer` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-010
  - Critério: `DefaultContextBuilder.build()` retorna `AuditContext` sem guardas e `copy()` isola o estado entre contextos; sem `resolveUserName`/`resolveUserCode`

- [x] T-012 Remover `ReadAuditScope`/`ReadAuditScopeTest` e resíduos (`readScope`, `affectedIds`, `dataAffected`) de `AuditContext` e da documentação técnica [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-011
  - Critério: nenhuma referência a `ReadAuditScope`, `readScope`, `affectedIds` ou `dataAffected` em `AuditContext`/`DefaultContextBuilder`/serviços

## Fase 2 — Remover lógica de auditoria dos serviços

- [x] T-020 Atualizar `FindSecuredBaseService.auditFind`: construir dois contextos com builders novos (`newContextBuilder()`): técnico com `newValue = dto` (LogOperation) e LGPD com `newValue = null`/`entityType` do DTO, propagando `logOperationId`; sem `ReadAuditScope`/guardas/deduplicação [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-011
  - Critério: `FindSecuredBaseService` não contém `auditReadItem`, `executeAuditChain`, `isExcludedReadType`, `formatItem` nem `ReadAuditScope`

- [x] T-021 Atualizar `ListSecuredBaseService.auditList`: construir dois contextos com builders novos (`newValue = página` para LogOperation; `newValue = null` para LGPD), resolver `entityType` pelo primeiro item ou tipo genérico do DTO (`resolveAuditDtoClass`), propagar `logOperationId`; sem guardas/deduplicação [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-011
  - Critério: `ListSecuredBaseService` não contém `auditReadList`, `executeAuditChain`, `isExcludedReadType`, `formatList` nem `ReadAuditScope`

- [x] T-022 Ajustar `BaseSecuredService`, `SaveSecuredBaseService` e `DeleteSecuredBaseService`: `newContextBuilder()` copia o builder configurado; `audit()` centraliza failure-mode LOG; save/delete usam builder novo com `oldValue`/`newValue` e `entityType` canônico [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-020, T-021
  - Critério: nenhum serviço seguro chama builder compartilhado diretamente; `audit()` não propaga falha de auditoria

- [x] T-023 Ajustar handlers: `LogOperationReadHandler`/`LogOperationListHandler` exigem payload e classe compatível; `LgpdAuditReadHandler.supports = isRead && newValue == null`; `LgpdAuditSaveHandler.supports = !isRead`; `AbstractLgpdAuditHandler.buildRecord` concentra guarda de anotações, `dataAffected = entityType` (fallback simple name), `executionContext` com fallback `CrudSecuredBaseService` e `resolveUserId` por `userCode`/mapa de detalhes [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-022
  - Critério: testes de handlers cobrem os `supports`, guarda de anotações e correlação `logOperationId`

## Fase 3 — Atualizar testes

- [x] T-030 Atualizar `LgpdReadAuditIntegrationTest.java` para o fluxo de dois contextos e `dataAffected` = canonical name do DTO, sem `ReadAuditScope` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-023
  - Critério: teste compila e passa sem referências a `ReadAuditScope`/`LgpdReadAuditProperties`

- [x] T-031 Atualizar `SecuredBaseServiceReadAuditTest.java`, `LgpdAuditServiceTest.java`, `LgpdAuditServiceReadTest.java`, `LgpdAuditSaveHandlerTest.java`, `DefaultContextBuilderTest.java` e `ContextBuilderDefaultsTest.java` para o builder novo por contexto, fluxo READ em dois contextos e fallbacks de handler [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-023
  - Critério: testes compilam e passam com `mvn test -pl ia-core-security-service`

## Fase 4 — Atualizar documentação AIUP

- [x] T-040 Atualizar `UC-090` e `UC-111` descrevendo `ContextBuilder` fluente (`create()`/`copy()`), builder novo por contexto, fluxo READ em dois contextos e serviço sem lógica de auditoria [UC-090] [UC-111] [RN-AUDIT-001] [RN-LOGOP-READ-001] [TC-AUDIT-001] [TC-LOGOP-READ-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md docs/test_cases/TC-LOGOP-READ-001.md
  - Depende de: T-031
  - Critério: UCs descrevem os dois contextos de leitura, `create()`/`copy()`, ausência de `ReadAuditScope`/`readScope`/`affectedIds`/`dataAffected` no contexto e guarda LGPD nos handlers

- [x] T-041 Atualizar `RN-AUDIT-001`, `RN-LOGOP-READ-001` e `RN-READ-AUDIT-EXIBICAO` removendo `resolveUserName`/`resolveUserCode`, `ReadAuditScope`, `LgpdReadAuditProperties` e critérios de deduplicação/exclusão; documentar `dataAffected` = `entityType` canônico, `executionContext = getFunctionalityTypeName()` e guarda de anotação no handler [UC-090] [UC-111] [RN-AUDIT-001] [RN-LOGOP-READ-001] [RN-READ-AUDIT-EXIBICAO] [TC-AUDIT-001] [TC-LOGOP-READ-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-LOGOP-READ-001.md docs/business-rules/RN-READ-AUDIT-EXIBICAO-Exibicao-Leituras-Auditoria.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md docs/test_cases/TC-LOGOP-READ-001.md
  - Depende de: T-031
  - Critério: RNs não mencionam `ReadAuditScope`, `resolveUserName`/`resolveUserCode`, `excluded-types`, `max-ids`, `failure-mode=FAIL` nem `enabled=false`

- [x] T-042 Atualizar `TC-AUDIT-001` e `TC-LOGOP-READ-001` removendo `resolveUserName`/`resolveUserCode`, `ReadAuditScope` e expectativas `ids=[...]`/`id=Y`; descrever os dois contextos de leitura, `dataAffected` canônico e cenários de não anotado [UC-090] [UC-111] [RN-AUDIT-001] [RN-LOGOP-READ-001] [TC-AUDIT-001] [TC-LOGOP-READ-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md docs/test_cases/TC-LOGOP-READ-001.md
  - Depende de: T-031
  - Critério: TCs descrevem o comportamento atual e não citam classes/configurações removidas

## Fase 5 — Validação final

- [x] T-050 Executar `mvn test -pl ia-core-security-service` e validar ausência de regressão [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-040, T-041, T-042
  - Critério: 0 falhas, 0 erros

- [x] T-051 Sincronizar `state.json.change_tracking`, `tasks.md` e `rastreabilidade/traceability-links.json` com evidências e validar readiness [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-050
  - Critério: `validate_change_readiness.py ia-core-auditoria-contexto-fluente` sem falhas e todas as tasks marcadas done

## Grafo de dependências

```
T001 --> T002
T002 --> T010 --> T011 --> T012
T011 --> T020 & T021 --> T022 --> T023 --> T030 & T031 --> T040 --> T041 --> T042
T042 --> T050 --> T051
```

## Referências AIUP

- CDU: `docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md`
- RN: `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md`
- TC: `docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md`
- CDU: `docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md`
- RN: `docs/business-rules/RN-LOGOP-READ-001.md`
- TC: `docs/test_cases/TC-LOGOP-READ-001.md`
