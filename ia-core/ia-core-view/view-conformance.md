# Gate de conformidade da camada view (`view-conformance`)

O profile Maven `view-conformance` de `ia-core-view` liga os validadores de
conformidade da camada view ao build. Ele roda os validadores estáticos sobre
`src/main/java` e falha o build em violação.

Rastreabilidade: T-041, UC-085, RN-VIEW-001, TC-CDU085-002, D-09 do design da
change `ia-core-view-ui-standardization`.

## Como executar

```bash
# a partir da raiz do reator (diretório do mvnw)
./mvnw -o -pl ia-core-view -Pview-conformance verify
```

- `-o` roda offline (tudo já está no repositório local). Omita em CI.
- O profile restringe o surefire a cinco alvos:
  - `ViewConformanceGate` - roda `ViewI18nValidator`, `ViewComponentValidator`
    e `ViewResponsivenessValidator` sobre `src/main/java` e compara o resultado
    com o baseline;
  - `ViewAccessibilityGate` - gate de acessibilidade WCAG 2.2 A/AA das views
    representativas no Browserless Testing (ver
    [Gate de acessibilidade](#gate-de-acessibilidade-wcag-22-aa-t-043));
  - `WcagContrastTest` - contraste AA dos pares de tokens do tema;
  - `ViewAccessibilityValidatorTest` - o `ViewAccessibilityValidator` valida
    componentes em runtime, não fontes, então é exercised pelos testes de cada
    regra (incluindo os casos de severidade ERROR);
  - `ViewArchitectureTest` - regras estruturais ArchUnit descritas em
    [Regras de arquitetura](#regras-de-arquitetura-archunit-t-042).
- Toda violação dos validadores estáticos é tratada como ERROR.
- Não use `-DskipTests` no job do gate: o surefire é quem executa o gate.

Properties opcionais (úteis para depurar o gate):

| Property | Default | Uso |
|---|---|---|
| `view.conformance.sources` | `src/main/java` | diretório de fontes varrido |
| `view.conformance.baseline` | `view-conformance-baseline.txt` | arquivo de baseline |
| `view.conformance.updateBaseline` | `false` | regrava o baseline a partir do código atual |

## Baseline ratchet

O baseline vive em `ia-core-view/view-conformance-baseline.txt` e registra as
violações já aceitas:

```text
# ratchet-floor: I18N=25 COMPONENT=2 RESPONSIVENESS=1
I18N src/main/java/.../PageView.java:205 View model não disponível
COMPONENT src/main/java/.../DefaultHomePageView.java:10 PageView não estende ...
RESPONSIVENESS src/main/java/.../AttachmentFormView.java:26 FormView sem ...
```

Regras do ratchet:

1. **Violação nova** (fora do baseline) **falha** o gate com arquivo, linha e
   mensagem.
2. **Redução é permitida e registrada**: quando uma violação é corrigida, o
   build passa e o log mostra `reducao registrada: N entrada(s)...`.
3. **Crescimento só com justificativa documentada**: o baseline não pode passar
   do piso (`ratchet-floor`) sem uma linha
   `# JUSTIFICATION(<I18N|COMPONENT|RESPONSIVENESS>): <motivo>` no cabeçalho.
4. As entradas casam por arquivo + detalhe da violação. O número da linha é
   informativo: mover código não invalida o baseline.
5. O baseline nunca é editado à mão para "passar". Alterá-lo exige correção
   real (redução) ou justificativa (crescimento), revisada no pull request.

## Como atualizar o baseline

```bash
./mvnw -o -pl ia-core-view -Pview-conformance verify \
  -Dview.conformance.updateBaseline=true
```

- **Após corrigir violações (redução):** o comando regrava o baseline e desce o
  piso para travar a redução - o número não pode voltar a subir sem
  justificativa.
- **Para aceitar uma violação nova (crescimento):** antes de rodar o comando,
  adicione ao cabeçalho do baseline
  `# JUSTIFICATION(<TIPO>): <motivo>`. Sem a justificativa a atualização falha
  de propósito.
- O baseline inicial foi gerado em 2026-12-23 com o comando acima: 25 I18N,
  2 COMPONENT e 1 RESPONSIVENESS - os mesmos números do Javadoc dos validadores.

## Regras de arquitetura (ArchUnit, T-042)

O `ViewArchitectureTest` complementa os validadores com regras estruturais
sobre o bytecode das views (`target/classes`):

| Regra | Verifica |
|---|---|
| R1 | `*PageView`/`*FormView`/`*ListView` concretas são assignáveis a `IPageView`/`IFormView`/`IListView` (estendem a base) |
| R2 | Nenhum construtor de componente Vaadin com fábrica `Has*Creator` fora dos pacotes `components.properties` e `components.dialog` |
| R3 | Nenhuma chamada de estilo inline (`Element.getStyle()` ou métodos de `Style`) |
| R4 | Classes base compartilhadas (`com.ia.core.view..`) sem constantes `LUMO_*`, exceto `ViewVariant` e `LumoThemeStrategy` |

Cada regra tem um caso conforme e um caso violador em fixtures dedicadas,
avaliados pela mesma `ArchRule` do código de produção - a violação é
demonstrada, não apenas descrita.

O teste importa o `ia-core-view` e os módulos `ia-core-*-view` que já estejam
compilados ao lado dele no reator. Em um checkout limpo onde só o
`ia-core-view` foi compilado, os demais módulos são registrados no log e
ignorados.

As violações aceitas ficam no baseline documentado item a item no Javadoc e
nos mapas `*_BASELINE` do teste (nunca em bloco): 4 entradas em R1
(`DefaultHomePageView`, `ConstrucaoPageView`, `DialogoPageView`,
`ValidacaoPageView`) e 8 classes em R2 (biblioteca base e `CheckboxGroup` em
`RoleFormView`/`UserFormView`), todas com dono e justificativa. R3 e R4 têm
baseline vazio: as 15 ocorrências de estilo inline foram movidas para classes
em `themes/core/view-styles.css` (LoginView, SecuredMenuView,
FrameDialogViewFactory, FilterRequestView). O teste falha quando uma entrada do
baseline deixa de violar a regra, forçando a remoção da dívida corrigida
(ratchet).

## Gate de acessibilidade WCAG 2.2 AA (T-043)

O `ViewAccessibilityGate` renderiza views representativas no Browserless
Testing e falha o build em violação WCAG 2.2 A/AA detectável sem navegador:

- `PageView` completa: toolbar de ações (com a aba da toolbar anexada pelo
  ciclo `beforeClientResponse`), `FormView` com campos rotulados e `ListView`
  (Grid) com itens;
- `HelpDialog` (`HelpDialogViewFactory`);
- `ExceptionDialog` (`ExceptionDialogViewFactory`);
- notificação (`HasNotificationCreator`).

Cada view é verificada pelo `WcagDomChecker` (DOM/ARIA) e pelo
`ViewAccessibilityValidator` (componentes). O `WcagContrastTest` cobre o
contraste dos tokens no mesmo profile. O relatório da execução é gravado em
`ia-core-view/target/wcag-accessibility-report.md`.

### Dependência de acessibilidade: axe-core não roda no Browserless

O axe-core é uma biblioteca **JavaScript**: precisa de um navegador real para
construir o DOM do cliente, computar layout/estilos e executar as regras. O
Browserless Testing executa a UI Vaadin na JVM, sem motor JavaScript - os
efeitos de cliente são apenas registrados (`ExecutedJavaScript`), não
executados. Também não há checker de acessibilidade oficial da Vaadin nos
artefatos gratuitos usados pelo módulo: o auxílio de acessibilidade do Vaadin
pertence ao TestBench (comercial), removido na T-044 (ADR-105).

Por isso **nenhuma dependência nova foi adicionada**: a alternativa aprovada
para este caso - asserções de DOM/ARIA - não exige biblioteca externa e roda
sobre o Browserless Testing que o módulo já usa. O `WcagDomChecker` implementa
as regras abaixo sobre a árvore de `Element` do servidor, sem jsoup e sem
JavaScript.

### Regras verificadas e critérios WCAG

| Regra | Critério WCAG 2.2 | Nível |
|---|---|---|
| `button-name` | 4.1.2 Name, Role, Value | A |
| `link-name` | 2.4.4 Link Purpose, 4.1.2 | A |
| `label` | 1.3.1 Info and Relationships, 3.3.2 Labels or Instructions, 4.1.2 | A |
| `image-alt` | 1.1.1 Non-text Content | A |
| `dialog-name` | 4.1.2 Name, Role, Value | A |
| `aria-valid-attr-value` | 4.1.2 Name, Role, Value | A |
| `aria-reference` | 4.1.2 Name, Role, Value | A |
| `aria-live-region` | 4.1.3 Status Messages | AA |
| `aria-hidden-focus` | 4.1.2 Name, Role, Value | A |
| `tabindex-positive` | 2.4.3 Focus Order | A |
| `heading-empty` | 1.3.1 Info and Relationships | A |
| `WcagContrastTest` (tokens) | 1.4.3 Contrast (Minimum) | AA |
| `ViewAccessibilityValidator` | 4.1.2 (rótulo de botão/campo, `aria-live`, `role`) | A |

### Exclusões justificadas (não verificáveis no Browserless)

| Critério | Motivo | Cobertura |
|---|---|---|
| 1.4.3 Contrast (Minimum) no DOM renderizado | exige estilos computados e layout do navegador | `WcagContrastTest` verifica os pares de tokens nas 4 combinações de tema/aparência, com par e ratio na mensagem; contraste do DOM renderizado fica na revisão manual (T-046) |
| 1.4.4 Resize Text, 1.4.10 Reflow | exige layout e viewport real | matriz de responsividade 320-1440 px, 200% zoom e RTL da T-048 |
| 1.4.1 Use of Color, 1.4.11 Non-text Contrast | exige estilos computados | tokens (`WcagContrastTest`) + revisão manual |
| 2.4.7 Focus Visible | exige renderização do foco no navegador | CSS de `:focus-visible` coberto pelos E2E de ajuda; revisão manual (T-046) |
| 2.5.8 Target Size (Minimum) | exige layout e medição de alvo | matriz de alvos de toque da T-048 |
| 2.1.1 Keyboard, 2.1.2 No Keyboard Trap | o Browserless não despacha eventos reais de teclado | ordem de foco parcial (`tabindex` positivo); revisão manual de teclado (T-046) e Playwright quando necessário |
| 2.3.3 Animation from Interactions | depende de `prefers-reduced-motion` no cliente | CSS de reduced motion verificado nos E2E de ajuda |
| 2.4.2 Page Titled, 3.1.1 Language of Page | pertencem ao documento (`index.html`), não à árvore da view | configuração da aplicação |
| 4.1.3 na notificação | o `aria-live` do card é aplicado pelo web component no cliente | o gate verifica o texto anunciado e a propriedade `assertive` (contrato da live region) |
| Células e linhas do `Grid` | renderizadas no cliente pela web component | o gate verifica o elemento `vaadin-grid` e seus atributos |
| 2.5.3 Label in Name | exige comparação com o nome acessível computado no navegador | revisão manual |

O gate automatizado **não declara AA sozinho**: a revisão manual de teclado,
foco e leitor de tela das views de referência continua obrigatória (AF-12,
T-046 / VIW_024).

### Baseline e limitações conhecidas (item a item)

Nenhuma violação das views de referência ficou suprimida: as encontradas foram
corrigidas (abaixo). Os itens que o gate não alcança ficam registrados um a um:

| Item | Justificativa | Dono |
|---|---|---|
| Ícones fechar/maximizar do `DialogHeaderBar` | são `Icon` com listener de clique: não têm `role`/`tabindex` no DOM, então não são detectáveis como widget; a correção exige redesenho visual e rótulos traduzidos | T-046 (revisão manual de teclado) |
| Contraste do DOM renderizado | exige navegador (ver exclusões) | T-046 / Playwright futuro |
| Notificação: `aria-live` do card | aplicado pelo web component no cliente | T-046 com leitor de tela |

### Correções feitas a partir do gate

- `PageView.createActionButton` - os botões de ação da toolbar eram somente
  ícone, sem nome acessível e sem tooltip (o `label` da ação era `null`). Agora
  recebem `aria-label` (label da ação, descrição de ajuda ou rótulo padrão) e
  tooltip. Regra `button-name`, WCAG 4.1.2.
- `ViewAccessibilityValidator` - no Vaadin 25, `TextField.setAriaLabel` grava a
  propriedade `accessibleName`, não o atributo `aria-label`. O validador passou
  a considerar `aria-label`, `accessibleName` e `accessibleNameRef`.
- `ViewI18nValidator` - o padrão de literal consumia a aspa de fechamento de um
  literal vazio como abertura do próximo, gerando uma violação fantasma em
  `ListView.java` (`", Objects.toString(item, "`). O tokenizer agora casa
  literais vazios e a filtragem por tamanho continua no teste do texto.

### Evidência da execução (2026-12-23)

Relatório gerado em `target/wcag-accessibility-report.md`:

```text
## Notificação
- elementos verificados: 1
- violações WCAG: 0
- erros do ViewAccessibilityValidator: 0
## HelpDialog
- elementos verificados: 7
- violações WCAG: 0
- erros do ViewAccessibilityValidator: 0
## PageView com formulário e lista
- elementos verificados: 44
- violações WCAG: 0
- erros do ViewAccessibilityValidator: 0
## ExceptionDialog
- elementos verificados: 19
- violações WCAG: 0
- erros do ViewAccessibilityValidator: 0
## Controle negativo: botão sem rótulo
- resultado: FALHA detectada, como esperado
- violações: button-name [WCAG 4.1.2 Name, Role, Value (A)] div/vaadin-button[0]:
  botão sem nome acessível (texto, aria-label ou aria-labelledby)
```

Experimento de injeção:

1. `./mvnw -o -pl ia-core-view -Pview-conformance verify` → `BUILD SUCCESS`
   (40 testes).
2. Injetando `new Button()` (sem texto e sem `aria-label`) no formulário de
   referência → `BUILD FAILURE`:
   `button-name [WCAG 4.1.2 Name, Role, Value (A)] .../form-view[1]/vaadin-form-layout[1]/vaadin-button[3]: botão sem nome acessível`.
3. Removendo o botão → `BUILD SUCCESS` (40 testes, 0 falhas).

## CI

O job `view-conformance` do workflow
`ia-core/.github/workflows/view-conformance.yml` roda o profile a cada push e
pull request:

```bash
./mvnw -B -pl ia-core-view -am -DskipTests install   # dependências do reator
./mvnw -B -pl ia-core-view -Pview-conformance verify # gate
```

Os relatórios do surefire são publicados como artefato quando o job falha.

## Validação do gate

Experimento de 2026-12-23 (registrado na task T-041):

1. Com o baseline atual: `BUILD SUCCESS`.
2. Injetando `ConformanceExperimentView` com uma string de UI literal:
   `BUILD FAILURE` apontando `I18N ...ConformanceExperimentView.java:11 Titulo
   do experimento sem Translator`.
3. Removendo o arquivo: `BUILD SUCCESS`.
4. Entrada extra no baseline sem justificativa: falha com
   `Baseline de I18N cresceu de 25 para 26 sem '# JUSTIFICATION(I18N)...'`.
5. Com a justificativa: passa e registra a redução da entrada que não existe no
   código.
