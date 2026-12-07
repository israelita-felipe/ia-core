---
name: implementing-vaadin-page-view
description: >-
  Implementing Vaadin CRUD pages in the Biblia project using the ia-core MVVM pattern with PageView,
  PageViewModel, FormView, ListView, and route-based navigation. Use when creating a standard entity
  management screen with search, list, and editor integration.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - vaadin
  - mvvm
  - page-view
  - crud
  - java
  - biblia
---

# Implementando Vaadin PageView no Biblia

Implementando páginas de CRUD no projeto Biblia seguindo os padrões do ia-core para `PageView`, `PageViewModel`, formulário e lista.

## 💡 Quando Usar Esta Skill

- Ao criar nova tela CRUD de entidade do domínio
- Ao implementar uma página que tenha listagem, pesquisa e formulário de edição
- Ao adicionar menu e rota para uma nova entidade
- Ao criar `PageViewModelConfig` com serviços de domínio e autenticação
- Ao seguir o mesmo padrão das páginas como `LivroPageView` e `LivroPageViewModel`

## ⚡ Referência Rápida

**Estrutura padrão**:
- `*PageView extends BibliaLogableEntityPageView<T>`
- `*PageViewModel extends BibliaLogableEntityPageViewModel<T>`
- `*PageViewModelConfig extends BibliaLogableEntityPageViewModelConfig<T>`
- `*FormView extends FormView<T>`
- `*ListView extends ListView<T>`

**Rota**:
```java
@Route(value = "livro", layout = BibliaLayoutView.class)
```

**Métodos essenciais**:
- `createFormView(IFormViewModel<T>)`
- `createListView(IListViewModel<T>)`
- `createFormViewModel(FormViewModelConfig<T>)`
- `createNewObject()`
- `createSearchRequest()`
- `getType()`

## 📝 Exemplos de Código

### Exemplo 1: PageView

```java
@Route(value = "livro", layout = BibliaLayoutView.class)
public class LivroPageView extends BibliaLogableEntityPageView<LivroDTO> {

    public LivroPageView(IPageViewModel<LivroDTO> viewModel) {
        super(viewModel);
    }

    @Override
    public LivroFormView createFormView(IFormViewModel<LivroDTO> formViewModel) {
        return new LivroFormView(formViewModel);
    }

    @Override
    public LivroListView createListView(IListViewModel<LivroDTO> listViewModel) {
        return new LivroListView(listViewModel);
    }
}
```

### Exemplo 2: PageViewModel

```java
@UIScope
@Component
public class LivroPageViewModel extends BibliaLogableEntityPageViewModel<LivroDTO> {

    public LivroPageViewModel(LivroPageViewModelConfig config) {
        super(config);
    }

    @Override
    public IFormViewModel<LivroDTO> createFormViewModel(FormViewModelConfig<LivroDTO> config) {
        return new LivroFormViewModel(config.cast());
    }

    @Override
    public LivroDTO createNewObject() {
        return LivroDTO.builder().build();
    }

    @Override
    protected SearchRequestDTO createSearchRequest() {
        return LivroDTO.getSearchRequest();
    }

    @Override
    public Class<LivroDTO> getType() {
        return LivroDTO.class;
    }
}
```

### Exemplo 3: PageViewModelConfig

```java
@UIScope
@Component
public class LivroPageViewModelConfig
        extends BibliaLogableEntityPageViewModelConfig<LivroDTO> {

    private final AbreviacaoService abreviacaoService;
    private final AutorService autorService;

    public LivroPageViewModelConfig(LivroService service,
                                    AbreviacaoService abreviacaoService,
                                    AutorService autorService,
                                    LogOperationManager logOperationManager) {
        super(service, logOperationManager);
        this.abreviacaoService = abreviacaoService;
        this.autorService = autorService;
    }

    @Override
    protected FormViewModelConfig<LivroDTO> createFormViewModelConfig(boolean readOnly) {
        return new LivroFormViewModelConfig(readOnly, abreviacaoService, autorService);
    }
}
```

### Exemplo 4: Menu e layout

```java
public class BibliaLayoutView extends SecuredLayoutView {

    public BibliaLayoutView(BibliaLayoutViewModel viewModel) {
        super(viewModel);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        createNavbar($(BibliaApplicationTranslator.MENU.GESTAO));
    }

    @Override
    public Class<? extends Component> getLoginPage() {
        return BibliaLoginView.class;
    }
}
```

## 🔧 Referência de API

**Base da página**:
- `BibliaLogableEntityPageView<T>`
- `BibliaLogableEntityPageViewModel<T>`
- `BibliaLogableEntityPageViewModelConfig<T>`

**Padrões do ia-core**:
- `PageView<T>` adiciona toolbar e editor
- `PageViewModel<T>` coordena create/edit/copy/delete/save
- `FormViewModelConfig<T>` carrega contexto do formulário
- `ListView<T>` renderiza a grade da entidade

## 🏗️ Arquitetura

A arquitetura da tela no Biblia segue a mesma estrutura do ia-core:

1. `PageView`: renderiza estrutura e ações de tela
2. `PageViewModel`: encapsula estado e operações de CRUD
3. `PageViewModelConfig`: injetar serviços e dependências
4. `FormView`: editor do dado
5. `ListView`: grade de consulta
6. `BibliaLayoutView`: shell e menu da aplicação

Esse desenho permite que a entidade tenha comportamento consistente com outras telas do projeto.

## ⚠️ Problemas Comuns

- Criar a página sem `@Route` ou sem layout
- Implementar formulário e lista diretamente na página, sem classes separadas
- Não criar `PageViewModelConfig` para injetar dependências do formulário
- Esquecer `createSearchRequest()` e filtros da entidade
- Não associar o item no menu da aplicação
- **Passar ViewModels aninhados (ex.: coleções, sub-forms) via construtor da View** — ViewModels aninhados devem ser construídos dentro do FormViewModel, nunca injetados na View via construtor. A View acessa-os via `getViewModel().getXxxViewModel()`. Veja ADR-008, seção 4.

## 🧩 ViewModels Aninhados (Nested ViewModels)

Quando um formulário precisa de um ViewModel aninhado (ex.: uma coleção dentro do formulário), siga este padrão:

1. No `*FormViewModelConfig`, adicione um campo `@Getter` com o **manager/serviço** necessário para criar o view model aninhado (não o próprio ViewModel).
2. No `*FormViewModel`, adicione um campo `@Getter` para o ViewModel aninhado.
3. No construtor do `*FormViewModel`, chame um método protegido que cria o ViewModel aninhado usando `new` com seu próprio config.
4. Na `*FormView`, acesse o ViewModel aninhado via `getViewModel().getXxxViewModel()`.

```java
// FormViewModel - correto
public class MeuFormViewModel extends FormViewModel<MeuDTO> {
    @Getter
    private MinhaColecaoViewModel colecaoViewModel;

    public MeuFormViewModel(MeuFormViewModelConfig config) {
        super(config);
        createColecaoViewModel(config);
    }

    protected void createColecaoViewModel(MeuFormViewModelConfig config) {
        this.colecaoViewModel = new MinhaColecaoViewModel(
            new MinhaColecaoViewModelConfig(config.getMinhaColecaoManager()));
        this.colecaoViewModel.setReadOnly(config.isReadOnly());
    }
}

// FormView - correto
public class MeuFormView extends FormView<MeuDTO> {
    public MeuFormView(IFormViewModel<MeuDTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        MinhaColecaoView view = new MinhaColecaoView(
            getViewModel().getColecaoViewModel(), viewFactory);
        add(view);
    }
}
```

### Propagação de setReadOnly e setModel

Sempre sobrescreva `setReadOnly` e `setModel` no `*FormViewModel` para propagar as mudanças para os viewmodels aninhados:

```java
@Override
public void setReadOnly(boolean readOnly) {
    super.setReadOnly(readOnly);
    if (this.colecaoViewModel != null) {
        this.colecaoViewModel.setReadOnly(readOnly);
    }
}

@Override
public void setModel(MeuDTO model) {
    super.setModel(model);
    if (this.colecaoViewModel != null) {
        this.colecaoViewModel.setModel(model);
    }
}
```

Também chame `setReadOnly` e `setModel` no viewmodel aninhado durante sua criação (dentro do método `createXxxViewModel`), para que o estado inicial esteja consistente.

## 📚 Referências


- `biblia-view/.../livro/page/LivroPageView.java`
- `biblia-view/.../livro/page/LivroPageViewModel.java`
- `biblia-view/.../livro/page/LivroPageViewModelConfig.java`
- `biblia-view/.../layout/BibliaLayoutView.java`
- `ia-core-view/.../PageView.java`

