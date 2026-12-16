# Tokens de Tema

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

## Tema Padrão (Lumo/Aura)

Os tokens de cor, tipografia e espaçamento definidos acima compõem o tema padrão da aplicação, aplicado sobre o tema Vaadin Lumo ou Aura (conforme ADR-056).

## Tema Alto Contraste (prefers-contrast: high)

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-contrast-border | 2px solid #000000 | Bordas mais grossas para elementos interativos |
| --ia-contrast-text | #000000 | Texto em preto puro sobre fundo branco |
| --ia-contrast-background | #ffffff | Fundo branco puro |

## Tema Movimento Reduzido (prefers-reduced-motion: reduce)

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-reduced-motion | none | Animações e transições desabilitadas |

## Regras de Aplicação (VIW_001 e VIW_002)

- Temas alternativos são ativados automaticamente via media queries CSS (prefers-contrast, prefers-reduced-motion).
- Alto contraste: bordas mais grossas (2px) e cores de contraste máximo.
- Movimento reduzido: animações e transições instantâneas (desabilitadas).
