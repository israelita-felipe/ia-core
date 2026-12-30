# jwt-token-registry Specification

## Purpose

Registro persistente dos tokens JWT emitidos, para que revogação, rotação e validação offline tenham uma fonte de verdade consultável por `jti`.

## Requirements

### Requirement: Todo token emitido é registrado antes da entrega
O sistema MUST persistir um registro com `jti`, `sub`, `iat`, `exp`, scopes e `status=ACTIVE` para cada token emitido, na mesma transação da emissão, e MUST publicar `TokenIssuedEvent` somente após o commit.

#### Scenario: Emissão bem-sucedida
- **WHEN** um token é emitido com sucesso
- **THEN** existe um registro `ACTIVE` com o mesmo `jti` e `sub` do token
- **AND** `TokenIssuedEvent` é publicado após o commit

#### Scenario: Falha ao persistir o registro
- **WHEN** a gravação do registro falha durante a emissão
- **THEN** a transação é revertida e nenhum token é entregue ao cliente

### Requirement: O jti identifica o token
Todo token emitido MUST conter o claim `jti` único, e o registro MUST ser localizável por esse valor.

#### Scenario: Dois tokens emitidos
- **WHEN** dois tokens são emitidos em sequência
- **THEN** cada um possui um `jti` distinto
- **AND** cada registro é encontrado por `findByJti`

### Requirement: Registros são consultáveis por titular e status
O sistema MUST permitir consultar registros por `sub`, `status` e faixa de `exp`, com paginação.

#### Scenario: Listagem paginada
- **WHEN** a listagem é consultada com filtro de status e paginação
- **THEN** apenas os registros correspondentes são retornados, com total e número de páginas
