# Design: Padronização de View e UI/UX sobre os Componentes Gratuitos do Vaadin

> **Status: READY.** Prontidão validada em 2026-12-23 (`validate_change_readiness.py`,
> exit 0) com blast radius HARD registrado. A Fase 0 de `tasks.md` atualiza os
> artefatos AIUP (`UC-085`, `RN-VIEW-001`, `TC-CDU085`) antes da implementação.
> O contexto abaixo foi verificado no código em 2026-12-23.

## Context

| Componente | Local real | Estado verificado em 2026-12-23 |
|---|---|---|
| Módulos view | `ia-core/ia-core-*-view` | 6 módulos, 469 arquivos Java (201/128/48/45/39/8). |
| Classes base | `ia-core-view/.../components/` | `PageView<T>`, `CollectionPageView<T>`, `FormView<T>`, `ListView<T>`, `MainLayoutView`, `AbstractMenuLayoutView`. |
| Fábricas | `.../components/properties/Has*Creator` | TextField, ComboBox, CheckBox, ColorPicker, DateTime, Password, TextArea, Uploader, TabSheet, DataProvider. **Faltam Button, Notification, Grid column, Badge.** |
| Diálogos | `.../components/dialog/` | `ViewFactory`, `DialogHeaderBar`, ConfirmDialog, ExceptionDialog, FrameDialog, InformationDialog, HelpDialog. |
| Tema | `.../view/theme/` | `ThemeStrategy` (Lumo/MD3), `Md3ThemeManager` (Facade), `ThemeState` (State), `Md3TokenRegistry` (Composite), `Md3SchemeFactory` (Factory), `ThemeAssetLoader`, `DesignSystemApplier`. Ativação por `ia-core.view.theme` (default `lumo`). |
| Tokens CSS | `ia-core-view/src/main/resources/META-INF/resources/themes/core/` | 9 arquivos, 2192 linhas (`md3-tokens` 241, `md3-utilities` 916, `md3-components` 524, `md3-bridge` 142, `component-styles` 191, `responsive` 54, `scroll` 40, `styles` 75, `tab-sheet` 9). |
| Tokens `--ia-*` | `docs/design-system/*.md` | Documentados (33 referências), **ausentes** de CSS e Java. |
| Tokens MD3 em Java | `Md3ThemeStrategy.getTokens()` linhas 64-73 | 6 valores duplicados de `md3-tokens.css` → viola MD3_001. |
| Validadores | `.../view/validation/` | 4 validadores + 4 testes; **nenhum uso** fora do pacote/testes; não ligados ao build. |
| Variantes Lumo | `*/src/main/java` | 11 arquivos com `addThemeVariants`/`LUMO_*`, incluindo `HasMessageNotification` e `ListView`. |
| Estilos inline | 7 classes | `PageView:250`, `SearchRequestView:118-291`, `DialogHeaderBar:47-282`, `ExceptionDialogViewFactory:142-178`, `AbstractMenuLayoutView:154`, `VariableSidebarComponent:76-78`, `InconsistenciaDialog:45,100`. |
| Strings hardcoded | classes base | `PageView:924,933,951-978`; `FormView:258-261`; `ExceptionDialogViewFactory:175,313-319,371-377`. |
| Instanciação crua | `*/src/main/java` | 24 `new Button`, 10 `new ComboBox`, 8 `new TextArea`, 8 `new Button("...")`; só 5 arquivos usam `Has*Creator`. |
| Testes de view | `ia-core-view-test/pom.xml` | Declara `vaadin-testbench-junit5` e `vaadin-testbench` (comerciais) + classes base de teste. |
| CSS direcional | `themes/core/*.css` | 12 propriedades físicas em 4 arquivos (`component-styles` 4, `md3-utilities` 6, `md3-components` 1, `styles` 1); nenhum teste RTL. |
| Stack Vaadin | `ia-core-view/pom.xml` | `vaadin-spring-boot-starter`, `vaadin-card-flow`, `vaadin-dev` opcional, `ckeditor-vaadin`, sem dependências Pro de componentes. Vaadin 25.x. |

**Restrições que moldam o design:**
- ADR-003 (Translator), ADR-008 (MVVM), ADR-056 (CSS), ADR-057 (WCAG 2.2),
  ADR-099 (CollectionPageView), ADR-100 (componentes de view),
  ADR-101 (construção CRUD), ADR-014 (Javadoc).
- `ia-core-view` é biblioteca: o tema `core` e sua ativação dependem do app
  consumidor.
- Vaadin 25 carrega Aura por padrão quando não há `AppShellConfigurator`, mas o
  ia-core fixa Lumo como default (`IaCoreViewThemeProperties.THEME_LUMO`).
- Nenhuma dependência comercial nova é permitida; AGENTS.md exige aprovação
  para novas dependências.

## Goals / Non-Goals

**Goals:**
1. Uma única camada semântica de tokens (`--ia-*`), com uma única fonte de
   verdade em CSS e nenhum valor duplicado em Java.
2. Catálogo explícito dos componentes gratuitos do Vaadin e das alternativas
   gratuitas aos componentes Pro.
3. Criação de componentes sempre via fábrica/`Has*Creator`, com variantes
   agnósticas de tema (Lumo ou MD3).
4. Ausência de estilos inline e de texto literal nas classes de view.
5. Conformidade verificável: validadores corretos rodando no build, regras
   ArchUnit, contraste e gate de acessibilidade.
6. Stack de testes baseada apenas em ferramentas gratuitas.
7. Documentação e rastreabilidade (UC/RN/TC) alinhadas ao código.

**Non-Goals:**
- Redesenho visual completo das telas ou troca do Vaadin por outro framework.
- Criar novos módulos view ou alterar contratos de negócio das views.
- Implementar os componentes Pro ou comprar assinatura Vaadin.
- Substituir o Lumo por Aura neste ciclo (decisão registrada como questão em
  aberto, OQ-VIEW-001).
- Reescrever todas as views concretas de uma vez; o padrão vale para as classes
  base primeiro e é propagado por fase.

## Decisions

### D-01: Uma camada semântica de tokens (`--ia-*`) sobre o tema
**Decisão:** `themes/core/ia-tokens.css` define todos os tokens semânticos
`--ia-*` (cor, tipografia, espaço, shape, elevação, motion) e é importado por
`styles.css`. Em Lumo, cada token referencia `--lumo-*`; com
`data-md3-theme="active"`, referencia `--md-sys-*`/`--md3-*`. A precedência
documentada é: `--ia-*` (semântico) → tokens do tema (`--md-sys-*` ou
`--lumo-*`) → style properties de componente (`--vaadin-*`).
**Rationale:** segue a ordem recomendada pela documentação oficial da Vaadin
(tema → variante → style properties → blocos CSS) e elimina a divergência
documentação ↔ implementação. `--ia-*` é o único nome público estável; o tema
pode mudar por baixo.
**Alternativa rejeitada:** manter quatro famílias paralelas (`--ia-*`,
`--lumo-*`, `--md-sys-*`, `--md3-*`) sem camada semântica - é o estado atual e
produz divergência silenciosa.

### D-02: MD3 tem uma única fonte de verdade em CSS
**Decisão:** `Md3TokenRegistry` lê os tokens de `md3-tokens.css`; os mapas de
`Md3ThemeStrategy.getTokens()` e `Md3SchemeFactory` não repetem valores de
paleta.
**Rationale:** MD3_001 é regra ERRO aceita; valores duplicados já divergem
potencialmente.
**Alternativa rejeitada:** gerar o CSS a partir do Java - inverteria a fonte e
quebraria o carregamento dinâmico de stylesheets.

### D-03: Catálogo restrito ao tier gratuito
**Decisão:** `docs/design-system/components.md` lista cada componente gratuito
aprovado, seu uso, a fábrica preferida e notas de acessibilidade. Componentes
Pro não podem ser adicionados; para cada um há uma alternativa gratuita
documentada (Charts → relatório Jasper/`ReportUtils`; CRUD → `PageView` +
`FormView` + `ListView`; Grid Pro → edição via diálogo `FormEditorView`;
Dashboard → `FlexLayout`/CSS Grid; Map → add-on gratuito ou imagem estática;
Rich Text Editor → `ckeditor-vaadin`/`RichTextArea`; Spreadsheet → download de
arquivo; PDF Viewer → `FrameDialogViewFactory`).
**Rationale:** a assinatura Pro é opcional e o projeto já usa alternativas
gratuitas; sem catálogo, componentes Pro entram por acidente.
**Alternativa rejeitada:** permitir Pro "se já estiver no classpath" - criaria
dependência comercial invisível.

### D-04: Fábricas obrigatórias; instanciação crua só no pacote de fábricas
**Decisão:** views concretas não instanciam componentes Vaadin diretamente;
usam `Has*Creator` ou uma fábrica. O pacote de fábricas/criadores é o único
autorizado a dar `new` em componentes.
**Rationale:** garante label, help, largura, variante e acessibilidade em um
único ponto; hoje 5 arquivos usam criadores contra dezenas de instanciações cruas.
**Alternativa rejeitada:** confiar em revisão manual - já falhou em escala.

### D-05: Variantes agnósticas de tema
**Decisão:** classes base compartilhadas não referenciam `LUMO_*`. Uma
abstração (`ViewVariant`/`HasViewVariants`) mapeia a variante semântica
(erro, sucesso, aviso, primária, contraste) para a variante do tema ativo
(Lumo ou MD3) e aplica a classe CSS correspondente.
**Rationale:** com MD3 ativo, `NotificationVariant.LUMO_*` e
`GridVariant.LUMO_*` não têm equivalente; o resultado é inconsistência visual.
**Alternativa rejeitada:** aplicar sempre Lumo - é o estado atual.

### D-06: CSS-first; nenhum `getStyle().set`
**Decisão:** estilos vivem em `themes/core/*.css` como classes; o Java só adiciona/remove classes (ADR-056).
**Rationale:** os 7 arquivos com estilo inline usam px mágicos e não participam do tema/MD3; classes CSS são testáveis e sobrescrevíveis pelo consumidor.
**Alternativa rejeitada:** manter inline "só em casos simples" - a exceção virou regra.

### D-07: i18n por construção
**Decisão:** nenhum texto de UI literal em Java de view; toda string passa pelo Translator (ADR-003), incluindo fallbacks de ajuda, descrições de ação e nomes de tipo de exceção no diálogo de erro.
**Rationale:** VIW_004 é regra ERRO; hoje há textos fixos justamente nas classes herdadas por todas as views.
**Alternativa rejeitada:** tolerar literais em classes abstratas - propaga o erro para todos os consumidores.

### D-08: Anatomia e tamanhos padrão
**Decisão:** página = toolbar + filtro + lista + editor; formulário = `FormLayout` com `ResponsiveStep`; diálogo = `DialogHeaderBar` + conteúdo + rodapé de ações. Tamanhos (editor 800x600, diálogos 700/980 px, 75vh) viram tokens de tamanho com defaults responsivos (`min(800px, 90vw)`).
**Rationale:** NN/g heurística 4 (consistência) e VIW_003 (mobile-first); hoje os tamanhos são literais espalhados.

### D-09: Validadores estruturais e gate de build
**Decisão:** corrigir os validadores (aria-live somente em live regions, role somente em componentes interativos, ignorar comentários/constantes, deduplicar, reportar linha) e executá-los em um profile Maven `view-conformance` e no CI, falhando em ERROR. Complementar com ArchUnit para regras estruturais.
**Rationale:** os validadores atuais são código morto e heurístico; sem gate, a regra não se sustenta (CodeA11y: ~96% das páginas têm violações de acessibilidade).
**Alternativa rejeitada:** manter validação só de acessibilidade estática em teste unitário - não cobre i18n, fábricas nem variantes.

### D-10: Gate de acessibilidade automatizado com ferramenta gratuita
**Decisão:** testes Browserless executam checagem de acessibilidade (axe-core ou o checker de acessibilidade da Vaadin) em views representativas; violações WCAG 2.2 AA bloqueiam.
**Rationale:** ADR-057 define AA como alvo; a documentação oficial da Vaadin declara que os componentes visam WCAG 2.1 AA mas que o uso feito pelo app também determina conformidade.

### D-11: Stack de testes gratuita
**Decisão:** `ia-core-view-test` deixa de depender de TestBench (Pro) e usa Browserless Testing (gratuito) + Playwright quando E2E real for necessário. A remoção exige aprovação explícita do usuário.
**Rationale:** o núcleo gratuito inclui Browserless Testing; TestBench é o único artefato comercial do projeto fora dos componentes. `ia-core-view/src/test` já usa `VaadinTestRunner` e testes browserless.

### D-12: Lumo permanece default; Aura vira questão em aberto
**Decisão:** manter `ia-core.view.theme=lumo` neste ciclo e registrar OQ-VIEW-001 para decidir sobre Aura (default do Vaadin 25) depois que a camada semântica estiver estável.
**Rationale:** trocar o tema base junto com a padronização ampliaria o risco sem evidência de ganho; a camada `--ia-*` torna a troca futura barata.

### D-13: Especificação de design legível por máquina, com linter
**Decisão:** manter `docs/design-system/` como fonte legível por humanos e adicionar uma representação legível por máquina: tokens em JSON no formato W3C DTCG e catálogo de componentes com metadados (fábrica, categoria, acessibilidade). Um linter no build verifica que todo token do JSON existe no CSS e vice-versa, que todo componente do catálogo tem fábrica ou justificativa e que nenhuma view usa componente fora do catálogo.
**Rationale:** DesignSpecs (2611.17713), OGen (2612.34248) e Affora (2609.19125) mostram que especificações estruturadas são consumíveis por humanos, agentes e validação automática; hoje a documentação é apenas prosa.
**Alternativa rejeitada:** manter somente Markdown - impossível validar automaticamente e sujeito a drift.

### D-14: Direcionalidade com propriedades lógicas
**Decisão:** o CSS do tema e os estilos gerados usam propriedades lógicas (`margin-inline-*`, `padding-inline-*`, `border-inline-*`, `text-align: start/end`, `inset-inline-*`). O lint proíbe propriedades físicas direcionais e um teste browserless valida a renderização com `dir="rtl"`.
**Rationale:** Yadav (2610.32934) mostra que CSS físico gera defeitos RTL que axe-core, Playwright e Stylelint não localizam; há 12 ocorrências físicas no tema atual.
**Alternativa rejeitada:** apenas documentar a diretriz - o RTL continua quebrado e invisível aos testes atuais.

### D-15: Detecção de drift do design system implementado
**Decisão:** um script de relatório compara catálogo/tokens documentados com o uso real no código (componentes instanciados, tokens referenciados e classes CSS) e publica o drift por módulo. Componente proibido usado ou token órfão falham o build; divergências menores viram relatório.
**Rationale:** DesignEvo (2611.32020) mostra que documentação e biblioteca não descrevem o que está implementado; F-01 e F-17 são exatamente esse drift.
**Alternativa rejeitada:** auditoria manual trimestral - já mostrou que não captura as divergências.

### D-16: Hierarquia de abas - profundidade máxima 2 e um eixo por nível
**Decisão:** uma jornada de UI pode ter no máximo **dois níveis de abas de conteúdo**: nível 1 = navegação do contêiner principal (rota/página ou diálogo principal); nível 2 = seções de detalhe dentro do contêiner. Um terceiro nível é proibido e deve ser substituído por Accordion/Details, seções com título, master-detail ou sub-rota. O `TabSheet` usado como toolbar de ações não conta como nível de conteúdo, mas deve ser visualmente distinto (variante de toolbar), único por página e nunca conter conteúdo de formulário. Ordem canônica: visão geral/identificação primeiro, coleções em ordem alfabética, subformulários por último; no máximo 7 abas por nível; conteúdo crítico sempre na primeira aba; alta frequência primeiro e selecionada por padrão; preservar seleção e fazer lazy-load; rótulos de 1-2 palavras via Translator, sem caixa alta e com ícone apenas junto de texto.
**Rationale:** NN/g (Tabs, Used Right) documenta que abas funcionam para poucos agrupamentos claros, que conteúdo em abas não padrão deve ser suplementar, que listas de abas empilhadas destroem a memória espacial e que abas não servem para comparar dados entre painéis; a literatura de divulgação progressiva sugere que um nível costuma bastar e que aprofundar demais piora a acurácia (arXiv:2607.17598). Hoje `RoleFormView` (FormView com `TabSheet`) embute `RolePrivilegePageView` (PageView com toolbar em `TabSheet`) e `ConfigurationPageView` embute um FormView em cada aba, sem controle de profundidade em `HasTabSheetCreator`.
**Alternativa rejeitada:** permitir N níveis "enquanto o Vaadin suportar" - o custo é o usuário se perder na hierarquia e a barra de abas virar carrossel.

### D-17: Responsividade com breakpoints canônicos e defaults progressivos
**Decisão:** os breakpoints canônicos são os do Lumo/Vaadin: XS < 640, S 640, M 768, L 1024, XL 1440 px, expostos em uma única fonte (`ScreenSize` em `IFormView` + documentação). `FormLayout` usa escala progressiva 1/2/4/6/6 colunas; `MapFormView` e `ConfigurationPageView` não podem forçar uma única etapa XSM. Larguras de diálogo, editor e painéis usam tamanho fluido com limite de viewport (`clamp()`/`min()`/`max()`), nunca px fixo que cause overflow em 320px. Componentes embutidos usam container queries quando disponíveis; a matriz de teste é 320/360/640/768/1024/1440 px + 200% zoom + RTL, com alvo de toque mínimo de 24px (WCAG 2.2).
**Rationale:** a documentação oficial da Vaadin recomenda desenhar para tamanhos fluidos e mobile-first, e os breakpoints do Lumo são 640/768/1024/1440; hoje `ScreenSize` usa 480/640/720/1080, `FormView` salta de 1 para 6 colunas em 640px e map/config ficam em 1 coluna sempre. Wiener et al. (arXiv:1511.01223) mostram que media queries globais não bastam para componentes modulares, e WCAG 2.2 exige reflow em 320px e zoom 200%.
**Alternativa rejeitada:** manter breakpoints próprios (480/720/1080) - cria duas linguagens concorrentes e desalinha do Lumo.

## Risks / Trade-offs

- **Classes base são herdadas por ~469 arquivos** → mudanças podem quebrar views concretas; mitigação: fases com dependências explícitas, testes de regressão e gate de build antes de propagar.
- **Fábricas obrigatórias geram atrito** → mitigação: criar os criadores faltantes primeiro (T-021) e migrar views concretas por último (T-023).
- **Variantes MD3 incompletas** → mitigação: mapear apenas variantes que existem nos dois temas e documentar fallback.
- **Migração de TestBench pode reduzir cobertura E2E** → mitigação: mapear cada teste TestBench para Browserless/Playwright antes de remover (T-044) e exigir aprovação.
- **Validadores heurísticos podem bloquear código correto** → mitigação: corrigir e testar os validadores (T-040) antes de ligá-los ao build (T-041).
- **Escopo amplo** → mitigação: cada task é atômica, com dependência explícita e verificação própria.

## Migration Plan

1. Fase 0 (baseline): inventário + atualização de UC/RN/TC + blast radius.
2. Fase 1 (tokens): camada semântica e fonte única MD3; sem remoção de tokens antigos.
3. Fase 2 (catálogo e fábricas): adição de criadores; views existentes continuam compilando.
4. Fase 3 (classes base): remoção de inline/LUMO_*/literais; cobertura `DesignSystemApplier`.
5. Fase 4 (enforcement): validadores no build e ArchUnit; primeiro em `ia-core-view`, depois nos demais módulos.
6. Fase 5 (documentação e encerramento): relatório, sincronização e arquivamento com aprovação.
7. **Rollback:** cada fase é aditiva ou reversível; a remoção de TestBench é a única irreversível e só ocorre após mapeamento dos testes.

## Open Questions

Decididas pelo usuário em 2026-12-23:

- **OQ-VIEW-001** (Aura vs Lumo): **manter Lumo como default neste ciclo.** Aura
  continua avaliável depois que a camada `--ia-*` estabilizar.
- **OQ-VIEW-002** (licença TestBench): **não há licença válida.** A migração
  T-044 para Browserless Testing é obrigatória.
- **OQ-VIEW-003** (quebra de compatibilidade das fábricas): **aceita a quebra,
  assumindo versão major** (ADR-037). É necessário guia de migração (T-029).
- **OQ-VIEW-004** (status do MD3): **promover MD3 a tema suportado**, com
  paridade das variantes semânticas e testes em ambos os temas (amplia T-022).

Pendentes:

- **OQ-VIEW-005** (formato da design spec): **respondida em 2026-12-23** -
  JSON no formato W3C DTCG para tokens + catálogo de componentes em YAML como
  fontes canônicas legíveis por máquina; o Markdown permanece como
  documentação derivada (T-025).
- **OQ-VIEW-006** (frequência do drift): **respondida em 2026-12-23** - roda no
  build de cada módulo view (T-045).
- **OQ-VIEW-007** (Grid em tela pequena): **respondida em 2026-12-23** - modo
  Card abaixo de 640px, usando a dependência `vaadin-card-flow` já presente
  (T-036).
- **OQ-VIEW-008** (largura do editor): **respondida em 2026-12-23** - por
  container query, alinhada a B-05 (T-036).

## Capabilities

### New Capabilities
- `view-ui-standardization` - contrato de tokens, catálogo gratuito, fábricas, variantes, i18n, gate de conformidade e acessibilidade.

### Modified Capabilities
- `md3-design-tokens` - fonte única em CSS e integração à camada semântica `--ia-*`.

## Referências

- Revisão completa: [literature-review.md](literature-review.md)
- Componentes gratuitos do Vaadin: [references/vaadin-free-components.md](references/vaadin-free-components.md)
- Standards e pesquisa acadêmica: [references/ui-ux-standards-and-research.md](references/ui-ux-standards-and-research.md)
- Evidências arXiv complementares (2026-12-23): DesignEvo (2611.32020), OGen (2612.34248), DesignSpecs (2611.17713), Design-System-Aware Development (2607.13156), Portal UX Agent (2511.00843), Affora (2609.19125), WCAG migration (2312.02992), BiDi verification (2610.32934), heuristic vs LLM ratings (2609.05423), Norwegian accessibility (2608.12552), GPT-4 mockup feedback (2403.13139).
- ADR-056, ADR-057, ADR-099, ADR-100, ADR-101 em `docs/architecture/decisions/`
- `docs/design-system/`, `docs/ui/`, `docs/use_cases/UC-085-melhorias-visuais.md`,
  `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md`,
  `docs/test_cases/TC-CDU085-melhorias-visuais.md`
