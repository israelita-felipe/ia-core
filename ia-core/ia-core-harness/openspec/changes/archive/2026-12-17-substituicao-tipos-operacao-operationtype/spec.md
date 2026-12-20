# Spec Delta

## Purpose

Substituir referencias diretas a `Operation` e `CrudOperationType` pela interface comum `OperationType` em classes de producao, permitindo que qualquer codigo dependa da interface unificada em vez de tipos concretos de seguranca ou servico.

## ADDED Requirements

### Requirement: CrudBaseService usa OperationType como tipo de parametro

O sistema SHALL alterar `CrudBaseService.afterSave(D, D, OperationType)` e `CrudBaseService.publishEventIfDtoNotNull(D, OperationType)` para aceitar `OperationType` em vez de `CrudOperationType`, e `CrudBaseService.afterDelete` para usar `OperationType.DELETE` em vez de `CrudOperationType.DELETED`.

#### Scenario: afterSave aceita OperationType
- **WHEN** codigo chama `afterSave(original, saved, operationType)`
- **THEN** `operationType` e do tipo `OperationType`

#### Scenario: afterDelete usa OperationType.DELETE
- **WHEN** `afterDelete` publica evento de exclusao
- **THEN** usa `OperationType.DELETE` como tipo de operacao

### Requirement: SaveBaseService usa OperationType como tipo de retorno e parametro

O sistema SHALL alterar `SaveBaseService.afterSave(D, D, OperationType)` para aceitar `OperationType`, `SaveBaseService.determineOperationType(D, D)` para retornar `OperationType`, e a variavel local `operationType` no metodo `save` para ser do tipo `OperationType`.

#### Scenario: determineOperationType retorna OperationType
- **WHEN** codigo chama `determineOperationType(original, saved)`
- **THEN** retorna um valor do tipo `OperationType`

### Requirement: OperationTypeStrategy retorna OperationType

O sistema SHALL alterar `OperationTypeStrategy.determine(D, D)` para retornar `OperationType` em vez de `CrudOperationType`, e a implementacao padrao para retornar `OperationType.INSERT` e `OperationType.UPDATE`.

#### Scenario: determine retorna OperationType
- **WHEN** `defaultStrategy()` determina o tipo de operacao
- **THEN** retorna `OperationType.INSERT` para nova entidade ou `OperationType.UPDATE` para atualizacao

### Requirement: Servicos segurados usam OperationType

O sistema SHALL alterar `SaveSecuredBaseService.performSave` para usar `OperationType.INSERT`/`OperationType.UPDATE`, `CrudSecuredBaseService.afterSave` e `afterDelete` para usar `OperationType`, e `DeleteSecuredBaseService.delete` para usar `OperationType.DELETE`.

#### Scenario: SaveSecuredBaseService usa OperationType.INSERT/UPDATE
- **WHEN** `performSave` cria o contexto de auditoria
- **THEN** usa `OperationType.INSERT` para create e `OperationType.UPDATE` para update

## REMOVED Requirements

### Requirement: Dependencia direta de CrudOperationType em CrudBaseService

**Reason**: Substituida por OperationType para permitir genéricia e unificacao de tipos de operacao.

**Migration**: Use `OperationType` em vez de `CrudOperationType` como tipo de parametro e variavel local.

### Requirement: Dependencia direta de CrudOperationType em SaveBaseService

**Reason**: Substituida por OperationType para permitir genéricia e unificacao de tipos de operacao.

**Migration**: Use `OperationType` em vez de `CrudOperationType` como tipo de retorno e parametro.

### Requirement: Dependencia direta de CrudOperationType em OperationTypeStrategy

**Reason**: Substituida por OperationType para permitir genéricia e unificacao de tipos de operacao.

**Migration**: Use `OperationType` em vez de `CrudOperationType` como tipo de retorno.

### Requirement: Dependencia direta de Operation em CoreSecurityAuthorizationManager

**Reason**: Substituida por OperationType para permitir genéricia e unificacao de tipos de operacao.

**Migration**: Use `OperationType` em vez de `Operation` como tipo de parametro no metodo `check`.

### Requirement: Dependencia direta de Operation em PrivilegeType

**Reason**: Substituida por OperationType para permitir genéricia e unificacao de tipos de operacao.

**Migration**: Use `Set<OperationType>` em vez de `Set<Operation>` como tipo de retorno de `getOperations`.

## RENAMED Requirements

### Requirement: Constantes de operacao CRUD

**Old**: `CrudOperationType.CREATED`, `CrudOperationType.UPDATED`, `CrudOperationType.DELETED`

**New**: `OperationType.INSERT`, `OperationType.UPDATE`, `OperationType.DELETE`

**Reason**: Unificar nomenclatura de operacoes sob a interface comum `OperationType`.

**Migration**: Substituir referencias a constantes de `CrudOperationType` por constantes equivalentes de `OperationType`.
