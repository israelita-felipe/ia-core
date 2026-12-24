# Guia de migração do ia-core-view

Guia para consumidores do `ia-core-view` migrarem da API anterior para a API da
padronização de view/UI (ADR-105, change `ia-core-view-ui-standardization`,
`UC-085` / `RN-VIEW-001` / `TC-CDU085-005`).

**Quebra de compatibilidade aceita.** O usuário aceitou a quebra das fábricas em
2026-12-23 (**OQ-VIEW-003**), assumindo uma **versão major** conforme a
**ADR-037** (Semantic Versioning 2.0.0). Este guia documenta o antes/depois por
API; a versão concreta da release é decisão do processo de release e **não** é
fixada aqui.

> **Escopo.** Este guia cobre as mudanças já presentes na árvore de código do
> módulo. Mudanças de responsividade ainda em andamento (por exemplo
> `T-036`, escala progressiva `1/2/4/6/6` de colunas) serão acrescentadas quando
> forem concluídas.

## Legenda de compatibilidade

| Marcador | Significado |
|---|---|
| **QUEBRA BINÁRIA** | O descritor do método mudou: classes compiladas contra a versão antiga falham em runtime (`NoSuchMethodError`) até serem recompiladas. |
| **QUEBRA DE FONTE** | O código do consumidor não compila mais sem ajuste. |
| **MUDANÇA DE COMPORTAMENTO** | Compila e roda, mas o comportamento visível ou estrutural mudou. |
| **ADITIVO** | Nova API; nada do que existia foi removido. |
| **NÃO QUEBRA** | Troca interna sem mudança de contrato. |

Resumo:

| API | Marcador |
|---|---|
| `HasTabSheetCreator.createTabSheet()` | QUEBRA BINÁRIA + QUEBRA DE FONTE (overrides) + MUDANÇA DE COMPORTAMENTO |
| `HasMessageNotification.show*` | QUEBRA BINÁRIA + QUEBRA DE FONTE |
| `IFormView.ScreenSize` | MUDANÇA DE COMPORTAMENTO (valores do enum) |
| `FormView` (defaults responsivos) | MUDANÇA DE COMPORTAMENTO |
| `PageView` / `CollectionPageView` (tamanhos e toolbar) | MUDANÇA DE COMPORTAMENTO |
| `ListView` (variante de Grid) | NÃO QUEBRA |
| `Has*Creator` novos | ADITIVO |
| `ViewVariant` / `HasViewVariants` / `ViewVariantStyle` / `ViewTheme` / `ViewThemeContext` | ADITIVO |
| `IaTabSheet` / `TabSheetLevel` / `TabSheetHierarchyException` | ADITIVO |

---

## 1. Fábricas `Has*Creator` novas

Todos os criadores ficam em
`com.ia.core.view.components.properties` e são interfaces `default`: basta a
view implementá-las (ou estender uma classe base que já as implemente) para
chamar os métodos. São **ADITIVO** - o código antigo continua compilando - mas a
partir desta versão o padrão (D-04) é que views concretas não instanciem
componentes Vaadin diretamente.

### 1.1 `HasButtonCreator`

Cria `Button` com nome acessível, ajuda como tooltip e variantes; o ícone é
sempre decorativo (`aria-hidden="true"`).

```java
// Antes
Button salvar = new Button("Salvar");
salvar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

// Depois
Button salvar = createButton("Salvar", ajuda, ButtonVariant.LUMO_PRIMARY);
```

| Antes | Depois |
|---|---|
| `new Button(label)` | `createButton(label, help)` |
| `button.addThemeVariants(...)` | `createButton(label, help, variants...)` |
| `button.setIcon(icon)` | `createButton(label, help, icon, variants...)` |
| `new Button()` + `setAriaLabel(...)` + `setIcon(...)` | `createIconButton(ariaLabel, help, icon, variants...)` |

### 1.2 `HasDatePickerCreator`

Estende `HasDateTimeCreator` e reutiliza a mesma internacionalização de data,
acrescentando largura total.

```java
// Antes
DatePicker inicio = createDateField("Início", ajuda);
inicio.setWidthFull();

// Depois
DatePicker inicio = createDatePicker("Início", ajuda);
```

| Antes | Depois |
|---|---|
| `createDateField(label, help)` + `setWidthFull()` | `createDatePicker(label, help)` |
| `new DatePicker(label)` | `createDatePicker(label, help)` |

### 1.3 `HasNumberFieldCreator`

```java
// Antes
NumberField valor = new NumberField("Valor");
IntegerField quantidade = new IntegerField("Quantidade");

// Depois
NumberField valor = createNumberField("Valor", ajuda);
IntegerField quantidade = createIntegerField("Quantidade", ajuda);

// Com limites e passo
NumberField percentual = createNumberField("Percentual", ajuda, 0, 100, 0.5);
IntegerField paginas = createIntegerField("Páginas", ajuda, 1, 999, 1);
```

Os limites (`min`/`max`) são dicas de componente e **não** substituem a
validação de regra de negócio no servidor.

### 1.4 `HasGridColumnCreator`

Estende `HasTranslator`: o header é traduzido pela chave informada e a coluna
recebe largura automática.

```java
// Antes
grid.addColumn(Pessoa::getNome)
    .setHeader($(PessoaTranslator.NOME))
    .setAutoWidth(true);

// Depois
addColumn(grid, Pessoa::getNome, PessoaTranslator.NOME);

// Também disponível
addColumn(grid, PessoaDTO.CAMPOS.NOME, PessoaTranslator.NOME); // por propriedade
addColumn(grid, new ComponentRenderer<>(...), PessoaTranslator.ACOES); // por renderer
```

### 1.5 `HasNotificationCreator`

```java
// Antes
Notification notification = new Notification(mensagem, 3000,
    Notification.Position.BOTTOM_END);
notification.open();

// Depois
Notification notification = createNotification(mensagem); // 3000 ms, BOTTOM_END
notification.open();

// Ou já aberta
showNotification(mensagem);

// Explícito
showNotification(mensagem, 5000, Notification.Position.TOP_END);
```

As constantes `DEFAULT_NOTIFICATION_DURATION` (3000) e
`DEFAULT_NOTIFICATION_POSITION` (`BOTTOM_END`) preservam os padrões anteriores.

### 1.6 `HasBadgeCreator`

```java
// Antes
Badge badge = new Badge(texto);
badge.addThemeVariants(BadgeVariant.SUCCESS);

// Depois
Badge badge = createBadge(texto, BadgeVariant.SUCCESS);
Badge contagem = createBadge("3", "3 pendências", "Existem 3 itens pendentes");
```

O texto do badge é sempre visível; o significado não pode depender só da cor.
Como `Badge` não tem slot de helper text, a ajuda vira o atributo `title`.

---

## 2. `HasTabSheetCreator` e `IaTabSheet`

Pacote: `com.ia.core.view.properties`.

### 2.1 `createTabSheet()` retorna `IaTabSheet`

```java
// Antes
default TabSheet createTabSheet() {
  return new TabSheet();
}

// Depois
default IaTabSheet createTabSheet() {
  return new IaTabSheet(TabSheetLevel.CONTAINER);
}
```

- **QUEBRA BINÁRIA:** o descritor mudou de
  `()Lcom/vaadin/flow/component/tabs/TabSheet;` para
  `()Lcom/ia/core/view/properties/IaTabSheet;`. Consumidores compilados contra a
  versão antiga recebem `NoSuchMethodError` até serem recompilados.
- **QUEBRA DE FONTE em overrides:** subclasses ou interfaces que sobrescrevem
  `TabSheet createTabSheet()` não compilam mais; o retorno do override precisa
  ser `IaTabSheet` (ou um subtipo).
- Atribuições antigas continuam compilando, porque `IaTabSheet extends TabSheet`:

```java
TabSheet sheet = createTabSheet();   // compila
IaTabSheet ias = createTabSheet();    // tipo novo
```

- **MUDANÇA DE COMPORTAMENTO:** o `IaTabSheet` aplica as regras da D-16:
  - profundidade máxima de **2 níveis de conteúdo**; o terceiro nível lança
    `TabSheetHierarchyException` (`VIW_020`);
  - abas registradas por chave preservam a seleção ao serem recriadas;
  - `addLazyTab(...)` só cria o conteúdo na primeira seleção.

### 2.2 `createToolBarTabSheet()` (novo)

```java
IaTabSheet toolbar = createToolBarTabSheet();
```

Cria `IaTabSheet(TabSheetLevel.TOOLBAR)`, com a classe CSS
`ia-toolbar-tabs` (`IaTabSheet.TOOLBAR_CSS_CLASS`). A toolbar não conta como
nível de conteúdo, é única por página e **não aceita conteúdo de formulário**:
`IaTabSheet.requireActionContent(component)` lança `IllegalArgumentException`
para campos com valor ou `FormLayout`.

### 2.3 `createLazyTab(...)` (novo)

```java
createLazyTab(tabSheet, "dados", "Dados", () -> new DadosFormView(...));
createLazyTab(tabSheet, "anexos", VaadinIcon.PAPERCLIP.create(), "Anexos",
    () -> new AnexosView(...));
```

O `Supplier` é chamado no máximo uma vez, na primeira seleção da aba.

### 2.4 Métodos `createTab(...)` existentes

As sobrecargas `createTab(...)` que recebem `TabSheet` continuam com a mesma
assinatura e comportamento (ADITIVO no tocante à nova hierarquia).

---

## 3. `HasMessageNotification`

Pacote: `com.ia.core.view.components.properties`. A interface agora estende
`HasNotificationCreator` e `HasViewVariants`.

### 3.1 Variantes: `NotificationVariant` do Lumo → `ViewVariant`

```java
// Antes
showMessage(NotificationVariant.LUMO_ERROR, "Falha ao salvar");

// Depois
showMessage(ViewVariant.ERROR, "Falha ao salvar");
```

**QUEBRA DE FONTE:** o overload `showMessage(NotificationVariant, String)` não
existe mais. O overload novo é `showMessage(ViewVariant, String)`.

### 3.2 Retorno: `void` → `Notification`

```java
// Antes
default void showMessage(String message) { ... }

// Depois
default Notification showMessage(String message) { ... }
```

A tabela vale para todos os métodos:

| Antes | Depois |
|---|---|
| `void showErrorMessage(String)` | `Notification showErrorMessage(String)` |
| `void showMessage(NotificationVariant, String)` | `Notification showMessage(ViewVariant, String)` |
| `void showMessage(String)` | `Notification showMessage(String)` |
| `void showPrimaryMessage(String)` | `Notification showPrimaryMessage(String)` |
| `void showSucessMessage(String)` | `Notification showSucessMessage(String)` |
| `void showWarnMessage(String)` | `Notification showWarnMessage(String)` |
| - | `Notification showInfoMessage(String)` **(novo)** |

- **QUEBRA DE FONTE:** classes que sobrescrevem esses métodos com `void` não
  compilam mais; o override precisa retornar `Notification`. Chamadas que
  ignoram o retorno continuam compilando.
- **QUEBRA BINÁRIA:** o descritor de retorno faz parte da assinatura;
  recompile todos os módulos consumidores.
- **Intenções semânticas:** `ViewVariant` tem `ERROR`, `SUCCESS`, `WARNING`,
  `INFO`, `PRIMARY` e `CONTRAST`. `showMessage(String)` mantém a intenção de
  contraste (`CONTRAST`), como antes (`LUMO_CONTRAST`).

### 3.2.1 Construtor de notificação substituível

A notificação agora é criada por `createNotification(message)` em vez de
`new Notification(...)` dentro da interface. Consumidores podem sobrescrever
`createNotification(...)` (por exemplo, para mudar duração/posição padrão sem
reimplementar as variantes).

---

## 4. `ViewVariant`, `HasViewVariants`, `ViewVariantStyle`, `ViewTheme` e `ViewThemeContext` (novos)

Pacotes: `com.ia.core.view.components.properties` (`ViewVariant`,
`HasViewVariants`, `ViewVariantStyle`) e `com.ia.core.view.theme` (`ViewTheme`,
`ViewThemeContext`).

Substituem o uso direto de variantes específicas de tema nas classes base
(D-05). Cada intenção mapeia para a variante nativa do tema ativo e **sempre**
aplica a classe CSS semântica `ia-variant-*`.

```java
// Antes
notification.addThemeVariants(NotificationVariant.LUMO_ERROR);

// Depois
applyViewVariant(notification, ViewVariant.ERROR); // em uma classe que implementa HasViewVariants
```

```java
// Resolver sem aplicar
ViewVariantStyle estilo = resolveViewVariant(ViewVariant.SUCCESS);
estilo.themeNames();   // nomes de tema nativos do tema ativo
estilo.cssClasses();   // sempre inclui "ia-variant-success"
estilo.cssFallback();  // true quando o tema não tem variante nativa
```

Matriz de variantes nativas:

| Intenção | Lumo | MD3 |
|---|---|---|
| `ERROR` | `error` | `error` |
| `SUCCESS` | `success` | `success` |
| `WARNING` | `warning` | `warning` |
| `INFO` | `primary` (fallback) | `info` |
| `PRIMARY` | `primary` | sem variante (CSS `ia-variant-primary`) |
| `CONTRAST` | `contrast` | sem variante (CSS `ia-variant-contrast`) |

**Tema ativo em código de consumidor:**

```java
ViewTheme tema = ViewThemeContext.getTheme();        // LUMO por padrão
ThemeState aparencia = ViewThemeContext.getAppearance(); // LIGHT por padrão
boolean md3 = tema.isMd3();
ViewTheme configurado = ViewTheme.fromName("md3");    // normaliza a configuração
```

Sem sessão Vaadin (teste unitário puro), `ViewThemeContext` retorna
`ViewTheme.LUMO` e `ThemeState.LIGHT`. O contexto é sincronizado na sessão pelo
`Md3ThemeManager` e vale para toda a sessão (limitação documentada: abas do
mesmo navegador compartilham o último tema/aparência).

---

## 5. `ScreenSize` (breakpoints)

`IFormView.ScreenSize`, em `com.ia.core.view.components.form`.

| Valor | Antes (px) | Depois (px) |
|---|---|---|
| `XSM` | 1 | 0 |
| `SM` | 480 | 640 |
| `MD` | 640 | 768 |
| `LG` | 720 | 1024 |
| `XLG` | 1080 | 1440 |

**MUDANÇA DE COMPORTAMENTO - não gera erro de compilação.** Os nomes do enum
foram preservados, mas cada um passou a valer outro breakpoint, agora alinhado
ao Lumo/Vaadin (640/768/1024/1440). Consequências para consumidores:

- `ScreenSize.SM.getWidthValue()` retorna `640px` (antes `480px`), e assim por
  diante; qualquer layout montado com `step(ScreenSize.X, n)` muda de faixa.
- Código que comparava números fixos (`if (largura >= 720)`) deve migrar para o
  enum ou para os mesmos breakpoints canônicos.

---

## 6. `FormView` - defaults responsivos

`FormView.createResponsiveSteps()` continua usando todos os `ScreenSize`, mas os
limiares mudaram (seção 5). Defaults atuais das colunas (métodos protegidos
`xsm()`, `sm()`, `md()`, `lg()`, `xlg()`, sobrescrevíveis):

| Faixa | Colunas |
|---|---|
| `XSM` (abaixo de 640px) | 1 |
| `SM` (640px) | 6 |
| `MD` (768px) | 6 |
| `LG` (1024px) | 6 |
| `XLG` (1440px) | 6 |

**MUDANÇA DE COMPORTAMENTO:** o salto de 1 para 6 colunas acontecia em 480px
(`SM` antigo) e agora acontece em 640px. Formulários em telas entre 480px e
639px passam a exibir 1 coluna em vez de 6.

Para preservar o layout antigo temporariamente, sobrescreva os métodos na sua
view:

```java
@Override
protected int sm() {
  return 6;
}
```

`MapFormView` e `ConfigurationPageView` mantêm o override de uma única etapa
`XSM` nesta versão; a correção para etapas progressivas está prevista em
`T-036` e será documentada quando concluída.

---

## 7. `PageView` e `CollectionPageView` - tamanhos e toolbar

### 7.1 Tamanho do editor vem de tokens

```java
// Antes
protected Size getEditorWidth()  { return Size.builder().size(800).unit(Unit.PIXELS).build(); }
protected Size getEditorHeight() { return Size.builder().size(600).unit(Unit.PIXELS).build(); }

// Depois
protected Size getEditorWidth()  { return ViewSizeTokens.editorWidth(); }
protected Size getEditorHeight() { return ViewSizeTokens.editorHeight(); }
```

Os tokens `--ia-size-editor-width` (800px) e `--ia-size-editor-height` (600px)
estão em `themes/core/ia-tokens.css`; os valores padrão são os mesmos de antes,
mas agora o consumidor pode sobrescrevê-los no CSS do tema:

```css
html {
  --ia-size-editor-width: min(800px, 90vw);
  --ia-size-editor-height: 70vh;
}
```

`Size` e `ViewSizeTokens` continuam disponíveis; `ViewSizeTokens.size(token)`
falha com mensagem explícita para token inexistente ou não convertível. O mesmo
vale para `PageEditor` e `PageActionFactory`, que também passaram a usar os
tokens.

`CollectionPageView` herda de `PageView` e, portanto, herda os mesmos
tamanhos/tokens - não há contrato próprio novo.

### 7.2 Toolbar da página usa `createToolBarTabSheet()`

```java
// Antes
public TabSheet createToolBar() {
  this.tabBar = createTabSheet();
  ...
}

// Depois
public TabSheet createToolBar() {
  this.tabBar = createToolBarTabSheet();
  ...
}
```

**MUDANÇA DE COMPORTAMENTO:** a toolbar da página agora é um
`IaTabSheet(TabSheetLevel.TOOLBAR)`, com a classe CSS `ia-toolbar-tabs` e a
recusa de conteúdo de formulário. Subclasses que sobrescreviam
`createTabSheet()` esperando customizar a toolbar devem sobrescrever
`createToolBarTabSheet()`. `addToolBarComponent(group, component)` valida o
conteúdo com `IaTabSheet.requireActionContent(component)` e lança
`IllegalArgumentException` para formulário.

---

## 8. `ListView` - variante de Grid agnóstica

```java
// Antes
addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);

// Depois
addThemeVariants(GridVariant.WRAP_CELL_CONTENT);
```

**NÃO QUEBRA** o contrato público: o nome de tema aplicado continua
`wrap-cell-content` nos dois casos. A constante específica do Lumo foi trocada
pela estrutural do Vaadin 25, que vale para Lumo e MD3. Se algum teste do
consumidor procurava a constante antiga, ajuste o import; se procurava o
atributo de tema, nada muda.

---

## 9. Mitigação para consumidores

### 9.1 Se você compila contra a API antiga

Sintomas mais comuns e onde estão:

| Erro | Causa | Seção |
|---|---|---|
| `cannot find symbol: method showMessage(NotificationVariant,String)` | overload removido | 3.1 |
| `showMessage(String) in X cannot implement showMessage(String) in HasMessageNotification; return type void is not compatible with Notification` | override com `void` | 3.2 |
| `createTabSheet() in X cannot override createTabSheet() in HasTabSheetCreator; return type TabSheet is not compatible with IaTabSheet` | override com `TabSheet` | 2.1 |
| `NoSuchMethodError: HasTabSheetCreator.createTabSheet()Lcom/vaadin/flow/component/tabs/TabSheet;` | dependência/binário antigo em runtime | 2.1 |
| `NoSuchMethodError: HasMessageNotification.showMessage(Ljava/lang/String;)V` | binário antigo em runtime | 3.2 |
| Nenhum erro, mas a tela mudou de layout | breakpoints do `ScreenSize` | 5, 6 |
| `IllegalArgumentException: A toolbar de ações não pode conter conteúdo de formulário` | toolbar recebeu campo/FormLayout | 2.2, 7.2 |
| `TabSheetHierarchyException` | terceiro nível de abas de conteúdo | 2.1 |

Para os `NoSuchMethodError`: limpe e recompile todo o reactor contra a nova
versão (`mvn -pl ia-core-view -am clean install`, ou o build completo do
projeto). Não misture artefatos compilados contra versões diferentes.

### 9.2 Como localizar os usos

```bash
# Notificações e variantes de notificação
grep -rn "NotificationVariant\.LUMO_" --include='*.java' .
grep -rn "showErrorMessage\|showSucessMessage\|showWarnMessage\|showPrimaryMessage" --include='*.java' .

# Overrides de showMessage / createTabSheet
grep -rn "showMessage\s*(" --include='*.java' .
grep -rn "createTabSheet()" --include='*.java' .

# Breakpoints e tamanhos
grep -rn "ScreenSize\." --include='*.java' .
grep -rn "getEditorWidth\|getEditorHeight" --include='*.java' .
grep -rn "GridVariant\.LUMO_WRAP_CELL_CONTENT" --include='*.java' .

# Instanciação crua a migrar para os criadores
grep -rn "new Button(\|new DatePicker(\|new NumberField(\|new IntegerField(\|new Badge(\|new Notification(" --include='*.java' .
```

### 9.3 Ordem de migração recomendada

1. Atualize a dependência do `ia-core-view` e recompile o consumidor contra a
   nova versão para ver todos os erros de uma vez (não tente manter binários
   antigos).
2. Troque `NotificationVariant.LUMO_*` por `ViewVariant.*` e ajuste os métodos
   de `HasMessageNotification` (retorno `Notification`).
3. Ajuste overrides de `createTabSheet()` para retornar `IaTabSheet`; use
   `createToolBarTabSheet()` na toolbar e `createLazyTab(...)` para abas
   carregadas sob demanda.
4. Substitua `new` de componentes pelos `Has*Creator` correspondentes.
5. Revise os layouts que dependem de `ScreenSize`: confira 320/360/640/768/
   1024/1440 px e 200% de zoom (matriz da D-17).
6. Rode os testes de UI (Browserless Testing) e verifique visualmente
   notificações, abas e formulários em Lumo e, se aplicável, MD3.

### 9.4 Rollback

Não há migração de dados, banco ou configuração persistida: o rollback é de
código/dependência.

1. **Volte o pin da dependência** no `pom.xml` do consumidor para a última
   versão compatível do `ia-core-view` e recompile todo o consumidor.
2. **Restaure os overrides antigos** (`void showMessage(...)`,
   `TabSheet createTabSheet()`) junto com o pin - não os mantenha com a versão
   nova.
3. **Evite binários mistos:** módulos compilados contra versões diferentes do
   `ia-core-view` na mesma aplicação produzem `NoSuchMethodError`; faça um
   build limpo após o pin.
4. **Rollback só visual dos breakpoints:** sobrescreva `xsm()/sm()/md()/lg()/
   xlg()` na sua `FormView` e os tokens `--ia-size-editor-*` no CSS; não é
   necessário reverter o módulo.
5. A remoção do TestBench (T-044) é a única parte irreversível da change; o
   rollback do restante é por fase (ADR-105, Migration Plan).

### 9.5 Checklist rápido

- [ ] Recompilei todo o consumidor contra a versão nova, sem binários antigos.
- [ ] Não uso mais `NotificationVariant.LUMO_*` nas classes que herdam de `HasMessageNotification`.
- [ ] Meus overrides de `showMessage`/`show*Message` retornam `Notification`.
- [ ] Meus overrides de `createTabSheet()` retornam `IaTabSheet`.
- [ ] A toolbar usa `createToolBarTabSheet()` e não contém formulário.
- [ ] Revisei os layouts afetados pelos breakpoints 640/768/1024/1440.
- [ ] Migrei os `new` de componentes para os criadores.
- [ ] Testes de UI verdes em Lumo (e MD3, quando aplicável).
