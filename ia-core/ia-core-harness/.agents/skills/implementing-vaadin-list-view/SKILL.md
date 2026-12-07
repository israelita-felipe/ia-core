---
name: implementing-vaadin-list-view
description: >-
  Implementing Vaadin Grid list views in Biblia following the ia-core list pattern with ListView,
  IListViewModel, sizing, columns, and CRUD selection behavior. Use when creating entity tables,
  search results, and page list sections.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - vaadin
  - list-view
  - grid
  - mvvm
  - java
  - biblia
---

# Implementando Vaadin ListView no Biblia

Implementando listas e grids para entidades do projeto Biblia com o padrão `ListView` do ia-core.

## 💡 Quando Usar Esta Skill

- Ao criar listagem de uma entidade em página CRUD
- Ao definir colunas e cabeçalhos traduzidos da grid
- Ao criar grade que faz seleção e navegação do item
- Ao adicionar comportamento de filtro e refresh da lista
- Ao seguir padrão semelhante a `LivroListView`

## ⚡ Referência Rápida

**Base**:
- `ListView<T extends Serializable> extends Grid<T>`
- `ListViewModel<T>`
- `IListViewModel<T>`

**Padrões**:
- `createColumns()` define colunas da grade
- `addColumn("nome").setHeader($(Translator))`
- `super.createColumns()` é chamado antes da customização
- `PageView` usa a lista para seleção, edição e exclusão

## 📝 Exemplos de Código

### Exemplo 1: ListView simples

```java
public class LivroListView extends ListView<LivroDTO> {

    public LivroListView(IListViewModel<LivroDTO> viewModel) {
        super(viewModel);
    }

    @Override
    protected void createColumns() {
        super.createColumns();
        addColumn("nome").setHeader($(LivroTranslator.NOME));
    }
}
```

### Exemplo 2: Grid com colunas adicionais

```java
@Override
protected void createColumns() {
    super.createColumns();
    addColumn(LivroDTO::getNome).setHeader($(LivroTranslator.NOME));
    addColumn(livro -> livro.getTestamento().name()).setHeader($(LivroTranslator.TESTAMENTO));
    addColumn(LivroDTO::getDescricao).setHeader($(LivroTranslator.DESCRICAO));
}
```

### Exemplo 3: Base do ia-core

```java
public abstract class ListView<T extends Serializable>
    extends Grid<T>
    implements IListView<T> {

    public ListView(IListViewModel<T> viewModel) {
        super(viewModel.getType(), false);
        setId(createId());
        this.viewModel = viewModel;
        createColumns();
        configureColumns();
    }
}
```

## 🔧 Referência de API

**`ListView<T>`**
- `refreshAll()`
- `refreshItem(T item)`
- `getDefaultColumnWidth()`
- `isColumnAutoWidth()`
- `isColumnResizeable()`

**`ListViewModel<T>`**
- `setReadOnly(boolean readOnly)`
- `getType()`
- `firePropertyChange` para reatividade

## 🏗️ Arquitetura

A lista no ia-core é um `Grid<T>` com responsabilidades bem delimitadas:

1. `ListView` cuida do visual e da grade
2. `ListViewModel` cuida do estado e readOnly
3. `PageView` integra lista com ações de CRUD e busca

Isso reduz acoplamento e mantém a UI consistente em todas as telas do projeto.

## ⚠️ Problemas Comuns

- Não implementar `createColumns()`
- Misturar lógica de negócio na grid
- Definir nomes de propriedades diferentes das propriedades do DTO
- Ignorar cabeçalho internacionalizado com `$(Translator)`
- Não usar `ListView` base e criar `Grid` manualmente em cada tela

## 📚 Referências

- `ia-core-view/.../ListView.java`
- `ia-core-view/.../viewModel/ListViewModel.java`
- `biblia-view/.../livro/list/LivroListView.java`
- `biblia-view/.../livro/page/LivroPageView.java`

