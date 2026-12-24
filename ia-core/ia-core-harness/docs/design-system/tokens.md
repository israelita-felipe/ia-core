# Tokens Semânticos de Design (`--ia-*`)

Vinculado a: UC-085-melhorias-visuais (docs/use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_013 - CamadaSemanticaTokensRule (docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md)
Teste: TC-CDU085-006 (docs/test_cases/TC-CDU085-melhorias-visuais.md)

Fonte única de verdade: `ia-core-view/src/main/resources/META-INF/resources/themes/core/ia-tokens.css`.
Este documento e o CSS devem conter exatamente o mesmo conjunto de tokens: o script
`validate_tokens.py` (T-013) falha o build quando há divergência.

> Representação legível por máquina: [spec/tokens.json](spec/tokens.json) (formato
> W3C DTCG), validada por `scripts/validate_design_spec.py`. Este documento é a
> documentação derivada.

## Precedência

```
--ia-* (semântico)
  -> tokens do tema (--lumo-* no modo Lumo; --md-sys-* / --md3-* com data-md3-theme="active")
  -> style properties de componente (--vaadin-*)
```

`--ia-*` é o único nome público estável: o tema pode mudar por baixo (Lumo ou MD3)
sem alterar o código das views.

## Modo MD3

Com `data-md3-theme="active"` no `<html>`, o bloco `:root[data-md3-theme="active"]`
de `ia-tokens.css` sobrescreve **cada** `--ia-*` para o `--md-sys-*`/`--md3-*`
correspondente. Regras do mapeamento:

- O bloco MD3 **nunca referencia `var(--ia-*)`**: a direção é sempre
  `--ia-*` -> token do tema, o que elimina ciclos de custom properties. O bridge
  na direção contrária (MD3 -> Lumo, para os componentes Vaadin) fica em
  `md3-bridge.css`.
- Quando o MD3 não define um equivalente, a célula MD3 registra o fallback
  mantido (token Lumo ou literal) e o motivo.
- Cores, superfícies, shape, elevação e motion vêm de `md3-tokens.css`; os
  valores mudam com o dark mode (`[data-theme="dark"]` / `html[theme~="dark"]`)
  sem bloco próprio, pois o `--ia-*` referencia o token MD3, não o valor.
- Especificidade: `:root[data-md3-theme="active"]` (0,2,0) vence `:root`
  (0,1,0) do modo Lumo e das media queries de preferência; as media queries
  MD3 no fim do arquivo reaplicam as preferências do usuário.

## Convenções

- Nomes canônicos: `--ia-<categoria>-<nome>` (`color`, `font`, `space`, `size`,
  `shape`, `elevation`, `motion`).
- **Lumo** e **MD3** são os valores de referência por tema: o token do tema que o
  `--ia-*` referencia em cada modo.
- **Fallback** é o valor usado quando o tema não define o token de referência
  (registrado como "sem equivalente" na tabela).
- Tokens de compatibilidade mantêm os nomes já publicados em
  [cores.md](cores.md), [tipografia.md](tipografia.md), [espacamento.md](espacamento.md)
  e [temas.md](temas.md); a reconciliação textual desses documentos é a T-050.

## Cor

### Marca e ações

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-color-primary` | `--lumo-primary-color` | `--md-sys-color-primary` | Marca, ações primárias, indicadores ativos. |
| `--ia-color-primary-text` | `--lumo-primary-text-color` | `--md-sys-color-primary` (sem variante de texto no MD3) | Texto e links na cor de marca sobre superfície. |
| `--ia-color-primary-container` | `--lumo-primary-color-10pct` | `--md-sys-color-primary-container` | Fundo suave de destaque (badges, seleção). |
| `--ia-color-on-primary` | `--lumo-primary-contrast-color` | `--md-sys-color-on-primary` | Texto e ícones sobre `--ia-color-primary`. |

### Secundária

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-color-secondary` | `--lumo-secondary-text-color` (fallback `--lumo-contrast-70pct`) | `--md-sys-color-secondary` | Cor secundária neutra para ações secundárias e texto auxiliar; Lumo não tem cor secundária de marca. |
| `--ia-color-on-secondary` | `--lumo-base-color` | `--md-sys-color-on-secondary` | Texto sobre `--ia-color-secondary`. |

### Estados

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-color-error` | `--lumo-error-color` | `--md-sys-color-error` | Fundo de erro, ícones e borda inválida. |
| `--ia-color-error-text` | `--lumo-error-text-color` | `--md-sys-color-error` (sem variante de texto no MD3) | Texto de erro sobre superfície. |
| `--ia-color-error-container` | `--lumo-error-color-10pct` | `--md-sys-color-error-container` | Fundo suave de erro. |
| `--ia-color-on-error` | `--lumo-error-contrast-color` | `--md-sys-color-on-error` | Texto sobre `--ia-color-error`. |
| `--ia-color-success` | `--lumo-success-color` | sem equivalente (fallback `--lumo-success-color`) | Fundo de sucesso e indicadores positivos. |
| `--ia-color-success-text` | `--lumo-success-text-color` | sem equivalente (fallback `--lumo-success-text-color`) | Texto de sucesso sobre superfície. |
| `--ia-color-success-container` | `--lumo-success-color-10pct` | sem equivalente (fallback `--lumo-success-color-10pct`) | Fundo suave de sucesso. |
| `--ia-color-on-success` | `--lumo-success-contrast-color` | sem equivalente (fallback `--lumo-success-contrast-color`) | Texto sobre `--ia-color-success`. |
| `--ia-color-warning` | `--lumo-warning-color` | sem equivalente (fallback `--lumo-warning-color`) | Fundo de aviso e indicadores de atenção. |
| `--ia-color-warning-text` | `--lumo-warning-text-color` | sem equivalente (fallback `--lumo-warning-text-color`) | Texto de aviso sobre superfície. |
| `--ia-color-warning-container` | `--lumo-warning-color-10pct` | sem equivalente (fallback `--lumo-warning-color-10pct`) | Fundo suave de aviso. |
| `--ia-color-on-warning` | `--lumo-warning-contrast-color` | sem equivalente (fallback `--lumo-warning-contrast-color`) | Texto sobre `--ia-color-warning`. |
| `--ia-color-info` | `--lumo-primary-color` | `--md-sys-color-primary` (MD3 não tem cor de informação) | Mensagens informativas; a primária é o equivalente nos dois temas. |
| `--ia-color-on-info` | `--lumo-primary-contrast-color` | `--md-sys-color-on-primary` | Texto sobre `--ia-color-info`. |

### Superfícies, texto e contorno

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-color-surface` | `--lumo-base-color` | `--md-sys-color-surface` | Fundo principal de telas e diálogos. |
| `--ia-color-surface-variant` | `--lumo-contrast-5pct` | `--md-sys-color-surface-variant` | Fundo alternativo sutil (linhas, cartões). |
| `--ia-color-surface-container` | `--lumo-contrast-10pct` | `--md-sys-color-surface-container` | Contêiner de conteúdo e divisores. |
| `--ia-color-surface-container-high` | `--lumo-contrast-20pct` | `--md-sys-color-surface-container-high` | Contêiner elevado e bordas de maior contraste. |
| `--ia-color-text` | `--lumo-body-text-color` | `--md-sys-color-on-surface` | Texto principal. |
| `--ia-color-text-header` | `--lumo-header-text-color` | `--md-sys-color-on-surface` (MD3 não distingue texto de cabeçalho) | Títulos e cabeçalhos. |
| `--ia-color-text-secondary` | `--lumo-secondary-text-color` | `--md-sys-color-on-surface-variant` | Texto secundário e labels auxiliares. |
| `--ia-color-text-tertiary` | `--lumo-tertiary-text-color` | `--md-sys-color-outline` (equivalente usado pelo bridge) | Placeholder e texto terciário. |
| `--ia-color-text-disabled` | `--lumo-disabled-text-color` | sem equivalente (fallback `--lumo-disabled-text-color`; MD3 usa opacidade de estado) | Texto e ícones desabilitados. |
| `--ia-color-outline` | `--lumo-contrast-30pct` | `--md-sys-color-outline` | Bordas e divisores de contraste padrão. |
| `--ia-color-outline-variant` | `--lumo-contrast-10pct` | `--md-sys-color-outline-variant` | Bordas sutis. |
| `--ia-color-scrim` | `--lumo-shade-50pct` | `--md-sys-color-scrim` a 50% (`color-mix`), paridade com o Lumo; o MD3 define o scrim opaco | Sobreposição de modal e drawer. |
| `--ia-color-focus-ring` | `--lumo-primary-color` | `--md-sys-color-primary` (MD3 não tem token de anel de foco) | Anel de foco de teclado (WCAG 2.2). |

## Tipografia

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-font-family` | `--lumo-font-family` | sem equivalente em `md3-tokens.css` (fallback `--lumo-font-family`; MD3 publica família em `--md-ref-typeface-*` no bridge) | Família principal de texto. |
| `--ia-font-size-xxs` | `--lumo-font-size-xxs` | `--md-sys-typescale-label-small-size` (aprox.) | Texto mínimo (badges pequenos). |
| `--ia-font-size-xs` | `--lumo-font-size-xs` | `--md-sys-typescale-body-small-size` | Texto extra pequeno. |
| `--ia-font-size-s` | `--lumo-font-size-s` | `--md-sys-typescale-body-medium-size` | Texto pequeno. |
| `--ia-font-size-m` | `--lumo-font-size-m` | `--md-sys-typescale-body-large-size` | Texto médio (base). |
| `--ia-font-size-l` | `--lumo-font-size-l` | sem equivalente (fallback `--lumo-font-size-l`; typescale sem passo equivalente) | Texto grande. |
| `--ia-font-size-xl` | `--lumo-font-size-xl` | sem equivalente (fallback `--lumo-font-size-xl`; typescale sem passo equivalente) | Título de seção. |
| `--ia-font-size-xxl` | `--lumo-font-size-xxl` | `--md-sys-typescale-headline-small-size` | Título de página. |
| `--ia-font-size-xxxl` | `--lumo-font-size-xxxl` | `--md-sys-typescale-headline-large-size` | Título de destaque. |
| `--ia-font-weight-light` | `300` (sem equivalente Lumo) | sem equivalente (fallback `300`) | Peso leve. |
| `--ia-font-weight-normal` | `400` (sem equivalente Lumo) | `--md-sys-typescale-body-large-weight` | Peso normal. |
| `--ia-font-weight-medium` | `500` (sem equivalente Lumo) | `--md-sys-typescale-label-large-weight` | Peso médio (labels e botões). |
| `--ia-font-weight-semibold` | `600` (sem equivalente Lumo) | sem equivalente (fallback `600`) | Peso seminegrito (títulos). |
| `--ia-font-weight-bold` | `700` (sem equivalente Lumo) | sem equivalente (fallback `700`) | Peso negrito. |
| `--ia-line-height-xs` | `--lumo-line-height-xs` | sem equivalente (fallback `--lumo-line-height-xs`; MD3 acopla line-height ao typescale) | Linha apertada. |
| `--ia-line-height-s` | `--lumo-line-height-s` | sem equivalente (fallback `--lumo-line-height-s`) | Linha compacta. |
| `--ia-line-height-m` | `--lumo-line-height-m` | sem equivalente (fallback `--lumo-line-height-m`) | Linha normal. |
| `--ia-line-height-l` | `1.75` (sem equivalente Lumo) | sem equivalente (fallback `1.75`) | Linha espaçada. |

## Espaço

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-space-xs` | `--lumo-space-xs` | `--md3-spacing-xs` | Espaçamento extra pequeno. |
| `--ia-space-s` | `--lumo-space-s` | `--md3-spacing-s` | Espaçamento pequeno. |
| `--ia-space-m` | `--lumo-space-m` | `--md3-spacing-m` | Espaçamento médio. |
| `--ia-space-l` | `--lumo-space-l` | `--md3-spacing-l` | Espaçamento grande. |
| `--ia-space-xl` | `--lumo-space-xl` | `--md3-spacing-xl` | Espaçamento extra grande. |

A escala de espaço MD3 (`--md3-spacing-*`, em `md3-tokens.css`) segue a grade
de 4dp do Material: 4/8/12/16/24/32/48 px (mais `base` e `xxl`). Quando o MD3
não está ativo, `md3-bridge.css` espelha os valores do Lumo.

## Tamanho

Tamanhos padrão de diálogos, editores e campos. Nem o Lumo nem o MD3 mantêm
uma escala de tamanho para esses elementos, então os valores atuais são os
literais centralizados nesta camada (fallback registrado). Os tokens de
diálogo já incluem o limite de viewport (`min()`); os do editor são o tamanho
base e o limite (`min(base, 95vw)`/`min(base, 85vh)`) é aplicado no uso em
`ViewSizeTokens`.

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-size-editor-width` | `800px` (sem equivalente Lumo) | sem equivalente (fallback `800px`; MD3 não define escala de tamanho) | Largura padrão do diálogo de edição das páginas. |
| `--ia-size-editor-height` | `600px` (sem equivalente Lumo) | sem equivalente (fallback `600px`) | Altura padrão do diálogo de edição das páginas. |
| `--ia-size-dialog-width-m` | `min(700px, 95vw)` (sem equivalente Lumo) | sem equivalente (mesmo valor; MD3 não define escala de tamanho) | Largura de diálogo médio (ex.: inconsistência de ontologia), limitada à viewport. |
| `--ia-size-dialog-width-l` | `min(980px, 95vw)` (sem equivalente Lumo) | sem equivalente (mesmo valor) | Largura de diálogo grande (ex.: ajuda online), limitada à viewport. |
| `--ia-size-dialog-height-m` | `min(500px, 80vh)` (sem equivalente Lumo) | sem equivalente (mesmo valor) | Altura de diálogo médio, limitada à altura da viewport. |
| `--ia-size-dialog-height-l` | `min(75vh, 90dvh)` (sem equivalente Lumo) | sem equivalente (mesmo valor) | Altura de diálogo grande: 75% da viewport, protegida pela altura dinâmica em mobile. |
| `--ia-size-text-area-s` | `100px` (sem equivalente Lumo) | sem equivalente (fallback `100px`) | Área de texto curta (explicação, sugestões). |
| `--ia-size-text-area-m` | `120px` (sem equivalente Lumo) | sem equivalente (fallback `120px`) | Área de texto média (axiomas). |
| `--ia-size-text-area-l` | `150px` (sem equivalente Lumo) | sem equivalente (fallback `150px`) | Área de texto longa (dados do job). |

## Shape

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-shape-radius-s` | `--lumo-border-radius-s` | `--md3-shape-extra-small` | Cantos pequenos (badges, inputs compactos). |
| `--ia-shape-radius-m` | `--lumo-border-radius-m` | `--md3-shape-small` | Cantos médios (padrão de campos e botões). |
| `--ia-shape-radius-l` | `--lumo-border-radius-l` | `--md3-shape-medium` | Cantos grandes (diálogos e cartões). |
| `--ia-shape-radius-full` | `9999px` (sem equivalente Lumo) | `--md3-shape-full` | Formas circulares (avatar, pill). |

## Elevação

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-elevation-0` | `none` | `--md3-elevation-0` | Superfície plana, sem sombra. |
| `--ia-elevation-1` | `--lumo-box-shadow-xs` | `--md3-elevation-1` | Sombra mínima (cards). |
| `--ia-elevation-2` | `--lumo-box-shadow-s` | `--md3-elevation-2` | Sombra baixa (popover). |
| `--ia-elevation-3` | `--lumo-box-shadow-m` | `--md3-elevation-3` | Sombra média (diálogo). |
| `--ia-elevation-4` | `--lumo-box-shadow-l` | `--md3-elevation-4` | Sombra alta (overlay). |
| `--ia-elevation-5` | `--lumo-box-shadow-xl` | `--md3-elevation-5` | Sombra máxima (modal principal). |

## Motion

| Token | Lumo | MD3 | Uso |
|-------|------|-----|-----|
| `--ia-motion-duration-short` | `150ms` (sem equivalente Lumo) | `--md3-motion-short` | Transições rápidas (hover, foco). |
| `--ia-motion-duration-medium` | `250ms` (sem equivalente Lumo) | `--md3-motion-medium` | Transições padrão (abertura de painel). |
| `--ia-motion-duration-long` | `400ms` (sem equivalente Lumo) | `--md3-motion-long` | Transições longas (diálogos grandes). |
| `--ia-motion-easing-standard` | `cubic-bezier(0.2, 0, 0, 1)` (sem equivalente Lumo) | `--md3-easing-standard` | Curva padrão. |
| `--ia-motion-easing-emphasized` | `cubic-bezier(0.05, 0.7, 0.1, 1)` (sem equivalente Lumo) | `--md3-easing-emphasized` | Curva de destaque. |
| `--ia-motion-easing-legacy` | `cubic-bezier(0.4, 0, 0.2, 1)` (sem equivalente Lumo) | `--md3-easing-legacy` | Curva legada (equivalente ao `ease` do CSS). |

## Compatibilidade

Aliases dos nomes publicados nas documentações anteriores. São mantidos como
camada de compatibilidade; novos usos devem preferir os nomes canônicos. No bloco
MD3 os aliases apontam direto ao token do tema (nunca a outro `--ia-*`).

| Token | Referência | MD3 |
|-------|------------|-----|
| `--ia-primary-color` | `--ia-color-primary` | `--md-sys-color-primary` |
| `--ia-primary-color-contrast` | `--ia-color-on-primary` | `--md-sys-color-on-primary` |
| `--ia-secondary-color` | `--ia-color-secondary` | `--md-sys-color-secondary` |
| `--ia-secondary-color-contrast` | `--ia-color-on-secondary` | `--md-sys-color-on-secondary` |
| `--ia-success-color` | `--ia-color-success` | sem equivalente (fallback `--lumo-success-color`) |
| `--ia-error-color` | `--ia-color-error` | `--md-sys-color-error` |
| `--ia-warning-color` | `--ia-color-warning` | sem equivalente (fallback `--lumo-warning-color`) |
| `--ia-info-color` | `--ia-color-info` | `--md-sys-color-primary` |
| `--ia-base-color` | `--ia-color-surface` | `--md-sys-color-surface` |
| `--ia-contrast` | `--ia-color-text` | `--md-sys-color-on-surface` |
| `--ia-secondary-text-color` | `--ia-color-text-secondary` | `--md-sys-color-on-surface-variant` |
| `--ia-tertiary-text-color` | `--ia-color-text-tertiary` | `--md-sys-color-outline` |
| `--ia-contrast-border` | `1px solid var(--ia-color-outline)`; em alto contraste `2px solid var(--lumo-contrast)` | `--md-sys-color-outline` (borda 1px); em alto contraste `--md-sys-color-on-surface` (borda 2px) |
| `--ia-contrast-text` | `--ia-color-text`; em alto contraste `--lumo-contrast` | `--md-sys-color-on-surface` |
| `--ia-contrast-background` | `--ia-color-surface`; em alto contraste `--lumo-base-color` | `--md-sys-color-surface` |
| `--ia-reduced-motion` | `auto`; em movimento reduzido `none` | sem equivalente (fallback `auto`; em movimento reduzido `none`) |

## Preferências do usuário

Os tokens abaixo são redefinidos por media query em `ia-tokens.css`:

- `prefers-contrast: high`: `--ia-contrast-border`, `--ia-contrast-text` e
  `--ia-contrast-background` passam a usar os tokens de contraste do tema ativo
  (claro ou escuro), em vez de preto e branco fixos. Com MD3 ativo, o bloco MD3
  reaplica a preferência sobre `--md-sys-color-on-surface`/`--md-sys-color-surface`.
- `prefers-reduced-motion: reduce`: `--ia-reduced-motion` vira `none` e as
  durações de motion viram `0ms` (também com MD3 ativo, em bloco próprio).

## Como adicionar um token

1. Defina o token no `:root` de `ia-tokens.css` referenciando o token Lumo
   correspondente (ou registre o fallback sem equivalente).
2. Defina o override no bloco `:root[data-md3-theme="active"]` referenciando o
   token MD3 correspondente (ou registre o fallback documentado). Nunca use
   `var(--ia-*)` dentro do bloco MD3.
3. Adicione a linha nas tabelas deste documento com os valores Lumo e MD3 e o uso.
4. Rode `python3 scripts/validate_tokens.py` (T-013) e o teste de contraste.
5. Vincule o token ao UC/RN/TC da mudança (rastreabilidade da change).
