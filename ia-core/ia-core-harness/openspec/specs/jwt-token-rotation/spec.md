# jwt-token-rotation Specification

## Purpose

Renovação e rotação de tokens JWT com limite de extensão, modos explícitos e concorrência segura.

## Requirements

### Requirement: A rotação exige token válido e respeita o limite
O sistema MUST renovar apenas tokens `ACTIVE` não expirados e MUST recusar um novo `exp` acima do limite máximo configurado.

#### Scenario: Extensão dentro do limite
- **WHEN** um token ativo é renovado com novo `exp` dentro do limite
- **THEN** o novo prazo é persistido e `TokenRotatedEvent` é publicado

#### Scenario: Limite excedido
- **WHEN** o novo `exp` ultrapassa o limite máximo
- **THEN** a operação é recusada com erro de negócio e o token permanece inalterado

#### Scenario: Token revogado
- **WHEN** a renovação é solicitada para um token revogado
- **THEN** a operação é recusada como não autenticada

### Requirement: Rotação com novo jti revoga o anterior
No modo de rotação de segurança, o sistema MUST revogar o registro anterior e registrar o novo token com novo `jti`.

#### Scenario: Novo jti emitido
- **WHEN** a rotação com novo `jti` é solicitada
- **THEN** o registro anterior fica `REVOKED`
- **AND** um novo registro `ACTIVE` é criado com novo `jti` e novo `exp`

### Requirement: A atualização é concorrente-segura
O sistema MUST usar locking otimista e tratar o conflito sem perda de dados.

#### Scenario: Duas renovações simultâneas
- **WHEN** duas renovações do mesmo registro concorrem
- **THEN** uma é concluída e a outra falha por locking otimista de forma tratada
