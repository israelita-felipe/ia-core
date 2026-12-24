# Proposal: Padronização de View e UI/UX sobre os Componentes Gratuitos do Vaadin

## Why

### Estado atual (verificado em 2026-12-23)

A camada view do ia-core tem **469 arquivos Java** em seis módulos
(`ia-core-view` 201, `ia-core-security-view` 128, `ia-core-llm-view` 48,
`ia-core-communication-view` 45, `ia-core-quartz-view` 39,
`ia-core-flyway-view` 8) e já possui três camadas de orientação documentadas:
ADR-056 (customização CSS de componentes Vaadin), ADR-057 (WCAG 2.2 AA),
ADR-099 (coleções em formulários), ADR-100 (padronização de componentes de
view) e ADR-101 (construção de views CRUD).

O problema é que a padronização ainda **não é uniforme nem verificável**:

| # | Problema | Evidência |
|---|---|---|
| 1 | **Tokens documentados sem implementação** | `--ia-*` aparece 33 vezes em `docs/design-system/` e nenhuma em CSS/Java |
| 2 | **Fonte de verdade duplicada** | `Md3ThemeStrategy.getTokens()` (linhas 64-73) repete valores de `md3-tokens.css` (linhas 12-55), violando MD3_001 |
| 3 | **Validação morta** | Os 4 `View*Validator` existem e têm testes, mas não são chamados por build, CI ou código de produção; o de acessibilidade ainda exige `aria-live`/`role` de todo componente |
| 4 | **Estilos e variantes fora do padrão** | 7 classes com `getStyle().set(...)`; 11 arquivos com `LUMO_*`, inclusive `HasMessageNotification` e `ListView` |
| 5 | **Texto literal e componentes crus** | Português fixo em `PageView` (924, 933, 951-978), `FormView` (258-261) e `ExceptionDialogViewFactory` (175, 313-319, 371-377); 24 `new Button`, 10 `new ComboBox`, 8 `new Button("...")` e só 5 arquivos usando `Has*Creator` |
| 6 | **Hierarquia de abas sem limite** | `RoleFormView` (FormView com `TabSheet`) embute `RolePrivilegePageView` (PageView com toolbar em abas); `ConfigurationPageView` embute um FormView em cada aba; `HasTabSheetCreator` não controla profundidade |
| 7 | **Responsividade com dois vocabulários** | `ScreenSize` usa 480/640/720/1080 px, o Lumo usa 640/768/1024/1440; `FormView` salta de 1 para 6 colunas em 640px; `MapFormView`/`ConfigurationPageView` ficam em 1 coluna sempre; diálogo de ajuda 980px/75vh e editor 800x600 fixos |
| 8 | **Stack de teste comercial** | `ia-core-view-test` e `ia-core-view` declaram `vaadin-testbench` (Pro), embora o Browserless Testing seja gratuito |
| 9 | **Sem catálogo nem gate estrutural** | Não há lista dos componentes gratuitos aprovados, alternativa para os Pro, nem ArchUnit para ADR-100/101 |

### O que a pesquisa mostra

- Design systems são **sociotécnicos**: o valor está tanto nos componentes quanto
  nas regras, a criação é bottom-up e o maior desafio é evoluir o sistema junto
  com os produtos (Lamine & Cheng, arXiv:2205.10713). Documentação e biblioteca
  **não capturam** o design system implementado - o drift é a norma
  (DesignEvo, arXiv:2611.32020).
- O retorno é mensurável: em empresa brasileira, desenvolvimento com IA
  *ciente do design system* reduziu o tempo de entrega em **46,7%-69,4%**,
  aumentou a completude e reduziu a variabilidade (arXiv:2607.13156).
- Abas funcionam para **poucos agrupamentos claros e de importância desigual**;
  listas de abas empilhadas destroem a memória espacial; conteúdo não padrão deve
  ser suplementar (NN/g, *Tabs, Used Right*). Divulgação progressiva profunda
  demais piora a acurácia (arXiv:2607.17598).
- Responsividade deve ser **mobile-first e fluida**, nunca desenhada para uma
  resolução específica (Vaadin, *Responsiveness*). Media queries globais não
  bastam para componentes modulares - container queries resolvem o contexto local
  (arXiv:1511.01223). WCAG 2.2 exige reflow em 320px, zoom 200% e alvo de toque de
  24px.
- Acessibilidade automatizada é **necessária e insuficiente**: conformidade de
  checklist não equivale a acessibilidade vivida (arXiv:2608.12552; Vaadin).

### Oportunidade

Uma única camada de padronização, verificável e documentada, que:
1. elimina divergências silenciosas entre documentação e código;
2. reduz o custo de criar e manter views nos seis módulos;
3. preserva o uso comercial gratuito do Vaadin;
4. deixa o caminho pronto para fluxos OAuth2/SSO e para agentes que consomem a UI.

A revisão completa está em [literature-review.md](literature-review.md).

## What Changes

### 1. Tokens e tema
- `themes/core/ia-tokens.css`: camada semântica `--ia-*` (cor, tipografia,
  espaço, shape, elevação, motion), referenciando `--lumo-*` no modo Lumo e
  `--md-sys-*`/`--md3-*` quando `data-md3-theme="active"`.
- `Md3TokenRegistry` lê os tokens de `md3-tokens.css`; `Md3ThemeStrategy` e
  `Md3SchemeFactory` deixam de repetir valores de paleta.
- Design spec legível por máquina (tokens JSON no formato W3C DTCG + catálogo
  de componentes), validada por linter no build.
- Validação de contraste de todos os pares semânticos nos temas claro/escuro e
  Lumo/MD3.

### 2. Catálogo e fábricas de componentes
- `docs/design-system/components.md`: catálogo dos componentes gratuitos
  aprovados (categoria, uso, fábrica, acessibilidade) e alternativa gratuita
  para cada componente Pro.
- Criadores faltantes: Button, DatePicker, NumberField, Grid column,
  Notification (agnóstica) e Badge.
- Abstração de variantes agnósticas (`ViewVariant`/`HasViewVariants`).
- Views concretas migradas para as fábricas.

### 3. Hierarquia de abas
- Diretriz `docs/design-system/tabs.md` (A-01 a A-12): profundidade máxima de
  **2 níveis de conteúdo**, um eixo por nível, toolbar fora da contagem,
  5-7 abas por nível, conteúdo crítico sempre visível, sem aninhar `TabSheet`.
- Suporte na base (`TabSheetLevel`, contador por árvore, variante de toolbar,
  lazy-load e preservação de seleção).
- Refatoração dos 5 formulários com abas e de `ConfigurationPageView`.

### 4. Responsividade
- Breakpoints canônicos do Lumo (640/768/1024/1440) como fonte única.
- `FormLayout` progressivo 1/2/4/6/6; remoção dos overrides que fixam 1 coluna.
- Tamanhos fluidos (`clamp()`/`min()`) no editor, diálogos e painéis; Grid com
  `minmax`; matriz de teste 320/360/640/768/1024/1440 + 200% zoom + RTL.

### 5. Classes base e consistência visual
- Estilos inline movidos para classes CSS em `themes/core/`.
- `LUMO_*` substituído por variantes agnósticas.
- Textos literais internacionalizados via Translator (ADR-003).
- Tamanhos mágicos centralizados em tokens.
- `DesignSystemApplier` aplicado a todas as classes base.
- Propriedades direcionais lógicas (`margin-inline-*` etc.) e teste RTL.

### 6. Enforcement e testes
- Validadores corrigidos (sem falsos positivos conhecidos) e ligados ao build
  Maven/CI, falhando em ERROR.
- Regras ArchUnit: estender a base, não instanciar componente cru fora das
  fábricas, não usar `getStyle().set`, não usar `LUMO_*` em classes
  compartilhadas.
- Gate de acessibilidade com Browserless Testing + axe-core.
- Relatório de drift entre catálogo/tokens e uso real.
- Migração de `ia-core-view-test` de TestBench (Pro) para Browserless Testing
  (gratuito), com aprovação explícita.

### 7. Documentação e rastreabilidade
- `docs/design-system/` (README, md3, components, tabs, responsividade),
  `docs/ui/`, `UC-085`, `RN-VIEW-001`, `TC-CDU085` e ADR consolidado.

## Scope

**Dentro do escopo:** `ia-core-view`, `ia-core-view-test` e, por herança das
classes base, `ia-core-security-view`, `ia-core-llm-view`,
`ia-core-quartz-view`, `ia-core-flyway-view` e `ia-core-communication-view`.

**Fora do escopo:** redesenho completo das telas, troca do Vaadin, criação de
novos módulos view, contratos de negócio das views, compra de assinatura Pro e
decisão sobre Aura (registrada como OQ-VIEW-001).

## Capabilities

### New Capabilities
- `view-ui-standardization` - contrato único de tokens, catálogo de componentes
  gratuitos, fábricas, variantes agnósticas, i18n, hierarquia de abas,
  responsividade, design spec e gates de conformidade/acessibilidade.

### Modified Capabilities
- `md3-design-tokens` - MD3 com fonte única em CSS e integração à camada
  semântica `--ia-*`.

## Impact

- **Módulos**: os 7 módulos view (6 de produção + `ia-core-view-test`).
- **Banco de dados**: nenhuma alteração.
- **Dependências**: nenhuma nova obrigatória; ArchUnit e axe-core são
  dependências de teste que exigem aprovação (AGENTS.md). TestBench é removido se
  aprovado.
- **Compatibilidade**: Lumo continua default; as fábricas obrigatórias podem
  expor divergências em views concretas, tratadas por fase.
- **Risco**: médio-alto - as classes base são herdadas por todas as views;
  mitigado por gates, matriz de testes e fases com dependências explícitas.

## Rollout (fases da change)

| Fase | Entrega | Gate |
|---|---|---|
| 0 | Inventário, AIUP, ADR e blast radius | Baseline aprovado |
| 1 | Tokens semânticos, MD3 com fonte única, breakpoints | Contraste e tokens verdes |
| 2 | Catálogo, fábricas, diretrizes de abas e responsividade | Catálogo e diretrizes aprovados |
| 3 | Classes base: abas, responsividade, estilos, i18n | Base sem antigos padrões |
| 4 | Build gates, ArchUnit, acessibilidade, drift, TestBench | Build falha em violação |
| 5 | Documentação, build completo e arquivamento | Readiness + aprovação |

## Aprovações necessárias

1. Migração de TestBench (Pro) para Browserless Testing - T-044 (decisão de
   migrar já tomada; resta o aval explícito da remoção após mapear os testes).
2. Dependências de teste ArchUnit e axe-core - T-042, T-043.
3. ✅ Divergência de breakpoints com ADR-056 (480/720/1080 → 640/768/1024/1440) -
   aprovada pelo usuário em 2026-12-23 (T-015).
4. ✅ Decisão sobre Aura como default - mantido Lumo neste ciclo (OQ-VIEW-001).
5. Arquivo final da change - T-053.

Formato da design spec (OQ-VIEW-005): decidido em 2026-12-23 - JSON DTCG +
catálogo YAML (T-025).

## Referências

- [literature-review.md](literature-review.md)
- [design.md](design.md) (decisões D-01 a D-17)
- [specs/view-ui-standardization/spec.md](specs/view-ui-standardization/spec.md)
- [tasks.md](tasks.md) (38 tarefas atômicas com dependências)
- [references/vaadin-free-components.md](references/vaadin-free-components.md)
- [references/ui-ux-standards-and-research.md](references/ui-ux-standards-and-research.md)
