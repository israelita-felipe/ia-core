# Diretriz de Abas (`TabSheet`)

Vinculado a: [UC-085 - Melhorias Visuais](../use_cases/UC-085-melhorias-visuais.md)
Regra: VIW_020 - HierarquiaAbasProfundidadeMaximaRule ([RN-VIEW-001](../business-rules/RN-VIEW-001-MelhoriasVisuais.md))
Caso de teste: TC-CDU085-005 - Padronização de Componentes de View ([TC-CDU085](../test_cases/TC-CDU085-melhorias-visuais.md))
Change: `ia-core-view-ui-standardization` (task T-026, decisão D-16)

> Este documento é a diretriz de organização, hierarquia e auditoria de abas da
> camada view do ia-core. Ele detalha a decisão D-16 do `design.md` a partir da
> evidência da revisão de literatura (§9.1) e de ADR-101 §12, e registra a
> auditoria de todas as `TabSheet` dos seis módulos view. As regras A-01 a A-12
> são aplicadas pelo validador de hierarquia de abas (T-035), pelas regras
> ArchUnit (T-027) e pelos testes browserless (T-047).

## Metadados

| Campo | Valor |
|-------|-------|
| Documento | Diretriz de abas da camada view |
| Versão | 1.0 |
| Status | Proposto - aguardando revisão do usuário |
| Data | 2026-12-23 |
| Base | Vaadin 25.x (componente `TabSheet`, tier gratuito), Lumo como tema padrão |
| Código verificado | Seis módulos `ia-core-*-view` em 2026-12-23 |
| ADRs | ADR-101 §12 (diretriz de formulários com abas), ADR-056, ADR-057, ADR-100 |
| Decisão de design | D-16 do [design.md](../../openspec/changes/ia-core-view-ui-standardization/design.md) |
| Evidência | [literature-review.md §9.1](../../openspec/changes/ia-core-view-ui-standardization/literature-review.md) |
| Change / task | `ia-core-view-ui-standardization` / T-026 |

## 1. Escopo

- Aplica-se a toda `TabSheet` criada na camada view do ia-core: abas de conteúdo
  de páginas, formulários e diálogos, e abas de toolbar de ações.
- Aplica-se aos seis módulos view de produção (`ia-core-view`,
  `ia-core-security-view`, `ia-core-quartz-view`, `ia-core-llm-view`,
  `ia-core-communication-view`, `ia-core-flyway-view`) e a
  `ia-core-view-test`.
- Não cobre `Tabs` isolado (menu, seleção de seção sem painel), `Accordion` nem
  `Details`: esses componentes são justamente as alternativas quando abas não
  são o padrão correto.
- A criação de `TabSheet` deve passar por `HasTabSheetCreator.createTabSheet()`
  (D-04); a instanciação crua `new TabSheet()` fica restrita ao pacote de
  fábricas.

## 2. Modelo de níveis

Uma **jornada de UI** é tudo o que o usuário alcança sem sair do contexto atual:
a rota/página, os diálogos que ela abre e o conteúdo embutido nesses diálogos.

| Nível | Definição | Exemplo |
|-------|-----------|---------|
| Nível 0 - toolbar | `TabSheet` que agrupa **ações** da página. Não é nível de conteúdo. | Barra de ações de `PageView` (Novo, Editar, Copiar, Excluir, Relatórios, Filtros) |
| Nível 1 - contêiner | Abas que dividem o objeto principal da jornada. | Formulário de edição com abas "Privilégios"/"Usuários"; página de configuração com abas por módulo |
| Nível 2 - detalhe | Abas dentro de uma aba de nível 1, para detalhar uma única área. | Periodicidade dentro da aba "Periodicidade" da configuração do scheduler |
| Nível 3 | **Proibido.** | Abas dentro de uma aba de detalhe |

Substituições para o que seria nível 3: `Accordion`/`Details`, seções com título
(`H3`/`H4`), master-detail (lista + painel de detalhe) ou sub-rota.

## 3. Regras

Convenção normativa (RFC 2119/8174): **MUST** = obrigatório, **MUST NOT** =
proibido, **SHOULD** = recomendado, com justificativa registrada para exceção.

### A-01 - Profundidade máxima de 2 níveis de conteúdo

**MUST NOT** haver mais de dois níveis de abas de conteúdo por jornada (nível 1
contêiner → nível 2 detalhe). `TabSheet` de toolbar não conta como nível (A-03).

Evidência: NN/g "Tabs, Used Right" (uma única fileira; abas empilhadas destroem a
memória espacial); He et al. (arXiv:2607.17598) - um nível de divulgação
progressiva costuma bastar e o segundo nível nunca ajudou.

```text
✅ RolePageView (toolbar)
   └── diálogo de edição → RoleFormView: TabSheet nível 1
       └── aba "Usuários" → CheckboxGroup (sem nova TabSheet)

✅ SchedulerConfigFormView: TabSheet nível 1
   └── aba "Periodicidade" → PeriodicidadeFormView: TabSheet nível 2
       └── aba "Exceções" → seções com título (sem nova TabSheet)

❌ SchedulerConfigFormView (nível 1)
   └── aba "Periodicidade" → PeriodicidadeFormView (nível 2)
       └── aba "Exceções" → outra TabSheet (nível 3)
```

### A-02 - Um eixo por nível

Cada nível **MUST** agrupar por **um único critério** (eixo). O nível 1 divide o
objeto em áreas funcionais; o nível 2 detalha **uma** dessas áreas. **MUST NOT**
misturar critérios no mesmo nível (campo + subformulário + coleção, por exemplo).

Evidência: NN/g (agrupamento lógico; abas são categorias do mesmo tipo).

```text
✅ Eixo "coleções relacionadas": "Privilégios" | "Usuários"
✅ Eixo "aspectos do job": "Job" | "Estado" | "Dados"
✅ Eixo "módulo de configuração": "Segurança" | "Quartz" | "Comunicação"

❌ Eixo misto: "Classe do Job" (campo) | "Periodicidade" (subformulário) | "Triggers" (coleção)
❌ Mesmo eixo repetido: "Usuários" no nível 1 e "Usuários ativos" no nível 2
```

### A-03 - Toolbar não conta como nível, mas é distinta e única por página

O `TabSheet` de toolbar de ações **MUST** ser visualmente distinto das abas de
conteúdo (variante/classe de toolbar), **MUST** ser único por página e **MUST
NOT** conter conteúdo de formulário. Toolbar embutida em aba de conteúdo **MUST**
ser evitada: cada `PageView` embutida cria a sua própria toolbar, e duas
toolbars na mesma jornada violam a unicidade.

Evidência: NN/g (não misturar abas de navegação e abas de conteúdo na mesma
página).

```text
✅ PageView: uma TabSheet de toolbar com botões; abas de conteúdo em outro componente.
✅ Aba de coleção: lista + ações próprias como botões de seção, sem segunda TabSheet.

❌ RoleFormView (nível 1) → aba "Privilégios" → RolePrivilegePageView → segunda TabSheet de toolbar.
❌ Toolbar com TextField, ComboBox ou qualquer campo de formulário.
```

### A-04 - Até 7 abas por nível

Um nível **MUST NOT** passar de 7 abas. Acima disso, agrupar por navegação
lateral, seções ou sub-rota. Poucas abas (2-3) são preferíveis a muitas; 5-7 é o
limite prático quando as abas são realmente necessárias.

Evidência: NN/g (abas funcionam para poucos agrupamentos claros).

```text
✅ 3 abas: "Job" | "Estado" | "Dados"

❌ Página de configuração com 12 módulos → 12 abas (usar lista lateral + painel)
```

### A-05 - Conteúdo crítico na primeira aba

O conteúdo mais importante **MUST** estar na primeira aba, que é a selecionada
por padrão. Abas que não a principal **SHOULD** conter conteúdo suplementar.
Uma aba de coleção nunca deve ser a primeira sem uma aba de identificação antes.

Evidência: NN/g (conteúdo mais usado primeiro e selecionado por padrão);
ADR-101 §12 (aba principal primeiro).

```text
✅ Primeira aba: identificação + dados escalares da entidade
✅ Primeira aba: "Básico" em PeriodicidadeFormView

❌ Primeira aba: coleção de privilégios, antes de qualquer identificação
❌ Primeira aba: dados raramente consultados
```

### A-06 - Abas para pares de conteúdo, não para sequência

Abas **MUST** ser usadas para conteúdos alternativos do mesmo nível. Um fluxo
com dependência de ordem (etapas) **MUST** usar wizard/steps, não abas.

Evidência: NN/g; ADR-101 §12.

```text
✅ Pares: "Dados cadastrais" | "Contatos" | "Anexos"
✅ Pares: "Recorrência" | "Exceções"

❌ Sequência: "Passo 1 - Dados" → "Passo 2 - Endereço" → "Passo 3 - Confirmação"
```

### A-07 - Não usar abas para comparação

Quando o usuário precisa ver informações de dois painéis ao mesmo tempo, **MUST**
usar página única com seções (ou master-detail), nunca abas.

Evidência: NN/g (abas escondem conteúdo por definição).

```text
✅ Comparar duas versões de configuração: duas seções lado a lado.

❌ Duas abas "Configuração atual" | "Configuração nova" para o usuário comparar.
```

### A-08 - Formulário curto sem abas

Formulário com menos de 10 campos escalares e sem coleções **MUST NOT** usar
abas; usar `FormLayout` simples e, no máximo, seções com título.

Evidência: ADR-101 §12; Einfeldt & Degbelo (arXiv:2102.02510) - em formulários
curtos não há diferença entre abas e scroll.

```text
✅ 6 campos + 0 coleções → FormLayout com seções.

❌ 4 campos em 3 abas.
✅ 11 campos somente leitura → abas permitidas (ADR-101 §12), mas seções são preferíveis.
```

### A-09 - Mobile: scroll e Accordion

Abaixo de 640 px, as abas **MUST** manter scroll horizontal (comportamento nativo
de `Tabs`) e o aninhamento **MUST** ser substituído por `Accordion`/`Details`.

Evidência: NN/g (em mobile, Accordion costuma funcionar melhor que abas);
Vaadin Tabs (scroll nativo).

```text
✅ Mobile: "Job | Estado | Dados" com scroll horizontal
✅ Mobile: conteúdo da aba nível 2 vira Accordion dentro da aba nível 1

❌ Mobile: TabSheet dentro de TabSheet
❌ Mobile: abas quebrando em várias linhas ou escondidas sem scroll
```

### A-10 - Rótulos curtos, i18n, sem caixa alta, ícone só com texto

Rótulos **MUST** vir do Translator (ADR-003), ter 1-2 palavras e **MUST NOT**
estar em caixa alta. Ícone **MUST** acompanhar texto; aba só com ícone é
proibida.

Evidência: NN/g (rótulos curtos e descritivos); ADR-101 §12 (acessibilidade 1-2).

```text
✅ $(PrivilegeTranslator.PRIVILEGE) → "Privilégio"
✅ $(QuartzJobTranslator.JOB_STATE) → "Estado da Tarefa" (2 palavras)

❌ "SCHEDULER TRIGGER CONFIGURATION" (4 palavras, caixa alta)
❌ Tab com ícone e sem rótulo
```

### A-11 - Alta frequência primeiro, seleção preservada, lazy-load

A aba mais usada **MUST** ser a primeira e selecionada por padrão. A seleção
**MUST** ser preservada quando a view for recriada/atualizada. Abas pesadas
(grids, formulários embutidos) **SHOULD** carregar sob demanda no primeiro
acesso, não na construção da view.

Evidência: NN/g; DesignEvo (drift); D-16.

```text
✅ tabSheet.addSelectedChangeListener(...) carregando conteúdo na primeira seleção
✅ seleção salva em campo e restaurada em refreshButtons()/recriação

❌ Criar as N abas e todo o conteúdo no createLayout, mesmo as nunca abertas
❌ Reabrir o diálogo e voltar sempre para a primeira aba
```

### A-12 - Acessibilidade (WCAG 2.2 / WAI-ARIA APG)

O `TabSheet` **MUST** garantir: navegação por teclado (setas, `Home`/`End`,
`Enter`/`Espaço`), foco visível, rótulos únicos e painel associado à aba
(`role=tab`/`tabpanel`, `aria-controls`). O componente Vaadin fornece o
comportamento nativo; a view **MUST NOT** quebrá-lo (remover foco, duplicar
rótulos, trocar o painel sem manter a associação) e **SHOULD** ser validada por
teste browserless.

Evidência: NN/g; WAI-ARIA APG; ADR-057 (WCAG 2.2 AA); ADR-101 §12
(acessibilidade).

```text
✅ TabSheet nativo com <NativeLabel> nos rótulos e ícone junto do texto
✅ Um painel por aba, mantendo a associação ao selecionar
✅ Teste browserless: setas + Home/End + Enter/Espaço

❌ outline: none sem substituto
❌ dois rótulos "Dados" em abas diferentes
❌ setSelectedTab trocando o painel para outro componente não associado
```

## 4. Relação com ADR-101 §12

| Regra do ADR-101 §12 | Situação neste documento | Observação |
|---|---|---|
| Aba principal (primeira) com escalares apenas | A-05 detalha | ADR §12 pressupõe uma aba principal; RoleFormView/UserFormView não têm |
| Aba por coleção com `CollectionPageView` | Mantida | Gera toolbar aninhada quando a coleção é `PageView` (A-03) |
| Aba por subformulário com `PageView` embutido | Mantida com restrição | O `PageView` embutido traz a própria toolbar `TabSheet` |
| Nome das abas via Translator | A-10 detalha | Inclui a regra de 1-2 palavras e caixa |
| Ícones `VaadinIcon` | A-10 detalha | Ícone sempre junto do texto |
| Ordem: principal, coleções alfabéticas, subformulários | A-02/A-05 detalham | Diverge em `SchedulerConfigFormView` |
| Acessibilidade (títulos, ícones, foco, contraste, estado ativo) | A-12 detalha | Comportamento nativo do Vaadin; falta teste |
| Responsividade (scroll/empilhamento < 640 px) | A-09 detalha | Accordion para aninhamento |

ADR-101 §12 continua válido para formulários com abas; esta diretriz não o
substitui, e nenhuma edição foi feita no ADR.

## 5. Auditoria das `TabSheet`

### 5.1 Método

```bash
grep -rn "TabSheet" ia-core/ia-core-*-view --include=*.java
grep -rn "new TabSheet\|createTabSheet()\|createTab(" ia-core/ia-core-*-view --include=*.java
```

Executado em 2026-12-23 sobre os seis módulos view (incluindo testes). Resultado:
64 ocorrências de `TabSheet` em 11 arquivos e 33 ocorrências de
`createTab(`/`createTabSheet()` em 8 arquivos. Os módulos `ia-core-llm-view`,
`ia-core-communication-view` e `ia-core-flyway-view` não têm nenhuma ocorrência.

### 5.2 Cobertura do grep (todas as ocorrências)

| Módulo | Arquivo | `TabSheet` (linhas) | `createTab(` / `createTabSheet()` (linhas) |
|---|---|---|---|
| ia-core-view | `components/configuracao/page/ConfigurationPageView.java` | 8, 49 | 49, 57 |
| ia-core-view | `components/configuracao/page/ConfigurationTabView.java` | - (nenhuma) | - |
| ia-core-view | `components/form/IFormView.java` | 15, 33 | - |
| ia-core-view | `components/page/IPageView.java` | 30, 67 | - |
| ia-core-view | `components/page/PageView.java` | 26, 38, 60, 90, 261, 262 | 262, 283 |
| ia-core-view | `components/page/factory/PageLayout.java` | 45, 60, 64, 65 | - (`tabSheetCreator.apply` na linha 65) |
| ia-core-view | `properties/HasTabSheetCreator.java` | 8, 11, 15, 55, 57, 62, 72, 74, 80, 92, 94, 100, 112, 114, 115 | 22, 35, 48, 62, 63, 80, 82, 100, 102, 114, 115 |
| ia-core-security-view | `role/form/RoleFormView.java` | 25, 38, 52 | 52, 91, 111 |
| ia-core-security-view | `user/form/UserFormView.java` | 26, 41, 113 | 113, 141, 163 |
| ia-core-quartz-view | `job/form/QuartzJobFormView.java` | 12, 26, 44, 47, 48, 51, 56, 61, 65 | 48, 51, 56, 61 |
| ia-core-quartz-view | `periodicidade/form/PeriodicidadeFormView.java` | 11, 26, 136, 139, 140, 143, 148, 153, 157 | 140, 143, 148, 153 |
| ia-core-quartz-view | `quartz/form/SchedulerConfigFormView.java` | 21, 36, 51, 64, 65, 66, 69, 72, 75 | 65, 66, 69, 72 |
| ia-core-llm-view | - | 0 | 0 |
| ia-core-communication-view | - | 0 | 0 |
| ia-core-flyway-view | - | 0 | 0 |

Total de `TabSheet` de UI em runtime: **7 pontos de criação** - 1 toolbar na base
`PageView` (herdada por todas as páginas e coleções) e 6 `TabSheet` de conteúdo
(`ConfigurationPageView`, `RoleFormView`, `UserFormView`,
`SchedulerConfigFormView`, `QuartzJobFormView`, `PeriodicidadeFormView`). A
fábrica `HasTabSheetCreator` e o caminho de toolbar de `PageLayout` completam os
9 locais de criação inventariados.

Legenda de conformidade: ✅ conforme · ⚠️ conforme com ressalva · ❌ divergente.

### 5.3 Inventário auditado

| # | Módulo | Classe:linha | Classificação | Nível (abas) | Rótulos / i18n | Ordem | Lazy-load / seleção | Conformidade |
|---|---|---|---|---|---|---|---|---|
| 1 | ia-core-view | `HasTabSheetCreator.java:114-117` | Fábrica/base (sem UI) | n/a | n/a | n/a | ❌ Não oferece profundidade, variante, lazy-load nem seleção | ⚠️ Base sem controle (T-027) |
| 2 | ia-core-view | `PageView.java:261-270` (uso 303-305, 327; `createTab` 283) | Toolbar (nível 0) | Grupos de ação: 3 por padrão (ações, relatórios, filtros) | ✅ `$(group)` via Translator, 1 palavra | ⚠️ Ordem de inserção das ações; filtro por último | ❌ Conteúdo criado no layout; ❌ sem seleção explícita | ⚠️ A-03 sem variante visual |
| 3 | ia-core-view | `PageLayout.java:45, 60-68` | Toolbar (código morto, sem chamadores) | n/a | n/a | n/a | n/a | ⚠️ API duplicada de toolbar |
| 4 | ia-core-view | `ConfigurationPageView.java:49-59` | Conteúdo nível 1 | N = módulos de configuração (dinâmico) | ⚠️ `$(modulo)` depende de chave no bundle | ⚠️ Ordem do backend, não garantida | ❌ Constrói toda aba no layout; ❌ sem seleção | ❌ A-04 potencial, A-11 |
| 5 | ia-core-security-view | `RoleFormView.java:52, 91, 111` | Conteúdo nível 1 + toolbar aninhada | 2 ("Privilégio", "Usuário") | ✅ 1 palavra, Translator | ⚠️ Primeira aba é coleção, sem aba de identificação | ❌ Eager; ❌ sem seleção | ❌ A-03, A-05, ADR-101 §12 |
| 6 | ia-core-security-view | `UserFormView.java:113, 141, 163` | Conteúdo nível 1 + toolbar aninhada | 2 ("Privilégio", "Papel") | ✅ 1 palavra, Translator | ⚠️ Primeira aba é coleção | ❌ Eager; ❌ sem seleção | ❌ A-03, A-05, ADR-101 §12 |
| 7 | ia-core-quartz-view | `SchedulerConfigFormView.java:65-75` (nível 2 em 101-105; toolbar em 83-92) | Conteúdo nível 1, contendo nível 2 e toolbar | 3 | ⚠️ 2 rótulos com 3+ palavras | ❌ Eixos misturados; subformulário antes da coleção | ❌ Eager; ❌ sem seleção | ❌ A-02, A-10 |
| 8 | ia-core-quartz-view | `QuartzJobFormView.java:48-65` | Conteúdo nível 1 | 3 ("Job", "Estado", "Dados") | ✅ 1-2 palavras, Translator | ✅ Básico primeiro | ❌ Eager; ❌ sem seleção | ⚠️ Formulário somente leitura com abas |
| 9 | ia-core-quartz-view | `PeriodicidadeFormView.java:140-157` | Nível 2 quando embutida em SchedulerConfigFormView; nível 1 isolada | 3 ("Básico", "Recorrência", "Exceções") | ❌ Chaves `periodicidade.tab.*` ausentes no bundle `en` | ✅ Básico primeiro | ❌ Eager; ❌ sem seleção | ⚠️ A-10 (i18n), A-11 |

Resumo: 4 pontos divergentes (#4, #5, #6, #7), 5 com ressalva (#1, #2, #3, #8,
#9) e nenhum plenamente conforme. A profundidade máxima encontrada é 2
(`SchedulerConfigFormView` → `PeriodicidadeFormView`, item #7 → #9), sem nível 3.

Aninhamento: 3 pontos têm `TabSheet` dentro de aba de conteúdo - toolbar de
`CollectionPageView` em #5 (`RolePrivilegePageView`), #6
(`UserPrivilegePageView`) e #7 (`SchedulerConfigTriggerCollectionPageView`) -
todos classificados como toolbar (nível 0), não como conteúdo.

Preservação de estado: o `TabSheet` mantém o conteúdo anexado ao trocar de aba,
então o estado dos campos é preservado nativamente na sessão; nenhuma view,
porém, preserva a **aba selecionada** após recriação/refresh (`setSelectedTab`
não existe no código - DIV-TAB-07).

### 5.4 Detalhes por instância

**#2 PageView (toolbar).** `createToolBar()` cria a `TabSheet`, e
`addToolBarComponent()` cria uma aba por grupo de ações com `createTab(tabBar,
$(group), hasComponent)`; `createDefaultPageActions()` coloca Novo/Editar/Copiar/
Visualizar/Excluir no grupo padrão, impressão em "Relatórios" e filtro em
"Filtros". Rótulos i18n, sem ícone (texto puro é permitido por A-10). Não há
variante visual que distinga a toolbar de uma aba de conteúdo, e não há
`addSelectedChangeListener`. É o mesmo `TabSheet` herdado por
`CollectionPageView` quando esta é embutida (ver #5, #6, #7).

**#4 ConfigurationPageView.** `FormView` que constrói uma `TabSheet` com uma aba
por módulo, cada aba contendo um `ConfigurationTabView` (formulário com
`Accordion` por categoria - exemplo correto de nível 3 substituído por
Accordion). O número de abas vem do backend (`listModulos()`) e não tem limite;
o rótulo é `$(modulo)`; todas as abas e todos os formulários são construídos no
`createLayout()`.

**#5 RoleFormView e #6 UserFormView.** Formulário com campos escalares no
`FormLayout` e uma `TabSheet` de 2 abas. A primeira aba contém
`RolePrivilegePageView`/`UserPrivilegePageView`, que estendem
`CollectionPageView` → `PageView` e, portanto, criam uma **segunda toolbar
`TabSheet` dentro de uma aba de conteúdo**. A segunda aba contém um
`CheckboxGroup`. Não há aba de identificação; a primeira aba é uma coleção.

**#7 SchedulerConfigFormView.** `TabSheet` de 3 abas: "Classe do Job"
(campo), "Periodicidade" (recebe `PeriodicidadeFormView`, que traz o nível 2) e
"Scheduler Trigger Configuration" (recebe `SchedulerConfigTriggerCollectionPageView`,
outra `PageView` com toolbar). Mistura três eixos no mesmo nível e coloca o
subformulário antes da coleção.

**#8 QuartzJobFormView.** `TabSheet` de 3 abas somente leitura: "Job" (6 campos),
"Estado" (4 campos) e "Dados" (1 campo). Estrutura coerente; o alerta é que
formulário somente leitura com 11 campos pode ser resolvido com seções, e não há
lazy-load.

**#9 PeriodicidadeFormView.** `TabSheet` de 3 abas ("Básico", "Recorrência",
"Exceções") usada como campo dentro de #7 - é o único caso de nível 2 da
auditoria. As chaves `periodicidade.tab.basic`, `.recurrence` e `.exceptions`
existem apenas no bundle `pt_BR`; em `en` o rótulo cai no fallback.

## 6. Divergências

Cada divergência é uma violação de uma regra A-xx, de ADR-101 §12 ou da decisão
D-16. A correção de código pertence a T-035; o enforcement, a T-027/T-035/T-047.

| ID | Local | Regra | Divergência | Severidade |
|---|---|---|---|---|
| DIV-TAB-01 | `RoleFormView:91`, `UserFormView:141`, `SchedulerConfigFormView:83-92` | A-03, ADR-101 §12 | Toolbar `TabSheet` aninhada dentro de aba de conteúdo (F-18); duas toolbars na mesma jornada | Alta |
| DIV-TAB-02 | `PageView:262`, `tab-sheet-styles.css` | A-03 | Toolbar sem variante/classe visual distinta das abas de conteúdo | Média |
| DIV-TAB-03 | `SchedulerConfigFormView:66-74` | A-02 | Mistura de eixos no nível 1 (campo + subformulário + coleção) | Média |
| DIV-TAB-04 | `SchedulerConfigFormView:66-74` | A-02, ADR-101 §12 (ordem) | Subformulário "Periodicidade" antes da coleção "Triggers" | Baixa |
| DIV-TAB-05 | `RoleFormView:52`, `UserFormView:113` | A-05, ADR-101 §12 (regra 1) | Primeira aba é coleção; não há aba principal de escalares | Média |
| DIV-TAB-06 | Todas as 7 `TabSheet` de UI | A-11 | Nenhuma aba usa lazy-load; conteúdo pesado criado no layout | Média |
| DIV-TAB-07 | Todas as 7 `TabSheet` de UI | A-11 | Nenhuma preservação de seleção (`setSelectedTab` inexistente); recriação volta à primeira aba | Média |
| DIV-TAB-08 | `SchedulerConfigFormView:67, 73` | A-10 | Rótulos com 3+ palavras ("Classe do Job", "Configuração do Trigger do Scheduler") | Baixa |
| DIV-TAB-09 | `PeriodicidadeFormView:144-154` | A-10 (i18n) | Chaves `periodicidade.tab.*` ausentes em `translations_quartz_service_model_en.properties` | Média |
| DIV-TAB-10 | `ConfigurationPageView:49-59` | A-04, A-11 | Número de abas sem limite, todas criadas eager, rótulo dependente de chave | Média |
| DIV-TAB-11 | Todas as `TabSheet` aninhadas | A-09 | Sem substituição do aninhamento por Accordion em < 640 px | Média |
| DIV-TAB-12 | `HasTabSheetCreator:62-69` | A-10, A-12 | Overload `createTab(TabSheet, Icon, Component)` permite aba só com ícone (hoje sem uso) | Baixa |
| DIV-TAB-13 | `HasTabSheetCreator:114-117` | D-16, A-01/A-03/A-11 | Fábrica não controla profundidade, variante de toolbar, lazy-load nem seleção | Alta |
| DIV-TAB-14 | `PageLayout:60-68` | A-03 | Caminho concorrente de criação de toolbar em código morto (sem chamadores) | Baixa |
| DIV-TAB-15 | Módulos view | A-12 | Nenhum teste de abas (profundidade, teclado, seleção, lazy-load) | Média |

### 6.1 Divergências específicas com ADR-101 §12

| Regra do ADR-101 §12 | Estado | Evidência |
|---|---|---|
| 1. Aba principal primeira, só escalares | ❌ | `RoleFormView` e `UserFormView` não têm aba principal; `ConfigurationPageView` não tem aba de identificação |
| 2. Aba por coleção com `CollectionPageView` | ✅ | `RolePrivilegePageView`, `UserPrivilegePageView`, `SchedulerConfigTriggerCollectionPageView` |
| 3. Aba por subformulário com `PageView` embutido | ⚠️ | Cumprida, mas a `PageView` embutida cria toolbar `TabSheet` (aninhamento não previsto pelo ADR) |
| 4. Nome das abas via Translator | ⚠️ | Cumprida em `pt_BR`; `en` incompleto em `PeriodicidadeFormView` |
| 5. Ícones `VaadinIcon` nas abas | ✅ | Abas de formulário com ícone + texto; toolbar sem ícone (não é formulário) |
| 6. Ordem: principal, coleções alfabéticas, subformulários | ❌ | `SchedulerConfigFormView` põe subformulário antes da coleção |
| Acessibilidade 1-5 | ⚠️ | Nativo do `TabSheet`; contraste, foco e estado ativo sem teste automatizado |
| Responsividade 1-2 | ⚠️ | Scroll horizontal é nativo; Accordion para aninhamento não implementado |

## 7. Enforcement e rastreabilidade

| Mecanismo | Task | O que cobre |
|---|---|---|
| `HasTabSheetCreator` com `TabSheetLevel`/contador por árvore, variante de toolbar, lazy-load e preservação de seleção | T-027 | A-01, A-03, A-11 |
| Regra VIW_020 no validador de hierarquia e regra ArchUnit de profundidade | T-035 | A-01, A-02 |
| Refatoração das views auditadas (`PeriodicidadeFormView`, `QuartzJobFormView`, `SchedulerConfigFormView`, `RoleFormView`, `UserFormView`, `ConfigurationPageView`) | T-035 | DIV-TAB-01 a 11 |
| Testes browserless de teclado, scroll, seleção e profundidade | T-047 | A-09, A-12 |
| Regra VIW_020 - HierarquiaAbasProfundidadeMaximaRule | RN-VIEW-001 | Todas |
| Caso de teste TC-CDU085-005 | TC-CDU085 | Todas |

## 8. Pendências

1. **Revisão do usuário** desta diretriz (verificação de T-026).
2. **T-027**: implementar o suporte de hierarquia na base (profundidade,
   variante de toolbar, lazy-load, seleção).
3. **T-035**: refatorar as views divergentes e remover o aninhamento de toolbar
   em aba de conteúdo (DIV-TAB-01).
4. **T-047**: escrever os testes browserless de abas.
5. **Bundle `en`**: completar as chaves `periodicidade.tab.*` (DIV-TAB-09) no
   serviço de tradução do módulo quartz - fora do escopo desta task de
   documentação.
6. **OQ a registrar**: qual variante visual distingue a toolbar de abas de
   conteúdo (classe CSS própria, `TabSheetVariant` ou tema)? - decisão de T-027.
7. **OQ a registrar**: `PageLayout` deve ser removido ou adotado como única
   fábrica de toolbar? (DIV-TAB-14).

## 9. Referências

- [NN/g - Tabs, Used Right](https://www.nngroup.com/articles/tabs-used-right/)
  (Sunwall, 2024, rev. 2026)
- He, Y.; Zhao, Y.; Wang, J.; Chen, H. *Is Progressive Disclosure All You Need
  for Long-Context Agents?* arXiv:2607.17598, 2026.
- Einfeldt, L.; Degbelo, A. *User Interface Factors of Mobile UX: A Study with
  an Incident Reporting Application*. HUCAPP 2021. arXiv:2102.02510.
- Springer, A.; Whittaker, S. *Progressive Disclosure: Designing for Effective
  Transparency*. arXiv:1811.02164, 2018.
- [WAI-ARIA Authoring Practices - Tabs pattern](https://www.w3.org/WAI/ARIA/apg/patterns/tabs/)
- [WCAG 2.2](https://www.w3.org/TR/WCAG22/) (W3C Recommendation, 2023)
- [Vaadin - Tab Sheet](https://vaadin.com/docs/latest/components/tabs)
- ADR-101 §12 - Diretriz UI/UX: Formulários com Abas (`docs/architecture/decisions/`)
- [design.md - D-16](../../openspec/changes/ia-core-view-ui-standardization/design.md)
- [literature-review.md §9.1](../../openspec/changes/ia-core-view-ui-standardization/literature-review.md)
- [RN-VIEW-001 - VIW_020](../business-rules/RN-VIEW-001-MelhoriasVisuais.md)
- [TC-CDU085-005](../test_cases/TC-CDU085-melhorias-visuais.md)
