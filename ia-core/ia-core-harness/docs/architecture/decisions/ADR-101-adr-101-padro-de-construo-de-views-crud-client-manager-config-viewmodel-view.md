---
adr: ADR-101
title: adr-101:-padrão-de-construção-de-views-crud-(client,-manager,-config,-viewmodel,-view)
status: Aceito
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-101
title: "ADR-101: Padrão de Construção de Views CRud (Client, Manager, Config, ViewModel, View)"
status: Aceito
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-101: Padrão de Construção de Views CRud (Client, Manager, Config, ViewModel, View)

## Status

✅ Aceito

## Deciders

- Israel Araújo

## Data

2026-11-20

## Tags

[architecture, pattern, vaadin, view, ui, crud, mvvm, client, manager, config]

## Contexto e Problema

O módulo `ia-core-view` fornece infraestrutura completa para construção de interfaces Vaadin seguindo o padrão MVVM (ADR-008). No entanto, ao desenvolver agentes, a padronização não está sendo seguida consistentemente.

Ao construir um CRUD na camada da view, é necessário desenvolver **cinco camadas obrigatórias**:

1. **`*Client`** — cliente REST (Feign) que se comunica com o serviço de backend
2. **`*Manager`** — gerenciador da view que orquestra o client e expõe operações CRUD
3. **`*Config` (ManagerConfig / ViewModelConfig)** — configuração de injeção de dependências e segurança
4. **`*ViewModel`** — lógica de apresentação (estado da página, CRUD, filtros)
5. **`*View`** — componentes UI (PageView, FormView, ListView, CollectionPageView)

Sem um ADR consolidado que abranja **todas** essas camadas em conjunto, desenvolvedores criam views de forma inconsistente, omitindo camadas ou misturando responsabilidades (ex: lógica de negócio na View).

## Drivers de Decisão

- **Padronização**: Todos os CRUDs de view devem seguir as 5 camadas obrigatórias
- **Separação de responsabilidades**: View não contém lógica de negócio; ViewModel não contém regras de domínio
- **Type Safety**: Uso de constantes `CAMPOS` do DTO para binding (ADR-040)
- **i18n obrigatória**: Labels, help text e validações via Translator (ADR-003)
- **Segurança**: Integração com `DefaultSecuredViewBaseManager` e `CoreSecurityViewAuthorizationManager`
- **Consistência**: Padrão aplicado em todos os módulos view (ia-core-view, ia-core-security-view, biblia-view)

## Opções Consideradas

| Opção | Prós | Contras | Decisão |
|-------|------|---------|---------|
| Manter documentação dispersa em ADRs individuais (CORE-008, CORE-099, CORE-100) | Sem trabalho adicional | Desenvolvedor precisa ler múltiplos ADRs para entender o fluxo completo | ❌ Rejeitado |
| Criar ADR consolidado das 5 camadas de construção de view CRUD | Documentação centralizada, fluxo completo, checklist claro | Requer trabalho inicial de documentação | ✅ Aceito |

## Decisão

Adotar o **ADR de Construção de Views CRud** que define as 5 camadas obrigatórias e o fluxo completo para criar qualquer view CRUD no framework ia-core.

Toda nova entidade com gerenciamento de interface deve ter:

```
<modulo>-view/
└── src/main/java/com/ia/<modulo>/view/<entidade>/
    ├── <Entidade>Client.java              # Camada 1: Client REST (Feign)
    ├── <Entidade>Manager.java             # Camada 2: Manager da view
    ├── <Entidade>ServiceConfig.java       # Camada 3: Config de DI + segurança
    ├── page/
    │   ├── <Entidade>PageView.java        # Camada 5a: View de página (PageView)
    │   ├── <Entidade>PageViewModel.java   # Camada 4a: ViewModel de página
    │   └── <Entidade>PageViewModelConfig.java  # Camada 3b: Config do ViewModel
    ├── form/
    │   ├── <Entidade>FormView.java        # Camada 5b: View de formulário (FormView)
    │   ├── <Entidade>FormViewModel.java   # Camada 4b: ViewModel de formulário
    │   └── <Entidade>FormViewModelConfig.java  # Camada 3c: Config do FormViewModel
    ├── collection/                        # Opcional: coleções em cascata (ADR-099)
    │   ├── <TipoColecao>CollectionPageView.java
    │   ├── <TipoColecao>CollectionPageViewModel.java
    │   └── <TipoColecao>CollectionPageViewModelConfig.java
    └── list/
        └── <Entidade>ListView.java        # Camada 5c: View de lista (ListView)
```

## Camada 1: Client (Feign REST)

**Arquivo**: `<Entidade>Client.java`

**Regras**:
- DEVE estender `DefaultBaseClient<DTO>` (que agrega Count, Find, Delete, List, Save)
- DEVE usar `@FeignClient` com nome e URL configurados via properties
- DEVE ser uma interface (implementação automática pelo Feign)
- NÃO DEVE conter lógica de negócio

```java
@FeignClient(name = "<Entidade>Client.NOME", url = "<Entidade>Client.URL")
public interface <Entidade>Client extends DefaultBaseClient<<Entidade>DTO> {
    String NOME = "<entidade>";
    String URL = "${feign.host}/api/${api.version}/${feign.url.<entidade>}";
}
```

## Camada 2: Manager

**Arquivo**: `<Entidade>Manager.java`

**Regras**:
- DEVE estender `DefaultSecuredViewBaseManager<DTO>` (segurança habilitada)
- OU estender `DefaultBaseManager<DTO>` (sem segurança)
- DEVE ser anotado com `@Service`
- DEVE receber `*ServiceConfig` no construtor
- DEVE implementar `getFunctionalityTypeName()` retornando o nome da entidade para logs de operação

```java
@Service
public class <Entidade>Manager extends DefaultSecuredViewBaseManager<<Entidade>DTO> implements <Entidade>UseCase {
    public <Entidade>Manager(<Entidade>ServiceConfig serviceConfig) {
        super(serviceConfig);
    }
    @Override
    public String getFunctionalityTypeName() {
        return <Entidade>Translator.<ENTIDADE>;
    }
}
```

## Camada 3: Configuração (DI + Segurança)

### 3a. ManagerConfig / ServiceConfig

**Arquivo**: `<Entidade>ServiceConfig.java`

**Regras**:
- DEVE ser anotado com `@Component`
- DEVE estender `DefaultSecuredViewBaseMangerConfig<DTO>`
- DEVE receber `BaseClient<DTO>` e `CoreSecurityViewAuthorizationManager` no construtor

```java
@Component
public class <Entidade>ServiceConfig extends DefaultSecuredViewBaseMangerConfig<<Entidade>DTO> {
    public <Entidade>ServiceConfig(BaseClient<<Entidade>DTO> client,
                                   CoreSecurityViewAuthorizationManager authorizationManager) {
        super(client, authorizationManager);
    }
}
```

### 3b. PageViewModelConfig

**Arquivo**: `<Entidade>PageViewModelConfig.java`

**Regras**:
- DEVE ser anotado com `@UIScope` e `@Component`
- DEVE estender a config base apropriada (`BibliaLogableEntityPageViewModelConfig` ou `EntityPageViewModelConfig`)
- DEVE receber o Manager/Service, LogOperationManager e eventuais serviços adicionais
- DEVE sobrescrever `createFormViewModelConfig(boolean readOnly)` para retornar o `*FormViewModelConfig`

```java
@UIScope
@Component
public class <Entidade>PageViewModelConfig extends BibliaLogableEntityPageViewModelConfig<<Entidade>DTO> {
    @Getter
    private final <OutroServico> outroServico;

    public <Entidade>PageViewModelConfig(<Entidade>Manager service,
                                         <OutroServico> outroServico,
                                         LogOperationManager logOperationService) {
        super(service, logOperationService);
        this.outroServico = outroServico;
    }

    @Override
    protected FormViewModelConfig<<Entidade>DTO> createFormViewModelConfig(boolean readOnly) {
        return new <Entidade>FormViewModelConfig(readOnly, outroServico);
    }
}
```

### 3c. FormViewModelConfig

**Arquivo**: `<Entidade>FormViewModelConfig.java`

**Regras**:
- DEVE estender `FormViewModelConfig<DTO>`
- DEVE receber `boolean readOnly` e serviços adicionais necessários para campos de combo/lookup

```java
public class <Entidade>FormViewModelConfig extends FormViewModelConfig<<Entidade>DTO> {
    @Getter
    private final <OutroServico> outroServico;

    public <Entidade>FormViewModelConfig(boolean readOnly, <OutroServico> outroServico) {
        super(readOnly);
        this.outroServico = outroServico;
    }
}
```

## Camada 4: ViewModel

### 4a. PageViewModel

**Arquivo**: `<Entidade>PageViewModel.java`

**Regras**:
- DEVE ser anotado com `@UIScope` e `@Component`
- DEVE estender a classe base apropriada (`BibliaLogableEntityPageViewModel` ou `EntityPageViewModel`)
- DEVE sobrescrever: `createFormViewModel()`, `createNewObject()`, `createSearchRequest()`, `getType()`, `getId()`
- NÃO DEVE conter lógica de negócio (apenas lógica de apresentação)

```java
@UIScope
@Component
public class <Entidade>PageViewModel extends BibliaLogableEntityPageViewModel<<Entidade>DTO> {

    public <Entidade>PageViewModel(<Entidade>PageViewModelConfig config) {
        super(config);
    }

    @Override
    public <Entidade>PageViewModelConfig getConfig() {
        return (<Entidade>PageViewModelConfig) super.getConfig();
    }

    @Override
    public IFormViewModel<<Entidade>DTO> createFormViewModel(FormViewModelConfig<<Entidade>DTO> config) {
        return new <Entidade>FormViewModel(config.cast());
    }

    @Override
    public <Entidade>DTO createNewObject() {
        return <Entidade>DTO.builder().build();
    }

    @Override
    protected SearchRequestDTO createSearchRequest() {
        return <Entidade>DTO.getSearchRequest();
    }

    @Override
    public Class<<Entidade>DTO> getType() {
        return <Entidade>DTO.class;
    }

    @Override
    public Long getId(<Entidade>DTO object) {
        return object.getId();
    }
}
```

### 4b. FormViewModel

**Arquivo**: `<Entidade>FormViewModel.java`

**Regras**:
- DEVE estender `FormViewModel<DTO>`
- DEVE receber `*FormViewModelConfig` no construtor
- DEVE sobrescrever `getConfig()` para retorno tipado

```java
public class <Entidade>FormViewModel extends FormViewModel<<Entidade>DTO> {

    public <Entidade>FormViewModel(<Entidade>FormViewModelConfig config) {
        super(config);
    }

    @Override
    public <Entidade>FormViewModelConfig getConfig() {
        return (<Entidade>FormViewModelConfig) super.getConfig();
    }
}
```

## Camada 5: View (UI)

### 5a. PageView

**Arquivo**: `<Entidade>PageView.java`

**Regras**:
- DEVE ser anotado com `@Route` (caminho em kebab-case) e `layout = <Layout>View.class`
- DEVE estender a classe base apropriada (`BibliaLogableEntityPageView` ou `EntityPageView` ou `PageView`)
- DEVE implementar `createFormView()` e `createListView()`
- NÃO DEVE conter lógica de negócio

```java
@Route(value = "<entidade>", layout = <Layout>View.class)
public class <Entidade>PageView extends BibliaLogableEntityPageView<<Entidade>DTO> {
    public static final String ROUTE = "<entidade>";

    public <Entidade>PageView(IPageViewModel<<Entidade>DTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public <Entidade>FormView createFormView(IFormViewModel<<Entidade>DTO> formViewModel) {
        return new <Entidade>FormView(formViewModel, viewFactory);
    }

    @Override
    public <Entidade>ListView createListView(IListViewModel<<Entidade>DTO> listViewModel) {
        return new <Entidade>ListView(listViewModel);
    }
}
```

### 5b. FormView

**Arquivo**: `<Entidade>FormView.java`

**Regras**:
- DEVE estender `FormView<DTO>`
- DEVE implementar `createLayout()`
- DEVE usar constantes `DTO.CAMPOS` para binding (ADR-040)
- DEVE usar `$(Translator.LABEL.X)` e `$(Translator.HELP.X)` para i18n (ADR-003)
- DEVE configurar binding com `getBinder()`
- NÃO DEVE usar strings hardcoded para labels

```java
public class <Entidade>FormView extends FormView<<Entidade>DTO> {

    public <Entidade>FormView(IFormViewModel<<Entidade>DTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        bind(<Entidade>DTO.CAMPOS.NOME,
            createTextField($(<Entidade>Translator.LABEL.NOME), $(<Entidade>Translator.HELP.NOME)));
        // ... mais campos ...
        getBinder().forField(nomeField)
            .asRequired($(<Entidade>Translator.VALIDATION.NOME_REQUIRED))
            .bind(<Entidade>DTO.CAMPOS.NOME);
    }

    @Override
    public <Entidade>FormViewModel getViewModel() {
        return (<Entidade>FormViewModel) super.getViewModel();
    }
}
```

### 5c. ListView

**Arquivo**: `<Entidade>ListView.java`

**Regras**:
- DEVE estender `ListView<DTO>`
- DEVE implementar `createColumns()`
- DEVE usar Translator para headers de coluna

```java
public class <Entidade>ListView extends ListView<<Entidade>DTO> {

    public <Entidade>ListView(IListViewModel<<Entidade>DTO> viewModel) {
        super(viewModel);
    }

    @Override
    protected void createColumns() {
        super.createColumns();
        addColumn(<Entidade>DTO::getNome)
            .setHeader($(<Entidade>Translator.LABEL.NOME));
        // ... mais colunas ...
    }
}
```

---

## 6. Coleções em Cascata dentro do FormView (ADR-099)

**Problema**: Muitos DTOs contêm coleções de objetos associados (ex: `schemas`, `campos`, `grupos` em `VersaoPerfilLeituraDFEDTO`) que precisam ser manipulados dentro do formulário pai. Adicionar `Grid` ou componentes Vaadin diretamente no `FormView` viola a separação de responsabilidades.

**Decisão**: Toda coleção em memória dentro de um `FormView` DEVE ser representada por uma `CollectionPageView<T>` específica, embutida como componente Vaadin no formulário pai.

### Estrutura para coleções em cascata

```
<modulo>-view/src/main/java/com/ia/<modulo>/view/<entidade>/
├── collection/
│   ├── <TipoColecao>CollectionPageView.java        # View da coleção
│   ├── <TipoColecao>CollectionPageViewModel.java   # ViewModel da coleção
│   └── <TipoColecao>CollectionPageViewModelConfig.java  # Config da coleção
```

### Regras obrigatórias

1. **NUNCA** adicionar `Grid`, `ListBox` ou componentes similares diretamente no `FormView` para manipular coleções de objetos associados
2. **SEMPRE** usar `CollectionPageView<T>` para coleções em memória dentro de formulários
3. O `CollectionPageViewModelConfig` deve receber um `DefaultCollectionBaseManager<T>` como serviço
4. O `DefaultCollectionBaseManager` deve receber um `DefaultCollectionBaseClient<T>` como cliente
5. Para coleções aninhadas (ex: grupos com subgrupos), cada nível de aninhamento tem sua própria `CollectionPageView`, embutida recursivamente
6. A coleção é mantida em memória pelo cliente durante a vida do formulário e persistida quando o formulário pai é salvo

### Exemplo: FormView com múltiplas coleções (VersaoPerfilLeituraDFE)

```java
public class VersaoPerfilLeituraDFEFormView extends FormView<VersaoPerfilLeituraDFEDTO> {

    @Override
    public void createLayout() {
        super.createLayout();

        // Campos scalares
        bind(VersaoPerfilLeituraDFEDTO.CAMPOS.NUMERO_VERSAO,
            createNumeroField($(VersaoPerfilLeituraDFETranslator.LABEL.NUMERO_VERSAO),
                $(VersaoPerfilLeituraDFETranslator.HELP.NUMERO_VERSAO)));

        bind(VersaoPerfilLeituraDFEDTO.CAMPOS.RASCUNHO,
            createCheckBoxField($(VersaoPerfilLeituraDFETranslator.LABEL.RASCUNHO),
                $(VersaoPerfilLeituraDFETranslator.HELP.RASCUNHO)));

        // Coleções em cascata (cada uma é uma CollectionPageView embutida)
        CollectionPageView<SchemaXsdPerfilDFEDTO> schemasView =
            new SchemaXsdCollectionPageView(schemasViewModel, viewFactory);
        add(schemasView, VersaoPerfilLeituraDFEDTO.CAMPOS.SCHEMAS);

        CollectionPageView<CampoPerfilLeituraDFEDTO> camposView =
            new CampoCollectionPageView(camposViewModel, viewFactory);
        add(camposView, VersaoPerfilLeituraDFEDTO.CAMPOS.CAMPOS);

        CollectionPageView<GrupoCampoPerfilDFEDTO> gruposView =
            new GrupoCollectionPageView(gruposViewModel, viewFactory);
        add(gruposView, VersaoPerfilLeituraDFEDTO.CAMPOS.GRUPOS);
    }
}
```

### Exemplo: Subgrupos aninhados recursivamente (GrupoCampoPerfilDFE)

```java
public class GrupoCollectionPageView extends CollectionPageView<GrupoCampoPerfilDFEDTO> {

    @Override
    protected void createLayout() {
        super.createLayout();
        addColumn(GrupoCampoPerfilDFEDTO::getNomeGrupo)
            .setHeader($(GrupoCampoPerfilDFETranslator.LABEL.NOME_GRUPO));
        addColumn(GrupoCampoPerfilDFEDTO::getXpathItens)
            .setHeader($(GrupoCampoPerfilDFETranslator.LABEL.XPATH_ITENS));

        // Cada grupo pode ter seus próprios subgrupos (CollectionPageView recursiva)
        // Embutida como célula ou detalhe expandido
    }
}
```

---

## 7. Métodos de Domínio Expostos na UI

**Problema**: O padrão diz "não coloque lógica de negócio no ViewModel", mas entidades como `VersaoPerfilLeituraDFE` têm métodos de domínio (ex: `isProntaParaHabilitacao()`, `temSchemaXSD()`) que precisam ser consultados na UI para habilitar/desabilitar botões e mostrar mensagens.

**Decisão**: O ViewModel DEVE expor métodos de apresentação que deleguem para a entidade/serviço, sem conter regras de negócio próprias. A View consome esses métodos para controlar visibilidade e estado de componentes.

### Padrão para métodos de domínio na UI

| Camada | Responsabilidade | Exemplo |
|--------|-----------------|---------|
| **Entidade** | Regras de domínio puro | `isProntaParaHabilitacao()`, `temSchemaXSD()` |
| **ViewModel** | Expõe métodos de apresentação | `canHabilitar()`, `isReadOnly()` |
| **View** | Consome para controlar UI | `isDeleteButtonVisible()`, botão Habilitar |

### Exemplo: ViewModel expondo método de domínio

```java
public class VersaoPerfilLeituraDFEPageViewModel extends BibliaLogableEntityPageViewModel<VersaoPerfilLeituraDFEDTO> {

    public boolean canHabilitar(VersaoPerfilLeituraDFEDTO object) {
        // Delegação para regra de domínio da entidade, não lógica própria
        return object != null && object.isProntaParaHabilitacao();
    }

    public boolean isEdicaoBloqueada(VersaoPerfilLeituraDFEDTO object) {
        return object != null && !object.isRascunho();
    }
}
```

### Exemplo: View consumindo método de domínio

```java
@Override
public boolean isEditButtonVisible() {
    var object = getViewModel().getSelected();
    return object != null && getViewModel().canEdit(object);
}

@Override
protected boolean canEdit(VersaoPerfilLeituraDFEDTO object) {
    return getViewModel().isEdicaoBloqueada(object) == false;
}
```

---

## 8. Translator com Interfaces BOTAO e MESSAGE

O padrão CORE-003 (i18n) documenta `LABEL`, `HELP` e `VALIDATION`. Para entidades com ações de negócio, o Translator DEVE também conter:

### Interface BOTAO — Labels de botões de ação

```java
public interface BOTAO {
    String VALIDAR = ENTITY + ".botao.validar";
    String HABILITAR = ENTITY + ".botao.habilitar";
    String CANCELAR = ENTITY + ".botao.cancelar";
}
```

Uso na View:
```java
button.setLabel($(VersaoPerfilLeituraDFETranslator.BOTAO.HABILITAR));
```

### Interface MESSAGE — Mensagens de negócio

```java
public interface MESSAGE {
    String NAO_PODE_EDITAR_HABILITADA = ENTITY + ".message.naoPodeEditarHabilitada";
    String VERSAO_SEM_CAMPOS_NEM_GRUPOS = ENTITY + ".message.versaoSemCamposNemGrupos";
    String ENTRY_POINT_JA_EXISTE = ENTITY + ".message.entryPointJaExiste";
}
```

Uso no ViewModel/View:
```java
showErrorMessage($(VersaoPerfilLeituraDFETranslator.MESSAGE.NAO_PODE_EDITAR_HABILITADA));
```

---

## 9. DTO com Campos Mistas (Scalares + Coleções Transientes)

DTOs como `VersaoPerfilLeituraDFEDTO` misturam campos scalares e coleções `@Transient`. As regras são:

| Tipo de campo | Onde aparece | Componente View |
|---------------|-------------|-----------------|
| Campo scalar (String, Integer, Boolean, Enum) | FormView principal | `createTextField`, `createCheckBoxField`, `createEnumComboBox` |
| Coleção `@Transient` (List de DTOs) | FormView principal, embutido | `CollectionPageView<T>` embutido via ADR-099 |
| Campo `@Transient` simples | FormView principal | Mesmo componente do tipo base |

O `PageViewModel` DEVE inicializar as coleções transientes no `createNewObject()`:
```java
@Override
public VersaoPerfilLeituraDFEDTO createNewObject() {
    return VersaoPerfilLeituraDFEDTO.builder()
        .rascunho(true)
        .schemas(new ArrayList<>())
        .campos(new ArrayList<>())
        .grupos(new ArrayList<>())
        .build();
}
```

---

## 10. Enums em Componentes de View

Enums como `TipoCampoPerfilDFE` e `PapelSchemaXSD` DEVEM ser renderizados com `createEnumComboBox()`:

```java
ComboBox<TipoCampoPerfilDFE> tipoField = createEnumComboBox(
    $(CampoPerfilLeituraDFETranslator.LABEL.TIPO_VALOR),
    $(CampoPerfilLeituraDFETranslator.HELP.TIPO_VALOR),
    TipoCampoPerfilDFE.class,
    item -> $(item) // LabelGenerator com i18n
);
add(tipoField, CampoPerfilLeituraDFEDTO.CAMPOS.TIPO_VALOR);
```

---

## 11. Subformulários (Form dentro de Form)

**Problema**: Alguns formulários precisam conter subformulários para entidades relacionadas (ex: `MetaFormView` contém um subformulário de `ContaDTO`). Sem um padrão, desenvolvedores instanciam `PageView` diretamente dentro do `FormView`, quebrando a separação de ViewModel e criando acoplamento.

**Decisão**: Subformulários DEVEM ser implementados como `PageView<T>` embutidas dentro do `FormView` pai, com seu próprio `ViewModel` e `Config`. O `FormView` pai não deve criar o ViewModel do subformulário diretamente; deve recebê-lo via injeção ou criar através do ViewModel do pai.

### Estrutura para subformulários

```
<modulo>-view/src/main/java/com/ia/<modulo>/view/<entidade>/
├── form/
│   ├── <Entidade>FormView.java              # FormView principal
│   ├── <Entidade>FormViewModel.java         # ViewModel do formulário principal
│   ├── <Entidade>FormViewModelConfig.java   # Config do formulário principal
│   └── subform/                             # Opcional: subformulários
│       ├── <SubEntidade>SubFormView.java    # SubFormView (estende PageView<SubDTO>)
│       ├── <SubEntidade>SubFormViewModel.java
│       └── <SubEntidade>SubFormViewModelConfig.java
```

### Regras obrigatórias

1. **NUNCA** instanciar `PageView` diretamente no construtor do `FormView` pai sem passar o `ViewModel` apropriado
2. O subformulário DEVE estender `PageView<SubDTO>` (ou `BibliaCollectionEntityPageView` para coleções)
3. O ViewModel do pai DEVE expor o ViewModel do subformulário (via getter)
4. O ViewModel do pai DEVE propagar `setReadOnly()` para o subformulário
5. O subformulário DEVE receber o `ViewFactory` do pai via construtor
6. Bindings do subformulário usam `SubDTO.CAMPOS` (não strings hardcoded)

### Exemplo: MetaFormView com subformulário de Conta

```java
public class MetaFormView extends FormView<MetaDTO> {

    private TabSheet tabSheet;
    private FormLayout informacoesGerais;
    private final ViewFactory viewFactory;

    public MetaFormView(IFormViewModel<MetaDTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
        this.viewFactory = viewFactory;
    }

    @Override
    public void createLayout() {
        super.createLayout();
        createMainTabSheet();
        createInformacoesGerais($(MetaTranslator.META));
    }

    protected void createMainTabSheet() {
        this.tabSheet = new TabSheet();
        add(tabSheet, 6);
    }

    protected void createInformacoesGerais(String label) {
        this.informacoesGerais = createFormLayout();
        createTab(tabSheet, VaadinIcon.FILE.create(), label, informacoesGerais);

        bind(MetaDTO.CAMPOS.VALOR,
            createValorField($(MetaTranslator.VALOR), $(MetaTranslator.HELP.VALOR)));
        bind(MetaDTO.CAMPOS.PRAZO,
            createPrazoField($(MetaTranslator.PRAZO), $(MetaTranslator.HELP.PRAZO)));

        createContaField($(MetaTranslator.CONTAS), $(MetaTranslator.HELP.CONTAS));
    }

    protected BibliaCollectionEntityPageView<ContaDTO> createContaField(
            String label, String help) {
        BibliaCollectionEntityPageView<ContaDTO> field = new BibliaCollectionEntityPageView<>(
            getViewModel().getContaPageViewModel(), this.viewFactory) {
            @Override
            public IFormView<ContaDTO> createFormView(
                    IFormViewModel<ContaDTO> formViewModel) {
                return new SelecionaContaFormView(formViewModel.cast(), this.viewFactory);
            }
            @Override
            public IListView<ContaDTO> createListView(
                    IListViewModel<ContaDTO> listViewModel) {
                return new ContaListView(listViewModel, this.viewFactory);
            }
        };
        field.setLabel(label);
        setHelp(field, help);
        field.setWidthFull();
        add(field, 6);
        return field;
    }
}
```

### Exemplo: ViewModel do pai expondo ViewModel do subformulário

```java
public class MetaFormViewModel extends FormViewModel<MetaDTO> {

    @Getter
    private AbstractContaCollectionPageViewModel contaPageViewModel;

    public MetaFormViewModel(MetaFormViewModelConfig config) {
        super(config);
        createContaPageViewModel(config);
    }

    protected void createContaPageViewModel(MetaFormViewModelConfig config) {
        var contaConfig = new BibliaCollectionEntityPageViewModelConfig<>(createContaService(config)) {
            @Override
            protected FormViewModelConfig<ContaDTO> createFormViewModelConfig(boolean readOnly) {
                return new SelecionaContaFormViewModelConfig(readOnly, config.getContaManager());
            }
        };
        this.contaPageViewModel = new AbstractContaCollectionPageViewModel(contaConfig) {
            @Override
            public IFormViewModel<ContaDTO> createFormViewModel(
                    FormViewModelConfig<ContaDTO> formConfig) {
                return new SelecionaContaFormViewModel(formConfig.cast());
            }
        };
    }

    @Override
    public void setReadOnly(boolean readOnly) {
        super.setReadOnly(readOnly);
        if (this.contaPageViewModel != null) {
            this.contaPageViewModel.setReadOnly(readOnly);
        }
    }
}
```

---

## 12. Diretriz UI/UX: Formulários com Abas (TabSheet)

**Objetivo**: Estabelecer regras obrigatórias para organização de formulários complexos em abas, garantindo consistência, acessibilidade e usabilidade.

### Quando usar abas

| Situação | Decisão |
|----------|---------|
| Formulário com > 10 campos scalares | ✅ Usar abas para agrupar |
| Formulário com coleções em cascata (schemas, campos, grupos) | ✅ Cada coleção em sua própria aba |
| Formulário com subformulários (ex: conta, contato) | ✅ Cada subformulário em sua própria aba |
| Formulário simples (< 10 campos, sem coleções) | ❌ Não usar abas; usar FormLayout simples |
| Campos todos relacionados a um único conceito | ❌ Não usar abas desnecessárias |

### Estrutura de abas padrão

```
FormView principal
├── TabSheet (abas principais)
│   ├── Aba 1: Informações Principais (obrigatório, sempre primeira)
│   │   ├── Campos scalares principais da entidade
│   │   └── Campos de identificação e status
│   ├── Aba 2: Coleção A (ex: Schemas XSD)
│   │   └── CollectionPageView<SchemaDTO>
│   ├── Aba 3: Coleção B (ex: Campos de mapeamento)
│   │   └── CollectionPageView<CampoDTO>
│   ├── Aba 4: Coleção C (ex: Grupos repetidos)
│   │   └── CollectionPageView<GrupoDTO>
│   └── Aba N: Subformulários relacionados (ex: Conta, Contato)
│       └── PageView<SubEntidade> embutido
```

### Regras de organização por aba

1. **Aba principal (primeira)**: DEVE conter apenas campos scalares essenciais da entidade (ID, nome, status, datas de auditoria). Nunca coleções ou subformulários aqui.
2. **Aba por coleção**: Cada coleção `@Transient` ou `@OneToMany` DEVE ter sua própria aba com `CollectionPageView`.
3. **Aba por subformulário**: Cada entidade relacionada (subformulário) DEVE ter sua própria aba com `PageView` embutido.
4. **Nome das abas**: Usar `$(Translator.LABEL.X)` para i18n. Nunca strings hardcoded.
5. **Ícones**: Usar `VaadinIcon` apropriado para cada aba (ex: `FILE` para principais, `TABLE` para coleções, `USER_CARD` para contatos).
6. **Ordem das abas**: Informações principais primeiro, depois coleções em ordem alfabética, depois subformulários por último.

### Exemplo: FormView com abas (VersaoPerfilLeituraDFE)

```java
public class VersaoPerfilLeituraDFEFormView extends FormView<VersaoPerfilLeituraDFEDTO> {

    private TabSheet tabSheet;
    private FormLayout informacoesGerais;

    @Override
    public void createLayout() {
        super.createLayout();
        createMainTabSheet();
        createInformacoesGerais($(VersaoPerfilLeituraDFETranslator.LABEL.INFORMACOES_GERAIS));
        createSchemasTab($(VersaoPerfilLeituraDFETranslator.LABEL.SCHEMAS));
        createCamposTab($(VersaoPerfilLeituraDFETranslator.LABEL.CAMPOS));
        createGruposTab($(VersaoPerfilLeituraDFETranslator.LABEL.GRUPOS));
    }

    protected void createMainTabSheet() {
        this.tabSheet = new TabSheet();
        add(tabSheet, 12);
    }

    protected void createInformacoesGerais(String label) {
        this.informacoesGerais = createFormLayout();
        createTab(tabSheet, VaadinIcon.FILE.create(), label, informacoesGerais);
        bind(VersaoPerfilLeituraDFEDTO.CAMPOS.NUMERO_VERSAO,
            createIntegerField($(...NUMERO_VERSAO), $(...HELP.NUMERO_VERSAO)));
        bind(VersaoPerfilLeituraDFEDTO.CAMPOS.RASCUNHO,
            createCheckBox($(...RASCUNHO), $(...HELP.RASCUNHO)));
    }

    protected void createSchemasTab(String label) {
        CollectionPageView<SchemaXsdPerfilDFEDTO> schemasView =
            new SchemaXsdCollectionPageView(schemasViewModel, viewFactory);
        createTab(tabSheet, VaadinIcon.TABLE.create(), label, schemasView);
        add(schemasView, 12);
    }
}
```

### Acessibilidade (WCAG 2.2)

1. **Títulos de aba**: DEVE ser descritivos e únicos. Não usar "Aba 1", "Aba 2".
2. **Ícones**: DEVE acompanhar texto; não usar ícone sozinho sem label.
3. **Foco**: DEVE ser possível navegar entre abas via teclado (Tab/Shift+Tab).
4. **Contraste**: Texto de aba DEVE ter contraste mínimo 4.5:1 contra o fundo.
5. **Estado ativo**: A aba ativa DEVE ser visualmente distinta (cor de fundo, borda, ou sublinhado).

### Responsividade

1. Em telas pequenas (< 640px), abas DEVE ficar empilhadas verticalmente ou usar scroll horizontal na TabSheet.
2. Campos dentro de cada aba DEVE usar `FormLayout` com `ResponsiveStep` apropriado.

---

## 13. Customização de ViewModels (PageViewModel, FormViewModel, ListViewModel, CollectionPageViewModel)

**Problema**: Nem todos os ViewModels seguem a estrutura padrão de 5 camadas. Alguns casos precisam de ViewModels personalizados com lógica adicional, clientes diretos, sub-ViewModels ou comportamento customizado (ex: `GerarEscalaFormViewModel` com `execute()`, `EventoPeriodoPageViewModel` com `EventoCalendarViewModel` embutido, `AbstractContaCollectionPageViewModel` com validação customizada no `save()`).

**Decisão**: ViewModels customizados DEVEM estender as classes base apropriadas e podem adicionar métodos próprios, desde que mantenham o contrato da interface base e não violem a separação de responsabilidades.

### Tipos de customização

| Tipo | Classe Base | Uso | Exemplo |
|------|-------------|-----|---------|
| **PageViewModel customizado** | `BibliaLogableEntityPageViewModel<DTO>` | Páginas com lógica adicional além de CRUD padrão | `EventoPeriodoPageViewModel` (calendário, navegação de meses) |
| **FormViewModel customizado** | `FormViewModel<DTO>` | Formulários com execução de ações, validação customizada | `GerarEscalaFormViewModel` (método `execute()`) |
| **ListViewModel customizado** | `ListViewModel<DTO>` | Listas com comportamento especial | `IntegracaoMarketplaceListViewModel` |
| **CollectionPageViewModel customizado** | `BibliaCollectionEntityPageViewModel<DTO>` | Coleções em memória com regras próprias | `AbstractContaCollectionPageViewModel` (validação duplicidade no `save()`) |
| **FormEditorViewModel customizado** | `IFormEditorViewModel<DTO>` | Editores embutidos em PageView | `GerarEscalaFormViewModel` implementa `IFormEditorViewModel` |

### Padrão para ViewModels customizados

#### 1. PageViewModel com sub-ViewModel

Quando uma página precisa de múltiplos ViewModels (ex: calendário + lista), o ViewModel principal DEVE conter o sub-ViewModel e propagar estado:

```java
@UIScope
@Component
public class EventoPeriodoPageViewModel
        extends FormViewModel<EventoCalendarDTO>
        implements HasErrorHandle {

    @Getter
    private final EventoCalendarViewModel eventoCalendarViewModel;

    public EventoPeriodoPageViewModel(EventoPeriodoPageViewModelConfig config) {
        super(config);
        this.eventoCalendarViewModel = createEventoCalendarViewModel(config);
        setModel(this.eventoCalendarViewModel.getModel());
        updateDateRange();
        loadCalendar();
    }

    @Override
    public void setModel(EventoCalendarDTO model) {
        super.setModel(model);
        if (this.eventoCalendarViewModel != null) {
            this.eventoCalendarViewModel.setModel(model);
        }
    }

    @Override
    public void setReadOnly(boolean readOnly) {
        super.setReadOnly(readOnly);
        if (this.eventoCalendarViewModel != null) {
            this.eventoCalendarViewModel.setReadOnly(readOnly);
        }
    }
}
```

#### 2. FormViewModel com cliente direto e ação customizada

Quando um formulário precisa chamar um serviço diretamente (não via Manager padrão):

```java
public class GerarEscalaFormViewModel extends FormViewModel<GeracaoEscalaRequestDTO>
        implements IFormEditorViewModel<GeracaoEscalaRequestDTO> {

    private final EscalaGeracaoClient escalaGeracaoClient;

    public GerarEscalaFormViewModel(GerarEscalaFormViewModelConfig config) {
        super(config);
        this.escalaGeracaoClient = config.getEscalaGeracaoClient();
    }

    @Override
    public IFormViewModel<GeracaoEscalaRequestDTO> getContentViewModel() {
        return this;
    }

    public GeracaoEscalaResultadoDTO execute(GeracaoEscalaRequestDTO request) {
        return escalaGeracaoClient.gerarEscalas(request);
    }
}
```

#### 3. CollectionPageViewModel com validação customizada

Quando uma coleção em memória precisa de regras de negócio no save:

```java
public abstract class AbstractContaCollectionPageViewModel
        extends BibliaCollectionEntityPageViewModel<ContaDTO> {

    @Override
    public ContaDTO save(ContaDTO object) throws ValidationException {
        if (getService().getData().contains(object)) {
            throw new ValidationException("Item já existe");
        }
        return super.save(object);
    }
}
```

### Config customizada para ViewModels

O `*ViewModelConfig` pode injetar clientes ou serviços adicionais além do Manager padrão:

```java
public class GerarEscalaFormViewModelConfig extends FormViewModelConfig<GeracaoEscalaRequestDTO> {

    @Getter
    private final EscalaGeracaoClient escalaGeracaoClient;

    public GerarEscalaFormViewModelConfig(boolean readOnly,
                                          EscalaGeracaoClient escalaGeracaoClient) {
        super(readOnly);
        this.escalaGeracaoClient = escalaGeracaoClient;
    }
}
```

```java
public class EscalaIntegranteFuncaoFormViewModelConfig extends FormViewModelConfig<EscalaIntegranteFuncaoDTO> {

    @Getter
    private final FuncaoManager funcaoManager;
    @Getter
    private final LogOperationManager logOperationManager;
    @Getter
    private final DefaultCollectionBaseManager<IntegranteDTO> integranteManager;

    public EscalaIntegranteFuncaoFormViewModelConfig(boolean readOnly,
                                                     DefaultCollectionBaseManager<IntegranteDTO> integranteManager,
                                                     FuncaoManager funcaoService,
                                                     LogOperationManager logOperationService) {
        super(readOnly);
        this.funcaoManager = funcaoService;
        this.logOperationManager = logOperationService;
        this.integranteManager = integranteManager;
    }
}
```

### Regras obrigatórias para ViewModels customizados

1. **DEVE** estender a classe base apropriada (`PageViewModel`, `FormViewModel`, `ListViewModel`, `CollectionPageViewModel`)
2. **DEVE** sobrescrever `getConfig()` para retorno tipado quando necessário
3. **DEVE** manter o contrato da interface base (não quebrar métodos abstratos)
4. **NÃO DEVE** conter lógica de domínio puro (delegar para entidade/serviço)
5. **DEVE** propagar `setReadOnly()` para sub-ViewModels quando houver
6. **DEVE** propagar `setModel()` para sub-ViewModels quando houver
7. O `*ViewModelConfig` pode injetar clientes ou serviços adicionais via construtor

---

## Consequências

### Positivas

- ✅ **Consistência**: Todos os CRUDs seguem as mesmas 5 camadas + regras para coleções e domínio
- ✅ **Manutenibilidade**: Fácil localizar camadas e responsabilidades
- ✅ **Onboarding**: Novos desenvolvedores têm checklist claro
- ✅ **Type Safety**: Binding via constantes CAMPOS do DTO
- ✅ **i18n**: Internacionalização obrigatória e padronizada (incluindo BOTAO e MESSAGE)
- ✅ **Segurança**: Integração automática com autorização do framework
- ✅ **Testabilidade**: ViewModel pode ser testado unitariamente sem UI
- ✅ **Cascata**: Coleções em memória tratadas com CollectionPageView, sem vazar Grid no FormView
- ✅ **Subformulários**: Padronizados como PageView embutido com ViewModel próprio
- ✅ **UX**: Formulários complexos organizados em abas com diretriz clara
- ✅ **Customização**: ViewModels podem ser estendidos para casos especiais sem quebrar o padrão

### Negativas

- ❌ **Curva de aprendizado**: Mais classes para criar por entidade
- ❌ **Verbosidade**: Código boilerplate inicial maior
- ❌ **Rigidez**: Menos flexibilidade para casos não padrão

### Mitigações

- Skill `implementing-vaadin-crud-view` para automação da criação
- Exemplos de referência em biblia-view (incluindo VersaoPerfilLeituraDFE com coleções, MetaFormView com subformulários, GerarEscalaFormViewModel com ação customizada, EventoPeriodoPageViewModel com sub-ViewModel)
- Code review deve verificar o checklist acima

## Links

- **Related ADRs:** CORE-008 (MVVM), CORE-099 (Coleções em Formulários), CORE-100 (Componentes de View), CORE-040 (Constantes CAMPOS), CORE-003 (Translator i18n), CORE-055 (Help Online), CORE-056 (CSS Customização)
- **Linked OpenSpec change:** Nenhuma (ADR de padronização de framework)

## Referências

1. **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
2. **ADR-099**: Coleções em Formulários via CollectionPageView
3. **ADR-100**: Padrão de Padronização de Componentes de View
4. **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes de DTO
5. **ADR-003**: Usar Translator para Internacionalização
6. **ia-core-view**: `DefaultBaseClient`, `DefaultBaseManager`, `PageView`, `ListView`, `FormView`, `CollectionPageView`
7. **ia-core-security-view**: `DefaultSecuredViewBaseManager`, `EntityPageView`, `EntityPageViewModel`, `EntityPageViewModelConfig`
8. **biblia-view**: Exemplos concretos (Agencia, Banco, Pessoa, VersaoPerfilLeituraDFE com coleções em cascata, MetaFormView com subformulários e abas, GerarEscalaFormViewModel, EventoPeriodoPageViewModel)
9. **VersaoPerfilLeituraDFEDTO**: DTO com campos scalares + coleções `@Transient` (schemas, campos, grupos)
10. **GrupoCampoPerfilDFE**: Exemplo de aninhamento recursivo (subgrupos)
11. **MetaFormView**: Exemplo de subformulário de Conta e uso de TabSheet para abas
12. **GerarEscalaFormViewModel**: Exemplo de FormViewModel customizado com `execute()` e cliente direto
13. **EventoPeriodoPageViewModel**: Exemplo de PageViewModel customizado com sub-ViewModel (`EventoCalendarViewModel`)
14. **AbstractContaCollectionPageViewModel**: Exemplo de CollectionPageViewModel com validação customizada no `save()`
15. **WCAG 2.2**: Web Content Accessibility Guidelines 2.2 - https://www.w3.org/TR/WCAG22/
16. **Material Design Tabs**: https://m3.material.io/components/tabs/guidelines
17. **NNGroup Tabs**: https://www.nngroup.com/articles/tabs/
