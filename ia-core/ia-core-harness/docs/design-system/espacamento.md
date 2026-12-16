# Tokens de Espaçamento

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

## Espaçamento

| Token | Valor | Uso |
|-------|-------|-----|
| --ia-space-xs | 0.25rem (4px) | Espaçamento extra pequeno |
| --ia-space-s | 0.5rem (8px) | Espaçamento pequeno |
| --ia-space-m | 1rem (16px) | Espaçamento médio |
| --ia-space-l | 1.5rem (24px) | Espaçamento grande |
| --ia-space-xl | 2rem (32px) | Espaçamento extra grande |

## Regras de Aplicação (VIW_001)

- Espaçamento deve usar os tokens acima (ou var(--lumo-space-*) quando alinhado ao tema Vaadin).
- Margens e paddings de componentes de view devem seguir esta escala.
