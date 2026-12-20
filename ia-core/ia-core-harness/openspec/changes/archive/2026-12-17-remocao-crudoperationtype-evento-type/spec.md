# Spec Delta

## Purpose

Remover `CrudOperationType` e `EventType` do codigo, consolidando todos os tipos de operacao em `OperationType` e `OperationEnum`.

## REMOVED Requirements

### Requirement: CrudOperationType enum

**Reason**: Tipo redundante substituido por OperationType + OperationEnum.

**Migration**: Use `OperationEnum.CREATE/UPDATE/DELETE` em vez de `CrudOperationType.CREATED/UPDATED/DELETED`.

### Requirement: EventType interface

**Reason**: Interface redundante substituida por OperationType.

**Migration**: Use `OperationType` diretamente em vez de `EventType`.

### Requirement: CrudOperationTypeTest

**Reason**: Teste de tipo removido.

**Migration**: Nao necessario, teste removido junto com a enum.

### Requirement: EventTypeTest

**Reason**: Teste de interface removida.

**Migration**: Nao necessario, teste removido junto com a interface.
