# Test-Case: PessoaFieldBuilder - Service Layer

## Visão Geral

**Classe**: `PessoaFieldBuilder` (e outros *FieldBuilder)
**Camada**: Service/Common Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractUnitTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário
- **Padrões**: Vaadin Binder, Translator, CAMPOS constants

## Cenários de Teste

### 1. Cenário: buildInformacoesGerais Cria Todos Campos Obrigatórios

**Dado** que PessoaFieldBuilder.buildInformacoesGerais(vm, layout) executado
**Quando** layout inspecionado
**Então** contém campos para todos CAMPOS de PessoaDTO:
- TIPO (ComboBox<TipoPessoa>)
- SEXO (ComboBox<Sexo>)
- DOCUMENTO (TextField)
- NOME (TextField, colspan=6)
- ESTADO_CIVIL (ComboBox<EstadoCivil>)
- DATA_NASCIMENTO (DatePicker)
- DATA_OBITO (DatePicker)
- DATA_ABERTURA (DatePicker)
- DATA_ENCERRAMENTO (DatePicker)
- OBSERVACOES (RichTextArea, colspan=6)

**Referência RN**: RVW_005

---

### 2. Cenário: Campos Bindados Corretamente ao Binder do ViewModel

**Dado** que buildInformacoesGerais executado com FormViewModel real
**Quando** campos criados
**Então**
- Cada campo tem binder.Binding correspondente
- Binding.getPropertyName() = PessoaDTO.CAMPOS.XXX
- Binding.getField() = componente criado
- Converter aplicado se necessário (ex: Enum converter para ComboBox)

**Referência RN**: RVW_005

---

### 3. Cenário: Labels e Help Vindos do Translator

**Dado** que PessoaTranslator tem chaves para todos campos
**Quando** campos criados
**Então**
- field.getLabel() = $(PessoaTranslator.CAMPO_XXX)
- field.getHelperText() ou getErrorMessage() = $(PessoaTranslator.HELP.CAMPO_XXX)
- Internacionalização funcional (testar com locale diferente)

**Referência RN**: RVW_005, ADR-003

---

### 4. Cenário: ComboBox Populado Com Enum Values

**Dado** que createTipoField, createSexoField, createEstadoCivilField
**Quando** ComboBox inspecionado
**Então**
- Items = todos values do enum (TipoPessoa.values(), etc.)
- ItemLabelGenerator usa $(enum.name()) para tradução
- Placeholder vazio ou "Selecione..."
- Null selection allowed se campo não obrigatório

**Referência RN**: RVW_005

---

### 5. Cenário: DatePicker Com Formato Correto

**Dado** que createDataNascimentoField, etc.
**Quando** DatePicker inspecionado
**Então**
- DatePicker.getDateFormat() = padrão brasileiro (dd/MM/yyyy)
- Locale = getLocale() da View/ViewModel
- Placeholder = formato esperado

**Referência RN**: RVW_005

---

### 6. Cenário: RichTextArea Para Observações

**Dado** que createObservacoesField
**Quando** RichTextArea inspecionada
**Então**
- Componente é RichTextArea (não TextArea simples)
- Toolbar básica habilitada (bold, italic, list)
- colspan = 6 (largura total)
- Bind para PessoaDTO.CAMPOS.OBSERVACOES

**Referência RN**: RVW_005

---

### 7. Cenário: buildContatosSubForm Cria SubFormView Com ViewModel

**Dado** que buildContatosSubForm(vm, tabSheet)
**Quando** executado
**Então**
- ContatoSubFormView instanciado com vm.getContatoSubFormViewModel()
- Adicionado ao tabSheet com aba "Contatos" e ícone VaadinIcon.USER_CARD
- SubFormView renderiza grid de contatos + botões adicionar/editar/remover

**Referência RN**: RVW_005, RVW_006

---

### 8. Cenário: buildEnderecosSubForm Similar a Contatos

**Dado** que buildEnderecosSubForm(vm, tabSheet)
**Quando** executado
**Então**
- EnderecoSubFormView instanciado com vm.getEnderecoSubFormViewModel()
- Aba "Endereços" com ícone VaadinIcon.GLOBE
- Grid com colunas: logradouro, numero, bairro, cidade, uf, tipo

**Referência RN**: RVW_005, RVW_006

---

## Fluxo do Teste

### Teste Unitário
1. Mock PessoaFormViewModel com SubFormViewModels
2. Criar FormLayout vazio
3. Chamar buildInformacoesGerais(vm, layout)
4. Verificar layout.getComponentCount() = 10 campos
5. Para cada campo: verificar tipo, label, help, binding, colspan
6. Verificar binder bindings via reflection ou API
7. Testar buildContatosSubForm: verificar TabSheet tem aba com SubFormView
8. Testar buildEnderecosSubForm similar

### Teste de Integração com View
1. SpringUIUnitTest com PessoaFormView real
2. Navegar para formulário de pessoa
3. Verificar todos campos renderizados
4. Preencher campos via Vaadin TestBench
5. Verificar binder lê valores corretamente
6. Testar validação: campos obrigatórios vazios → erro