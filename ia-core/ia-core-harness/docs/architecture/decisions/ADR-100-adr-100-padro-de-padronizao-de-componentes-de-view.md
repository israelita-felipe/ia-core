---
adr: ADR-100
title: adr-100:-padrão-de-padronização-de-componentes-de-view
status: Superseded
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-100
title: "ADR-100: Padrão de Padronização de Componentes de View"
status: Superseded
deciders: ## Deciders
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-100: Padrão de Padronização de Componentes de View

## Status

✅ Aceito

## Deciders

- Israel Araújo

## Data

2026-11-18

## Tags

[architecture, pattern, vaadin, view, ui, components]

## Contexto e Problema

O módulo `ia-core-view` fornece infraestrutura completa para construção de interfaces Vaadin seguindo o padrão MVVM (ADR-008). No entanto, existem múltiplas interfaces e classes para criação de componentes (HasTextFieldCreator, HasComboBoxCreator, HasDateTimeCreator, etc.) sem um ADR consolidado que:

1. Defina qual componente usar para cada tipo de dado
2. Padronize a criação de formulários, páginas e coleções
3. Especifique padrões de binding com DTOs (usando CAMPOS)
4. Documente validação e internacionalização por tipo de campo
5. Garanta consistência em toda a aplicação

Atualmente, desenvolvedores podem criar componentes de forma inconsistente, dificultando manutenção e onboarding.

## Drivers de Decisão

- **Consistência**: Garantir que todos os formulários sigam o mesmo padrão
- **Manutenibilidade**: Facilitar manutenção com componentes padronizados
- **Onboarding**: Novos desenvolvedores precisam de guias claros
- **Type Safety**: Usar componentes apropriados para cada tipo de dado
- **i18n**: Internacionalização obrigatória via Translator (ADR-003)
- **Validação**: Integração com Jakarta Validation via FormValidator

## Opções Consideradas

### Opção 1: Manter documentação dispersa em código
- **Vantagens**: Sem trabalho adicional
- **Desvantagens**: Difícil de encontrar, inconsistências, curva de aprendizado alta
- **Decisão**: ❌ Rejeitado

### Opção 2: Criar ADR consolidando padrões existentes
- **Vantagens**: Documentação centralizada, fácil consulta, padronização clara
- **Desvantagens**: Requer trabalho inicial de documentação
- **Decisão**: ✅ Aceito

## Decisão

Adotar o **ADR de Padronização de Componentes de View** que consolida todos os padrões do `ia-core-view` e define diretrizes obrigatórias para criação de componentes UI.

## Estrutura de Views

### 1. PageView (Páginas CRUD Completas)

**Uso**: Páginas de listagem com CRUD completo (criar, editar, visualizar, excluir, copiar, imprimir, filtrar)

**Estrutura Obrigatória**:
```java
@Route("minha-entidade")
public class MinhaEntidadePageView extends PageView<MinhaEntidadeDTO> {

    public MinhaEntidadePageView(MinhaEntidadePageViewModelConfig config) {
        super(config.createViewModel(), config.getViewFactory());
    }

    @Override
    public IFormView<MinhaEntidadeDTO> createFormView(IFormViewModel<MinhaEntidadeDTO> viewModel) {
        return new MinhaEntidadeFormView(viewModel, getViewFactory());
    }

    @Override
    public IListView<MinhaEntidadeDTO> createListView(IListViewModel<MinhaEntidadeDTO> viewModel) {
        return new MinhaEntidadeListView(viewModel);
    }
}
```

**Regras**:
- **DEVE** estender `PageView<T>`
- **DEVE** usar `@Route` com caminho em kebab-case
- **DEVE** implementar `createFormView()` retornando `FormView` específico
- **DEVE** implementar `createListView()` retornando `ListView` específico
- **DEVE** receber `ViewModelConfig` no construtor
- **NÃO DEVE** adicionar lógica de negócio no View (deve estar no ViewModel)

**Ações Padrão** (fornecidas automaticamente):
- Novo (criar)
- Editar
- Copiar
- Visualizar
- Excluir
- Imprimir
- Filtrar

### 2. FormView (Formulários de Edição)

**Uso**: Formulários para criação/edição de entidades

**Estrutura Obrigatória**:
```java
public class MinhaEntidadeFormView extends FormView<MinhaEntidadeDTO> {

    private TextField nomeField;
    private ComboBox<Status> statusCombo;

    public MinhaEntidadeFormView(IFormViewModel<MinhaEntidadeDTO> viewModel, ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    public void createLayout() {
        super.createLayout();

        // Usar constantes CAMPOS do DTO
        nomeField = createTextField(
            $(MinhaEntidadeTranslator.LABEL.NOME),
            $(MinhaEntidadeTranslator.HELP.NOME)
        );
        add(nomeField, MinhaEntidadeDTO.CAMPOS.NOME);

        statusCombo = createEnumComboBox(
            $(MinhaEntidadeTranslator.LABEL.STATUS),
            $(MinhaEntidadeTranslator.HELP.STATUS),
            Status.class,
            item -> $(item)
        );
        add(statusCombo, MinhaEntidadeDTO.CAMPOS.STATUS);

        // Binding com Binder
        getBinder().forField(nomeField)
            .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
            .bind(MinhaEntidadeDTO.CAMPOS.NOME);

        getBinder().forField(statusCombo)
            .asRequired($(MinhaEntidadeTranslator.VALIDATION.STATUS_REQUIRED))
            .bind(MinhaEntidadeDTO.CAMPOS.STATUS);
    }
}
```

**Regras**:
- **DEVE** estender `FormView<T>`
- **DEVE** implementar `createLayout()`
- **DEVE** usar constantes `CAMPOS` do DTO para binding (ADR-040)
- **DEVE** usar Translator para labels e help text (ADR-003)
- **DEVE** configurar binding com `getBinder()`
- **DEVE** adicionar help text via `setHelp()` ou `setHelperText()`
- **NÃO DEVE** usar strings hardcoded para labels
- **NÃO DEVE** adicionar lógica de negócio (deve estar no ViewModel)

**Colspan Responsivo**:
```java
// Campo ocupa 1 coluna em mobile, 2 em desktop
add(nomeField, 2);

// Campo ocupa largura total
add(descricaoField, 12);
```

### 3. CollectionPageView (Coleções em Memória)

**Uso**: Manipulação de coleções associadas a um formulário (ex: versões de perfil, itens de uma lista)

**Estrutura Obrigatória** (conforme ADR-099):
```java
public class VersaoCollectionPageView
        extends CollectionPageView<VersaoDTO> {

    public VersaoCollectionPageView(
            ICollectionPageViewModel<VersaoDTO> viewModel,
            ViewFactory viewFactory) {
        super(viewModel, viewFactory);
    }

    @Override
    protected void createLayout() {
        super.createLayout();
        addColumn(VersaoDTO::getNome)
                .setHeader($(VersaoTranslator.LABEL.NOME));
        addColumn(VersaoDTO::getDataInicio)
                .setHeader($(VersaoTranslator.LABEL.DATA_INICIO));
    }

    @Override
    public ICollectionPageViewModel<VersaoDTO> getViewModel() {
        return super.getViewModel().cast();
    }
}
```

**Regras**:
- **DEVE** estender `CollectionPageView<T>`
- **DEVE** ser usado para coleções em memória dentro de formulários
- **NUNCA** deve usar `Grid` diretamente no `FormView` para coleções
- **DEVE** ser embutido no `FormView` como componente, não como página separada
- **DEVE** usar `DefaultCollectionBaseManager` e `DefaultCollectionBaseClient`

### 4. ListView (Listas com Grid)

**Uso**: Listas tabulares em PageView

**Estrutura Obrigatória**:
```java
public class MinhaEntidadeListView extends ListView<MinhaEntidadeDTO> {

    public MinhaEntidadeListView(IListViewModel<MinhaEntidadeDTO> viewModel) {
        super(viewModel);
    }

    @Override
    protected void createColumns() {
        addColumn(MinhaEntidadeDTO::getNome)
                .setHeader($(MinhaEntidadeTranslator.LABEL.NOME))
                .setSortable(true);

        addColumn(MinhaEntidadeDTO::getStatus)
                .setHeader($(MinhaEntidadeTranslator.LABEL.STATUS))
                .setSortable(true);

        addColumn(MinhaEntidadeDTO::getDataCriacao)
                .setHeader($(MinhaEntidadeTranslator.LABEL.DATA_CRIACAO))
                .setSortable(true);
    }
}
```

**Regras**:
- **DEVE** estender `ListView<T>`
- **DEVE** implementar `createColumns()`
- **DEVE** usar Translator para headers
- **DEVE** configurar ordenação com `setSortable(true)`
- **NÃO DEVE** adicionar lógica de negócio

## Padrões de Componentes por Tipo de Dado

### Texto Simples (String)

**Componente**: `TextField` via `HasTextFieldCreator`

```java
TextField nomeField = createTextField(
    $(MinhaEntidadeTranslator.LABEL.NOME),
    $(MinhaEntidadeTranslator.HELP.NOME)
);
add(nomeField, MinhaEntidadeDTO.CAMPOS.NOME);
```

**Validação**:
```java
getBinder().forField(nomeField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.NOME);
```

### Texto Longo (String, TextArea)

**Componente**: `TextArea` via `HasTextAreaCreator`

```java
TextArea descricaoField = createTextArea(
    $(MinhaEntidadeTranslator.LABEL.DESCRICAO),
    $(MinhaEntidadeTranslator.HELP.DESCRICAO)
);
add(descricaoField, MinhaEntidadeDTO.CAMPOS.DESCRICAO);
```

**Texto Rico (HTML)**:
```java
RichTextArea conteudoField = createRichTextArea(
    $(MinhaEntidadeTranslator.LABEL.CONTEUDO),
    $(MinhaEntidadeTranslator.HELP.CONTEUDO)
);
add(conteudoField, MinhaEntidadeDTO.CAMPOS.CONTEUDO);
```

### Número Inteiro (Integer, Long)

**Componente**: `TextField` com `createInteiroTextField()`

```java
TextField idadeField = createInteiroTextField(
    $(MinhaEntidadeTranslator.LABEL.IDADE),
    $(MinhaEntidadeTranslator.HELP.IDADE)
);
add(idadeField, MinhaEntidadeDTO.CAMPOS.IDADE);
```

### Número Decimal (BigDecimal, Double)

**Componente**: `TextField` com `createNumeroTextField()`

```java
TextField valorField = createNumeroTextField(
    $(MinhaEntidadeTranslator.LABEL.VALOR),
    $(MinhaEntidadeTranslator.HELP.VALOR)
);
add(valorField, MinhaEntidadeDTO.CAMPOS.VALOR);
```

### Valor Monetário (BigDecimal)

**Componente**: `TextField` com `createValorMonetarioTextField()`

```java
TextField precoField = createValorMonetarioTextField(
    $(MinhaEntidadeTranslator.LABEL.PRECO),
    $(MinhaEntidadeTranslator.HELP.PRECO)
);
add(precoField, MinhaEntidadeDTO.CAMPOS.PRECO);
```

**Nota**: Adiciona prefixo "R$" automaticamente.

### Data (LocalDate)

**Componente**: `DatePicker` via `HasDateTimeCreator`

```java
DatePicker dataNascimentoField = createDateField(
    $(MinhaEntidadeTranslator.LABEL.DATA_NASCIMENTO),
    $(MinhaEntidadeTranslator.HELP.DATA_NASCIMENTO)
);
add(dataNascimentoField, MinhaEntidadeDTO.CAMPOS.DATA_NASCIMENTO);
```

**Validação**:
```java
getBinder().forField(dataNascimentoField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.DATA_NASCIMENTO_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.DATA_NASCIMENTO);
```

### Data e Hora (LocalDateTime)

**Componente**: `DateTimePicker` via `HasDateTimeCreator`

```java
DateTimePicker dataHoraField = createDateTimePickerField(
    $(MinhaEntidadeTranslator.LABEL.DATA_HORA),
    $(MinhaEntidadeTranslator.HELP.DATA_HORA)
);
add(dataHoraField, MinhaEntidadeDTO.CAMPOS.DATA_HORA);
```

### Hora (LocalTime)

**Componente**: `TimePicker` via `HasDateTimeCreator`

```java
TextField horaField = createTimeField(
    $(MinhaEntidadeTranslator.LABEL.HORA),
    $(MinhaEntidadeTranslator.HELP.HORA)
);
add(horaField, MinhaEntidadeDTO.CAMPOS.HORA);
```

### Enum (Seleção Única)

**Componente**: `ComboBox` via `createEnumComboBox()`

```java
ComboBox<Status> statusField = createEnumComboBox(
    $(MinhaEntidadeTranslator.LABEL.STATUS),
    $(MinhaEntidadeTranslator.HELP.STATUS),
    Status.class,
    item -> $(item) // LabelGenerator com i18n
);
add(statusField, MinhaEntidadeDTO.CAMPOS.STATUS);
```

**Validação**:
```java
getBinder().forField(statusField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.STATUS_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.STATUS);
```

### Enum (Seleção Múltipla)

**Componente**: `CheckboxGroup` via `createEnumCheckBox()`

```java
CheckboxGroup<Permissao> permissoesField = createEnumCheckBox(
    $(MinhaEntidadeTranslator.LABEL.PERMISSOES),
    $(MinhaEntidadeTranslator.HELP.PERMISSOES),
    Permissao.class,
    item -> $(item) // LabelGenerator com i18n
);
add(permissoesField, MinhaEntidadeDTO.CAMPOS.PERMISSOES);
```

### Boolean (Checkbox)

**Componente**: `Checkbox` via `createCheckBoxField()`

```java
Checkbox ativoField = createCheckBoxField(
    $(MinhaEntidadeTranslator.LABEL.ATIVO),
    $(MinhaEntidadeTranslator.HELP.ATIVO)
);
add(ativoField, MinhaEntidadeDTO.CAMPOS.ATIVO);
```

### Entidade Relacionada (ComboBox com DataProvider)

**Componente**: `ComboBox` via `createComboBox()` com DataProvider

```java
ComboBox<PessoaDTO> pessoaField = createComboBox(
    $(MinhaEntidadeTranslator.LABEL.PESSOA),
    $(MinhaEntidadeTranslator.HELP.PESSOA),
    pessoaService.findAll()
);
pessoaField.setItemLabelGenerator(pessoa -> pessoa.getNome());
add(pessoaField, MinhaEntidadeDTO.CAMPOS.PESSOA);
```

**Converter para ID**:
```java
getBinder().forField(pessoaField)
    .withConverter(
        pessoa -> pessoa != null ? pessoa.getId() : null,
        id -> id != null ? pessoaService.findById(id) : null
    )
    .bind(MinhaEntidadeDTO.CAMPOS.PESSOA);
```

### Cor (Hexadecimal)

**Componente**: `ColorPicker` via `HasColorPickerCreator`

```java
ColorPicker corField = createColorPicker(
    $(MinhaEntidadeTranslator.LABEL.COR),
    $(MinhaEntidadeTranslator.HELP.COR)
);
add(corField, MinhaEntidadeDTO.CAMPOS.COR);
```

### Upload de Arquivo

**Componente**: `Upload` via `HasUploaderCreator`

```java
Upload arquivoField = createUploadField(
    $(MinhaEntidadeTranslator.LABEL.ARQUIVO),
    $(MinhaEntidadeTranslator.HELP.ARQUIVO),
    uploadHandler
);
add(arquivoField, MinhaEntidadeDTO.CAMPOS.ARQUIVO);
```

## Padrões de Binding com DTOs

### Uso de Constantes CAMPOS (ADR-040)

**DTO com CAMPOS**:
```java
public class MinhaEntidadeDTO extends AbstractBaseEntityDTO {
    public static final class CAMPOS {
        public static final String NOME = "nome";
        public static final String DESCRICAO = "descricao";
        public static final String STATUS = "status";
        public static final String DATA_NASCIMENTO = "dataNascimento";
    }

    private String nome;
    private String descricao;
    private Status status;
    private LocalDate dataNascimento;

    // getters/setters
}
```

**Binding no FormView**:
```java
// ✅ CORRETO - usar constantes CAMPOS
getBinder().forField(nomeField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.NOME);

// ❌ INCORRETO - usar strings hardcoded
getBinder().forField(nomeField)
    .asRequired("Nome é obrigatório")
    .bind("nome");
```

## Internacionalização (i18n)

### Padrão Obrigatório (ADR-003)

**Translator com constantes**:
```java
public class MinhaEntidadeTranslator {
    public static final class LABEL {
        public static final String NOME = "minhaentidade.label.nome";
        public static final String DESCRICAO = "minhaentidade.label.descricao";
        public static final String STATUS = "minhaentidade.label.status";
    }

    public static final class HELP {
        public static final String NOME = "minhaentidade.help.nome";
        public static final String DESCRICAO = "minhaentidade.help.descricao";
        public static final String STATUS = "minhaentidade.help.status";
    }

    public static final class VALIDATION {
        public static final String NOME_REQUIRED = "minhaentidade.validation.nome.required";
        public static final String STATUS_REQUIRED = "minhaentidade.validation.status.required";
    }
}
```

**Arquivo de propriedades**:
```properties
# Labels
minhaentidade.label.nome=Nome
minhaentidade.label.descricao=Descrição
miniaentidade.label.status=Status

# Help text
minhaentidade.help.nome=Nome completo da entidade (mínimo 3 caracteres)
miniaentidade.help.descricao=Descrição detalhada da entidade
miniaentidade.help.status=Status atual da entidade

# Validações
miniaentidade.validation.nome.required=Nome é obrigatório
miniaentidade.validation.status.required=Status é obrigatório
```

**Uso no FormView**:
```java
TextField nomeField = createTextField(
    $(MinhaEntidadeTranslator.LABEL.NOME),
    $(MinhaEntidadeTranslator.HELP.NOME)
);

getBinder().forField(nomeField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.NOME);
```

## Validação

### Validação no FormView (Vaadin Binder)

**Validações Comuns**:
```java
// Campo obrigatório
getBinder().forField(nomeField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
    .bind(MinhaEntidadeDTO.CAMPOS.NOME);

// Validação de tamanho
getBinder().forField(nomeField)
    .asRequired($(MinhaEntidadeTranslator.VALIDATION.NOME_REQUIRED))
    .withValidator(nome -> nome.length() >= 3,
        $(MinhaEntidadeTranslator.VALIDATION.NOME_MIN_LENGTH))
    .bind(MiniaEntidadeDTO.CAMPOS.NOME);

// Validação customizada
getBinder().forField(emailField)
    .asRequired($(MiniaEntidadeTranslator.VALIDATION.EMAIL_REQUIRED))
    .withValidator(email -> email.contains("@"),
        $(MiniaEntidadeTranslator.VALIDATION.EMAIL_INVALID))
    .bind(MiniaEntidadeDTO.CAMPOS.EMAIL);
```

### Validação via Jakarta Validation (FormValidator)

**DTO com anotações Jakarta Validation**:
```java
public class MinhaEntidadeDTO extends AbstractBaseEntityDTO {
    @NotBlank(message = "{miniaentidade.validation.nome.required}")
    @Size(min = 3, message = "{miniaentidade.validation.nome.min.length}")
    private String nome;

    @NotNull(message = "{miniaentidade.validation.status.required}")
    private Status status;

    @Email(message = "{miniaentidade.validation.email.invalid}")
    private String email;
}
```

**Uso do FormValidator no ViewModel**:
```java
@Component
public class MinhaEntidadeFormViewModel extends FormViewModel<MinhaEntidadeDTO> {

    private final FormValidator formValidator;

    public MinhaEntidadeFormViewModel(
            MinhaEntidadeFormViewModelConfig config,
            FormValidator formValidator) {
        super(config);
        this.formValidator = formValidator;
    }

    public boolean isValid() {
        return !formValidator.hasErrors(getModel());
    }

    public Map<String, String> getValidationErrors() {
        return formValidator.validateToMap(getModel());
    }
}
```

## Help Online (ADR-055)

### Helper Text Inline (Sempre Visível)

```java
TextField nomeField = new TextField("Nome");
nomeField.setHelperText("Digite o nome completo (mínimo 3 caracteres)");
```

Ou via `HasHelp`:
```java
TextField nomeField = createTextField("Nome", "Digite o nome completo (mínimo 3 caracteres)");
```

### Help Online (Botão ?)

**Implementar HasHelp no FormView**:
```java
public class MinhaEntidadeFormView extends FormView<MinhaEntidadeDTO> implements HasHelp {

    @Override
    public String getHelpTitle() {
        return $(MiniaEntidadeTranslator.HELP.FORM_TITLE);
    }

    @Override
    public String getHelpDescription() {
        return $(MiniaEntidadeTranslator.HELP.FORM_DESCRIPTION);
    }

    @Override
    public Map<Component, Component> getHelpFields() {
        // Retorna automaticamente campos configurados com setHelp()
        return super.getHelpFields();
    }
}
```

**Nota**: O botão de ajuda é adicionado automaticamente pelo construtor de `FormView`.

## Responsividade (ADR-056)

### Breakpoints Padrão (Vaadin Lumo)
- XS: < 640px (mobile)
- S: >= 640px (small tablets)
- M: >= 768px (tablets)
- L: >= 1024px (small desktops)
- XL: >= 1440px (large desktops)

### Colspan no FormLayout

```java
// 1 coluna em mobile, 2 em tablet/desktop
add(nomeField, 2);

// Largura total em todos os tamanhos
add(descricaoField, 12);

// 1 coluna em mobile, 3 em tablet, 4 em desktop
add(campoComplexo, 4);
```

### Customização de ResponsiveSteps

```java
@Override
protected List<ResponsiveStep> createResponsiveSteps() {
    return Arrays.asList(
        step(ScreenSize.XSM, 1),  // Mobile: 1 coluna
        step(ScreenSize.SM, 2),    // Small tablet: 2 colunas
        step(ScreenSize.MD, 3),    // Tablet: 3 colunas
        step(ScreenSize.LG, 4),    // Desktop: 4 colunas
        step(ScreenSize.XLG, 6)    // Large desktop: 6 colunas
    );
}
```

## Consequências

### Positivas

- ✅ **Consistência**: Todos os formulários seguem o mesmo padrão
- ✅ **Manutenibilidade**: Fácil de manter e estender
- ✅ **Onboarding**: Novos desenvolvedores têm guias claros
- ✅ **Type Safety**: Componentes apropriados para cada tipo de dado
- ✅ **i18n**: Internacionalização obrigatória e padronizada
- ✅ **Validação**: Integração consistente com Jakarta Validation
- ✅ **Responsividade**: Layouts responsivos padrão

### Negativas

- ❌ **Curva de Aprendizado**: Desenvolvedores precisam aprender padrões
- ❌ **Verbosidade**: Mais código boilerplate inicial
- ❌ **Rigidez**: Menos flexibilidade para casos não padrão

### Mitigações

- Documentação completa com exemplos
- Skills para automação (implementing-vaadin-form-binding, implementing-vaadin-list-view)
- Templates de código para casos comuns
- Exceções documentadas para casos especiais

## Links

- **Supersedes:**
- **Superseded-by:**
- **Related ADRs:** CORE-008, CORE-055, CORE-056, CORE-099, CORE-040, CORE-003
- **Linked OpenSpec change:**

## Notas

Este ADR consolida padrões já existentes no `ia-core-view` e adiciona diretrizes faltantes para garantir consistência em toda a aplicação. Os padrões aqui definidos são obrigatórios para novos componentes view e devem ser aplicados em refatorações existentes quando possível.

## Referências

1. **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
2. **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes
3. **ADR-003**: Usar Translator para i18n
4. **ADR-055**: Padrão de Help Online em Vaadin
5. **ADR-056**: Padrão de Customização de Componentes Vaadin com CSS
6. **ADR-099**: Padrão de Coleções em Formulários via CollectionPageView
7. **Vaadin Documentation**: https://vaadin.com/docs/latest/components
8. **Jakarta Validation**: https://docs.jboss.org/hibernate/stable/validator/reference/en-US/html_single/
