# Design

## Visao geral
A interface `OperationType` ja existe em `ia-core-model` e e implementada por `OperationEnum` e `CrudOperationType`. Esta change substitui referencias diretas a `Operation` e `CrudOperationType` por `OperationType` nas assinaturas de metodos de producao, sem remover os enuns existentes.

## Mudancas por classe

### 1. CrudBaseService (ia-core-service)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `afterSave(D original, D saved, CrudOperationType operationType)` para `afterSave(D original, D saved, OperationType operationType)`
- Alterar `publishEventIfDtoNotNull(D dto, CrudOperationType operationType)` para `publishEventIfDtoNotNull(D dto, OperationType operationType)`
- Alterar `CrudOperationType.DELETED` para `OperationType.DELETE` em `afterDelete`
- Atualizar Javadoc references

### 2. SaveBaseService (ia-core-service)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `afterSave(D original, D saved, CrudOperationType operationType)` para `afterSave(D original, D saved, OperationType operationType)`
- Alterar `default CrudOperationType determineOperationType(D original, D saved)` para `default OperationType determineOperationType(D original, D saved)`
- Alterar variavel local `CrudOperationType operationType` para `OperationType operationType` no metodo `save`
- Atualizar Javadoc references

### 3. OperationTypeStrategy (ia-core-service)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `CrudOperationType determine(D original, D saved)` para `OperationType determine(D original, D saved)`
- Alterar `CrudOperationType.UPDATED` para `OperationType.UPDATE` na implementacao padrao
- Alterar `CrudOperationType.CREATED` para `OperationType.INSERT` na implementacao padrao
- Atualizar Javadoc references

### 4. SaveSecuredBaseService (ia-core-security-service)
- `OperationType` ja e importado (linha 5)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Alterar `CrudOperationType.CREATED` para `OperationType.INSERT` na linha 141
- Alterar `CrudOperationType.UPDATED` para `OperationType.UPDATE` na linha 141

### 5. CrudSecuredBaseService (ia-core-security-service)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `afterSave(D original, D saved, CrudOperationType operationType)` para `afterSave(D original, D saved, OperationType operationType)`
- Alterar `CrudOperationType.DELETED` para `OperationType.DELETE` em `afterDelete`
- Atualizar Javadoc references

### 6. DeleteSecuredBaseService (ia-core-security-service)
- `OperationType` ja e importado (linha 6)
- Remover import `com.ia.core.service.event.CrudOperationType`
- Alterar `CrudOperationType.DELETED` para `OperationType.DELETE` na linha 116

### 7. CoreSecurityAuthorizationManager (ia-core-security-service-model)
- Remover import `com.ia.core.security.model.functionality.Operation`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `check(HasFunctionality root, Operation operation, Object object)` para `check(HasFunctionality root, OperationType operation, Object object)`
- Manter referencias a `OperationEnum.CREATE/DELETE/READ/UPDATE` como valores (eles implementam OperationType)

### 8. PrivilegeType (ia-core-security-model)
- Remover import `com.ia.core.security.model.functionality.Operation`
- Adicionar import `com.ia.core.model.operation.OperationType`
- Alterar `Set<Operation> getOperations()` para `Set<OperationType> getOperations()` (declaracao abstrata e implementacoes)
- `Set.of(OperationEnum.values())` continua valido (OperationEnum implements OperationType)
- `Set.of()` continua valido (conjunto vazio)

## Retrocompatibilidade
- `OperationEnum` continua implementando `Operation` e `OperationType`
- `CrudOperationType` continua implementando `EventType` e `OperationType`
- Valores string dos enuns nao sao alterados (`CREATE` vs `INSERT`, etc.)
- Metodos `isCreated()`/`isUpdated()`/`isDeleted()` de `CrudOperationType` continuam disponiveis

## Testes afetados
- Testes que usam `CrudOperationType` diretamente serao atualizados para usar `OperationType` onde aplicavel
- Testes de `PrivilegeType` e `CoreSecurityAuthorizationManager` serao revisados

## Riscos
- Baixo: `OperationType` e uma interface com apenas `String value()`, ambos os enuns ja a implementam
- Medio: Alteracao de assinatura de metodos publicos em classes base pode afetar subclasses externas
- Mitigacao: Os enuns originais continuam existindo, permitindo migracao gradual
