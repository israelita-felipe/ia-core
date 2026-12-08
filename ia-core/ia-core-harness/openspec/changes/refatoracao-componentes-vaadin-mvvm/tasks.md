# Tarefas: Melhorias nos componentes visuais Vaadin

## Fase 1: Análise
- [ ] 1.1 Inventariar componentes base em ia-core-view (PageView, FormView, ListView, Dialog, Card, Layouts)
- [ ] 1.2 Identificar gaps vs padrões Vaadin 25
- [ ] 1.3 Revisar uso no Biblia

## Fase 2: Especificação
- [ ] 2.1 Definir diretrizes de composição
- [ ] 2.2 Definir padrões de Dialog/Form/Grid
- [ ] 2.3 Definir checklist de acessibilidade

## Fase 3: Proposta de Melhorias
- [ ] 3.1 Propor refatorações incrementais (sem breaking changes)
- [ ] 3.2 Documentar exemplos
- [ ] 3.3 Validar com padrões existentes

## Fase 4: Análise e Incremento (concluída em análise)
- [x] 4.1 Inventariar componentes base (PageView/FormView/ListView/Dialog/Card/Layouts)
- [x] 4.2 Mapear gaps e oportunidades (composição, estilos, diálogos, grid, acessibilidade)
- [x] 4.3 Identificar padrão de Cards no Biblia vs ausência no ia-core-view
- [x] 4.4 Documentar análise em `analysis.md`

## Fase 5: Propostas de melhorias incrementais
- [ ] 5.1 Criar diretrizes detalhadas em design.md (composição, diálogos, formulários, listas, cards, acessibilidade, temas)
- [ ] 5.2 Atualizar spec.md com requisitos concretos baseados na análise
- [ ] 5.3 Propor Card base reutilizável (opcional, sem breaking change) no ia-core-view
- [ ] 5.4 Sugerir melhorias em ListView (empty state hooks, variantes padronizadas)
- [ ] 5.5 Sugerir melhorias em FormView (documentação, padrões)
- [ ] 5.6 Atualizar RN-001 com regras práticas

## Fase 6: Padrões de Projeto e Clean Code
- [ ] 6.1 Avaliar extração de responsabilidades de PageView (ToolbarManager/ActionManager) - análise apenas, sem quebrar API
- [ ] 6.2 Propor Card base (Composite) no ia-core-view
- [ ] 6.3 Planejar migração gradual de getStyle().set() para classes CSS + variáveis Lumo
- [ ] 6.4 Documentar diretrizes SOLID/composição no design
- [ ] 6.5 Validar aplicação de ISP (interfaces pequenas) mantida
