# Diretriz de Responsividade Mobile-First

Vinculado a: [UC-085 - Melhorias Visuais](../use_cases/UC-085-melhorias-visuais.md)
Regras: VIW_003 - ResponsividadeMobileFirstRule e VIW_021 - BreakpointsCanonicosMatrizViewportsRule ([RN-VIEW-001](../business-rules/RN-VIEW-001-MelhoriasVisuais.md))
Caso de teste: TC-CDU085-003 - Responsividade Mobile-First ([TC-CDU085](../test_cases/TC-CDU085-melhorias-visuais.md))
Change: `ia-core-view-ui-standardization` (task T-028, decisão D-17)

> Este documento é a diretriz de responsividade da camada view do ia-core. Ele
> detalha a decisão D-17 do `design.md` a partir da evidência da revisão de
> literatura (§9.2) e do ADR-056 §2, define as regras B-01 a B-12 e registra a
> auditoria estática das classes base, dos diálogos e das views de referência na
> matriz 320/360/640/768/1024/1440 px, 200% de zoom e RTL. A correção do código
> pertence a T-036; o validador e a matriz browserless, a T-048.

## Metadados

| Campo | Valor |
|-------|-------|
| Documento | Diretriz de responsividade da camada view |
| Versão | 1.0 |
| Status | Proposto - aguardando revisão do usuário |
| Data | 2026-12-23 |
| Base | Vaadin 25.4.0 (`vaadin.version` do `pom.xml` raiz), Lumo como tema padrão |
| Código verificado | Seis módulos `ia-core-*-view` em 2026-12-23 (auditoria estática) |
| ADRs | ADR-056 §2 (breakpoints e mobile-first), ADR-057 (WCAG 2.2), ADR-100, ADR-101 |
| Decisão de design | D-17 do [design.md](../../openspec/changes/ia-core-view-ui-standardization/design.md) |
| Evidência | [literature-review.md §9.2](../../openspec/changes/ia-core-view-ui-standardization/literature-review.md) |
| Change / task | `ia-core-view-ui-standardization` / T-028 |

## 1. Escopo

- Aplica-se a toda view da camada view do ia-core: classes base (`PageView`,
  `CollectionPageView`, `FormView`, `ListView`, `MainLayoutView`), diálogos
  (`HelpDialogViewFactory`, `ExceptionDialogViewFactory`, `DialogHeaderBar`,
  `InconsistenciaDialog`) e views concretas de referência
  (`ConfigurationPageView`, `MapFormView`, `QuartzJobFormView`).
- Aplica-se aos seis módulos view de produção (`ia-core-view`,
  `ia-core-security-view`, `ia-core-quartz-view`, `ia-core-llm-view`,
  `ia-core-communication-view`, `ia-core-flyway-view`) e a
  `ia-core-view-test`.
- Cobre layout, tamanho, reflow, alvo de toque, zoom e RTL. Não cobre tipografia
  detalhada (ver [tipografia.md](tipografia.md)), cor (ver [cores.md](cores.md))
  nem espaçamento (ver [espacamento.md](espacamento.md)).

## 2. Breakpoints canônicos e unidade

### 2.1 Fonte única

Os breakpoints são os do Lumo/Vaadin, declarados no ADR-056 §2 e no enum
`IFormView.ScreenSize` (`ia-core-view/.../components/form/IFormView.java:44-54`):

| Classe | Faixa | `ScreenSize` | Uso típico |
|--------|-------|--------------|------------|
| XS | < 640 px | `XSM(0)` | Celular retrato, base mobile-first |
| S | ≥ 640 px | `SM(640)` | Tablet pequeno / celular paisagem |
| M | ≥ 768 px | `MD(768)` | Tablet retrato |
| L | ≥ 1024 px | `LG(1024)` | Desktop pequeno |
| XL | ≥ 1440 px | `XLG(1440)` | Desktop grande |

O `ScreenSize` é a fonte de verdade no Java; esta tabela e as media queries do
CSS usam os mesmos seis valores. Nenhum breakpoint próprio (480/720/1080) pode
ser criado.

### 2.2 Unidades

| Unidade | Quando usar | Exemplo |
|---------|-------------|---------|
| `%` / `em` / `rem` | Tamanho relativo ao contêiner ou à fonte | `width: 100%`, `gap: 1rem` |
| `min()` / `max()` / `clamp()` | Tamanho fluido com limite de viewport | `min(980px, 95vw)`, `clamp(1rem, 2vw, 1.5rem)` |
| `dvh` / `dvw` | Altura/largura da viewport móvel | `min-height: 100dvh` (já exposto como `--vh`/`--vw` em `responsive-styles.css:6-9`) |
| `px` | Apenas ícones, bordas, alvo de toque e limites rígidos documentados | ícone 16px, alvo mínimo 24px |

## 3. Regras

Convenção normativa (RFC 2119/8174): **MUST** = obrigatório, **MUST NOT** =
proibido, **SHOULD** = recomendado, com justificativa registrada para exceção.

### B-01 - Breakpoints canônicos do Lumo como fonte única

A camada view **MUST** usar os breakpoints XS < 640, S 640, M 768, L 1024 e
XL 1440 px como fonte única (`IFormView.ScreenSize` + esta documentação). CSS
**MUST** usar os mesmos valores em media/container queries.

Evidência: Vaadin (Lumo responsive utility classes); ADR-056 §2; T-015 já alinhou
o enum.

```text
✅ @media (min-width: 640px) { ... }
✅ step(ScreenSize.MD, 4)
✅ @container (min-width: 40em) { ... }

❌ @media (min-width: 720px) { ... }
❌ enum próprio com 480/720/1080
```

### B-02 - Mobile-first

O estilo base **MUST** ser o da menor tela, e a evolução **MUST** ser feita com
`min-width` (mobile-first). `max-width` só é permitido para limites e casos
específicos documentados, nunca como estratégia principal.

Evidência: Vaadin Responsiveness; ADR-056 §2.

```text
✅ .search-request-panel { width: 100%; }
   @media (min-width: 768px) { .search-request-panel { width: 60%; } }

❌ .search-request-panel { width: 60%; }
   @media (max-width: 767px) { .search-request-panel { width: 100%; } }
```

### B-03 - `FormLayout` progressivo 1/2/4/6/6

O `FormLayout` padrão **MUST** usar cinco passos responsivos: XSM 1, SM 2, MD 4,
LG 6, XLG 6 colunas. **MUST NOT** saltar de 1 para 6 colunas. `MapFormView` e
`ConfigurationPageView` **MUST NOT** sobrescrever os passos para uma única etapa
XSM.

Evidência: Vaadin Form Layout; o campo Vaadin tem largura padrão de 12em (192px,
`field-base-styles.js:153` na distribuição 25.4.0) - seis colunas em 640px deixam
~106px por campo, com rótulo truncado.

```text
✅ createResponsiveSteps() =
     step(XSM, 1), step(SM, 2), step(MD, 4), step(LG, 6), step(XLG, 6)

❌ createResponsiveSteps() = step(XSM, 1), step(SM, 6)
❌ createResponsiveSteps() = step(XSM, 1)          // sempre 1 coluna
```

### B-04 - Tamanhos fluidos com limite de viewport

Larguras de diálogo, editor e painéis **MUST** ser fluidas com `clamp()`,
`min()` ou `max()` e limite de viewport; **MUST NOT** existir largura fixa em
pixels que cause overflow em 320px. Valores de referência: diálogo
`min(980px, 95vw)`, editor `min(800px, 95vw)` × `min(600px, 85vh)`.

Evidência: WCAG 1.4.10; Vaadin (desenhar para tamanhos fluidos).

```text
✅ dialog.setWidth("min(980px, 95vw)");
   dialog.setHeight("min(75vh, 90vh)");

❌ dialog.setWidth("980px");
❌ Size.builder().size(800).unit(Unit.PIXELS).build()
```

### B-05 - Container queries para componente embutido

Componente embutido (conteúdo de aba, diálogo, coleção dentro de página) **MUST**
responder ao contêiner em que está, não apenas à viewport: o contêiner declara
`container-type: inline-size` e o componente usa `@container`. Largura relativa à
viewport (`vw`) **MUST NOT** ser usada dentro de componente embutido.

Evidência: Wiener, Ekholm & Haller (arXiv:1511.01223) - media queries são
globais e impedem modularidade; element/container queries respondem ao contexto
local.

```text
✅ .ia-tab-content { container-type: inline-size; }
   @container (max-width: 40em) { .ia-grid { ... } }

❌ column.setWidth("30vw")   // dentro de aba/diálogo = 30% da viewport, não do contêiner
```

### B-06 - Reflow em 320px, zoom 200% e alvo de toque ≥ 24px

A view **MUST** ter reflow sem scroll bidimensional em 320 CSS px (WCAG 1.4.10),
**MUST** suportar 200% de zoom/resize de texto sem perda de conteúdo (WCAG 1.4.4)
e todo controle interativo **MUST** ter alvo de toque de no mínimo 24×24 px
(WCAG 2.5.8).

Evidência: WCAG 2.2; ADR-057.

```text
✅ botão de ícone com min-width e min-height de 24px
✅ conteúdo de tabela com scroll nativo (dados tabulares são isentos de 1.4.10)

❌ Icon de 16px como alvo clicável
❌ página com scroll horizontal em 320px
```

### B-07 - Preferir a responsividade nativa do Vaadin

**MUST** preferir o comportamento nativo: `AppLayout` (drawer overlay e
hambúrguer), `Dialog` (overlay limitado à viewport, rodapé com wrap), `FormLayout`
(passos responsivos), `Tabs`/`TabSheet` (scroll horizontal), overlays de
DatePicker/Select/ContextMenu e overflow do MenuBar. **MUST NOT** reimplementar
esses comportamentos em JavaScript.

Evidência: Vaadin Responsiveness.

```text
✅ MainLayoutView extends AppLayout + DrawerToggle
✅ Toolbar TabSheet com scroll nativo em < 640px

❌ JS próprio recalculando largura de diálogo
❌ Media query manual para o drawer do AppLayout
```

### B-08 - Grid em tela pequena

Em tela pequena o Grid **MUST** priorizar colunas ou usar modo Card (a dependência
`vaadin-card-flow` já existe em `ia-core-view/pom.xml:125`), **MUST NOT** manter
colunas espremidas. Largura de coluna **MUST** ser fluida (`autoWidth` com
`flexGrow`, ou unidade relativa como `em`/`rem`) em vez de percentual fixo da
viewport.

Evidência: Vaadin; NN/g (tabelas em mobile).

```text
✅ coluna com setAutoWidth(true) + setFlexGrow(1), ou setWidth("12em")
✅ em XS: ocultar colunas de baixa prioridade ou renderizar Card por item

❌ todas as colunas com setWidth("30vw")
```

### B-09 - Diálogo em mobile

Em viewport pequena o diálogo **MUST** ter ~95vw de largura e ~90vh de altura
(respeitando o `min()` com o tamanho de projeto), e o rodapé de ações **MUST**
empilhar. O Vaadin já limita o overlay à viewport e permite wrap no rodapé
(`vaadin-dialog-overlay-base-styles.js:45-55` na distribuição 25.4.0); a view
**MUST NOT** criar linha de botões que não quebra.

Evidência: Vaadin Dialog; WCAG 1.4.10.

```text
✅ setWidth("min(700px, 95vw)"); setHeight("min(500px, 90vh)");
   footer com flex-wrap: wrap (ou coluna em XS)

❌ setWidth("700px"); setHeight("500px");
❌ HorizontalLayout(botaoLongo, botaoFechar) sem wrap
```

### B-10 - Ação não essencial acessível por overflow

Uma ação não essencial **MAY** ser ocultada em tela pequena, mas **MUST**
continuar acessível por menu de overflow (MenuBar, aba "Mais" ou equivalente).
Nunca esconder uma ação sem alternativa.

Evidência: NN/g; Vaadin MenuBar (overflow nativo).

```text
✅ Toolbar mantém todas as ações em abas com scroll em XS
✅ Ações secundárias em MenuBar com overflow

❌ "Relatórios" escondido em < 640px sem alternativa
```

### B-11 - Matriz de teste

Toda view **MUST** ser validada na matriz abaixo (ver a tabela de execução em
§5). O teste browserless da matriz pertence a T-048.

Evidência: WCAG 2.2; ADR-056; DesignBench.

```text
320, 360, 640, 768, 1024, 1440 px + 200% de zoom + dir="rtl"
```

### B-12 - Declaração e teste por view

Toda view **MUST** declarar sua responsividade (na spec de `docs/ui/` ou no
Javadoc da classe) e **SHOULD** ter teste de regressão de viewport, com
screenshot quando a infraestrutura permitir.

Evidência: DesignBench (avaliação multi-dimensional); P-09.

```text
✅ Ver o modelo de declaração em §6.
```

## 4. Relação com ADR-056, ADR-057 e WCAG 2.2

| Critério / regra | Situação neste documento | Observação |
|---|---|---|
| ADR-056 §2 - breakpoints 640/768/1024/1440 | B-01 detalha | Mesma fonte, agora com enum único |
| ADR-056 §2 - mobile-first | B-02 detalha | CSS atual sem media query de largura (DIV-RSP-10) |
| ADR-056 §2 - Form Layout responsive | B-03 detalha | Steps atuais 1/6/6/6/6 (DIV-RSP-01) |
| WCAG 2.2 1.4.10 Reflow (320px) | B-06 e B-11 | Editor e diálogos fixos ainda não reflowam por projeto |
| WCAG 2.2 1.4.4 Resize text (200%) | B-06 e B-11 | Zoom equivale a viewport efetiva menor - depende de B-03 |
| WCAG 2.2 2.5.8 Target size (24px) | B-06 | Ícones do `DialogHeaderBar` têm 16px (DIV-RSP-09) |

ADR-056 e ADR-057 continuam válidos; esta diretriz não os substitui e nenhuma
edição foi feita nos ADRs.

## 5. Matriz de teste (B-11) e critérios de verificação

| # | Viewport | Classe | O que valida | Critério de aceite |
|---|----------|--------|--------------|--------------------|
| 1 | 320 px | XS | Reflow mínimo (WCAG 1.4.10) | Sem scroll horizontal na página; formulário em 1 coluna |
| 2 | 360 px | XS | Celular típico | Idem 320 |
| 3 | 640 px | S | Primeiro passo de crescimento | Formulário em 2 colunas |
| 4 | 768 px | M | Tablet retrato | Formulário em 4 colunas |
| 5 | 1024 px | L | Desktop pequeno | Formulário em 6 colunas; configuração com > 1 coluna |
| 6 | 1440 px | XL | Desktop grande | 6 colunas; largura máxima dos diálogos respeitada |
| 7 | 200% de zoom | - | WCAG 1.4.4 | Tela de 1280px comporta-se como 640px: conteúdo completo, sem corte |
| 8 | `dir="rtl"` | - | Direcionalidade | Layout espelhado sem sobreposição; propriedades lógicas |

Como cada viewport é aplicado: media query para CSS; `ScreenSize` para o Java
(`FormLayout`); `dir="rtl"` no `<html>` ou em um ancestral do componente; zoom do
navegador a 200% (ou viewport efetiva de metade da largura).

## 6. Declaração de responsividade por view (B-12)

Toda view de referência declara, na sua spec de `docs/ui/` ou no Javadoc:

```markdown
### Declaração de responsividade - <NomeDaView>
| Campo | Valor |
|-------|-------|
| Breakpoints | XS < 640 / S 640 / M 768 / L 1024 / XL 1440 |
| FormLayout | 1 / 2 / 4 / 6 / 6 colunas |
| Container queries | sim / não / n/a |
| Tamanho fluido | <valores declarados> |
| Alvo de toque mínimo | <valor> |
| Matriz | 320/360/640/768/1024/1440 + 200% + RTL |
| Evidência | <teste browserless / screenshot / auditoria estática> |
| Divergências | <DIV-RSP-xx> |
```

As specs existentes em `docs/ui/` (`UC-085-page-view.md`, `UC-085-form-view.md`,
`UC-085-help-online-component.md`, `UC-085-exception-dialog-view.md`,
`UC-085-frame-dialog-view.md`) recebem esta seção em T-050.

## 7. Auditoria

### 7.1 Método

```bash
# antes de qualquer teste browserless
pgrep -af 'maven|mvnw'

# breakpoints e passos responsivos
grep -rn "createResponsiveSteps\|ScreenSize\." ia-core/ia-core-*-view/src/main --include=*.java
grep -rn "setWidth\|setHeight\|setMinWidth\|setMaxWidth\|Size.builder" \
  ia-core/ia-core-*-view/src/main --include=*.java
grep -rn "@media\|@container\|container-type" \
  ia-core/ia-core-view/src/main/resources/META-INF/resources/themes/core/*.css
grep -rn "LumoUtility" ia-core/ia-core-*-view/src/main --include=*.java
grep -rnE "margin-(left|right)|padding-(left|right)|text-align:\s*(left|right)" \
  ia-core/ia-core-view/src/main/resources/META-INF/resources/themes/core/*.css
```

Executado em 2026-12-23 sobre os seis módulos view.

**Limitação registrada:** a matriz browserless (B-11) pertence a T-048 e não foi
executada nesta task; há processos Maven do IDE ativos no ambiente
(`RemoteMavenServer36`) e esta task é somente de documentação. Os valores da
matriz abaixo são derivados estaticamente do código e da distribuição Vaadin
25.4.0 local (`node_modules`/`~/.m2`): overlay com inset de 8px
(`vaadin-overlay-base-styles.js:19-22`), `max-width: min(100%, 100%)` do painel
do diálogo (`vaadin-dialog-overlay-base-styles.js:41`), campo com 12em
(`field-base-styles.js:153`) e botão Lumo de 36px / small de 30px
(`sizing.css:9-10`). A confirmação em runtime é pendência de T-048.

### 7.2 Legenda

- **Largura real**: `100%` da viewport para páginas; para diálogos,
  `min(declarada, viewport − 16px)` (o overlay tem 8px de inset em cada lado).
  `H` nas tabelas = altura da viewport.
- **Overflow horizontal**: "sim" quando o conteúdo excede o contêiner e exige
  scroll; a página em si não rola na horizontal.
- **Colunas**: colunas efetivas do `FormLayout` naquele viewport.
- **Alvo**: menor alvo de toque clicável encontrado.
- Conformidade: ✅ conforme · ⚠️ conforme com ressalva · ❌ divergente.

### 7.3 Matriz consolidada

| # | View | Largura declarada | Overflow em 320 | Colunas 320 → 1440 | Menor alvo | Conf. | Divergência |
|---|------|-------------------|-----------------|--------------------|------------|-------|-------------|
| 1 | `PageView` (+ editor) | Página 100%; editor 800×600 px | Não na página; campos espremidos no editor ≥ 640 | 1/1/6/6/6/6 (editor) | 16px (HeaderBar do editor) | ❌ | DIV-RSP-04, -09 |
| 2 | `CollectionPageView` | 100% | Não | n/a (Grid) | 16px (HeaderBar herdado) | ⚠️ | DIV-RSP-04, -09, -10 |
| 3 | `FormView` | 100% | Não | 1/1/6/6/6/6 | 30px (ajuda) | ❌ | DIV-RSP-01 |
| 4 | `ListView` | 100% | Sim (scroll nativo do Grid) | n/a | 36px (linha) | ⚠️ | DIV-RSP-08, -11 |
| 5 | `MainLayoutView` | 100% | Não | n/a | 36px (DrawerToggle) | ✅ | - |
| 6 | `ConfigurationPageView` | 100% | Não | 1/1/1/1/1/1 | 36px (salvar) | ❌ | DIV-RSP-03 |
| 7 | `MapFormView` | 100% | Não | 1/1/1/1/1/1 | 36px (campos) | ❌ | DIV-RSP-02 |
| 8 | `HelpDialog` | 980px × 75vh | Não | n/a | 16px (HeaderBar) | ❌ | DIV-RSP-05, -09 |
| 9 | `ExceptionDialog` | `max-content` ≤ viewport − 16 | Não | n/a | 16px (HeaderBar) | ⚠️ | DIV-RSP-09 |
| 10 | `InconsistenciaDialog` | 700px × 500px | Sim (linha de ações) | n/a | 36px (botões) | ❌ | DIV-RSP-06 |
| 11 | `QuartzJobFormView` | 100% | Não | 1/1/6/6/6/6 (colspan 3) | 36px (campos) | ⚠️ | DIV-RSP-13 |

Resumo: 6 views divergentes (#1, #3, #6, #7, #8, #10), 4 com ressalva (#2, #4,
#9, #11) e 1 conforme (#5). Nenhuma view tem teste de viewport.

### 7.4 PageView (+ editor)

`PageView.java:531-534` (`setSizeFull`), `:693-704` (editor 600×800),
`EditorView.java:157-161` (`setSize` no `Dialog`), `ListView` 30vw no editor,
`view-styles.css:52-64` (painel de filtro 60%).

| Viewport | Largura real | Overflow horizontal | Colunas (form do editor) | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|--------------------------|---------------|----------------------|
| 320 px | Página 320; editor 304×(600 ou H−16) | Não | 1 | 36px (ações); 16px (HeaderBar) | Editor `min(800px, 95vw)` × `min(600px, 85vh)`; HeaderBar 24px |
| 360 px | Página 360; editor 344 | Não | 1 | idem | idem |
| 640 px | Página 640; editor 624 | Não na página; campos espremidos no editor (~98px/coluna) | 6 | idem | Steps 1/2/4/6/6 |
| 768 px | Página 768; editor 752 | Campos espremidos | 6 | idem | idem |
| 1024 px | Página 1024; editor 800 | Campos espremidos (~128px/coluna) | 6 | idem | idem + container query no editor |
| 1440 px | Página 1440; editor 800 | Campos espremidos | 6 | idem | idem |
| 200% zoom | Efetivo 640 em tela de 1280 | Campos espremidos | 6 | idem | idem (B-03 resolve) |
| RTL | Mesma largura | Não - tema sem propriedade física direcional (14 lógicas em uso) | 6 | idem | Testar em T-048 |

Observação: o painel de filtro é absoluto (`inset-inline-end`) com 60% da largura
= 192px em 320px; não causa overflow, mas fica espremido (DIV-RSP-07).

### 7.5 CollectionPageView

`CollectionPageView.java:18-41` - herda tudo de `PageView`, com
`setPadding(false)`, `setMargin(false)` e `setSpacing(false)`.

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100% do contêiner (página ou aba) | Não | n/a | 16px (HeaderBar herdado) | Mesmas de PageView |
| 360 px | idem | Não | n/a | idem | idem |
| 640 px | idem | Não | n/a | idem | idem |
| 768 px | idem | Não | n/a | idem | idem |
| 1024 px | idem; embutida em aba/diálogo o contêiner é menor que a viewport | Colunas do Grid mais largas que o contêiner (30vw da viewport) | n/a | idem | B-05: container query; B-08: colunas fluidas |
| 1440 px | idem | idem (coluna de 432px dentro de contêiner menor) | n/a | idem | idem |
| 200% zoom | idem | idem | n/a | idem | idem |
| RTL | idem | Não no tema | n/a | idem | Testar em T-048 |

### 7.6 FormView

`FormView.java:159-164` e `:195-244`; `IFormView.java:44-54`.

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100% do contêiner (~288px útil) | Não | 1 | 30px (ajuda); campos 32px+ | Manter 1 |
| 360 px | 100% | Não | 1 | idem | Manter 1 |
| 640 px | 100% | Não (FormLayout limita a 100%), mas ~98px por campo contra 192px padrão | 6 | idem | 2 colunas |
| 768 px | 100% | Campos espremidos (~120px) | 6 | idem | 4 colunas |
| 1024 px | 100% | Campos ~163px | 6 | idem | 6 colunas |
| 1440 px | 100% | Não | 6 | idem | 6 colunas |
| 200% zoom | Efetivo 640 em tela de 1280 | Campos espremidos | 6 | idem | Steps progressivos resolvem |
| RTL | 100% | Não | 6 | idem | Testar em T-048 |

`QuartzJobFormView` (`ia-core-quartz-view/.../job/form/QuartzJobFormView.java:219`)
herda esta matriz e usa `colspan 3` nos campos (`:110-208`, 10 usos), que é
clampado para a largura total em 1 coluna; a `TextArea` de 150px de altura é um
tamanho mágico (DIV-RSP-13).

### 7.7 ListView

`ListView.java:45-58, 68-72`.

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100% | Sim - scroll nativo do Grid; 96px por coluna | n/a | 36px (linha) | Auto width/flexGrow; ocultar colunas de baixa prioridade ou Card |
| 360 px | 100% | Sim; 108px por coluna | n/a | 36px | idem |
| 640 px | 100% | Sim; 192px por coluna | n/a | 36px | idem |
| 768 px | 100% | Sim; 230px por coluna | n/a | 36px | idem |
| 1024 px | 100% | Sim; 307px por coluna | n/a | 36px | idem |
| 1440 px | 100% | Sim; 432px por coluna | n/a | 36px | idem |
| 200% zoom | idem | Sim | n/a | 36px | idem |
| RTL | 100% | Sim (scroll nativo) | n/a | 36px | Testar em T-048 |

Nota: dados tabulares são isentos do reflow de 1.4.10, mas 30vw produz colunas
espremidas em XS e enormes em XL (B-08).

### 7.8 MainLayoutView

`MainLayoutView.java:26-53` (`AppLayout`, `RouterLayout`), `:97-118`
(`createNavbar`, `DrawerToggle`, título).

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100%; drawer em overlay (nativo) | Não | n/a | 36px (toggle) | Nenhuma - declarar e testar (B-12) |
| 360 px | 100% | Não | n/a | 36px | idem |
| 640 px | 100% | Não | n/a | 36px | idem |
| 768 px | 100% | Não | n/a | 36px | idem |
| 1024 px | 100% − largura do drawer (conteúdo do menu) | Não | n/a | 36px | idem |
| 1440 px | 100% − largura do drawer | Não | n/a | 36px | idem |
| 200% zoom | idem | Não | n/a | 36px | idem |
| RTL | 100% | Não | n/a | 36px | AppLayout trata RTL nativamente |

Acima de 800px de largura (e 600px de altura) o drawer ocupa espaço; abaixo vira
overlay com scrim (`vaadin-app-layout-base-styles.js:204`, nativo). É o exemplo
conforme de B-07.

### 7.9 ConfigurationPageView

`ConfigurationPageView.java:41-45` (override de uma única etapa XSM) e `:47-68`
(TabSheet com uma aba por módulo + botão salvar). `ConfigurationTabView`
(`:28-29`) estende `MapListFormView` (`:24`), que estende `MapFormView` - herda a
mesma etapa única.

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100% | Não; abas com scroll nativo | 1 | 36px | Manter 1 |
| 360 px | 100% | Não | 1 | 36px | Manter 1 |
| 640 px | 100% | Não | 1 | 36px | 2 |
| 768 px | 100% | Não | 1 | 36px | 4 |
| 1024 px | 100% | Não; campos com ~1000px de largura | 1 | 36px | 6 (cenário da spec: "mais de uma coluna") |
| 1440 px | 100% | Não; campos com ~1400px | 1 | 36px | 6 |
| 200% zoom | Efetivo 640 | Não | 1 | 36px | Steps progressivos |
| RTL | 100% | Não | 1 | 36px | Testar em T-048 |

### 7.10 MapFormView

`MapFormView.java:44-47` (override de uma única etapa XSM). É a base de
`MapListFormView` e de `ConfigurationTabView`, usada dentro de abas e diálogos.

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 100% do contêiner | Não | 1 | 36px | Manter 1 |
| 360 px | 100% | Não | 1 | 36px | Manter 1 |
| 640 px | 100% | Não | 1 | 36px | 2 |
| 768 px | 100% | Não | 1 | 36px | 4 |
| 1024 px | 100% | Não | 1 | 36px | 6 |
| 1440 px | 100% | Não | 1 | 36px | 6 |
| 200% zoom | Efetivo 640 | Não | 1 | 36px | Steps progressivos |
| RTL | 100% | Não | 1 | 36px | Testar em T-048 |

### 7.11 HelpDialog

`HelpDialogViewFactory.java:53-88` - `dialog.setWidth("980px")` (`:59`) e
`setHeight("75vh")` (`:60`); conteúdo HTML com `aria-live` (`:67`).

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 304px (declarada 980, limitada) | Não (conteúdo com wrap e scroll) | n/a | 16px (HeaderBar) | `min(980px, 95vw)`; ícones 24px |
| 360 px | 344px | Não | n/a | 16px | idem |
| 640 px | 624px | Não | n/a | 16px | idem |
| 768 px | 752px | Não | n/a | 16px | idem |
| 1024 px | 980px | Não | n/a | 16px | idem |
| 1440 px | 980px | Não | n/a | 16px | idem |
| 200% zoom | idem à largura efetiva | Não | n/a | 16px | idem |
| RTL | idem | Não | n/a | 16px | Testar em T-048 |

Altura: 75vh é fluida e não causa overflow vertical; em mobile cabe junto com o
limite nativo de 100% do overlay. A altura pode ser mantida, com `min(75vh, 90vh)`
por clareza (B-09).

### 7.12 ExceptionDialog

`ExceptionDialogViewFactory.java:125-185` - sem largura declarada; `Dialog`
padrão `max-content` limitado a 100% do overlay. Conteúdo técnico em
`view-styles.css:80-88` (`max-height: 200px; overflow: auto; word-break:
break-word`).

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | conteúdo até 304px | Não | n/a | 16px (HeaderBar); OK 36px | Ícones 24px |
| 360 px | até 344px | Não | n/a | idem | idem |
| 640 px | até 624px | Não | n/a | idem | idem |
| 768 px | até 752px | Não | n/a | idem | idem |
| 1024 px | até conteúdo | Não | n/a | idem | idem |
| 1440 px | até conteúdo | Não | n/a | idem | idem |
| 200% zoom | idem | Não | n/a | idem | idem |
| RTL | idem | Não | n/a | idem | Testar em T-048 |

É o diálogo mais próximo de conforme: largura automática já limitada pela
viewport, detalhes com scroll e quebra de palavra, um único botão no rodapé.

### 7.13 InconsistenciaDialog

`InconsistenciaDialog.java:39-94` - `setSizeFull()` (`:40`), `setWidth("700px")`
(`:41`), `setHeight("500px")` (`:42`), áreas de texto 100/120/100px (`:58, :64,
:70`) e linha de botões sem wrap (`:82-84`).

| Viewport | Largura real | Overflow horizontal | Colunas | Alvo de toque | Proposta de correção |
|----------|--------------|---------------------|---------|---------------|----------------------|
| 320 px | 304px; altura min(500, H−16) | Sim - estimado: "Corrigir Automaticamente" (~230px) + "Fechar" (~90px) > 288px úteis | n/a | 36px | `min(700px, 95vw)`; `min(500px, 90vh)`; ações com wrap/coluna |
| 360 px | 344px | Sim (estimado) | n/a | 36px | idem |
| 640 px | 624px | Não | n/a | 36px | idem |
| 768 px | 700px | Não | n/a | 36px | idem |
| 1024 px | 700px | Não | n/a | 36px | idem |
| 1440 px | 700px | Não | n/a | 36px | idem |
| 200% zoom | idem | Possível em telas baixas (altura fixa) | n/a | 36px | idem |
| RTL | idem | Idem | n/a | 36px | Testar em T-048 |

Alturas fixas das áreas de texto devem virar `clamp()`/token (T-033).

### 7.14 DialogHeaderBar (componente transversal)

`DialogHeaderBar.java:37-48` - `HeaderBarButton extends Icon` com
`setSize("16px")` (`:46`); `view-styles.css:28-31` dá apenas `margin: 8px` (a
margem não amplia o alvo clicável). Presente em `HelpDialog`, `ExceptionDialog`
e no editor de `PageView`: em todos, o alvo é 16×16px < 24px (WCAG 2.5.8).

## 8. Divergências

Cada divergência é uma violação de uma regra B-xx, de ADR-056 §2 ou da decisão
D-17. A correção de código pertence a T-036; o validador e a matriz, a T-048.

| ID | Local | Regra | Divergência | Severidade |
|----|-------|-------|-------------|------------|
| DIV-RSP-01 | `FormView.java:159-164, 195-244` | B-03 | Passos 1/6/6/6/6: salto de 1 para 6 colunas em 640px, sem 2/4 | Alta |
| DIV-RSP-02 | `MapFormView.java:44-47` | B-03 | Override para uma única etapa XSM - 1 coluna em qualquer tela | Alta |
| DIV-RSP-03 | `ConfigurationPageView.java:41-45` | B-03 | Override para uma única etapa XSM - 1 coluna em qualquer tela | Alta |
| DIV-RSP-04 | `PageView.java:693-704`; `PageEditor.java:204, 213`; `PageActionFactory.java:189, 198` | B-04 | Editor 800×600 px fixos (duplicados em código morto) | Alta |
| DIV-RSP-05 | `HelpDialogViewFactory.java:59-60` | B-04, B-09 | Diálogo de ajuda 980px × 75vh fixos | Média |
| DIV-RSP-06 | `InconsistenciaDialog.java:40-42, 58, 64, 70, 82-84` | B-04, B-09 | 700×500 fixos, áreas 100/120/100, ações sem wrap | Média |
| DIV-RSP-07 | `view-styles.css:52-64`; `SearchRequestView.java:275` | B-04 | Painel de filtro com 60% de largura em todas as telas | Média |
| DIV-RSP-08 | `ListView.java:68-72` | B-08 | Todas as colunas com 30vw (96px em 320, 432px em 1440) | Média |
| DIV-RSP-09 | `DialogHeaderBar.java:45-48`; `view-styles.css:28-31` | B-06 | Alvo de toque de 16×16px nos botões de maximizar/fechar | Média |
| DIV-RSP-10 | `responsive-styles.css` (arquivo inteiro; `:22` reduced-motion, `:36` print) | B-02, B-05 | Nenhuma media query de largura e nenhuma container query no tema | Média |
| DIV-RSP-11 | `ia-core-view/pom.xml:125`; `ListView.java:45-58` | B-08 | `vaadin-card-flow` disponível e sem uso; sem modo Card nem priorização de colunas | Baixa |
| DIV-RSP-12 | Módulos view | B-11, B-12 | Nenhum teste de viewport, zoom, RTL ou alvo de toque | Alta |
| DIV-RSP-13 | `QuartzJobFormView.java:219` | B-04 | Altura mágica de 150px na TextArea | Baixa |
| DIV-RSP-14 | `ViewResponsivenessValidator.java` + baseline | B-01, B-11 | Validador heurístico (só presença textual de `ResponsiveStep`), sem checar valores/breakpoints/larguras; falso positivo em `AttachmentFormView` (herda os passos) | Média |

Nenhuma divergência de propriedade física direcional foi encontrada no tema
atual: há 14 usos de propriedades lógicas e 0 físicas nos CSS de
`themes/core/`.

## 9. Enforcement e rastreabilidade

| Mecanismo | Task | O que cobre |
|---|---|---|
| Correção dos defaults responsivos (`FormView`, `MapFormView`, `ConfigurationPageView`, editor, `HelpDialog`, `InconsistenciaDialog`, `QuartzJobFormView`, Grid 30vw, filtro 60%) | T-036 | B-03, B-04, B-08 |
| Tokens de tamanho (diálogo, editor, alturas) | T-033 | B-04 |
| `ViewResponsivenessValidator` com regras reais (largura fixa sem limite, passos progressivos, breakpoints canônicos) ligado ao gate | T-048 | B-01, B-02, B-11 |
| Matriz browserless 320/360/640/768/1024/1440 + 200% + RTL + alvos de toque | T-048 | B-06, B-11, B-12 |
| Testes browserless de abas (scroll < 640px) | T-047 | B-07 (abas) |
| ArchUnit (CSS-first, sem estilo inline) | T-042 | B-02 |
| VIW_003 e VIW_021 - regras de negócio | RN-VIEW-001 | Todas |
| TC-CDU085-003 | TC-CDU085 | Todas |

## 10. Pendências

1. **Revisão do usuário** desta diretriz (verificação de T-028).
2. **T-036**: corrigir os defaults responsivos e os tamanhos fixos (DIV-RSP-01 a
   -08, -13).
3. **T-048**: reescrever o validador e executar a matriz browserless
   (DIV-RSP-12, -14).
4. **T-033**: centralizar tamanhos mágicos em tokens (editor, diálogos, 150px).
5. **T-050**: adicionar a declaração de responsividade de §6 às specs de
   `docs/ui/`.
6. **Zoom, RTL e alvo de toque em runtime**: não executados nesta task
   (documentação apenas; processos Maven do IDE ativos) - ficam para T-048.
7. **OQ a registrar**: modo Card do Grid por breakpoint ou apenas colunas
   fluidas (B-08/DIV-RSP-11)? - decidir em T-036/T-048.
8. **OQ a registrar**: o editor de 800px deve responder ao contêiner (4 colunas)
   ou à viewport (6 colunas) em desktop? - B-05 sugere contêiner; decidir em
   T-036.

## 11. Referências

- [Vaadin - Responsiveness](https://vaadin.com/docs/latest/designing-apps/responsiveness)
- [Vaadin - Lumo responsive utility classes](https://vaadin.com/docs/latest/styling/lumo/utility-classes)
- [Vaadin - Form Layout](https://vaadin.com/docs/latest/components/form-layout)
- [Vaadin - Dialog](https://vaadin.com/docs/latest/components/dialog)
- [WCAG 2.2](https://www.w3.org/TR/WCAG22/) (W3C Recommendation, 2023) - 1.4.4,
  1.4.10, 2.5.8
- Wiener, P.; Ekholm, J.; Haller, K. *Modular Responsive Web Design using Element
  Queries*. arXiv:1511.01223, 2015.
- Wang et al. *Guidelines for Adaptive UI*. arXiv:2405.08302, 2024.
- Dubiel et al. *Interaction Context Modeling*. arXiv:2203.16882, 2022.
- ADR-056 §2 - Design Responsivo Mobile-First (`docs/architecture/decisions/`)
- ADR-057 - WCAG 2.2 AA (`docs/architecture/decisions/`)
- ADR-100, ADR-101 - componentes de view e construção CRUD
- [design.md - D-17](../../openspec/changes/ia-core-view-ui-standardization/design.md)
- [literature-review.md §9.2](../../openspec/changes/ia-core-view-ui-standardization/literature-review.md)
- [tabs.md](tabs.md), [components.md](components.md), [tokens.md](tokens.md)
- [RN-VIEW-001 - VIW_003/VIW_021](../business-rules/RN-VIEW-001-MelhoriasVisuais.md)
- [TC-CDU085-003](../test_cases/TC-CDU085-melhorias-visuais.md)
