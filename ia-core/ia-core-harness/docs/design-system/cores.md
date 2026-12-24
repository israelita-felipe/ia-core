# Tokens de Cor

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

> Visão da categoria **cor**. A lista canônica, com o valor Lumo e MD3 de cada
> token, está em [tokens.md](tokens.md#cor); os valores executáveis ficam em
> `ia-tokens.css`. Este documento não repete valores.

## Famílias de tokens

| Família | Tokens | Uso |
|---------|--------|-----|
| Marca e ações | `--ia-color-primary`, `--ia-color-primary-text`, `--ia-color-primary-container`, `--ia-color-on-primary` | Marca, ações primárias, indicadores ativos e fundo suave de destaque. |
| Secundária | `--ia-color-secondary`, `--ia-color-on-secondary` | Ações secundárias e texto auxiliar. |
| Estados | `--ia-color-error`, `--ia-color-error-text`, `--ia-color-error-container`, `--ia-color-on-error`, `--ia-color-success`, `--ia-color-success-text`, `--ia-color-success-container`, `--ia-color-on-success`, `--ia-color-warning`, `--ia-color-warning-text`, `--ia-color-warning-container`, `--ia-color-on-warning`, `--ia-color-info`, `--ia-color-on-info` | Feedback, validação e indicadores. |
| Superfícies, texto e contorno | `--ia-color-surface`, `--ia-color-surface-variant`, `--ia-color-surface-container`, `--ia-color-surface-container-high`, `--ia-color-text`, `--ia-color-text-header`, `--ia-color-text-secondary`, `--ia-color-text-tertiary`, `--ia-color-text-disabled`, `--ia-color-outline`, `--ia-color-outline-variant`, `--ia-color-scrim`, `--ia-color-focus-ring` | Fundos, hierarquia de texto, bordas, modal e anel de foco. |
| Compatibilidade | `--ia-primary-color`, `--ia-primary-color-contrast`, `--ia-secondary-color`, `--ia-secondary-color-contrast`, `--ia-success-color`, `--ia-error-color`, `--ia-warning-color`, `--ia-info-color`, `--ia-base-color`, `--ia-contrast`, `--ia-secondary-text-color`, `--ia-tertiary-text-color`, `--ia-contrast-border`, `--ia-contrast-text`, `--ia-contrast-background` | Nomes publicados anteriormente. Novos usos devem preferir os nomes canônicos. |

## Regras de aplicação (VIW_001)

- Toda cor de UI usa um token `--ia-*`; nenhum hexadecimal ou `rgb()` direto em
  CSS ou Java de view.
- A intenção semântica (erro, sucesso, aviso, informação, primária, contraste)
  passa por `ViewVariant`/`HasViewVariants`; não referencie variantes de um tema
  específico em classes compartilhadas (VIW_017).
- Contraste mínimo 4.5:1 para texto normal e 3:1 para texto grande
  (WCAG 2.2 AA, VIW_002).
- O valor muda com o tema (Lumo ou MD3) e a aparência (claro/escuro) sem
  alterar a view: a resolução é do CSS, descrita em [tokens.md](tokens.md).
