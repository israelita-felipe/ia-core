# Tasks: Tradução de campo (field) na view de log de operação

Tasks atômicas ordenadas por dependência. Cada task declara suas pré-condições em `Depende de:`.

## Fase 0 — Pré-requisitos de governança e reconhecimento

- [x] T-001 Confirmar artefatos AIUP aprovados (UC-113 / RN-AUDIT-003 / TC-AUDIT-003) e mapear `CAMPOS` ↔ chaves de `UserTranslator`, `RoleTranslator` e `PrivilegeTranslator` com os labels reais de `translations_security_service_model_{pt_BR,en}.properties` (ex.: `userName`/`user.userName` = `Nome do usuário`/`User name`, `password`/`user.password` = `Senha`/`Password`, `name`/`role.name` = `Nome`/`Name`) [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: nenhuma
  - Critério: tabela explícita de `property` → chave de tradução → label pt_BR/en validada com os bundles `translations_security_service_model_{pt_BR,en}.properties`
- [x] T-002 Registrar classificação de blast radius e aprovação em `state.json.change_tracking.ia-core-log-view-field-translation.blast_radius_gates` [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-001

## Fase 1 — Propagação de `entityType` em `ia-core-security-service-model`

- [x] T-010 Adicionar campo opcional `entityType` a `OperationItemDetailsDTO`, preservando o construtor público de 3 argumentos e `@SuperBuilder(toBuilder = true)` [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-002
  - Critério: `compareTo`, `CAMPOS` e `cloneObject` permanecem coerentes
- [x] T-011 Propagar `LogOperationDTO.type` em `LogOperationDetailsDTO.calculateDiff()` (L130-135) para cada `OperationItemDetailsDTO` criado [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-010
- [x] T-012 Testes unitários de `LogOperationDetailsTest` verificando propagação de `entityType` para CREATE/UPDATE/DELETE/READ, preservação do construtor de 3 argumentos e integridade de `CAMPOS`/`cloneObject` [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-011

**Gate 1:** `mvn test -pl ia-core-security-service-model` passa; `entityType` propagado sem alterar `oldValue`/`newValue`.

## Fase 2 — Resolução e renderização em `ia-core-security-view`

- [x] T-020 Criar `FieldTranslatorResolver.resolve(String entityType, String property, Function<String, String> translator)` com registros de `UserDTO`, `RoleDTO` e `PrivilegeDTO` (pacotes `com.ia.core.security.service.model.*`), mapa explícito `CAMPOS` → chaves de Translator (`UserTranslator`, `RoleTranslator`, `PrivilegeTranslator`) e Javadoc completo [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-001, T-012
- [x] T-021 Implementar fallback de `FieldTranslatorResolver` para `entityType` nulo/desconhecido, `type` legado (`"User"`, `"Usuario"`, `"Tipo"`), propriedade sem mapeamento, `translator` nulo ou que devolve a chave, e índices de lista (`"[0]"`, `"[1]"`) [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-020
- [x] T-022 Integrar `FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$)` na coluna "property" de `OperationItemDetailsListView` (L30), com chave `"property"`, mantendo 3 colunas e cabeçalho `$(LogOperationTranslator.PROPERTY)` [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-020, T-021
- [x] T-023 Testes unitários de `FieldTranslatorResolver` com `CoreViewTranslator` real (`i18n/translations_security_service_model`): domínios registrados em `pt_BR`/`en` com os labels reais, fallback, trim e índices de lista [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-021
- [x] T-024 Testes de `OperationItemDetailsListView` (`LogOperationViewsTest`) verificando labels traduzidos via `this::$`, fallback e limite de 3 colunas [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-022, T-023

**Gate 2:** `mvn test -pl ia-core-security-view` passa; coluna "property" exibe labels traduzidos sem regressão de colunas/ordenação.

## Fase 3 — Validação final e sincronização

- [x] T-030 Executar `mvn test -pl ia-core-security-service-model,ia-core-security-view` e gates `validate_i18n_keys.py` / `validate_tokens.py` [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-024
- [x] T-031 Revisar diff contra UC-113/RN-AUDIT-003/TC-AUDIT-003 e sincronizar `state.json.change_tracking` com evidências [UC-113] [RN-AUDIT-003] [TC-AUDIT-003] docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md docs/business-rules/RN-AUDIT-003.md docs/test_cases/TC-AUDIT-003.md
  - Depende de: T-030

## Grafo de dependências

```mermaid
flowchart TD
  T001 --> T002
  T002 --> T010 --> T011 --> T012
  T001 & T012 --> T020 --> T021
  T020 & T021 --> T022
  T021 --> T023
  T022 & T023 --> T024 --> T030 --> T031
```

## Referências AIUP

- CDU: `docs/use_cases/UC-113-Traducao-De-Campos-Na-View-De-Log.md`
- RN: `docs/business-rules/RN-AUDIT-003.md`
- TC: `docs/test_cases/TC-AUDIT-003.md`

## Critérios de Aceite

- Coluna "property" exibe label traduzido quando disponível.
- `FieldTranslatorResolver` suporta `UserDTO`, `RoleDTO` e `PrivilegeDTO` e recebe a função de tradução.
- Fallback retorna o nome bruto para `type` desconhecido/legado, propriedade sem tradução, `translator` ausente ou índice de lista.
- Testes unitários e de view passando com cobertura mínima de 85%.
