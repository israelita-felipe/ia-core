# Tokens de Tipografia

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

> Visão da categoria **tipografia**. A lista canônica, com o valor Lumo e MD3 de
> cada token, está em [tokens.md](tokens.md#tipografia); os valores executáveis
> ficam em `ia-tokens.css`. Este documento não repete valores.

## Família

| Token | Uso |
|-------|-----|
| `--ia-font-family` | Família principal de texto. |

## Tamanhos

| Token | Uso |
|-------|-----|
| `--ia-font-size-xxs` | Texto mínimo (badges pequenos). |
| `--ia-font-size-xs` | Texto extra pequeno. |
| `--ia-font-size-s` | Texto pequeno. |
| `--ia-font-size-m` | Texto médio (base). |
| `--ia-font-size-l` | Texto grande. |
| `--ia-font-size-xl` | Título de seção. |
| `--ia-font-size-xxl` | Título de página. |
| `--ia-font-size-xxxl` | Título de destaque. |

## Pesos

| Token | Uso |
|-------|-----|
| `--ia-font-weight-light` | Peso leve. |
| `--ia-font-weight-normal` | Peso normal. |
| `--ia-font-weight-medium` | Labels e botões. |
| `--ia-font-weight-semibold` | Títulos. |
| `--ia-font-weight-bold` | Negrito. |

## Line Height

| Token | Uso |
|-------|-----|
| `--ia-line-height-xs` | Linha apertada. |
| `--ia-line-height-s` | Linha compacta. |
| `--ia-line-height-m` | Linha normal. |
| `--ia-line-height-l` | Linha espaçada. |

## Regras de aplicação (VIW_001)

- Todos os tamanhos, pesos e alturas de linha usam os tokens acima.
- O comportamento responsivo (breakpoints, reflow, zoom) está em
  [responsividade.md](responsividade.md), não aqui.
