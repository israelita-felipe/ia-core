# Design

## Visao geral
`CrudOperationType` e `EventType` sao tipos redundantes apos a consolidacao em `OperationType`. Esta change remove ambos e atualiza todas as referencias para usar `OperationEnum` diretamente.

## Mudancas

### 1. CrudBaseService (ia-core-service) - MAIN
- Alterar `CrudOperationType.DELETED` para `() -> OperationType.DELETE` na linha 71 (`afterDelete`)
- Remover import `com.ia.core.service.event.CrudOperationType`
- `OperationType` ja estava importado (linha 4), necessario apenas ajustar a chamada

### 2. CrudOperationType.java (ia-core-service) - REMOVIDO
- Arquivo deletado completamente

### 3. EventType.java (ia-core-service) - REMOVIDO
- Arquivo deletado completamente

### 4. Testes atualizados
- `CrudBaseServiceTest.java`: substituir `CrudOperationType.CREATED/UPDATED/DELETED` por `OperationEnum.CREATE/UPDATE/DELETE`
- `AuditChainRollbackIntegrationTest.java`: substituir `CrudOperationType.CREATED` por `OperationEnum.CREATE`
- `LogOperationHandlerTest.java`: substituir `CrudOperationType.CREATED/UPDATED/DELETED` por `OperationEnum.CREATE/UPDATE/DELETE`
- `LgpdAuditHandlerTest.java`: substituir `CrudOperationType.CREATED/UPDATED` por `OperationEnum.CREATE/UPDATE`
- `DefaultContextBuilderTest.java`: substituir `CrudOperationType.CREATED/UPDATED` por `OperationEnum.CREATE/UPDATE`

### 5. Testes removidos
- `CrudOperationTypeTest.java` deletado
- `EventTypeTest.java` deletado

## Retrocompatibilidade
- `OperationEnum` continua existindo com valores CREATE, DELETE, READ, UPDATE, OTHER
- `OperationEnum` implementa `Operation` e `OperationType`
- Valores string diferem: `CrudOperationType.CREATED` = "CREATED" vs `OperationEnum.CREATE` = "CREATE"

## Riscos
- Baixo: `CrudOperationType` so era usado em `CrudBaseService.afterDelete` e testes
- Baixo: `EventType` so era implementada por `CrudOperationType`
