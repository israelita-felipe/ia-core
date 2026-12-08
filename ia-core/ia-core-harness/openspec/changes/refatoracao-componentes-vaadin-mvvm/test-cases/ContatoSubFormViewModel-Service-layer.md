# Test-Case: ContatoSubFormViewModel - Service Layer

## Visão Geral

**Classe**: `ContatoSubFormViewModel` (e outros *SubFormViewModel)
**Camada**: Service/ViewModel Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractViewModelTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário + Integração
- **Padrões**: Collection management, Callback notification, CRUD operations

## Cenários de Teste

### 1. Cenário: SubFormViewModel Inicializa Com Coleção Do Modelo Pai

**Dado** que ContatoSubFormViewModel construído com callback onCollectionChange
**Quando** parentViewModel.setModel(pessoaComContatos) chamado
**Então**
- SubFormViewModel.collection = pessoa.getContatos() (lista mutável)
- collectionProperty (se ObservableList) reflete itens
- onCollectionChange callback configurado para notificar pai

**Referência RN**: RVW_006

---

### 2. Cenário: Adicionar Contato Atualiza Coleção e Notifica Pai

**Dado** que SubFormViewModel tem coleção inicial (pode ser vazia)
**Quando** addContato(contatoDTO) chamado via SubFormView
**Então**
- contato adicionado à collection interna
- onCollectionChange.accept(collectionAtualizada) chamado
- parentViewModel.model.getContatos() reflete adição
- validationErrorsProperty vazio se contato válido

**Referência RN**: RVW_006

---

### 3. Cenário: Remover Contato Atualiza Coleção e Notifica Pai

**Dado** que coleção tem contatos
**Quando** removeContato(contatoDTO) chamado
**Então**
- contato removido da collection
- onCollectionChange.accept(collectionAtualizada) chamado
- pai notificado

**Referência RN**: RVW_006

---

### 4. Cenário: Editar Contato Atualiza Item Na Coleção

**Dado** que contato existente na coleção
**Quando** updateContato(contatoAntigo, contatoNovo) chamado
**Então**
- Item substituído na collection (mesma posição ou por ID)
- onCollectionChange notificado
- Pai reflete mudança

**Referência RN**: RVW_006

---

### 5. Cenário: Validação de Contato Impede Adição Inválida

**Dado** que ContatoDTO tem validações (tipo obrigatório, valor obrigatório)
**Quando** addContato(contatoInvalido) tentado
**Então**
- validationErrorsProperty populado com erros
- Contato NÃO adicionado à collection
- onCollectionChange NÃO chamado
- SubFormView exibe erros inline

**Referência RN**: RVW_006, RVW_007

---

### 6. Cenário: setReadOnly Propaga Para SubFormView

**Dado** que SubFormViewModel.setReadOnly(true) chamado (pelo pai)
**Quando** readOnlyProperty muda
**Então**
- SubFormViewModel.readOnlyProperty = true
- SubFormView (ouvinte) desabilita botões adicionar/editar/remover
- Grid torna-se não-editável

**Referência RN**: RVW_006, RVW_007

---

### 7. Cenário: SubFormViewModel Isolado Entre Instâncias

**Dado** que duas PessoaFormViewModels (prototype) cada uma com seu ContatoSubFormViewModel
**Quando** FormView1 adiciona contato, FormView2 não afetado
**Então**
- FormView1.contatoSubFormViewModel.collection tem 1 item
- FormView2.contatoSubFormViewModel.collection vazia
- Mudanças em um não vazam para outro

**Referência RN**: RVW_001, RVW_006

---

## Fluxo do Teste

### Teste Unitário
1. Mock parent callback onCollectionChange
2. Instanciar ContatoSubFormViewModel com callback
3. Simular parent.setModel(pessoaComContatos) → verificar collection inicializada
4. Testar addContato: verificar collection, callback, validação
5. Testar removeContato: verificar collection, callback
6. Testar updateContato: verificar substituição
7. Testar validação: contato sem tipo/valor → erro, não adicionado
8. Testar setReadOnly: verificar propaga para View (se testável)

### Teste de Integração
1. Spring context com PessoaFormViewModel real
2. Verificar ContatoSubFormViewModel injetado
3. Fluxo completo: novo pessoa -> adicionar 2 contatos -> salvar
4. Verificar pessoa salva tem 2 contatos
5. Editar pessoa -> remover 1 contato -> salvar
5. Verificar pessoa atualizada tem 1 contato