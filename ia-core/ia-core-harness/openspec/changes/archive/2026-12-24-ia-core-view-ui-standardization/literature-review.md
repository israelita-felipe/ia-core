# Revisão de Literatura: Padronização de View e UI/UX para o Framework ia-core

**Data:** 2026-12-23  
**Projeto:** ia-core (camada view)  
**Objetivo:** fundamentar a padronização da camada view do ia-core sobre os
componentes gratuitos do Vaadin, articulando evidência acadêmica, standards
(WCAG, DTCG, ISO), documentação oficial da Vaadin e o estado atual do código.

---

## 1. Método

Fontes consultadas em 2026-12-23:

- Busca web de literatura acadêmica (1988-2026), com foco em 2022-2026, sobre
  design systems, padrões HCI corporativos, consistência de interface,
  acessibilidade e avaliação de UI;
- Standards e especificações: WCAG 2.2 (W3C), WAI-ARIA Authoring Practices,
  Design Tokens Format Module 2025.10 (W3C DTCG), Material Design 3,
  ISO 9241-210;
- Documentação oficial da Vaadin (versão 25): lista de componentes, licenças,
  temas (Aura/Lumo), style properties, acessibilidade e pricing;
- Código-fonte do ia-core: 6 módulos view, classes base, tema, validadores e
  ADRs relacionados.

Não é uma revisão sistemática com critérios formais de inclusão/exclusão; é uma
revisão dirigida por problema (problem-driven), suficiente para fundamentar
decisões de arquitetura de UI no projeto.

---

## 2. Fundamentos: consistência como princípio de usabilidade

Consistência é um dos princípios mais antigos e mais citados de IHC.

- **Nielsen (1994), heurística 4 - "Consistency and standards"**: usuários não
  devem se perguntar se palavras, situações ou ações diferentes significam a
  mesma coisa. A consistência interna (dentro do produto) e a externa
  (convenções da indústria) reduzem carga cognitiva. A heurística foi derivada
  de análise fatorial de 249 problemas de usabilidade e permanece estável desde
  então ([NN/g](https://www.nngroup.com/articles/ten-usability-heuristics/)).
- **Nielsen & Molich (1990)** introduziram a avaliação heurística como método
  barato de inspeção de interfaces (CHI '90, DOI
  [10.1145/97243.97281](https://doi.org/10.1145/97243.97281)).
- **Grudin (1989), "Coordinating user interfaces for consistency"** (DOI
  [10.1145/67900.67910](https://doi.org/10.1145/67900.67910)) sistematizou os
  métodos de coordenação: padrão centralizado, aplicações exemplares,
  evangelização, código compartilhado e consistência baseada em estilo. O
  artigo também registra os **perigos** da consistência: burocracia, atraso do
  primeiro produto, "consistência tola" (uniformidade onde a diferença é
  melhor) e erosão quando o padrão não evolui. A lição para o ia-core é que o
  padrão precisa de um processo de emenda, não apenas de um documento.
- **"Managing the use of style guides in an organisational setting"** (1999,
  Interacting with Computers, DOI
  [10.1016/S0953-5438(98)00069-1](https://doi.org/10.1016/S0953-5438(98)00069-1))
  mostra que style guides entregam benefício tangível de consistência, mas o
  **processo de gestão** do guia é a parte subdefinida: sem gestão, o guia
  envelhece e deixa de ser seguido.

Implicação para o ia-core: documentar a regra não basta. É preciso um
**mecanismo de execução** (build, testes, validadores) e um **ciclo de
atualização** dos artefatos.

---

## 3. Design systems como infraestrutura sociotécnica

- **Lamine & Cheng (2022), "Understanding and supporting the design systems
  practice"** ([arXiv:2205.10713](https://arxiv.org/abs/2205.10713)): estudo
  com líderes de design systems mostra que o valor está tanto nos componentes
  reutilizáveis quanto nas **diretrizes e regras** incorporadas; que a criação é
  **bottom-up** (componentes sobem dos produtos para o sistema); e que o
  desafio maior é **balancear padronização e customização** e evoluir o sistema
  junto com os produtos.
- **"Design Systems for Scalable Digital Applications"** (2022, JMCA, DOI
  [10.47363/jmca/2022(1)e131](https://doi.org/10.47363/jmca/2022(1)e131)):
  design systems otimizam processo, evitam repetição e mantêm similaridade de UX
  entre aplicações.
- **Frost, Atomic Design (2016)** e **Kholmatova, Design Systems (2017)**
  consolidaram a composição em níveis (átomos, moléculas, organismos, templates,
  páginas) e a noção de **linguagem compartilhada** entre design e engenharia.

Implicação: o ia-core já tem os "átomos" (componentes Vaadin e `Has*Creator`) e
alguns "organismos" (`PageView`, `FormView`, `ListView`), mas falta a
**camada de linguagem** que amarra tudo: o catálogo, os tokens semânticos e as
regras verificáveis.

---

## 4. Padrões HCI corporativos em três camadas

- **"Maximizing the Value of Enterprise Human-Computer Interaction Standards"**
  ([arXiv:2105.05375](https://arxiv.org/abs/2105.05375)) descreve a prática de
  padrões HCI em três níveis: internacional (ISO/ANSI-HFES), corporativo
  (empresa) e de produto. Para o nível corporativo, propõe dois grupos de
  padrão:
  - **Design standards**: UI design standards, biblioteca de recursos visuais,
    biblioteca de padrões conceituais e **biblioteca de componentes em código**;
  - **Methodology standards**: processo UCD, UX quality standards, modelo de
    maturidade e padrões holísticos de UX (performance, fluxo, redação, i18n,
    ajuda).
- **"Enhancing Usability Through Cross-Enterprise Design Standards: The Luxce
  Model"** (2023, DOI
  [10.1177/21695067231192570](https://doi.org/10.1177/21695067231192570))
  relata o desafio de manter padrões em portfólio grande com equipes e
  contratantes distintos, e defende governança viva dos padrões.

Implicação: o ia-core precisa dos quatro artefatos de design do nível
corporativo - UI standards, recursos visuais, padrões conceituais e biblioteca
de componentes em código - e de pelo menos dois metodológicos - processo de
validação e métricas de qualidade de UX. Hoje tem ADRs (standards), tokens
(recurso visual parcial), classes base (componentes) e validadores (métricas
potenciais), mas faltam o catálogo, a ligação entre eles e o processo.

---

## 5. Tokens de design como contrato

O **Design Tokens Format Module 2025.10** do W3C Design Tokens Community Group
([tr.designtokens.org/format](https://tr.designtokens.org/format/)) define
token como par nome/valor tipado, com grupos, aliases e tipos compostos
(cor, dimensão, tipografia, sombra, borda, transição etc.). O objetivo é
interoperabilidade entre ferramentas de design, tradução e documentação.

Implicação: tokens são **contrato**, não decoração. Um token documentado que
não existe no CSS (ou vice-versa) é uma quebra de contrato. O ia-core tem hoje
quatro famílias (`--ia-*`, `--lumo-*`, `--md-sys-*`, `--md3-*`) sem uma camada
semântica única - o oposto do que o formato propõe.

---

## 6. Acessibilidade: de checklist a requisito de engenharia

- **WCAG 2.2** ([W3C Recommendation](https://www.w3.org/TR/WCAG22/)) organiza os
  critérios em POUR (percebível, operável, compreensível, robusto) e define o
  nível AA como o alvo legal mais comum.
- **WAI-ARIA Authoring Practices** ([APG](https://www.w3.org/WAI/ARIA/apg/))
  fornece padrões de teclado, foco e papéis para componentes interativos.
- **Vaadin (documentação oficial de acessibilidade)**: os componentes visam
  WCAG 2.1 AA, são testados com NVDA+Chrome/Firefox, JAWS+Chrome/Firefox,
  VoiceOver+Safari (macOS/iOS), e auditados anualmente por agência externa
  (TetraLogical). A própria Vaadin ressalva que **componentes acessíveis não
  garantem aplicação acessível**: o uso (layouts, contraste, teclado, estilos)
  também precisa ser acessível.
- **CodeA11y** ([arXiv:2502.10884](https://arxiv.org/abs/2502.10884)): assistentes
  de IA geram código com violações de acessibilidade por padrão; validação
  automatizada e supervisão são necessárias.
- **Comfort Mode** ([arXiv:2506.10324](https://arxiv.org/abs/2506.10324)):
  acessibilidade além da conformidade, com personalização (contraste,
  tipografia, movimento) mantendo a identidade visual.
- **ELEMENTS** ([arXiv:2311.16601](https://arxiv.org/abs/2311.16601)): web
  components exigem acessibilidade intrínseca - semântica, teclado, ARIA.

Implicação: o gate de acessibilidade do ia-core deve testar o **uso dos
componentes nas views**, não apenas os componentes Vaadin; e deve ser
executável no build.

---

## 7. Avaliação multi-dimensional de UI

**DesignBench** ([arXiv:2506.06251](https://arxiv.org/abs/2506.06251)) mostra que
avaliação de UI precisa cobrir geração, edição, reparo, fidelidade visual,
acessibilidade e performance. **DesignRepair**
([arXiv:2411.01606](https://arxiv.org/abs/2411.01606)) demonstra que diretrizes
de design codificadas funcionam como base de conhecimento para reparo de
interfaces.

Implicação: um único validador (por exemplo, contraste) não representa
"qualidade de UI". O ia-core deve combinar validadores estáticos (estrutura,
i18n, tokens, fábricas), testes browserless (comportamento e acessibilidade) e
revisão humana de fidelidade visual.

---

## 8. Documentação oficial da Vaadin: o que é gratuito

Pesquisa nas páginas oficiais ([components](https://vaadin.com/docs/latest/components),
[styling components](https://vaadin.com/docs/latest/styling/styling-components),
[themes](https://vaadin.com/docs/latest/styling/themes),
[Lumo](https://vaadin.com/docs/latest/styling/themes/lumo),
[accessibility](https://vaadin.com/accessibility), [pricing](https://vaadin.com/pricing)):

| Item | Gratuito? | Evidência |
|---|---|---|
| Framework Vaadin (Flow) | Sim, Apache 2.0 | Pricing: "Open source (Apache 2.0), free for commercial use" |
| 50+ componentes core | Sim, Apache 2.0 | `vaadin/web-components` lista core vs Pro; pricing confirma |
| Temas Aura e Lumo | Sim | Docs de temas: ambos embutidos |
| Figma libraries | Sim | Pricing (Free) e página de componentes |
| Browserless Testing | Sim | Pricing (Free) |
| Copilot | Sim | Pricing (Free) |
| Components Pro (Charts, CRUD, Grid Pro, Dashboard, Map, Rich Text Editor, Spreadsheet, Board, PDF Viewer) | Não | `vaadin/web-components` "Pro Components"; pricing |
| TestBench | Não | Pricing (Pro) |

O default do Vaadin 25 é **Aura** quando não há `AppShellConfigurator`
explícito; **Lumo** continua suportado e é o default do ia-core. A ordem
recomendada de customização é: tema → variante → style properties
(`--vaadin-*` de componente, `--aura-*`/`--lumo-*` de tema) → blocos CSS com
`::part()`.

O catálogo detalhado está em
[references/vaadin-free-components.md](references/vaadin-free-components.md).

---

## 9. Evidências arXiv complementares (busca por termos em 2026-12-23)

Segunda rodada de busca na API oficial do arXiv (`export.arxiv.org/api/query`,
`sortBy=relevance`), usando os termos que emergiram da primeira revisão.

**Rendimento dos termos:**

- **Alto rendimento** (resultados no domínio de UI): `"design system"`,
  `"design-system-aware"`, `"design guidelines"`, `"usability heuristics"`,
  `"web components" + accessibility`, `"style guide" + "user interface"`.
- **Ruidosos** (a maioria dos hits é de outro domínio): `"design tokens"`
  (tokenização de LLMs), `"interface consistency"` (física, redes, RTL),
  `"component library"` (engenharia de software genérica), `"design system"`
  isolado (552 resultados, muitos em materiais/proteínas).
- **Praticamente vazio**: `Vaadin` (1 resultado, sobre containers, sem relação
  com UI).

**Papers selecionados (13):**

| ID | Título | Ano | Achado principal | O que fundamenta no ia-core |
|---|---|---|---|---|
| 2607.13156 | Design-System-Aware Development with AI: Evaluating Productivity and Design Consistency (SBES Industry) | 2026 | Experimento controlado em empresa brasileira: desenvolvimento assistido por IA *com* design system reduziu o tempo de entrega em 46,7%-69,4%, aumentou a completude das tarefas e reduziu a variabilidade de desempenho | Justifica o investimento no catálogo, tokens e fábricas (proposta e design) |
| 2611.32020 | DesignEvo: Recovering and Tracking Repository-Level Implemented Design Systems Across Commits | 2026 | Documentação e biblioteca de componentes **não capturam** o design system implementado; recuperação em nível de repositório com F1 0,85 e acurácia de ciclo de vida 0,84 | Validação docs ↔ código (T-013) e detecção de drift (T-045) |
| 2612.34248 | OGen: Ontology-Grounded Generative UI in Enterprise Design Systems via Knowledge Graphs | 2026 | Design system como ontologia/grafo (vocabulário Atomic Design); a saída é **validada contra o component registry** e usa fallback explícito para nós não suportados | Catálogo como registry verificável; política de fallback para componente ausente |
| 2611.17713 | DesignSpecs: A DESIGN.md Dataset of Visual Design Specifications for AI Agents | 2026 | 36.906 arquivos DESIGN.md com tokens + prosa; linter oficial filtra os válidos; especificação de design legível por máquina serve agentes e humanos | Design spec legível por máquina + linter (T-025) |
| 2511.00843 | Portal UX Agent: A Plug-and-Play Engine for Rendering UIs from Natural Language Specifications | 2025 | Geração limitada: o LLM planeja e um renderizador determinístico monta a UI a partir de componentes e templates **aprovados**, com auditabilidade | Fábricas + catálogo fechado (T-020 a T-023) |
| 2609.19125 | Affora: A Design System for Agent-Friendly Interfaces | 2026 | Design system legível por humanos e agentes; *executable checks*; variação visual preservada desde que o significado de interação permaneça | Checks executáveis; um catálogo serve devs e agentes |
| 2312.02992 | Advancing Web Accessibility: A guide to transitioning Design Systems from WCAG 2.0 to WCAG 2.1 | 2023 | Processo em quatro fases: avaliação, planejamento estratégico, implementação e teste; barreiras e lições de migração | Fases do gate de acessibilidade (T-041 a T-043) |
| 2312.12579 | Human-System Interface Style Guide for ACORN Digital Control System | 2023 | Guia de estilo corporativo para desenvolvimento por muitos contribuidores durante anos, visando interfaces congruentes | Documentação como produto de longo prazo (T-050) |
| 2609.05423 | Characterising divergence between heuristic and language-model ratings of mobile user interface quality | 2026 | Concordância fraca entre heurística e LLM (kappa < 0,15 em 17/18 células); os dois instrumentos medem coisas diferentes | Heurística determinística no build; LLM só como revisão consultiva |
| 2610.32934 | Runtime BiDi Structural Verification Catches Right-to-Left Layout Defects that Accessibility, Actionability, and Logical-Property Linting Miss | 2026 | CSS direcional **físico** causa defeitos RTL que axe-core, Playwright e Stylelint não localizam; invariantes de runtime pegam 13/14 bugs reais |
| 2608.12552 | Legally Mandated, but Still Inaccessible: Digital Tensions in Older Adults' Use of Norwegian Web Services | 2026 | Conformidade de checklist não se traduz em acessibilidade vivida; é preciso ir além do mínimo legal |
| 2403.13139 | Generating Automatic Feedback on UI Mockups with Large Language Models (CHI) | 2024 | Feedback automático por LLM é útil para erros sutis e semântica, mas imperfeito e degrada ao longo de iterações; revisão humana continua necessária |
| 2209.06034 | Assessing User Interface Design Artifacts: A Tool-Supported Behavior-Based Approach | 2022 | BDD conecta requisitos a task models, protótipos e GUI final, detectando inconsistências entre artefatos |

**Leitura integrada dos novos achados:**

1. **Drift é a norma, não a exceção.** DesignEvo mostra que documentação e biblioteca
   não descrevem o que está implementado. Para o ia-core, isso significa que
   documentar tokens e regras não basta: é preciso comparar continuamente
   documentação, catálogo e código (T-013, T-025, T-045).
2. **Design system é contrato executável.** OGen, DesignSpecs, Affora e Portal UX
   Agent convergem: registry de componentes, especificação legível por máquina,
   checks executáveis e fallback explícito. É a mesma direção do catálogo +
   fábricas + validadores da change.
3. **Acessibilidade automatizada é necessária e insuficiente.** O paper norueguês e o
   de RTL mostram que conformidade de checklist deixa passar barreiras reais; o
   gate de axe precisa ser complementado por teste RTL e revisão manual.
4. **Heurísticas determinísticas e julgamento por LLM são instrumentos distintos.**
   Não se deve substituir o gate determinístico por um LLM-as-judge; o LLM é
   consultivo.
5. **O investimento compensa.** O experimento brasileiro (SBES Industry 2026) é a
   evidência mais direta de retorno de um design system capaz de reduzir tempo e
   variabilidade.

### 9.1 Refinamento: organização de abas e profundidade

**Evidência:**

- **NN/g, "Tabs, Used Right"** (2024, rev. 2026): abas servem para
  agrupamentos claros e **poucos**; o conteúdo das abas não padrão deve ser
  **suplementar, não crítico**; não usar abas quando o usuário precisa ver
  informações de abas diferentes ao mesmo tempo (comparação); usar **uma única
  fileira** e não empilhar listas de abas dentro de um mesmo controle (isso
  destrói a memória espacial); manter a lista **acima** do painel; conteúdo
  mais usado primeiro e selecionado por padrão; rótulos curtos e descritivos
  (1-2 palavras), sem caixa alta; não misturar abas de navegação com abas
  na mesma página; em mobile, Accordion costuma funcionar melhor que abas.
- **NN/g, "Progressive Disclosure"** e **Springer & Whittaker**
  ([arXiv:1811.02164](https://arxiv.org/abs/1811.02164)): revelar
  incrementalmente ajuda o usuário a construir heurísticas, mas excesso de
  transparência simultânea distrai.
- **He et al. (2026)** ([arXiv:2607.17598](https://arxiv.org/abs/2607.17598)):
  em navegação por divulgação progressiva, **um nível é suficiente**; um
  segundo nível de roteamento nunca ajudou e às vezes piorou a acurácia. É uma
  analogia de navegação de contexto, não um estudo de UI, mas converge com a
  orientação do NN/g.
- **Levites Strekalova et al. (2026)**
  ([arXiv:2609.01569](https://arxiv.org/abs/2609.01569)): propõem a heurística
  *Phased Feature Disclosure* para reduzir sobrecarga em plataformas de
  pesquisa complexas.
- **Einfeldt & Degbelo (2021)**
  ([arXiv:2102.02510](https://arxiv.org/abs/2102.02510)): em formulários
  curtos não houve diferença entre abas e scroll como modalidade de navegação;
  para formulários curtos, abas não trazem ganho.
- **ADR-101 §12** já orienta quando usar abas em formulários (mais de 10
  campos, coleções, subformulários), mas **não limita profundidade** nem
  distingue toolbar de conteúdo.

**Diretriz proposta (vai para `docs/design-system/tabs.md` na T-026):**

| # | Diretriz | Evidência |
|---|---|---|
| A-01 | Profundidade máxima de **2 níveis de abas de conteúdo** por jornada (contêiner principal → detalhe) | NN/g (uma fileira); arXiv:2607.17598 |
| A-02 | **Um eixo por nível**: nível 1 = áreas funcionais do objeto; nível 2 = detalhe de uma área. Nunca repetir o mesmo eixo | NN/g (agrupamento lógico) |
| A-03 | `TabSheet` de **toolbar de ações não conta como nível**, mas deve ser visualmente distinto, único por página e sem conteúdo de formulário | NN/g (in-page vs navigation) |
| A-04 | **5-7 abas por nível**; acima disso agrupar ou usar navegação lateral/seções | NN/g (poucas abas) |
| A-05 | **Conteúdo crítico sempre visível** na primeira aba; abas não padrão são suplementares | NN/g |
| A-06 | Abas para **pares de conteúdo**; fluxo sequencial usa wizard/steps | NN/g; ADR-101 §12 |
| A-07 | **Não usar abas para comparar** dados entre painéis - nesse caso, página única com seções | NN/g |
| A-08 | **Formulário curto (&lt; 10 campos, sem coleções) sem abas** | ADR-101 §12; arXiv:2102.02510 |
| A-09 | **Mobile**: abas com scroll horizontal; substituir aninhamento por Accordion | NN/g (accordions on mobile) |
| A-10 | **Rótulos de 1-2 palavras, i18n, sem caixa alta**, ícone sempre acompanhado de texto | NN/g |
| A-11 | **Alta frequência primeiro** e selecionada por padrão; preservar seleção; lazy-load de abas pesadas | NN/g |
| A-12 | **Acessibilidade**: teclado (setas, Home/End, Enter/Espaço), foco visível, rótulos únicos, painel associado | NN/g; WAI-ARIA APG |

### 9.2 Refinamento: responsividade mobile-first

**Evidência:**

- **Vaadin, "Responsiveness"** (documentação oficial): a UI deve ser
  *adaptada*, não esticada; as opções vão de reduzir funcionalidades em telas
  pequenas a construir UI responsiva, começar pelo mobile, criar UIs separadas
  só quando necessário e desenhar para tamanhos fluidos (nunca resoluções
  fixas). Vários componentes já são responsivos: App Layout (drawer
  overlay/hambúrguer), Dialog/ConfirmDialog (toolbar vertical quando falta
  espaço), Form Layout (colunas e posição do label), Tabs (scroll), Date
  Picker/Select/Context Menu (overlay no rodapé) e Menu Bar (overflow).
- **Vaadin, Lumo responsive utility classes**: abordagem mobile-first com
  breakpoints `Small` 640px, `Medium` 768px, `Large` 1024px e `XLarge` 1440px
  (os mesmos do ADR-056), nos grupos AlignItems, Display, FlexDirection,
  FontSize, Grid e Position. As utility classes são específicas do Lumo; com
  Aura devem ser usadas media/container queries.
- **Wiener, Ekholm & Haller (2015)**
  ([arXiv:1511.01223](https://arxiv.org/abs/1511.01223)): media queries são
  globais e impedem modularidade; *element queries* (hoje container queries)
  permitem que o componente responda ao contexto local - essencial para
  componentes embutidos em abas e diálogos.
- **Wang et al. (2024)**
  ([arXiv:2405.08302](https://arxiv.org/abs/2405.08302)): diretrizes de UI
  adaptativa validadas com usuários e praticantes - adaptar ao contexto, não
  apenas ao tamanho da tela.
- **Dubiel et al. (2022)**
  ([arXiv:2203.16882](https://arxiv.org/abs/2203.16882)): o contexto de
  interação precisa ser modelado explicitamente para haver adaptação.
- **WCAG 2.2**: 1.4.10 Reflow (320 CSS px sem scroll bidimensional),
  1.4.4 Resize text (200%) e 2.5.8 Target size (mínimo 24x24).

**Diagnóstico no ia-core:**

- `ScreenSize` (`IFormView` linhas 38-48) usa **480/640/720/1080 px**,
  divergente dos breakpoints 640/768/1024/1440 do ADR-056/Lumo.
- `FormView.createResponsiveSteps()` (linhas 159-164): **1 coluna só em XSM;
  6 colunas a partir de 640px** - sem os passos 2/3/4.
- `MapFormView` (linhas 44-47) e `ConfigurationPageView` (linhas 41-45)
  sobrescrevem para uma única etapa XSM → **1 coluna em qualquer tela**.
- `responsive-styles.css` **não tem nenhuma media query de largura** (só
  `prefers-*` e `print`).
- Tamanhos fixos: `PageView` editor 800x600, `HelpDialogViewFactory` 980px/75vh,
  `InconsistenciaDialog` 700x500 (e áreas de 100/120px), `QuartzJobFormView`
  150px.
- `ViewResponsivenessValidator` é heurístico e **sem uso**; não há teste de
  viewport.
- Nenhum uso de `LumoUtility` responsivo ou container queries no código
  principal.

**Diretriz proposta (vai para `docs/design-system/responsividade.md` na T-028):**

| # | Diretriz | Evidência |
|---|---|---|
| B-01 | Breakpoints canônicos = Lumo: XS &lt;640, S 640, M 768, L 1024, XL 1440, em uma única fonte (`ScreenSize` + documentação) | Vaadin; ADR-056 |
| B-02 | Mobile-first: estilo base para o menor, `min-width` para crescer | Vaadin |
| B-03 | `FormLayout` progressivo: 1 → 2 → 4 → 6 → 6 colunas; nunca 1 → 6; map/config não podem forçar 1 coluna sempre | Vaadin Form Layout |
| B-04 | Tamanhos fluidos (`clamp()`/`min()`/`max-width`); diálogo `min(980px, 95vw)`, editor `min(800px, 95vw)` × `min(600px, 85vh)` | WCAG 1.4.10; Vaadin |
| B-05 | Componente embutido (aba, diálogo, coleção) responde por container query, não só viewport | arXiv:1511.01223 |
| B-06 | Reflow em 320px, zoom 200% e alvo de toque ≥ 24px | WCAG 2.2 |
| B-07 | Preferir a responsividade nativa do Vaadin (AppLayout, Dialog, FormLayout, Tabs, overlays) | Vaadin |
| B-08 | Grid em tela pequena: priorizar colunas ou modo Card (a dependência `vaadin-card-flow` já existe), sem colunas espremidas | Vaadin; NN/g |
| B-09 | Diálogo em mobile: ~95vw de largura, ~90vh de altura, rodapé empilhado | Vaadin Dialog |
| B-10 | Ação não essencial pode ser ocultada em tela pequena, mas sempre acessível por overflow menu | NN/g; Vaadin |
| B-11 | Matriz de teste: 320, 360, 640, 768, 1024, 1440 px + 200% zoom + RTL | WCAG; ADR-056 |
| B-12 | Toda view declara e testa sua responsividade; screenshot/regressão quando disponível | DesignBench |

## 10. Síntese: princípios acionáveis para padronização

| # | Princípio | Evidência | Aplicação no ia-core |
|---|---|---|---|
| P-01 | **Uma camada semântica de tokens**, com fonte única de verdade | DTCG; NN/g; MD3_001 | `--ia-*` em `ia-tokens.css`; sem valores duplicados em Java |
| P-02 | **Contrato documento ↔ código verificado** | DTCG; style guide management (1999) | `validate_tokens.py` no build |
| P-03 | **Catálogo de componentes** explícito e restrito ao gratuito | Vaadin pricing; design systems | `components.md` + alternativa para cada Pro |
| P-04 | **Composição via fábricas**, não instanciação crua | design systems bottom-up; Intel HCI standards | `Has*Creator`; ArchUnit |
| P-05 | **Variantes agnósticas de tema** | MD3/Lumo docs; Comfort Mode | `ViewVariant`; zero `LUMO_*` em classes compartilhadas |
| P-06 | **CSS-first**: nenhum estilo inline | ADR-056; Grudin (estilo separado do conteúdo) | classes em `themes/core`; ArchUnit |
| P-07 | **i18n por construção** | ADR-003; NN/g heurística 2 | Translator em todo texto; validador |
| P-08 | **Acessibilidade executável**, não checklist | WCAG 2.2; CodeA11y; Vaadin | axe-core em Browserless; contraste em tokens |
| P-09 | **Avaliação multi-dimensional** | DesignBench; DesignRepair | validadores + browserless + revisão visual |
| P-10 | **Documentação como produto** e governança viva | Luxce; style guides; design systems practice | docs/design-system + ciclo de atualização |
| P-11 | **Consistência com evolução** (evitar "consistência tola") | Grudin | exceções documentadas; OQ para decidir Aura |
| P-12 | **Stack de ferramentas gratuita** por padrão | Vaadin pricing | Browserless; remover TestBench |
| P-13 | **Especificação de design executável e legível por máquina** (registry + linter + checks) | OGen, DesignSpecs, Affora, Portal UX Agent | `components.md` + design spec + `validate_tokens.py` |
| P-14 | **Direcionalidade**: propriedades lógicas, nunca físicas | BiDi runtime verification | `margin-inline-*` etc.; teste RTL |
| P-15 | **Gates automatizados complementam, não substituem, avaliação humana** | Noruega 2026; GPT-4 mockups 2024 | Revisão manual de teclado/screen reader + UX |
| P-16 | **Abas: profundidade máxima 2 e um eixo por nível** | NN/g tabs; arXiv:2607.17598; ADR-101 §12 | Diretriz de abas + validador de hierarquia |
| P-17 | **Responsividade mobile-first verificável**: breakpoints canônicos, defaults progressivos e tamanhos fluidos | Vaadin Responsiveness; WCAG 1.4.10/2.5.8; arXiv:1511.01223 | Matriz de viewports no gate + tokens de breakpoint |

---

## 11. Diagnóstico do ia-core

| ID | Achado | Evidência (2026-12-23) | Princípio | Severidade |
|---|---|---|---|---|
| F-01 | Tokens `--ia-*` só na documentação | 33 referências em `docs/design-system/`; nenhuma em CSS/Java | P-01, P-02 | Alta |
| F-02 | Tokens MD3 duplicados em Java e CSS | `Md3ThemeStrategy.getTokens()` linhas 64-73 vs `md3-tokens.css` linhas 12-55 | P-01 | Alta |
| F-03 | Validadores sem uso | Nenhum uso de `View*Validator` fora do pacote/testes | P-08, P-09 | Alta |
| F-04 | Validadores heurísticos com falsos positivos | `ViewAccessibilityValidator` linhas 79-100 exige `aria-live`/`role` de todo componente | P-08 | Média |
| F-05 | Estilos inline com px mágicos | 7 classes (`PageView:250`, `SearchRequestView:118-291`, `DialogHeaderBar:47-282`, `ExceptionDialogViewFactory:142-178`, `AbstractMenuLayoutView:154`, `VariableSidebarComponent:76-78`, `InconsistenciaDialog:45,100`) | P-06 | Média |
| F-06 | Variantes `LUMO_*` em classes compartilhadas | `HasMessageNotification`, `ListView`, 11 arquivos | P-05 | Média-Alta |
| F-07 | Texto literal de UI em classes base | `PageView:924,933,951-978`; `FormView:258-261`; `ExceptionDialogViewFactory:175,313-319,371-377` | P-07 | Alta |
| F-08 | Componentes crus fora de fábricas | 24 `new Button`, 10 `new ComboBox`, 8 `new TextArea`, 8 `new Button("...")`; 5 arquivos usam `Has*Creator` | P-04 | Média |
| F-09 | Tamanhos mágicos | editor 800x600 (`PageView:693-704`), diálogos 700/980 px, 75vh/500px | P-05, P-08 | Média |
| F-10 | TestBench (Pro) na stack de teste | `ia-core-view-test/pom.xml`, `ia-core-view/pom.xml` | P-12 | Alta |
| F-11 | Sem catálogo de componentes gratuitos | ausência de `components.md`; alternativas Pro indefinidas | P-03 | Média |
| F-12 | Sem regra estrutural automatizada | nenhum ArchUnit para ADR-100/101 | P-04, P-06 | Alta |
| F-13 | Lumo default vs Aura default do Vaadin 25 | `IaCoreViewThemeProperties.THEME_LUMO` vs docs de temas | P-11 | Baixa-Média |
| F-14 | `DesignSystemApplier` com cobertura parcial | aplicado em Page/Form/List; não em Collection/MainLayout/diálogos | P-01, P-05 | Média |
| F-15 | CSS direcional com propriedades físicas | 12 ocorrências em 4 arquivos (`component-styles` 4, `md3-utilities` 6, `md3-components` 1, `styles` 1) | P-14 | Média |
| F-16 | Sem design spec legível por máquina nem linter | apenas Markdown em `docs/design-system/`; `validate_tokens.py` ausente | P-13 | Média |
| F-17 | Sem detecção de drift entre catálogo/tokens e uso real | nenhum relatório compara uso no código com o catálogo/tokens | P-13 | Média |
| F-18 | Aninhamento de `TabSheet` sem limite | `RoleFormView` (FormView com abas) embute `RolePrivilegePageView` (PageView com toolbar em abas); `ConfigurationPageView` embute FormView por aba; `HasTabSheetCreator` não controla profundidade | P-16 | Média-Alta |
| F-19 | Dois conjuntos de breakpoints concorrentes | `ScreenSize` (`IFormView:38-48`) usa 480/640/720/1080; Lumo/ADR-056 usa 640/768/1024/1440 | P-17 | Alta |
| F-20 | Defaults de formulário inconsistentes | `FormView:159-164` = 1 coluna só em XSM e 6 a partir de 640px; `MapFormView:44-47` e `ConfigurationPageView:41-45` = 1 coluna sempre | P-17 | Média-Alta |
| F-21 | Tamanhos fixos sem limite de viewport | editor 800x600 (`PageView:693-704`), `HelpDialogViewFactory:59-60` 980px/75vh, `InconsistenciaDialog:38-39` 700x500, `QuartzJobFormView:221` 150px; Grid 30vw; filtro 60% | P-17 | Média |
| F-22 | Sem teste de responsividade e validador heurístico sem uso | `responsive-styles.css` sem media query de largura; `ViewResponsivenessValidator` sem uso | P-17 | Alta |

---

## 12. Recomendações priorizadas

| # | Recomendação | Prioridade | Task |
|---|---|---|---|
| R-01 | Criar a camada `--ia-*` e validar docs ↔ CSS ↔ Java | P0 | T-010, T-013 |
| R-02 | Eliminar a duplicação de tokens MD3 em Java | P0 | T-012 |
| R-03 | Escrever o catálogo de componentes gratuitos e alternativas Pro | P0 | T-020 |
| R-04 | Corrigir e ligar os validadores ao build/CI | P0 | T-040, T-041 |
| R-05 | Adicionar regras ArchUnit para fábricas, variantes e estilo | P0 | T-042 |
| R-06 | Remover estilos inline e `LUMO_*` das classes base | P1 | T-030, T-031 |
| R-07 | Internacionalizar as classes base | P1 | T-032 |
| R-08 | Criar as fábricas faltantes e migrar views concretas | P1 | T-021, T-023 |
| R-09 | Centralizar tamanhos e anatomia de diálogo/formulário | P1 | T-024, T-033 |
| R-10 | Gate de acessibilidade com Browserless + axe | P1 | T-043 |
| R-11 | Migrar de TestBench para Browserless | P1 | T-044 |
| R-12 | Documentar e atualizar o design system | P2 | T-050 |
| R-13 | Usar propriedades lógicas e teste RTL | P1 | T-014 |
| R-14 | Criar design spec legível por máquina com linter | P1 | T-025 |
| R-15 | Detectar drift do design system implementado | P2 | T-045 |
| R-16 | Revisão manual de acessibilidade (teclado/screen reader) e UX | P1 | T-046 |
| R-17 | Diretriz de abas com profundidade máxima 2 e enforcement | P1 | T-026, T-027, T-035, T-047 |
| R-18 | Unificar breakpoints e responsividade mobile-first verificável | P0 | T-015, T-028, T-036, T-048 |

---

## 13. Referências

### Standards e organizações

1. W3C. *Web Content Accessibility Guidelines (WCAG) 2.2*. W3C
   Recommendation, 5 out 2023. https://www.w3.org/TR/WCAG22/
2. W3C. *WAI-ARIA Authoring Practices Guide (APG)*.
   https://www.w3.org/WAI/ARIA/apg/
3. W3C Design Tokens Community Group. *Design Tokens Format Module 2025.10*.
   https://tr.designtokens.org/format/
4. ISO. *ISO 9241-210: Ergonomics of human-system interaction - Human-centred
   design for interactive systems*.
5. Material Design. *Material Design 3 (M3)*. https://m3.material.io/

### Literatura acadêmica e profissional

6. Nielsen, J. *10 Usability Heuristics for User Interface Design*. NN/g,
   1994 (rev. 2024). https://www.nngroup.com/articles/ten-usability-heuristics/
7. Nielsen, J.; Molich, R. *Heuristic evaluation of user interfaces*. CHI '90.
   DOI 10.1145/97243.97281.
8. Grudin, J. (ed.) *Coordinating user interfaces for consistency*. 1989.
   DOI 10.1145/67900.67910.
9. *Managing the use of style guides in an organisational setting: practical
   lessons in ensuring UI consistency*. Interacting with Computers, 1999.
   DOI 10.1016/S0953-5438(98)00069-1.
10. Lamine, Y.; Cheng, J. *Understanding and supporting design systems
    practice*. arXiv:2205.10713, 2022.
11. *Design Systems for Scalable Digital Applications: A Framework for
    Consistency and Efficiency*. JMCA, 2022. DOI 10.47363/jmca/2022(1)e131.
12. *Maximizing the Value of Enterprise Human-Computer Interaction Standards:
    Strategies and Applications*. arXiv:2105.05375, 2021.
13. *Enhancing Usability Through Cross-Enterprise Design Standards: The Luxce
    Model*. 2023. DOI 10.1177/21695067231192570.
14. Frost, B. *Atomic Design*. 2016.
15. Kholmatova, A. *Design Systems*. 2017.
16. Shneiderman, B. *Eight Golden Rules of Interface Design* (1987; ed.
    atualizada).
17. *Beyond Compliance: A User-Autonomy Framework for Inclusive and
    Customizable Web Accessibility* (Comfort Mode). arXiv:2506.10324, 2025.
18. *CodeA11y: Making AI Coding Assistants Useful for Accessible Web
    Development*. arXiv:2502.10884, 2025.
19. *DesignRepair: Dual-Stream Design Guideline-Aware Frontend Repair with
    LLMs*. arXiv:2411.01606, 2024.
20. *ELEMENTS: Harnessing Customized Built-in Web Components*.
    arXiv:2311.16601, 2023.
21. *DesignBench: A Comprehensive Benchmark for MLLM-based Front-end Code
    Generation*. arXiv:2506.06251, 2025.

### Documentação oficial da Vaadin

22. Vaadin. *Components* (Vaadin 25.4).
    https://vaadin.com/docs/latest/components
23. Vaadin. *Styling Vaadin Components*.
    https://vaadin.com/docs/latest/styling/styling-components
24. Vaadin. *Themes & Base Styles* (Aura default, Lumo).
    https://vaadin.com/docs/latest/styling/themes
25. Vaadin. *Lumo Theme Reference*.
    https://vaadin.com/docs/latest/styling/themes/lumo
26. Vaadin. *Accessibility in the Vaadin Platform*.
    https://vaadin.com/accessibility
27. Vaadin. *Pricing: Free, Pro and Enterprise*.
    https://vaadin.com/pricing
28. Vaadin. *web-components* (licenças core vs Pro).
    https://github.com/vaadin/web-components

### Evidências arXiv complementares (2026-12-23)

29. Silva, L.; Rocha, T.; Davila, N.; Pinto, G. *Design-System-Aware Development
    with AI: Evaluating Productivity and Design Consistency*. SBES Industry
    2026. arXiv:2607.13156.
30. Yuan, M. et al. *DesignEvo: Recovering and Tracking Repository-Level
    Implemented Design Systems Across Commits*. arXiv:2611.32020, 2026.
31. Cho, S.; Park, C. *OGen: Ontology-Grounded Generative UI in Enterprise Design
    Systems via Knowledge Graphs*. EACL 2027 Demo. arXiv:2612.34248, 2026.
32. Wei, J.; Maalej, W. *DesignSpecs: A DESIGN.md Dataset of Visual Design
    Specifications for AI Agents*. arXiv:2611.17713, 2026.
33. Li, X.; Jiang, N.; Selvaraj, J. *Portal UX Agent: A Plug-and-Play Engine for
    Rendering UIs from Natural Language Specifications*. arXiv:2511.00843, 2025.
34. Gao, J. *Affora: A Design System for Agent-Friendly Interfaces*.
    arXiv:2609.19125, 2026.
35. Shah, H. *Advancing Web Accessibility: A guide to transitioning Design
    Systems from WCAG 2.0 to WCAG 2.1*. WeST 2023. arXiv:2312.02992.
36. Hill, R. et al. *Human-System Interface Style Guide for ACORN Digital
    Control System*. arXiv:2312.12579, 2023.
37. Sadi, M. R. K. et al. *Characterising divergence between heuristic and
    language-model ratings of mobile user interface quality*. arXiv:2609.05423,
    2026.
38. Yadav, K. *Runtime BiDi Structural Verification Catches Right-to-Left Layout
    Defects that Accessibility, Actionability, and Logical-Property Linting
    Miss*. arXiv:2610.32934, 2026.
39. Inal, Y.; Shalawadi, S.; Papachristos, E. *Legally Mandated, but Still
    Inaccessible: Digital Tensions in Older Adults' Use of Norwegian Web
    Services*. arXiv:2608.12552, 2026.
40. Duan, P.; Warner, J.; Li, Y.; Hartmann, B. *Generating Automatic Feedback on
    UI Mockups with Large Language Models*. CHI 2024. arXiv:2403.13139.
41. Silva, T. R.; Winckler, M. *Assessing User Interface Design Artifacts: A
    Tool-Supported Behavior-Based Approach*. arXiv:2209.06034, 2022.

### Organização de abas e divulgação progressiva

42. Sunwall, E. *Tabs, Used Right*. Nielsen Norman Group, 2024 (rev. 2026).
    https://www.nngroup.com/articles/tabs-used-right/
43. Einfeldt, L.; Degbelo, A. *User Interface Factors of Mobile UX: A Study
    with an Incident Reporting Application*. HUCAPP 2021. arXiv:2102.02510.
44. Springer, A.; Whittaker, S. *Progressive Disclosure: Designing for
    Effective Transparency*. arXiv:1811.02164, 2018.
45. He, Y.; Zhao, Y.; Wang, J.; Chen, H. *Is Progressive Disclosure All You
    Need for Long-Context Agents?* arXiv:2607.17598, 2026.
46. Levites Strekalova, Y. A. et al. *Evaluating Usability in Biomedical
    Visualization: Rethinking Heuristic Evaluation for Spatial Omics and
    Multidisciplinary Research Platforms*. arXiv:2609.01569, 2026.

### Responsividade e UIs adaptativas

47. Vaadin. *Responsiveness*.
    https://vaadin.com/docs/latest/designing-apps/responsiveness
48. Vaadin. *Lumo Breakpoints and Responsive Utility Classes*.
    https://vaadin.com/docs/latest/styling/themes/lumo/lumo-breakpoint
49. Wiener, L.; Ekholm, T.; Haller, P. *Modular Responsive Web Design using
    Element Queries*. arXiv:1511.01223, 2015.
50. Wang, W. et al. *Designing Adaptive User Interfaces for mHealth
    Applications Targeting Chronic Disease: A User-Centered Approach*.
    arXiv:2405.08302, 2024.
51. Dubiel, M. et al. *A Contextual Framework for Adaptive User Interfaces:
    Modelling the Interaction Environment*. arXiv:2203.16882, 2022.
