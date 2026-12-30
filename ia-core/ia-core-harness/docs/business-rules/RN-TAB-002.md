# RN-TAB-002

## Visão Geral
Todo `label` de aba MUST ser semântico, traduzido via Translator e normalizado (trim e capitalização) antes da criação da aba.

## Referência
- **CDU**: UC-112 (Política de Criação de Tabs em Formulários)
- **Módulo**: ia-core-view, ia-core-security-view
- **Regra**: TAB-002

## Regra

### TAB-002 - Label semântico de tab
- **Nome**: Label semântico de tab
- **Descrição**: Os métodos `createTab(...)` e `createLazyTab(...)` que recebem `String label` devem exigir um rótulo não nulo, não vazio, com pelo menos 3 caracteres e derivado de chave do Translator do domínio; o rótulo deve ser normalizado com trim e primeira letra maiúscula.
- **Severidade**: MEDIA
- **Referência CDU**: UC-112-Politica-De-Criacao-De-Tabs

## Critérios
- `label` nulo ou vazio após trim lança `IllegalArgumentException`
- `label` com menos de 3 caracteres lança `IllegalArgumentException`
- Rótulos válidos são normalizados preservando a chave derivada utilizada por `IaTabSheet.derivedKey()`
- Formulários existentes usam `$(Translator.KEY)` (ex.: `$(UserTranslator.USER)`)

## Padrão de implementação
Centralizar a validação em `HasTabSheetCreator.validateTabLabel(String)` e invocá-la em cada sobrecarga com `String label`.

## Referências
- `ia-core-view/src/main/java/com/ia/core/view/properties/HasTabSheetCreator.java` L37-170
- `ia-core-view/src/main/java/com/ia/core/view/properties/IaTabSheet.java` L469
- `docs/design-system/tabs.md` A-10
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | ia-core-tab-policy |
