# Spec Delta

## Purpose

Define a interface comum OperationType em ia-core-model para unificar os contratos de operação (READ, INSERT, DELETE, UPDATE) usados por AuditHandler, AuditContext, ContextBuilder e classes relacionadas, permitindo que qualquer enum ou classe implemente a interface sem depender de tipos concretos de segurança ou serviço.

## ADDED Requirements

### Requirement: OperationType interface defines value contract

O sistema SHALL fornecer uma interface comum `OperationType` em `ia-core-model` com o método `String value()` que representa o tipo de operação.

#### Scenario: Interface pode ser implementada por qualquer enum
- **WHEN** um enum implementa `OperationType`
- **THEN** ele deve fornecer a implementação de `String value()`

#### Scenario: Interface expõe apenas o contrato de valor
- **WHEN** código depende de `OperationType`
- **THEN** ele não depende de `OperationEnum` nem de `CrudOperationType`

### Requirement: Operações padronizadas READ, INSERT, DELETE, UPDATE

O sistema SHALL definir as operações READ, INSERT, DELETE e UPDATE como valores da interface `OperationType`.

#### Scenario: Cada operação tem um valor string distinto
- **WHEN** uma operação é consultada via `value()`
- **THEN** retorna uma string distinta para READ, INSERT, DELETE e UPDATE

### Requirement: AuditHandler depende da interface comum

O sistema SHALL permitir que `AuditHandler`, `AuditContext`, `ContextBuilder` e `LogOperationHandler` dependam de `OperationType` em vez de tipos concretos.

#### Scenario: AuditHandler aceita OperationType
- **WHEN** um `AuditHandler` processa uma operação
- **THEN** ele recebe e retorna `OperationType`, não `OperationEnum` nem `CrudOperationType`

#### Scenario: Novos enuns podem criar AuditHandler
- **WHEN** um novo enum implementa `OperationType`
- **THEN** ele pode ser usado por `AuditHandler` sem alterar o handler base

## REMOVED Requirements

### Requirement: Dependência direta de OperationEnum em AuditContext

**Reason**: Substituída pela interface comum OperationType para permitir genéricia.

**Migration**: Use `OperationType` em vez de `OperationEnum` em `AuditContext`.

### Requirement: Dependência direta de CrudOperationType em ContextBuilder

**Reason**: Substituída pela interface comum OperationType para permitir genéricia.

**Migration**: Use `OperationType` em vez de `CrudOperationType` em `ContextBuilder`.
