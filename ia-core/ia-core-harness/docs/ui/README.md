# Especificações de Interface do Usuário (UI)

## Objetivo

Este diretório armazena especificações de interface extraídas da camada Vaadin view do ia-core, seguindo o padrão Visor do Reversa. As specs são geradas a partir de screenshots das views, sem necessidade de o sistema estar em execução.

## Convenções

- Cada arquivo especifica uma view ou componente Vaadin
- Formato: `docs/ui/<UC-ID>-<nome-da-view>.md`
- Conteúdo: descrição da view, campos, botões, grids, diálogos, validações, mensagens, navegação
- Rastreabilidade: vinculado ao UC correspondente em `docs/use_cases/`
- Padrão: cada spec referencia o design system em `docs/design-system/` (tokens, catálogo, abas, responsividade) e declara a responsividade da view
- Checklist de contribuição: [CONTRIBUTING.md](../../CONTRIBUTING.md#checklist-de-view)

## Quando aplicar

Aplique a extração de specs de UI quando:
- Houver views Vaadin sem especificação correspondente
- Mudanças na camada view precisem de baseline de especificação
- For necessário documentar o comportamento atual da interface antes de refatorar

## Habilidade relacionada

Use a skill `reverse-engineer` para extrair specs de interface de código existente, ou `/visordocs` quando disponível.

STATUS: DONE

## SUMMARY: Pasta docs/ui criada para especificações de interface extraídas via screenshots (G-009).
