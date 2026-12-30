# Tasks: Remoção de LgpdReadAuditSupport

Tasks atômicas com hierarquia de dependências. Cada task referencia os artefatos AIUP aplicáveis (UC-090, RN-AUDIT-001, TC-AUDIT-001; UC-111, RN-LOGOP-READ-001, TC-LOGOP-READ-001 quando aplicável).

## Fase 0 — Pré-requisitos e baseline

- [x] T-001 Confirmar artefatos AIUP aprovados (UC-090 / RN-AUDIT-001 / TC-AUDIT-001) e registrar classificação de blast radius em `state.json.change_tracking.ia-core-lgpd-read-audit-removal.blast_radius_gates` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: nenhuma
  - Critério: classificação HARD registrada com reasons, affected_components, confidence e timestamp

- [x] T-002 Caracterizar baseline de `LgpdReadAuditSupport` (312 linhas), `LgpdReadAuditProperties`, `LgpdReadAuditConfiguration`, chamadores (`FindSecuredBaseService`, `ListSecuredBaseService`, `AbstractSecuredBaseService`, `BaseSecuredService`) e testes (`LgpdReadAuditSupportTest`, `LgpdReadAuditIntegrationTest`, `SecuredBaseServiceReadAuditTest`) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-001
  - Critério: baseline documentado com arquivos e linhas

## Fase 1 — Mover lógica READ para os hooks find/findAll

- [x] T-010 Mover montagem do contexto READ ITEM e execução da chain para `FindSecuredBaseService.find()`, usando `ContextBuilder.newContext(...)` + `ReadAuditScope.enter()`/`close()` + `markIfAbsent`, com try/catch aplicando modo de falha [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-002
  - Critério: nenhuma chamada a `LgpdReadAuditSupport` permanece em `FindSecuredBaseService`

- [x] T-011 Mover montagem do contexto READ LIST e execução da chain para `ListSecuredBaseService.findAll()`, usando `ContextBuilder.newContext(...)` + `ReadAuditScope.enter()`/`close()` + `markIfAbsent`, com try/catch aplicando modo de falha [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-002
  - Critério: nenhuma chamada a `LgpdReadAuditSupport` permanece em `ListSecuredBaseService`

- [x] T-012 Remover campo `lgpdReadAuditSupport`, getter e setter de `AbstractSecuredBaseService` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-010, T-011
  - Critério: `AbstractSecuredBaseService` não referencia `LgpdReadAuditSupport`

- [x] T-013 Remover método default `getLgpdReadAuditSupport()` de `BaseSecuredService` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-012
  - Critério: `BaseSecuredService` não referencia `LgpdReadAuditSupport`

## Fase 2 — Remover classes de suporte de leitura

- [x] T-020 Remover `LgpdReadAuditSupport.java` (sem @Deprecated) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-013
  - Critério: arquivo excluído, nenhuma referência no código main

- [x] T-021 Remover `LgpdReadAuditProperties.java` (sem @Deprecated) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-020
  - Critério: arquivo excluído, nenhuma referência no código main

- [x] T-022 Remover `LgpdReadAuditConfiguration.java` (sem @Deprecated) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-021
  - Critério: arquivo excluído, nenhuma referência no código main

## Fase 3 — Atualizar testes

- [x] T-030 Remover `LgpdReadAuditSupportTest.java` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-020
  - Critério: arquivo excluído

- [x] T-031 Atualizar `LgpdReadAuditIntegrationTest.java`: remover injeção/configuração do bean `LgpdReadAuditSupport` e chamadas `setLgpdReadAuditSupport`; manter cenários de integração (findAll/find READ, DTO não anotado, modos de falha, commit fora de transação read-only) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-022
  - Critério: teste compila e passa sem `LgpdReadAuditSupport`

- [x] T-032 Atualizar `SecuredBaseServiceReadAuditTest.java`: remover instância de `LgpdReadAuditSupport` e chamadas `setLgpdReadAuditSupport`; manter cenários de hook (find/findAll audita, não anotado não audita, resultado preservado, chamada aninhada) [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-013
  - Critério: teste compila e passa sem `LgpdReadAuditSupport`

## Fase 4 — Atualizar documentação AIUP

- [x] T-040 Atualizar `UC-090` removendo menções a `LgpdReadAuditSupport` no fluxo READ e referências de classe [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-032
  - Critério: UC-090 descreve apenas `AuditContext` + `ContextBuilder` + `ReadAuditScope`

- [x] T-041 Atualizar `RN-AUDIT-001` removendo menções a `LgpdReadAuditSupport` no padrão de implementação e referências de classe [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-032
  - Critério: RN-AUDIT-001 não menciona `LgpdReadAuditSupport`

- [x] T-042 Atualizar `TC-AUDIT-001` removendo menções a `LgpdReadAuditSupport` nos pré-condições, dados de teste e passos [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-032
  - Critério: TC-AUDIT-001 não menciona `LgpdReadAuditSupport`

## Fase 5 — Validação final

- [x] T-050 Executar `mvn test -pl ia-core-security-service` e validar ausência de regressão na correlação `logOperationId`, detecção LGPD, `REQUIRES_NEW` e modo de falha `LOG`/`FAIL` [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-040, T-041, T-042
  - Critério: 0 falhas, 0 erros

- [x] T-051 Sincronizar `state.json.change_tracking` e `tasks.md` com evidências de cada task concluída [UC-090] [RN-AUDIT-001] [TC-AUDIT-001] docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md
  - Depende de: T-050
  - Critério: state.json e tasks.md consistentes, todas as tasks marcadas done

## Grafo de dependências

```
T001 --> T002
T002 --> T010 & T011
T010 & T011 --> T012 --> T013
T013 --> T020 --> T021 --> T022
T020 --> T030
T022 --> T031
T013 --> T032
T030 & T031 & T032 --> T040 --> T041 --> T042
T042 --> T050 --> T051
```

## Referências AIUP

- CDU: `docs/use_cases/UC-090-Consolidacao-Auditoria-LGPD.md`
- RN: `docs/business-rules/RN-AUDIT-001-Consolidacao-Auditoria-LGPD.md`
- TC: `docs/test_cases/TC-AUDIT-001-consolidacao-auditoria-lgpd.md`
- CDU: `docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md`
- RN: `docs/business-rules/RN-LOGOP-READ-001.md`
- TC: `docs/test_cases/TC-LOGOP-READ-001.md`
