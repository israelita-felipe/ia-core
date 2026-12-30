# Proposal: Tradução de campo (field) na view de log de operação a partir do DTO

## Why

`OperationItemDetailsListView` exibe `OperationItemDetailsDTO.property` com o nome técnico bruto (`password`, `userName`, `userCode`), sem referência ao DTO de origem nem ao seu Translator. O auditor vê identificadores internos em vez de labels localizados, violando a política de internacionalização da UI (RN-I18N-001).

## What Changes

- Adicionar campo opcional `entityType` a `OperationItemDetailsDTO`, preservando o construtor público de 3 argumentos.
- Propagar `LogOperationDTO.type` em `LogOperationDetailsDTO.calculateDiff()` para cada `OperationItemDetailsDTO` gerado.
- Criar `FieldTranslatorResolver` em `com.ia.core.security.view.utils` com mapa explícito entre `entityType` canônico, campos do DTO (`CAMPOS`, ADR-040) e chaves dos Translators (`UserTranslator`, `RoleTranslator`, `PrivilegeTranslator`, ADR-003), recebendo a função de tradução (`Function<String, String>`) injetada pela view (`this::$`), com fallback determinístico para o nome bruto.
- Alterar a coluna "property" de `OperationItemDetailsListView` para resolver o label traduzido, mantendo as 3 colunas e o cabeçalho `$(LogOperationTranslator.PROPERTY)`.
- Adicionar testes unitários do resolvedor com `CoreViewTranslator` real (pt_BR/en) e testes da view, incluindo fallback para `type` legado (`"User"`, `"Usuario"`, `"Tipo"`) e índices de lista (`"[0]"`, `"[1]"`).

## Capabilities

### New Capabilities
- `audit-view-field-translation`: resolução e exibição de labels traduzidos de propriedades auditadas na view de detalhes do log de operação, com fallback determinístico.

### Modified Capabilities
Nenhuma.

## Impact

| Módulo | Impacto |
|--------|---------|
| `ia-core-security-service-model` | `OperationItemDetailsDTO`, `LogOperationDetailsDTO` (adição aditiva de `entityType`) |
| `ia-core-security-view` | `FieldTranslatorResolver` (novo utilitário), `OperationItemDetailsListView`, `LogOperationViewsTest` |
| `ia-core-harness` | Rastreabilidade AIUP (UC-113, RN-AUDIT-003, TC-AUDIT-003) e `state.json.change_tracking` |

Fora de escopo: mudanças em `LogOperation`, esquema de banco, serialização de `oldValue`/`newValue` e nos bundles de tradução.
