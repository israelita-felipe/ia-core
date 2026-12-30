# RN-TAB-003

## Visão Geral
Labels genéricos que não descrevem o conteúdo da aba MUST ser rejeitados em tempo de execução.

## Referência
- **CDU**: UC-112 (Política de Criação de Tabs em Formulários)
- **Módulo**: ia-core-view
- **Regra**: TAB-003

## Regra

### TAB-003 - Proibição de labels genéricos
- **Nome**: Proibição de labels genéricos
- **Descrição**: A validação de `label` e de `title` deve rejeitar (case-insensitive, após trim) textos que contenham "Tab de", "Aba de", "Tab " ou "Aba " seguido de dígito, ou o próprio termo "Tab"/"Aba" isolado, lançando `IllegalArgumentException`.
- **Severidade**: MEDIA
- **Referência CDU**: UC-112-Politica-De-Criacao-De-Tabs

## Critérios
- "Tab de Usuario", "Tab 1", "Aba 1", "Tab", "Aba" são rejeitados
- "Dados Pessoais", "Enderecos", "Contas Bancarias" são aceitos
- A comparação ignora maiúsculas/minúsculas e aplica trim antes da verificação
- O título de `TabSheet` usa a mesma política de rejeição de padrões genéricos

## Padrão de implementação
Expressão regular centralizada em `HasTabSheetCreator.validateTabLabel(String)`, reutilizada por `createTabSheet(String title)`.

## Referências
- `docs/design-system/tabs.md` A-10
- `docs/architecture/decisions/ADR-010-adr-010-padres-de-nomenclatura-para-o-projeto.md`
- Nível de confiança: 🟡 INFERRED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-view |
| Linked OpenSpec change | ia-core-tab-policy |
