# Tasks: Política de criação de tabs (hasTabcreator)

Tasks atômicas ordenadas por dependência. Cada task declara suas pré-condições em `Depende de:`; executar em ordem de fase, respeitando os gates.

## Fase 0 — Pré-requisitos de governança (bloqueante)

- [ ] T-001 Confirmar artefatos AIUP aprovados e rastreabilidade UC-112 / RN-TAB-001..005 / TC-TAB-001..005 antes de codificar [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P0]
  - Depende de: nenhuma
  - Critério: `python3 scripts/validate_change_readiness.py ia-core-tab-policy` sem falhas de AIUP
- [ ] T-002 Registrar classificação HARD de blast radius e aprovação humana em `state.json.change_tracking.ia-core-tab-policy.blast_radius_gates` [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P0]
  - Depende de: T-001
  - Critério: classificação determinística de `scripts/blast_radius.py` registrada e aprovada

## Fase 1 — Núcleo da política em `ia-core-view`

- [ ] T-010 Criar anotação `@TabDomain` (`TYPE`, `FIELD`, `METHOD`, `RUNTIME`) em `com.ia.core.view.properties` com Javadoc completo [UC-112] [RN-TAB-005] [TC-TAB-005] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-005.md docs/test_cases/TC-TAB-005.md [P0]
  - Depende de: T-002
- [ ] T-011 Adicionar campo `title`, `getTitle()` e construtor sobrecarregado `IaTabSheet(TabSheetLevel, String)` preservando construtores existentes [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P0]
  - Depende de: T-002
- [ ] T-012 Implementar `HasTabSheetCreator.validateTabLabel(String)` com trim, capitalização, tamanho mínimo e rejeição de padrões genéricos (case-insensitive) [UC-112] [RN-TAB-002] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-002.md docs/test_cases/TC-TAB-002.md [P0]
  - Depende de: T-002
- [ ] T-013 Adicionar sobrecarga `createTabSheet(String title)` que valida `title` e delega a `createTabSheet()`, preservando a versão sem argumentos para toolbar [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P0]
  - Depende de: T-011, T-012
- [ ] T-014 Aplicar `validateTabLabel` em `createTab(Icon, String)` e `createTab(String)` [UC-112] [RN-TAB-002] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-002.md docs/test_cases/TC-TAB-002.md [P0]
  - Depende de: T-012
- [ ] T-015 Aplicar `validateTabLabel` em `createTab(TabSheet, Icon, String, Component)` e `createTab(TabSheet, String, Component)` [UC-112] [RN-TAB-003] [TC-TAB-003] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-003.md docs/test_cases/TC-TAB-003.md [P0]
  - Depende de: T-012
- [ ] T-016 Aplicar `validateTabLabel` nas duas sobrecargas de `createLazyTab(IaTabSheet, ...)` com `String label` [UC-112] [RN-TAB-002] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-002.md docs/test_cases/TC-TAB-002.md [P0]
  - Depende de: T-012
- [ ] T-017 Verificar preservação de `createTab(Icon)`, `createToolBarTabSheet()` e `IaTabSheet.derivedKey()` (chaves de seleção estáveis) [UC-112] [RN-TAB-001] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-002.md [P0]
  - Depende de: T-013, T-014, T-015, T-016

**Gate 1:** `ia-core-view` compila; todas as sobrecargas com `label` validam e chaves derivadas existentes permanecem estáveis.

## Fase 2 — Testes unitários da política

- [ ] T-020 Testes unitários de `validateTabLabel`: labels nulos, vazios, curtos, genéricos ("Tab de Usuario", "Tab 1", "Aba 1", "Tab") e válidos normalizados [UC-112] [RN-TAB-003] [TC-TAB-003] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-003.md docs/test_cases/TC-TAB-003.md [P1]
  - Depende de: T-012
- [ ] T-021 Testes unitários de `createTabSheet(String)`: título válido, nulo, vazio, genérico e `getTitle()` [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P1]
  - Depende de: T-013
- [ ] T-022 Executar e ajustar `IaTabSheetTest` e `UC085TabSheetBrowserlessTest` para a nova validação sem enfraquecer asserções [UC-112] [RN-TAB-001] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-002.md [P1]
  - Depende de: T-017, T-020, T-021

**Gate 2:** `mvn test -pl ia-core-view` passa com cobertura ≥ 85% na política de abas.

## Fase 3 — Aplicação nas views de segurança

- [ ] T-030 Revisar `UserFormView`: `createTabSheet("Cadastro de Usuario")`, `@TabDomain("Usuario")` nas chaves L40-44 e manutenção de ícones e labels do Translator [UC-112] [RN-TAB-005] [TC-TAB-005] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-005.md docs/test_cases/TC-TAB-005.md [P2]
  - Depende de: T-022
- [ ] T-031 Revisar `RoleFormView`: `createTabSheet("Cadastro de Role")`, `@TabDomain("Role")` nas chaves L39-43 e manutenção de ícones e labels do Translator [UC-112] [RN-TAB-004] [TC-TAB-005] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-004.md docs/test_cases/TC-TAB-005.md [P2]
  - Depende de: T-022
- [ ] T-032 Documentar em `design.md`/review que `PrivilegePageView` e `PrivilegeFormView` não criam abas de conteúdo e não declaram `@TabDomain` (AF-4) [UC-112] [RN-TAB-005] [TC-TAB-005] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-005.md docs/test_cases/TC-TAB-005.md [P2]
  - Depende de: T-010
- [ ] T-033 Atualizar e executar `UserPageViewTest` e `RolePageViewTest` verificando `@TabDomain`, `title` e chaves de seleção (`"user"`, `"roles"`, `"privileges"`) [UC-112] [RN-TAB-004] [TC-TAB-005] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-004.md docs/test_cases/TC-TAB-005.md [P2]
  - Depende de: T-030, T-031, T-032

**Gate 3:** Views de segurança compilam e preservam navegação, ícones, rótulos traduzidos e chaves de seleção.

## Fase 4 — Validação final e sincronização

- [ ] T-040 Executar `mvn test -pl ia-core-view,ia-core-security-view` e gates de UI (`validate_i18n_keys.py`, `validate_tokens.py`, `lint_logical_css.py`) [UC-112] [RN-TAB-002] [TC-TAB-002] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-002.md docs/test_cases/TC-TAB-002.md [P2]
  - Depende de: T-033
- [ ] T-041 Revisar diff contra UC-112/RN-TAB-001..005/TC-TAB-001..005 e sincronizar `state.json.change_tracking` com evidências [UC-112] [RN-TAB-001] [TC-TAB-001] docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md docs/business-rules/RN-TAB-001.md docs/test_cases/TC-TAB-001.md [P2]
  - Depende de: T-040

## Grafo de dependências

```mermaid
flowchart TD
  T001 --> T002
  T002 --> T010 & T011 & T012
  T012 --> T013 & T014 & T015 & T016 & T020
  T013 & T014 & T015 & T016 --> T017
  T013 --> T021
  T017 & T020 & T021 --> T022
  T022 --> T030 & T031
  T010 --> T032
  T030 & T031 & T032 --> T033
  T033 --> T040 --> T041
```

## Referências AIUP

- CDU: `docs/use_cases/UC-112-Politica-De-Criacao-De-Tabs.md`
- RN: `docs/business-rules/RN-TAB-001.md`, `RN-TAB-002.md`, `RN-TAB-003.md`, `RN-TAB-004.md`, `RN-TAB-005.md`
- TC: `docs/test_cases/TC-TAB-001.md`, `TC-TAB-002.md`, `TC-TAB-003.md`, `TC-TAB-005.md`

## Critérios de Aceite

- `HasTabSheetCreator.createTabSheet(String title)` existe e valida o `title`.
- Qualquer `createTab(...)`/`createLazyTab(...)` com `String label` lança `IllegalArgumentException` para labels genéricos.
- `@TabDomain` criado e aplicado em `UserFormView` e `RoleFormView`; ausência justificada em `PrivilegePageView`/`PrivilegeFormView`.
- Testes unitários e Browserless passando com cobertura mínima de 85%.


## Comparação com código atual

Verificação por grep no codebase `ia-core` (artefatos relevantes):

- `HasTabSheetCreator`: 36 arquivo(s) encontrado(s) — ex.: ia-core-view/README.md
- `TabDomain`: 8 arquivo(s) encontrado(s) — ex.: ia-core-harness/openspec/changes/ia-core-tab-policy/specs/view-ui-standardization/spec.md
- `IaTabSheet`: 54 arquivo(s) encontrado(s) — ex.: ia-core-view/CHANGELOG.md
