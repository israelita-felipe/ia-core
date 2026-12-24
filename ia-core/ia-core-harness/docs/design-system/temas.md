# Temas e Preferências

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_001 - IdentidadeVisualConsistenteRule, VIW_002 - AcessibilidadeWcagAaRule
(docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

> Visão dos **modos de tema**. Os valores dos tokens ficam em `ia-tokens.css` e
> estão documentados em [tokens.md](tokens.md); este documento descreve quando
> cada modo é ativado.

## Temas base

| Tema | Status | Ativação |
|------|--------|----------|
| Lumo | Padrão | `ia-core.view.theme=lumo` (default) |
| MD3 | Suportado | `ia-core.view.theme=md3`; ver [md3.md](md3.md) |
| Aura | Não adotado neste ciclo | Em avaliação (OQ-VIEW-001) |

As views consomem sempre a camada semântica `--ia-*`: trocar Lumo por MD3 não
exige alteração no código da view.

## Aparência escura

Ativada por `ia-core.view.dark-mode` na inicialização ou por
`Md3ThemeManager.toggleDarkMode()` em runtime. O atributo `data-theme="dark|light"`
é aplicado ao documento e os tokens `--ia-*` (que referenciam o tema) respondem
sem bloco próprio.

## Alto contraste (`prefers-contrast: high`)

Os tokens `--ia-contrast-border`, `--ia-contrast-text` e
`--ia-contrast-background` passam a usar os tokens de contraste do tema ativo
(claro ou escuro), em vez de preto e branco fixos. Com MD3 ativo, o bloco MD3
reaplica a preferência sobre `--md-sys-color-on-surface`/`--md-sys-color-surface`.

## Movimento reduzido (`prefers-reduced-motion: reduce`)

`--ia-reduced-motion` vira `none` e as durações de motion viram `0ms` (também
com MD3 ativo, em bloco próprio). Animações e transições são desabilitadas.

## Regras de aplicação (VIW_001 e VIW_002)

- Temas alternativos e preferências são ativados automaticamente por media
  queries CSS (`prefers-contrast`, `prefers-reduced-motion`) ou pela configuração
  de tema, nunca por valor fixo na view.
- Contraste mínimo de 4.5:1 para texto normal e 3:1 para texto grande
  (WCAG 2.2 AA).
- Nenhuma classe compartilhada referencia variante de um tema específico
  (`LUMO_*`); a intenção passa por `ViewVariant`/`HasViewVariants`.
