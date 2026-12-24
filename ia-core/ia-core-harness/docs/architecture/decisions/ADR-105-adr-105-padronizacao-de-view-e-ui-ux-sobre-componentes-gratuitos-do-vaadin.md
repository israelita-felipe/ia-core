---
adr: ADR-105
title: "ADR-105: Padronização de View e UI/UX sobre os Componentes Gratuitos do Vaadin"
status: Aceito
deciders: Israel Felipe de Lima Araújo Silva
data: 2026-12-23
tags:
  - adr
  - decisao-arquitetural
  - architecture
  - vaadin
  - view
  - ui
  - design-system
  - design-tokens
  - accessibility
  - responsiveness
  - testing
---

# ADR-105: Padronização de View e UI/UX sobre os Componentes Gratuitos do Vaadin

## Status

✅ **Aceito** - aceite do usuário em 2026-12-23.

## Deciders

- Israel Felipe de Lima Araújo Silva

## Data

**Data:** 2026-12-23

## Tags

[architecture, vaadin, view, ui, design-system, design-tokens, accessibility, responsiveness, i18n, testing]

## Contexto e Problema

A camada view do ia-core tem **469 arquivos Java de produção** em seis módulos
(`ia-core-view` 201, `ia-core-security-view` 128, `ia-core-llm-view` 48,
`ia-core-communication-view` 45, `ia-core-quartz-view` 39, `ia-core-flyway-view`
8 - soma verificada em 2026-12-23) e já possui camadas de orientação documentadas: ADR-056 (customização CSS
de componentes Vaadin), ADR-057 (WCAG 2.2 AA), ADR-099 (coleções em formulários),
ADR-100 (padronização de componentes de view) e ADR-101 (construção de views
CRUD). Ainda assim, a padronização **não é uniforme nem verificável**:

| # | Problema | Evidência (2026-12-23) |
|---|---|---|
| 1 | Tokens documentados sem implementação | 33 referências a `--ia-*` em `docs/design-system/` e nenhuma em CSS/Java |
| 2 | Fonte de verdade duplicada | `Md3ThemeStrategy.getTokens()` (linhas 64-73) repete valores de `md3-tokens.css` (linhas 12-55), violando MD3_001 |
| 3 | Validação morta | Os 4 `View*Validator` existem e têm testes, mas não são chamados por build, CI ou produção; o de acessibilidade ainda exige `aria-live`/`role` de todo componente |
| 4 | Estilos e variantes fora do padrão | 7 classes com `getStyle().set(...)`; 11 arquivos com `LUMO_*`, incluindo `HasMessageNotification` e `ListView` |
| 5 | Texto literal e componentes crus | Português fixo em `PageView`, `FormView` e `ExceptionDialogViewFactory`; 24 `new Button`, 10 `new ComboBox`, 8 `new TextArea`; só 5 arquivos usam `Has*Creator` |
| 6 | Hierarquia de abas sem limite | `RoleFormView` embute `RolePrivilegePageView` (toolbar em abas); `ConfigurationPageView` embute um `FormView` por aba; `HasTabSheetCreator` não controla profundidade |
| 7 | Responsividade com dois vocabulários | `ScreenSize` (`IFormView:38-48`) usa 480/640/720/1080 px; o Lumo usa 640/768/1024/1440; `FormView` salta de 1 para 6 colunas em 640 px; `MapFormView`/`ConfigurationPageView` ficam em 1 coluna sempre |
| 8 | Stack de teste comercial | `ia-core-view-test` e `ia-core-view` declaram `vaadin-testbench` (Pro), embora o Browserless Testing seja gratuito |
| 9 | Sem catálogo nem gate estrutural | Não há lista dos componentes gratuitos aprovados, alternativa para os Pro, nem ArchUnit para ADR-100/101 |

A revisão de literatura da change (`literature-review.md`) mostra que design
systems são sociotécnicos - o valor está nas regras e no processo, não só nos
componentes (Lamine & Cheng, arXiv:2205.10713); que documentação e biblioteca não
descrevem o design system efetivamente implementado, e que o drift é a norma
(DesignEvo, arXiv:2611.32020); que abas funcionam para poucos agrupamentos
claros e que aprofundar a divulgação progressiva demais piora a acurácia
(NN/g; arXiv:2607.17598); e que responsividade deve ser mobile-first, fluida e
verificável em 320 px, 200% de zoom e RTL (Vaadin; WCAG 2.2;
arXiv:1511.01223).

**Questões do design respondidas pelo usuário em 2026-12-23:**

- **OQ-VIEW-001:** Lumo permanece o tema padrão neste ciclo; Aura continua
  avaliável depois.
- **OQ-VIEW-002:** não há licença TestBench válida; a migração para Browserless
  Testing é obrigatória.
- **OQ-VIEW-003:** a quebra de compatibilidade das fábricas é aceita com versão
  major (ADR-037), com guia de migração.
- **OQ-VIEW-004:** MD3 é promovido a tema suportado, com paridade das variantes
  semânticas e testes nos dois temas.

A mudança OpenSpec `ia-core-view-ui-standardization` especifica o contrato
(`specs/view-ui-standardization/spec.md`) e o executa em fases (`tasks.md`),
com rastreabilidade em `UC-085`, `RN-VIEW-001` e `TC-CDU085`.

## Drivers de Decisão

- **Uma única linguagem visual:** uma camada semântica de tokens (`--ia-*`) com
  fonte única de verdade, sem valores duplicados entre CSS e Java.
- **Uso comercial gratuito:** apenas componentes do tier gratuito do Vaadin e
  ferramentas de teste gratuitas.
- **Conformidade verificável:** catálogo, fábricas, validadores e gates
  automatizados no build e no CI, em vez de revisão manual.
- **Acessibilidade executável:** WCAG 2.2 AA com automação e revisão humana.
- **Tema intercambiável:** Lumo como default e MD3 suportado, com variantes
  agnósticas e paridade semântica.
- **Consistência e previsibilidade de UI:** i18n por construção, anatomia
  padrão, hierarquia de abas limitada e responsividade mobile-first.
- **Manutenibilidade dos seis módulos view:** padrão aplicado nas classes base
  primeiro e propagado por fase.
- **Documentação como produto:** design system legível por humanos e por
  máquinas, com detecção de drift.
- **Sem novas dependências comerciais:** nenhuma assinatura Pro entra no
  projeto.

## Opções Consideradas

| Opção | Prós | Contras | Decisão |
|---|---|---|---|
| Manter o estado atual: documentação dispersa e validação manual | Nenhum trabalho adicional | Documentação diverge do código; validadores mortos; inconsistência em 469 arquivos | ❌ Rejeitado |
| Contratar Vaadin Pro/TestBench e padronizar sobre componentes Pro | Menos alternativas a documentar; ferramentas prontas | Dependência comercial e custo recorrente; OQ-VIEW-002 registra que não há licença válida; o projeto já usa alternativas gratuitas | ❌ Rejeitado |
| Manter os breakpoints próprios de `ScreenSize` (480/640/720/1080) | Nenhuma migração | Duas linguagens concorrentes; desalinha do Lumo; `FormView` salta de 1 para 6 colunas em 640 px | ❌ Rejeitado |
| Documentar a padronização sem ligar gates ao build | Menor esforço inicial | Já falhou em escala: regras sem enforcement não se sustentam | ❌ Rejeitado |
| Consolidar uma camada de padronização verificável sobre o tier gratuito, em um ADR, com gates e fases | Uma linguagem única; conformidade verificável; sem custo comercial; MD3 suportado | Escopo amplo; impacto em classes base herdadas; requer migração e aprovações | ✅ Aceito |

## Decisão

Adotar a **padronização de view e UI/UX sobre os componentes gratuitos do
Vaadin**, consolidando as 17 decisões abaixo. Este ADR complementa ADR-003,
ADR-008, ADR-014, ADR-037, ADR-040, ADR-056, ADR-057, ADR-099, ADR-100 e ADR-101;
ele não revoga nem edita nenhum deles. Qualquer conflito aparente é resolvido
pela leitura conjunta, e as divergências que exigem aprovação separada estão
listadas ao final da seção.

> As palavras-chave `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`,
> `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `MAY` e `OPTIONAL` neste ADR são
> interpretadas conforme RFC 2119 e RFC 8174.

### D-01: Uma camada semântica de tokens (`--ia-*`) sobre o tema

**Decisão:** `themes/core/ia-tokens.css` define todos os tokens semânticos
`--ia-*` (cor, tipografia, espaço, shape, elevação, motion) e é importado por
`styles.css`. Em Lumo, cada token referencia `--lumo-*`; com
`data-md3-theme="active"`, referencia `--md-sys-*`/`--md3-*`. A precedência
documentada é: `--ia-*` (semântico) → tokens do tema (`--md-sys-*` ou
`--lumo-*`) → style properties de componente (`--vaadin-*`).

**Justificativa:** segue a ordem recomendada pela documentação oficial da
Vaadin (tema → variante → style properties → blocos CSS) e elimina a divergência
entre documentação e implementação. `--ia-*` é o único nome público estável; o
tema pode mudar por baixo.

**Alternativa rejeitada:** manter quatro famílias paralelas (`--ia-*`,
`--lumo-*`, `--md-sys-*`, `--md3-*`) sem camada semântica - é o estado atual e
produz divergência silenciosa.

### D-02: MD3 tem uma única fonte de verdade em CSS

**Decisão:** `Md3TokenRegistry` lê os tokens de `md3-tokens.css`; os mapas de
`Md3ThemeStrategy.getTokens()` e de `Md3SchemeFactory` não repetem valores de
paleta.

**Justificativa:** MD3_001 é regra ERRO aceita e os valores duplicados já
divergem potencialmente entre Java e CSS.

**Alternativa rejeitada:** gerar o CSS a partir do Java - inverteria a fonte e
quebraria o carregamento dinâmico de stylesheets.

### D-03: Catálogo restrito ao tier gratuito

**Decisão:** `docs/design-system/components.md` lista cada componente gratuito
aprovado, seu uso, a fábrica preferida e notas de acessibilidade. Componentes
Pro MUST NOT ser adicionados; para cada um há uma alternativa gratuita
documentada: Charts → relatório Jasper/`ReportUtils`; CRUD → `PageView` +
`FormView` + `ListView`; Grid Pro → edição via diálogo `FormEditorView`;
Dashboard → `FlexLayout`/CSS Grid; Map → add-on gratuito ou imagem estática;
Rich Text Editor → `ckeditor-vaadin`/`RichTextArea`; Spreadsheet → download de
arquivo; PDF Viewer → `FrameDialogViewFactory`. Componentes Pro restantes
(por exemplo Board) MUST ter alternativa gratuita registrada no catálogo antes
de qualquer uso.

**Justificativa:** a assinatura Pro é opcional e o projeto já usa alternativas
gratuitas; sem catálogo, componentes Pro entram por acidente.

**Alternativa rejeitada:** permitir Pro "se já estiver no classpath" - criaria
dependência comercial invisível.

### D-04: Fábricas obrigatórias; instanciação crua só no pacote de fábricas

**Decisão:** views concretas MUST NOT instanciar componentes Vaadin
diretamente; MUST usar `Has*Creator` ou uma fábrica. O pacote de
fábricas/criadores é o único autorizado a executar `new` em componentes. A
quebra de compatibilidade das fábricas é aceita com versão major (OQ-VIEW-003,
ADR-037), acompanhada de guia de migração.

**Justificativa:** garante label, help, largura, variante e acessibilidade em um
único ponto; hoje 5 arquivos usam criadores contra dezenas de instanciações
cruas.

**Alternativa rejeitada:** confiar em revisão manual - já falhou em escala.

### D-05: Variantes agnósticas de tema

**Decisão:** classes base compartilhadas MUST NOT referenciar `LUMO_*`. Uma
abstração (`ViewVariant`/`HasViewVariants`) mapeia a variante semântica (erro,
sucesso, aviso, primária, contraste) para a variante do tema ativo (Lumo ou MD3)
e aplica a classe CSS correspondente. MD3 é tema suportado com paridade das
variantes semânticas, incluindo dark mode (OQ-VIEW-004).

**Justificativa:** com MD3 ativo, `NotificationVariant.LUMO_*` e
`GridVariant.LUMO_*` não têm equivalente, produzindo inconsistência visual.

**Alternativa rejeitada:** aplicar sempre Lumo - é o estado atual.

### D-06: CSS-first; nenhum `getStyle().set`

**Decisão:** estilos vivem em `themes/core/*.css` como classes; o Java apenas
adiciona/remove classes (`addClassName`/`addClassNames`), conforme ADR-056.
Nenhuma classe de view pode alterar estilo via `getStyle().set(...)`.

**Justificativa:** os 7 arquivos com estilo inline usam px mágicos e não
participam do tema nem do MD3; classes CSS são testáveis e sobrescrevíveis pelo
consumidor.

**Alternativa rejeitada:** manter inline "só em casos simples" - a exceção
virou regra.

### D-07: i18n por construção

**Decisão:** nenhum texto de UI literal em Java de view; toda string passa pelo
Translator (ADR-003), incluindo fallbacks de ajuda, descrições de ação e nomes
de tipo de exceção no diálogo de erro.

**Justificativa:** VIW_004 é regra ERRO e hoje há textos fixos justamente nas
classes herdadas por todas as views.

**Alternativa rejeitada:** tolerar literais em classes abstratas - propaga o
erro para todos os consumidores.

### D-08: Anatomia e tamanhos padrão

**Decisão:** página = toolbar + filtro + lista + editor; formulário =
`FormLayout` com `ResponsiveStep`; diálogo = `DialogHeaderBar` + conteúdo +
rodapé de ações. Tamanhos (editor 800x600, diálogos 700/980 px, 75vh) viram
tokens de tamanho com defaults responsivos (`min(800px, 90vw)`).

**Justificativa:** heurística 4 de NN/g (consistência) e VIW_003 (mobile-first);
hoje os tamanhos são literais espalhados.

**Alternativa rejeitada:** manter literais por view - impede consistência e
overflow previsível.

### D-09: Validadores estruturais e gate de build

**Decisão:** corrigir os validadores existentes (aria-live somente em live
regions, role somente em componentes interativos, ignorar comentários/constantes,
deduplicar, reportar linha) e executá-los em um profile Maven
`view-conformance` e no CI, falhando em severidade ERROR. Complementar com
ArchUnit para as regras estruturais (estender a classe base, não instanciar
componente cru fora das fábricas, não usar `getStyle().set`, não usar `LUMO_*`
em classes compartilhadas).

**Justificativa:** os validadores atuais são código morto e heurístico; sem
gate, a regra não se sustenta (CodeA11y, arXiv:2502.10884, reporta ~96% das
páginas com violações de acessibilidade).

**Alternativa rejeitada:** manter validação apenas de acessibilidade estática
em teste unitário - não cobre i18n, fábricas nem variantes.

### D-10: Gate de acessibilidade automatizado com ferramenta gratuita

**Decisão:** testes Browserless executam checagem de acessibilidade (axe-core
ou o checker oficial da Vaadin) em views representativas; violações WCAG 2.2 AA
bloqueiam o build. O gate automatizado MUST NOT ser a única evidência de AA:
uma revisão manual de teclado e leitor de tela das views de referência continua
obrigatória.

**Justificativa:** ADR-057 define AA como alvo, e a documentação oficial da
Vaadin declara que os componentes visam WCAG 2.1 AA, mas o uso feito pelo app
também determina conformidade; conformidade de checklist não equivale a
acessibilidade vivida (arXiv:2608.12552).

**Alternativa rejeitada:** declarar AA apenas com base em ferramentas
automatizadas.

### D-11: Stack de testes gratuita

**Decisão:** `ia-core-view-test` deixa de depender de TestBench (Pro) e passa a
usar Browserless Testing (gratuito) + Playwright quando E2E real for necessário.
A remoção exige aprovação explícita do usuário (T-044).

**Justificativa:** o núcleo gratuito inclui Browserless Testing; TestBench é o
único artefato comercial do projeto fora dos componentes, e OQ-VIEW-002
registra que não há licença válida. `ia-core-view/src/test` já usa
`VaadinTestRunner` e testes browserless.

**Alternativa rejeitada:** manter TestBench como dependência obrigatória -
exige licença comercial sem licença válida disponível.

### D-12: Lumo permanece default; Aura vira questão em aberto

**Decisão:** manter `ia-core.view.theme=lumo` neste ciclo e registrar
OQ-VIEW-001 para decidir sobre Aura (default do Vaadin 25) depois que a camada
semântica estiver estável.

**Justificativa:** trocar o tema base junto com a padronização ampliaria o
risco sem evidência de ganho; a camada `--ia-*` torna a troca futura barata.

**Alternativa rejeitada:** migrar para Aura neste ciclo.

### D-13: Especificação de design legível por máquina, com linter

**Decisão:** manter `docs/design-system/` como fonte legível por humanos e
adicionar uma representação legível por máquina: tokens em JSON no formato W3C
DTCG e catálogo de componentes com metadados (fábrica, categoria,
acessibilidade). Um linter no build verifica que todo token do JSON existe no
CSS e vice-versa, que todo componente do catálogo tem fábrica ou justificativa e
que nenhuma view usa componente fora do catálogo.

**Justificativa:** DesignSpecs (arXiv:2611.17713), OGen (arXiv:2612.34248) e
Affora (arXiv:2609.19125) mostram que especificações estruturadas são
consumíveis por humanos, agentes e validação automática; hoje a documentação é
apenas prosa.

**Alternativa rejeitada:** manter somente Markdown - impossível validar
automaticamente e sujeito a drift.

### D-14: Direcionalidade com propriedades lógicas

**Decisão:** o CSS do tema e os estilos gerados MUST usar propriedades lógicas
(`margin-inline-*`, `padding-inline-*`, `border-inline-*`, `text-align:
start/end`, `inset-inline-*`). O lint proíbe propriedades físicas direcionais e
um teste browserless valida a renderização com `dir="rtl"`.

**Justificativa:** Yadav (arXiv:2610.32934) mostra que CSS físico gera defeitos
RTL que axe-core, Playwright e Stylelint não localizam; há 12 ocorrências
físicas no tema atual.

**Alternativa rejeitada:** apenas documentar a diretriz - o RTL continua
quebrado e invisível aos testes atuais.

### D-15: Detecção de drift do design system implementado

**Decisão:** um script de relatório compara catálogo e tokens documentados com
o uso real no código (componentes instanciados, tokens referenciados e classes
CSS) e publica o drift por módulo. Componente proibido usado ou token órfão
falham o build; divergências menores viram relatório. A periodicidade de
execução é decidida em OQ-VIEW-006 (T-045).

**Justificativa:** DesignEvo (arXiv:2611.32020) mostra que documentação e
biblioteca não descrevem o que está implementado; os achados F-01 e F-17 do
diagnóstico são exatamente esse drift.

**Alternativa rejeitada:** auditoria manual trimestral - já mostrou que não
captura as divergências.

### D-16: Hierarquia de abas - profundidade máxima 2 e um eixo por nível

**Decisão:** uma jornada de UI pode ter no máximo **dois níveis de abas de
conteúdo**: nível 1 = navegação do contêiner principal (rota/página ou diálogo
principal); nível 2 = seções de detalhe dentro do contêiner. Um terceiro nível
é proibido e MUST ser substituído por Accordion/Details, seções com título,
master-detail ou sub-rota. O `TabSheet` usado como toolbar de ações não conta
como nível de conteúdo, mas MUST ser visualmente distinto (variante de
toolbar), único por página e MUST NOT conter conteúdo de formulário. Ordem
canônica: visão geral/identificação primeiro, coleções em ordem alfabética,
subformulários por último; no máximo 7 abas por nível (faixa recomendada 5-7);
conteúdo crítico sempre na primeira aba; alta frequência primeiro e selecionada
por padrão; preservar seleção e fazer lazy-load; rótulos de 1-2 palavras via
Translator, sem caixa alta e com ícone apenas junto de texto.

**Justificativa:** NN/g (*Tabs, Used Right*) documenta que abas funcionam para
poucos agrupamentos claros, que conteúdo não padrão deve ser suplementar, que
listas de abas empilhadas destroem a memória espacial e que abas não servem
para comparar dados entre painéis; a literatura de divulgação progressiva
sugere que um nível costuma bastar e que aprofundar demais piora a acurácia
(arXiv:2607.17598). Hoje `RoleFormView` embute `RolePrivilegePageView` e
`ConfigurationPageView` embute um `FormView` por aba, sem controle de
profundidade em `HasTabSheetCreator`.

**Alternativa rejeitada:** permitir N níveis "enquanto o Vaadin suportar" - o
custo é o usuário se perder na hierarquia e a barra de abas virar carrossel.

### D-17: Responsividade com breakpoints canônicos e defaults progressivos

**Decisão:** os breakpoints canônicos são os do Lumo/Vaadin: XS < 640, S 640,
M 768, L 1024, XL 1440 px, expostos em uma única fonte (`ScreenSize` em
`IFormView` + documentação). `FormLayout` usa escala progressiva 1/2/4/6/6
colunas; `MapFormView` e `ConfigurationPageView` MUST NOT forçar uma única etapa
XSM. Larguras de diálogo, editor e painéis usam tamanho fluido com limite de
viewport (`clamp()`/`min()`/`max()`), nunca px fixo que cause overflow em
320 px. Componentes embutidos usam container queries quando disponíveis; a
matriz de teste é 320/360/640/768/1024/1440 px + 200% de zoom + RTL, com alvo de
toque mínimo de 24 px (WCAG 2.2).

**Justificativa:** a documentação oficial da Vaadin recomenda desenhar para
tamanhos fluidos e mobile-first, e ADR-056 já documenta os breakpoints do Lumo
(640/768/1024/1440); hoje `ScreenSize` usa 480/640/720/1080, `FormView` salta de
1 para 6 colunas em 640 px e map/config ficam em 1 coluna sempre. Wiener et al.
(arXiv:1511.01223) mostram que media queries globais não bastam para
componentes modulares, e WCAG 2.2 exige reflow em 320 px e zoom 200%.

**Alternativa rejeitada:** manter breakpoints próprios (480/640/720/1080) -
cria duas linguagens concorrentes e desalinha do Lumo.

### Pendências de aprovação e questões abertas

Este ADR consolida as decisões, mas as seguintes aprovações permanecem
separadas e MUST ser obtidas antes da implementação correspondente:

| Pendência | Detalhe | Onde |
|---|---|---|
| **Divergência de breakpoints** | 480/640/720/1080 (`ScreenSize` em `IFormView:38-48`) → 640/768/1024/1440 (ADR-056/Lumo). Alinha o código ao Lumo, mas altera comportamento responsivo existente e exige aprovação separada. | T-015 |
| **Remoção de TestBench** | `ia-core-view-test` e `ia-core-view` perdem a dependência Pro. OQ-VIEW-002 registra que não há licença válida e que a migração é obrigatória, mas a remoção exige aprovação explícita do usuário após o mapeamento dos testes. | T-044 |
| **Dependências de teste** | ArchUnit (`archunit-junit5`) e axe-core são novas dependências de teste e exigem aprovação (AGENTS.md). | T-042, T-043 |
| **OQ-VIEW-005** | Formato da design spec legível por máquina: DESIGN.md (prosa + tokens) ou JSON DTCG puro + catálogo YAML. | T-025 |
| **OQ-VIEW-006** | Periodicidade do drift detection: build de todo módulo view ou job periódico. | T-045 |
| **Aceite deste ADR** | Aceito pelo usuário em 2026-12-23. | T-004 |

## Consequências

### Positivas

- ✅ Uma única linguagem visual e semântica (`--ia-*`), com fonte única de
  verdade em CSS e sem duplicação em Java.
- ✅ Conformidade verificável por build/CI: tokens, i18n, responsividade,
  componentes, acessibilidade e drift deixam de depender de revisão manual.
- ✅ Uso comercial gratuito preservado: nenhum componente Pro, nenhuma
  dependência comercial obrigatória.
- ✅ MD3 promovido a tema suportado com paridade de variantes, mantendo Lumo
  como default.
- ✅ Acessibilidade tratada como requisito de engenharia (WCAG 2.2 AA),
  combinando automação e revisão humana.
- ✅ Views mais previsíveis: anatomia padrão, abas com profundidade máxima 2,
  i18n por construção e responsividade mobile-first.
- ✅ Design system legível por humanos e por agentes, com detecção de drift.

### Negativas e custos

- ❌ **Impacto amplo:** as classes base são herdadas por 469 arquivos Java de
  produção; mudanças podem quebrar views concretas.
- ❌ **Migração:** views concretas passam a usar fábricas; a quebra de
  compatibilidade exige versão major (ADR-037) e guia de migração.
- ❌ **Novas dependências de teste:** ArchUnit e axe-core exigem aprovação.
- ❌ **Remoção de TestBench:** pode reduzir a cobertura E2E se os testes não
  forem mapeados para Browserless/Playwright.
- ❌ **Validadores heurísticos:** podem bloquear código correto até serem
  corrigidos.
- ❌ **Escopo amplo:** 40 tarefas em 5 fases.

### Mitigações

- Fases com dependências explícitas, gates por fase e testes de regressão antes
  de propagar (`tasks.md`).
- Criar as fábricas faltantes antes de migrar as views concretas.
- Corrigir e testar os validadores antes de ligá-los ao build.
- Mapear cada teste TestBench para Browserless/Playwright antes da remoção.
- Guia de migração das fábricas com nota de versão major.
- Rollback por fase: cada fase é aditiva ou reversível, exceto a remoção de
  TestBench, que só ocorre após o mapeamento e a aprovação.

### Neutras

- Nenhuma alteração de banco de dados, de módulos ou de contratos de negócio
  das views.
- Lumo permanece default neste ciclo; Aura continua em avaliação futura.

## Links

- Related ADRs: ADR-003 (Translator/i18n), ADR-008 (MVVM), ADR-012 (testes),
  ADR-014 (Javadoc), ADR-016 (práticas de ADR), ADR-037 (Semantic Versioning),
  ADR-040 (constantes CAMPOS), ADR-052 (MADR/RFC 2119), ADR-056 (CSS em
  componentes Vaadin), ADR-057 (WCAG 2.2), ADR-099 (coleções em formulários),
  ADR-100 (padronização de componentes de view), ADR-101 (construção de views
  CRUD)
- Linked OpenSpec change: ia-core-view-ui-standardization
- AIUP: `docs/use_cases/UC-085-melhorias-visuais.md`,
  `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md`,
  `docs/test_cases/TC-CDU085-melhorias-visuais.md`
- Design system: `docs/design-system/`, `docs/ui/`
- Change docs: `openspec/changes/ia-core-view-ui-standardization/proposal.md`,
  `design.md`, `specs/view-ui-standardization/spec.md`, `literature-review.md`,
  `tasks.md`

## Referências

### Standards e especificações

1. W3C. *Web Content Accessibility Guidelines (WCAG) 2.2*. W3C
   Recommendation, 2023. https://www.w3.org/TR/WCAG22/
2. W3C. *WAI-ARIA Authoring Practices Guide (APG)*.
   https://www.w3.org/WAI/ARIA/apg/
3. W3C Design Tokens Community Group. *Design Tokens Format Module 2025.10*.
   https://tr.designtokens.org/format/
4. ISO. *ISO 9241-210: Ergonomics of human-system interaction - Human-centred
   design for interactive systems*.
5. Material Design. *Material Design 3 (M3)*. https://m3.material.io/
6. IETF. *RFC 2119* e *RFC 8174* - palavras-chave normativas.

### Documentação oficial da Vaadin

7. Vaadin. *Components* (Vaadin 25). https://vaadin.com/docs/latest/components
8. Vaadin. *Styling Vaadin Components*.
   https://vaadin.com/docs/latest/styling/styling-components
9. Vaadin. *Themes & Base Styles* (Aura default, Lumo).
   https://vaadin.com/docs/latest/styling/themes
10. Vaadin. *Lumo Theme Reference*.
    https://vaadin.com/docs/latest/styling/themes/lumo
11. Vaadin. *Responsiveness*.
    https://vaadin.com/docs/latest/designing-apps/responsiveness
12. Vaadin. *Accessibility in the Vaadin Platform*.
    https://vaadin.com/accessibility
13. Vaadin. *Pricing: Free, Pro and Enterprise*. https://vaadin.com/pricing
14. Vaadin. *web-components* (licenças core vs Pro).
    https://github.com/vaadin/web-components

### Literatura acadêmica e profissional

15. Nielsen, J. *10 Usability Heuristics for User Interface Design*. NN/g,
    1994 (rev. 2024).
    https://www.nngroup.com/articles/ten-usability-heuristics/
16. Nielsen, J.; Molich, R. *Heuristic evaluation of user interfaces*. CHI '90.
    DOI 10.1145/97243.97281.
17. Grudin, J. (ed.) *Coordinating user interfaces for consistency*. 1989.
    DOI 10.1145/67900.67910.
18. *Managing the use of style guides in an organisational setting*. Interacting
    with Computers, 1999. DOI 10.1016/S0953-5438(98)00069-1.
19. Lamine, Y.; Cheng, J. *Understanding and supporting design systems
    practice*. arXiv:2205.10713, 2022.
20. *Maximizing the Value of Enterprise Human-Computer Interaction Standards*.
    arXiv:2105.05375, 2021.
21. *Enhancing Usability Through Cross-Enterprise Design Standards: The Luxce
    Model*. 2023. DOI 10.1177/21695067231192570.
22. Frost, B. *Atomic Design*. 2016.
23. Kholmatova, A. *Design Systems*. 2017.
24. Sunwall, E. *Tabs, Used Right*. Nielsen Norman Group, 2024 (rev. 2026).
    https://www.nngroup.com/articles/tabs-used-right/

### Evidências arXiv complementares (2026-12-23)

25. Silva, L.; Rocha, T.; Davila, N.; Pinto, G. *Design-System-Aware Development
    with AI*. SBES Industry 2026. arXiv:2607.13156.
26. Yuan, M. et al. *DesignEvo: Recovering and Tracking Repository-Level
    Implemented Design Systems Across Commits*. arXiv:2611.32020, 2026.
27. Cho, S.; Park, C. *OGen: Ontology-Grounded Generative UI in Enterprise
    Design Systems via Knowledge Graphs*. arXiv:2612.34248, 2026.
28. Wei, J.; Maalej, W. *DesignSpecs: A DESIGN.md Dataset of Visual Design
    Specifications for AI Agents*. arXiv:2611.17713, 2026.
29. Gao, J. *Affora: A Design System for Agent-Friendly Interfaces*.
    arXiv:2609.19125, 2026.
30. He, Y.; Zhao, Y.; Wang, J.; Chen, H. *Is Progressive Disclosure All You Need
    for Long-Context Agents?* arXiv:2607.17598, 2026.
31. Yadav, K. *Runtime BiDi Structural Verification Catches Right-to-Left
    Layout Defects that Accessibility, Actionability, and Logical-Property
    Linting Miss*. arXiv:2610.32934, 2026.
32. Wiener, L.; Ekholm, T.; Haller, P. *Modular Responsive Web Design using
    Element Queries*. arXiv:1511.01223, 2015.
33. Inal, Y.; Shalawadi, S.; Papachristos, E. *Legally Mandated, but Still
    Inaccessible: Digital Tensions in Older Adults' Use of Norwegian Web
    Services*. arXiv:2608.12552, 2026.
34. *CodeA11y: Making AI Coding Assistants Useful for Accessible Web
    Development*. arXiv:2502.10884, 2025.
35. *DesignBench: A Comprehensive Benchmark for MLLM-based Front-end Code
    Generation*. arXiv:2506.06251, 2025.
