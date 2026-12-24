# Design spec legível por máquina

Representação legível por máquina do design system da camada view do ia-core,
ao lado da documentação em prosa de [`docs/design-system/`](../README.md).

| Arquivo | Formato | Fonte canônica de |
|---------|---------|-------------------|
| [`tokens.json`](tokens.json) | JSON no formato W3C DTCG (perfil ia-core) | Nomes, tipos, aliases e valores padrão (Lumo) dos tokens `--ia-*` |
| [`components.yaml`](components.yaml) | YAML | Catálogo de componentes gratuitos aprovados, componentes Pro (proibidos) e alternativas gratuitas |
| `README.md` | Markdown | Este documento: formato, regras e manutenção |

O Markdown continua sendo a documentação explicativa para humanos
([`tokens.md`](../tokens.md), [`components.md`](../components.md)), mas é
**derivado**: toda mudança de token ou componente começa pela spec e pelo CSS,
e o texto acompanha.

Vinculado a: [UC-085](../../use_cases/UC-085-melhorias-visuais.md),
[RN-VIEW-001](../../business-rules/RN-VIEW-001-MelhoriasVisuais.md),
[TC-CDU085](../../test_cases/TC-CDU085-melhorias-visuais.md).
Change: `ia-core-view-ui-standardization` (task T-025, decisões D-13 e
OQ-VIEW-005).

## Validação

```bash
python3 scripts/validate_design_spec.py
```

O linter (`scripts/validate_design_spec.py`) compara a spec com o CSS, com o
catálogo em prosa e com o código dos módulos view:

| Código de saída | Significado |
|-----------------|-------------|
| `0` | Spec, CSS, catálogo e código consistentes |
| `1` | Divergência (token presente em um lado e ausente no outro, valor diferente, componente Pro aprovado ou usado, componente fora do catálogo) |
| `2` | Arquivo ausente, ilegível ou estruturalmente inválido (JSON/YAML malformado, token sem `$value`/`$type`, campo obrigatório ausente) |

Opções: `--tokens-json`, `--components-yaml`, `--components-md`,
`--tokens-css`, `--code-root`, `--quiet`.

A validação de tokens contra `tokens.md` (e do bloco MD3) continua em
`scripts/validate_tokens.py`; os dois scripts são complementares.

## `tokens.json` - perfil ia-core do formato DTCG

O arquivo segue a convenção do
[Design Tokens Community Group](https://www.designtokens.org/tr/2025.10/format/):
grupos são objetos, tokens têm `$value` e `$type` (próprio ou herdado do grupo),
e aliases usam `{caminho.do.token}`.

**Regra de mapeamento:** o caminho DTCG com os segmentos unidos por hífen é o nome
da custom property CSS, com o prefixo `--ia-`. Exemplos:

| Caminho DTCG | Custom property |
|--------------|-----------------|
| `color.primary` | `--ia-color-primary` |
| `font.size.m` | `--ia-font-size-m` |
| `motion.easing.standard` | `--ia-motion-easing-standard` |
| `primary-color` (raiz) | `--ia-primary-color` |

**Convenções do perfil:**

- `$value` preserva a expressão CSS do bloco `:root` de `ia-tokens.css`.
  Quando o valor é uma referência ao tema (`var(--lumo-*)`), a expressão é
  mantida como texto: o token semântico aponta para o tema ativo.
- Quando o CSS referencia outro `--ia-*`, o `$value` é um **alias DTCG**
  (`{color.primary}`), e o CSS deve ser exatamente `var(--ia-color-primary)`.
- Os tokens de compatibilidade (`--ia-primary-color`, `--ia-contrast`, ...)
  ficam na raiz do JSON porque o nome CSS não tem categoria.
- Os overrides do bloco MD3 (`:root[data-md3-theme="active"]`) permanecem
  somente no CSS, validados por `validate_tokens.py`.
- `$value` composto (objetos DTCG de `border`, `shadow`, etc.) não é usado:
  expressões CSS compostas viram texto (`"1px solid var(--ia-color-outline)"`).

## `components.yaml`

Cada entrada do catálogo gratuito tem:

```yaml
- id: text-field            # kebab-case, único
  name: TextField           # nome exato da tabela de components.md
  category: data-entry      # data-entry | actions-feedback | data-display | navigation
                            #   | dialogs-overlays | authentication | layout | content-html
  tier: free                # free | pro
  approved: true            # free: true; pro: sempre false
  types: [TextField]        # classes Vaadin/ia-core que resolvem para esta entrada
  factory_status: E         # E existente | P planejado | B classe base | N nativo | D a definir
  factory: "HasTextFieldCreator.createTextField(label, help)"
  purpose: "Texto curto, busca, filtro, código, telefone"
  accessibility: "Label sempre visível; erro do Binder anunciado; teclado nativo"
  avoid_when: "Texto longo, senha ou rich text"
```

Componentes Pro ficam em `pro_components`, sempre com `approved: false` e uma
`alternative` gratuita:

```yaml
- id: charts
  name: Charts
  tier: pro
  approved: false
  types: [Chart]
  offers: "Gráficos interativos"
  alternative: "Relatório Jasper via ReportUtils (estático)"
  note: "Exige entrada no catálogo e aprovação se um add-on gratuito for adotado"
```

`non_components` lista tipos importados do Vaadin que não são componentes
visuais (interfaces, eventos, variantes, enums, mixins, tipos de dados e classes
infraestruturais - `components.md` §7.3).

**Resolução de tipos no código:** para cada `new Tipo(...)` cujo import venha de
`com.vaadin.flow.component.*` (ou de `com.ia.core`, quando o tipo é um componente
do catálogo), o linter sobe pelos tipos aninhados do import (`UploadI18N.AddFiles`
→ `UploadI18N`) até achar uma entrada do catálogo ou um `non_component`. Um tipo
do Vaadin que não resolve é reportado com arquivo e linha.

## Como adicionar um token

1. Defina o token no `:root` de `ia-tokens.css` (e o override MD3, se houver).
2. Adicione a linha em `tokens.md`.
3. Adicione o token em `tokens.json`, no grupo DTCG correspondente, com `$type`
   e `$value` iguais ao CSS (alias `{...}` quando o CSS usar `var(--ia-*)`).
4. Vincule ao UC/RN/TC da mudança e rode:
   `python3 scripts/validate_tokens.py` e `python3 scripts/validate_design_spec.py`.

## Como adicionar um componente

1. Confirme que ele é do tier gratuito do Vaadin e que não há componente Pro
   equivalente já coberto por alternativa.
2. Adicione a entrada em `components.md` (finalidade, fábrica, acessibilidade,
   quando não usar).
3. Adicione a entrada em `components.yaml` com `name` idêntico ao da tabela,
   `types`, fábrica e categoria; crie o creator/`Has*Creator` quando aplicável.
4. Rode `python3 scripts/validate_design_spec.py` e os testes de defaults do
   componente.
