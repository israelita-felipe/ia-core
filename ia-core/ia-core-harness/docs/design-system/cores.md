# Tokens de Cor

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

## Cores Primárias

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-primary-color | #1976d2 | Cor primária da marca (botões principais, links ativos) |
| --ia-primary-color-contrast | #ffffff | Texto sobre cor primária |

## Cores Secundárias

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-secondary-color | #757575 | Cor secundária (botões secundários, texto auxiliar) |
| --ia-secondary-color-contrast | #ffffff | Texto sobre cor secundária |

## Cores de Estado

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-success-color | #2e7d32 | Mensagens de sucesso |
| --ia-error-color | #c62828 | Mensagens de erro |
| --ia-warning-color | #ed6c02 | Mensagens de aviso |
| --ia-info-color | #1565c0 | Mensagens de informação |

## Cores de Fundo e Texto

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-base-color | #ffffff | Fundo principal de telas e diálogos |
| --ia-contrast | #212121 | Texto principal (alto contraste) |
| --ia-secondary-text-color | #757575 | Texto secundário |
| --ia-tertiary-text-color | #9e9e9e | Texto terciário / placeholders |

## Regras de Aplicação (VIW_001)

- Todas as cores de UI devem ser definidas via CSS custom properties acima.
- Nenhuma cor hardcoded (hexadecimal direto) em CSS ou Java de view.
- Contraste mínimo 4.5:1 para texto normal, 3:1 para texto grande (WCAG 2.2 AA).
