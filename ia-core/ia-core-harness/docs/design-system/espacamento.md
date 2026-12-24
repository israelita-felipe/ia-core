# Tokens de Espaçamento

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_001 - IdentidadeVisualConsistenteRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)

> Visão da categoria **espaço**. A lista canônica, com o valor Lumo e MD3 de
> cada token, está em [tokens.md](tokens.md#espaço); os valores executáveis
> ficam em `ia-tokens.css`. Este documento não repete valores.

## Espaçamento

| Token | Uso |
|-------|-----|
| `--ia-space-xs` | Espaçamento extra pequeno. |
| `--ia-space-s` | Espaçamento pequeno. |
| `--ia-space-m` | Espaçamento médio. |
| `--ia-space-l` | Espaçamento grande. |
| `--ia-space-xl` | Espaçamento extra grande. |

## Regras de aplicação (VIW_001)

- Espaçamento de view usa os tokens acima; não use `px` avulso em margem,
  padding ou gap.
- Prefira propriedades lógicas (`margin-inline-*`, `padding-inline-*`,
  `gap`) para funcionar em RTL ([responsividade.md](responsividade.md)).
- Margens e paddings de componentes seguem esta escala.
