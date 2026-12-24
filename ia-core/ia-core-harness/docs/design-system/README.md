# Design System da Camada View

Índice da documentação do design system do ia-core: a camada semântica de
tokens `--ia-*`, o catálogo de componentes gratuitos do Vaadin, as diretrizes de
abas e de responsividade e a especificação legível por máquina.

Vinculado a: [UC-085](../use_cases/UC-085-melhorias-visuais.md) ·
[RN-VIEW-001](../business-rules/RN-VIEW-001-MelhoriasVisuais.md) ·
[TC-CDU085](../test_cases/TC-CDU085-melhorias-visuais.md)
Change: `ia-core-view-ui-standardization`

## Precedência dos tokens

A ordem de resolução é sempre a mesma (detalhes em [tokens.md](tokens.md)):

```text
--ia-* (camada semântica - único nome público estável)
  -> tokens do tema (--lumo-* no modo Lumo;
       --md-sys-* / --md3-* com data-md3-theme="active")
     -> style properties de componente (--vaadin-*)
        -> blocos CSS de componente
```

- `--ia-*` é o único nome que a view usa; o tema (Lumo ou MD3) pode mudar por
  baixo sem alterar código.
- O bloco MD3 de `ia-tokens.css` nunca referencia `var(--ia-*)`: a direção é
  sempre `--ia-*` -> token do tema, sem ciclos de custom properties. O bridge
  na direção contrária (MD3 -> Lumo, para os componentes Vaadin) fica em
  `md3-bridge.css`.
- Especificidade: `:root[data-md3-theme="active"]` (0,2,0) vence `:root`
  (0,1,0) do modo Lumo e das media queries de preferência.

## Índice dos documentos

| Documento | Papel |
|-----------|-------|
| [tokens.md](tokens.md) | Camada semântica `--ia-*`: precedência, modo MD3, tabelas por categoria (cor, tipografia, espaço, tamanho, shape, elevação, motion), compatibilidade e preferências do usuário. |
| [cores.md](cores.md) | Visão da categoria cor: famílias de tokens e regras de aplicação. Os valores são de tokens.md. |
| [tipografia.md](tipografia.md) | Visão da categoria tipografia: família, tamanhos, pesos e line heights. |
| [espacamento.md](espacamento.md) | Visão da categoria espaço. |
| [temas.md](temas.md) | Temas e preferências: Lumo (padrão), MD3 (suportado), aparência escura, alto contraste e movimento reduzido. |
| [md3.md](md3.md) | Material Design 3 como tema suportado: fonte única em CSS, bridge MD3 ↔ Lumo, ativação, classes MD3 e paridade de variantes. |
| [components.md](components.md) | Catálogo fechado dos componentes gratuitos aprovados (finalidade, fábrica, acessibilidade) e a alternativa gratuita de cada componente Pro. |
| [tabs.md](tabs.md) | Diretriz de abas A-01 a A-12: profundidade máxima de 2 níveis, um eixo por nível, toolbar, 5-7 abas, i18n, lazy-load, seleção e acessibilidade, com a auditoria das `TabSheet` dos seis módulos. |
| [responsividade.md](responsividade.md) | Diretriz mobile-first B-01 a B-12: breakpoints canônicos, `FormLayout` 1/2/4/6/6, container queries, matriz 320/360/640/768/1024/1440 + 200% zoom + RTL, alvo de toque e auditoria das classes base e diálogos. |
| [spec/README.md](spec/README.md) | Especificação legível por máquina: formato, regras de mapeamento e validação. |
| [spec/tokens.json](spec/tokens.json) | Tokens `--ia-*` em JSON no formato W3C DTCG (perfil ia-core). |
| [spec/components.yaml](spec/components.yaml) | Catálogo de componentes em YAML, incluindo os componentes Pro proibidos e suas alternativas gratuitas. |

## Fontes de verdade

| O que | Fonte canônica | Derivados |
|-------|----------------|-----------|
| Tokens | `ia-core-view/src/main/resources/META-INF/resources/themes/core/ia-tokens.css` (valores executáveis) e [spec/tokens.json](spec/tokens.json) (especificação) | [tokens.md](tokens.md) e as visões por categoria |
| Catálogo de componentes | [spec/components.yaml](spec/components.yaml) e [components.md](components.md) | Tabela de decisão em components.md |
| Comportamento dos temas | `themes/core/*.css` e `com.ia.core.view.theme` | [md3.md](md3.md), [temas.md](temas.md) |
| Abas | [tabs.md](tabs.md) e `IaTabSheet`/`TabSheetLevel` | - |
| Responsividade | [responsividade.md](responsividade.md) e `IFormView.ScreenSize` | - |

O Markdown é a documentação explicativa; toda mudança de token ou componente
começa pela spec e pelo CSS, e o texto acompanha.

## Temas

- **Lumo** é o tema padrão (`ia-core.view.theme=lumo`).
- **MD3** é um tema suportado (`ia-core.view.theme=md3`), com paridade das
  variantes semânticas e testes nos dois temas (OQ-VIEW-004; ver [md3.md](md3.md)).
- **Aura** não foi adotado neste ciclo; a decisão continua em aberto
  (OQ-VIEW-001).
- Aparência escura, alto contraste e movimento reduzido seguem as preferências
  do usuário descritas em [temas.md](temas.md).

## Validação

Executado no `ia-core-harness`:

```bash
python3 scripts/validate_tokens.py        # tokens.md <-> ia-tokens.css (inclui o bloco MD3)
python3 scripts/validate_design_spec.py   # spec <-> CSS <-> catálogo <-> código
```

Executado na raiz `ia-core` (diretório pai deste módulo):

```bash
./mvnw -o -pl ia-core-view -Pview-conformance verify   # validadores + ArchUnit
```

## Stack de testes

Os testes da camada view usam **Browserless Testing** (gratuito, ADR-105), com o
gate de acessibilidade WCAG 2.2 AA. TestBench (Pro) não é dependência
obrigatória de nenhum módulo (D-11; ver [components.md](components.md) §4).

## Como usar este diretório

1. Antes de criar ou alterar uma view, leia [components.md](components.md)
   (o que pode ser usado), [tabs.md](tabs.md) (se houver abas) e
   [responsividade.md](responsividade.md).
2. Para estilo, use apenas tokens `--ia-*` de [tokens.md](tokens.md), com o CSS
   em `themes/core/`.
3. Siga o checklist de view em
   [CONTRIBUTING.md](../../CONTRIBUTING.md#checklist-de-view).
4. Ao adicionar um token ou componente, siga
   [spec/README.md](spec/README.md#como-adicionar-um-token) e
   [spec/README.md](spec/README.md#como-adicionar-um-componente).
