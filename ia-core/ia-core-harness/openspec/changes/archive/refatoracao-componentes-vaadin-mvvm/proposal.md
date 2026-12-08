# Proposta: Melhorias nos componentes visuais Vaadin do ia-core-view

## Why

O ia-core-view já possui uma base sólida MVVM (PageView, FormView, ListView, dialog components) herdada e usada pelo Biblia. Com Vaadin 25 trazendo melhorias em overlays/popover, TreeGrid, acessibilidade, novos componentes e padrões de composição, é necessário revisar e padronizar os componentes base para melhorar reutilização, consistência, acessibilidade e manutenibilidade.

## What Changes

- Padronizar composição de componentes (Composite vs classes simples), fronteiras claras e comunicação (setters/events/callbacks/signals)
- Melhorar Dialogs (uso de padrões Vaadin 25, acessibilidade, fechamento controlado)
- Aprimorar FormView/FormLayout (responsividade, binding, validação)
- Aprimorar ListView/Grid (empty state, lazy loading, seleção, paginação)
- Padronizar Cards e layouts reutilizáveis
- Fortalecer tratamento de erros/exceções em diálogos
- Considerar integração com padrões de acessibilidade (WCAG)
- Documentar padrões e guidelines

## Capabilities
### New Capabilities
- `ui/vaadin-base-components`: Padrões padronizados para PageView/FormView/ListView/Dialog/Card/Layouts
- `ui/vaadin-composition-guidelines`: Diretrizes de composição, comunicação entre componentes e encapsulamento
- `ui/vaadin-accessibility`: Diretrizes de acessibilidade para componentes base

### Modified Capabilities
- None

## Impact
- **ia-core-view**: Refatoração orientada a padrões (sem alterar API pública quando possível)
- **Biblia**: Herda melhorias via ia-core
- **Sem breaking changes desnecessários**
