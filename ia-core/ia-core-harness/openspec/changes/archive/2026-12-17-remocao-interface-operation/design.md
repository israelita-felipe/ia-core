# Design

## Visao geral
A interface `Operation` declara apenas `String value()`, que ja existe em `OperationType`. Esta change remove `Operation` e atualiza `OperationEnum` para depender apenas de `OperationType`.

## Mudancas

### 1. OperationEnum.java (ia-core-security-model) - MAIN
- Remover `implements Operation` da declaracao do enum
- `OperationEnum` passa a implementar apenas `OperationType`
- O metodo `value()` continua disponível via `OperationType`

### 2. Operation.java (ia-core-security-model) - REMOVIDO
- Arquivo deletado completamente

### 3. SecurityValueObjectContractTest.java (ia-core-security-service) - TEST
- Alterar `isInstanceOf(com.ia.core.security.model.functionality.Operation.class)` para `isInstanceOf(com.ia.core.model.operation.OperationType.class)`
- Adicionar import `com.ia.core.model.operation.OperationType`

## Retrocompatibilidade
- `OperationEnum` continua expondo `value()` via `OperationType`
- Valores string dos enuns nao sao alterados (CREATE="CREATE", etc.)
- Nenhum outro codigo referencia `Operation` diretamente (apenas o teste)

## Riscos
- Baixo: `Operation` so era implementada por `OperationEnum` e referenciada em um teste
- Baixo: `value()` ja existe em `OperationType`
