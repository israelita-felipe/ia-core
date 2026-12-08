# Test-Case: AsyncCommand - Service Layer

## Visão Geral

**Classe**: `AsyncCommand<R>` (implementa `Command<R>`)
**Camada**: Service/Common Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractUnitTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário
- **Padrões**: CompletableFuture, ObservableValue, Exception handling

## Cenários de Teste

### 1. Cenário: Command Executa Operação Assíncrona Com Sucesso

**Dado** que AsyncCommand criado com Supplier que retorna resultado
**Quando** execute() chamado
**Então**
- loadingProperty muda para true imediatamente (síncrono)
- Operação executada em background thread
- Ao completar: loadingProperty = false, resultProperty = resultado, errorProperty = null
- Listeners nas properties notificados em ordem

**Referência RN**: RVW_008

---

### 2. Cenário: Command Propaga Exceção Como Erro

**Dado** que AsyncCommand criado com Supplier que lança exceção
**Quando** execute() chamado
**Então**
- loadingProperty = true imediatamente
- Ao completar: loadingProperty = false, errorProperty = exceção, resultProperty = null
- Exceção original preservada (cause chain)

**Referência RN**: RVW_008

---

### 3. Cenário: Command Múltiplas Execuções Sequenciais

**Dado** que AsyncCommand já executado com sucesso
**Quando** execute() chamado novamente
**Então**
- loadingProperty = true novamente
- Operação executada novamente
- Properties anteriores limpas (result/error resetados antes de nova execução)

**Referência RN**: RVW_008

---

### 4. Cenário: Command Com Operação Longa Permite Cancelamento

**Dado** que AsyncCommand com operação longa (>5s)
**Quando** execute() chamado e depois cancel() chamado (se implementado)
**Então**
- Operação interrompida se possível
- loadingProperty = false
- errorProperty = CancellationException ou similar

**Referência RN**: RVW_008 (opcional - cancelamento)

---

### 5. Cenário: View Observa Command Properties Corretamente

**Dado** que View registra listeners em command.loadingProperty, errorProperty, resultProperty
**Quando** command.execute() → completa com sucesso
**Então**
- View recebe loading=true → mostra spinner
- View recebe loading=false + result=valor → esconde spinner, mostra sucesso
- View recebe loading=false + error=ex → esconde spinner, mostra erro

**Referência RN**: RVW_008

---

## Fluxo do Teste

### Teste Unitário
1. Criar AsyncCommand com Supplier mockado (sucesso, erro, delay)
2. Verificar estado inicial: loading=false, error=null, result=null
3. Chamar execute()
4. Verificar loading=true imediato (assert antes de await)
5. Aguardar CompletableFuture completar (awaitility ou join)
6. Verificar loading=false, result=valor, error=null (sucesso) OU error=exceção (falha)
7. Verificar listeners notificados via ObservableValue listeners
8. Testar segunda execução: properties resetadas corretamente

### Teste de Concorrência
1. Executar múltiplos AsyncCommands paralelos
2. Verificar isolamento: cada command tem suas próprias properties
3. Verificar thread-safety das ObservableValue updates