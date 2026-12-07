---
name: implementing-vaadin-form-binding
description: >-
  Implementing Vaadin form binding in Biblia using ia-core FormView and Binder patterns for fields,
  translation labels, combo boxes, rich text areas, and responsive layout. Use when creating entity
  forms, data binding, validation, and tabbed editing screens.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - vaadin
  - form-binding
  - binder
  - translator
  - java
  - biblia
---

# Implementando Vaadin Form Binding no Biblia

Implementando binding de dados em formulários do projeto Biblia com `FormView`, `Binder` e tradução do ia-core.

## 💡 Quando Usar Esta Skill

- Ao criar um formulário para uma entidade do domínio
- Ao vincular propriedades do DTO aos componentes de tela
- Ao usar `ComboBox`, `TextField`, `TextArea`, `RichTextArea`, `DatePicker`
- Ao montar layouts responsivos em abas e tabs
- Ao reutilizar tradutores e ajuda de campos em formulário

## ⚡ Referência Rápida

**Base**:
- `FormView<T extends Serializable>`
- `FormViewModel<T>`
- `bind("property", component)`

**Layout**:
- `add(component, colspan)`
- `createResponsiveSteps()` com `xsm/sm/md/lg/xlg`
- `createTabSheet()` e `createTab(...)` para abas

**Padrões da ia-core**:
- `$(LivroTranslator.NOME)` para rótulos
- `$(LivroTranslator.HELP.NOME)` para texto auxiliar
- `DataProviderFactory.createBaseDataProviderFromManager(...)` para combobox de entidades

## 📝 Exemplos de Código

### Exemplo 1: FormView básico

```java
public class LivroFormView extends FormView<LivroDTO> {

    public LivroFormView(IFormViewModel<LivroDTO> viewModel) {
        super(viewModel);
    }

    @Override
    public void createLayout() {
        super.createLayout();
        bind("nome", createNomeField($(LivroTranslator.NOME), $(LivroTranslator.HELP.NOME)));
        bind("descricao", createDescricaoField($(LivroTranslator.DESCRICAO), $(LivroTranslator.HELP.DESCRICAO)));
    }
}
```

### Exemplo 2: Campos com ComboBox e provider

```java
public ComboBox<AutorDTO> createAutorField(String label, String help,
                                          DataProvider<AutorDTO, String> dataProvider) {
    ComboBox<AutorDTO> field = createComboBox(label, help, dataProvider);
    this.tabGeralContent.add(field, 2);
    return field;
}

protected DataProvider<AutorDTO, String> createAutorDataProvider() {
    return DataProviderFactory
        .createBaseDataProviderFromManager(this.getViewModel().getConfig().getAutorService(),
            AutorDTO.propertyFilters());
}
```

### Exemplo 3: Estrutura com abas

```java
@Override
public void createLayout() {
    super.createLayout();
    createMainTabSheet();
    bindDadosGerais();
    bindCapitulos();
}

protected void bindDadosGerais() {
    createGeralTabSheet(VaadinIcon.HOME.create(), $(LivroTranslator.LIVRO_CLASS));
    bind("abreviacao", createAbreviacaoField(...));
    bind("testamento", createTestamentoField(...));
    bind("autor", createAutorField(...));
    bind("nome", createNomeField(...));
    bind("descricao", createDescricaoField(...));
}
```

### Exemplo 4: FormViewModel

```java
public class LivroFormViewModel extends FormViewModel<LivroDTO> {

    public LivroFormViewModel(LivroFormViewModelConfig config) {
        super(config);
    }

    @Override
    public LivroFormViewModelConfig getConfig() {
        return (LivroFormViewModelConfig) super.getConfig();
    }
}
```

## 🔧 Referência de API

**`FormView<T>`**
- `bind(String propertyName, Component component)`
- `add(component, colspan)`
- `createTextField(...)`, `createComboBox(...)`, `createDatePicker(...)`
- `createRichTextArea(...)`, `createEnumComboBox(...)`
- `refreshFields()`

**`FormViewModel<T>`**
- `setModel(T model)`
- `setReadOnly(boolean readOnly)`
- `getModel()`
- `isReadOnly()`

## 🏗️ Arquitetura

No ia-core, o formulário é um `CustomField<T>` com:

1. `Binder` gerenciado pela classe base
2. `FormLayout` com steps responsivos
3. `ViewModel` como bean de dados
4. Tradução no rótulo e ajuda do componente
5. `PageView`/`PageViewModel` criando e gerenciando o editor

Assim, a tela é composta por componentes visuais e o modelo de dados permanece separado da lógica da UI.

## ⚠️ Problemas Comuns

- Usar `setValue()` sem `bind()` no campo
- Criar campos sem `bind("propriedade", campo)`
- Ignorar `readOnly` do formulário
- Embaralhar lógica empresarial em `FormView`
- Não configurar `DataProvider` para `ComboBox` de domínio
- Usar texto hardcoded em vez de `$(Translator)`

## 📚 Referências

- `ia-core-view/.../FormView.java`
- `ia-core-view/.../viewModel/FormViewModel.java`
- `biblia-view/.../livro/form/LivroFormView.java`
- `biblia-view/.../livro/form/LivroFormViewModel.java`
- `biblia-view/.../livro/form/LivroFormViewModelConfig.java`

