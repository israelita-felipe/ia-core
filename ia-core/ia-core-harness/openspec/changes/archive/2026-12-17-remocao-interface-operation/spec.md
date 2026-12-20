# Spec Delta

## Purpose

Remover interface `Operation` redundante, consolidando o contrato `value()` em `OperationType`.

## REMOVED Requirements

### Requirement: Operation interface

**Reason**: Interface redundante - seu unico metodo `value()` ja existe em `OperationType`.

**Migration**: Use `OperationType` diretamente em vez de `Operation`.

### Requirement: OperationEnum implements Operation

**Reason**: `OperationType` ja fornece o contrato `value()`.

**Migration**: `OperationEnum` implementa apenas `OperationType`.

### Requirement: Teste isInstanceOf(Operation.class)

**Reason**: Interface `Operation` removida.

**Migration**: Teste verifica `isInstanceOf(OperationType.class)`.
