# jwt-token-validation Specification

## Purpose

Validação de tokens JWT por requisição com cache local de TTL por entrada e fallback ao registry persistido.

## Requirements

### Requirement: A validação consulta o cache antes do registry
O sistema MUST validar cada requisição autenticada consultando o cache local por `jti` e, em caso de ausência, o registry, aceitando apenas tokens `ACTIVE` não expirados.

#### Scenario: Cache hit válido
- **WHEN** o `jti` ativo está no cache
- **THEN** a requisição é aceita sem consulta ao banco

#### Scenario: Cache miss
- **WHEN** o `jti` não está no cache
- **THEN** o sistema consulta o registry, aceita o token ativo e popula o cache

#### Scenario: Token revogado ou expirado
- **WHEN** o token está revogado ou expirado
- **THEN** a requisição é rejeitada como não autenticada
- **AND** o cache recebe o resultado negativo

### Requirement: O TTL do cache é por entrada
O sistema MUST expirar cada entrada em `min(exp - now, 24h)` e MUST invalidá-la proativamente quando o token for revogado.

#### Scenario: Token com expiração curta
- **WHEN** um token com 10 minutos restantes é armazenado
- **THEN** a entrada expira em 10 minutos, não em 24 horas

#### Scenario: Revogação invalida o cache
- **WHEN** `TokenRevokedEvent` é processado
- **THEN** a entrada correspondente é removida
- **AND** a próxima validação rejeita o token

### Requirement: Token legado segue política explícita
Para token sem `jti` ou sem registro, o sistema MUST aplicar a política de transição aprovada e MUST registrar métrica da decisão.

#### Scenario: Token legado recebido
- **WHEN** um token sem registro é validado
- **THEN** a política aprovada (OQ-JWT-008) é aplicada
- **AND** a métrica correspondente é incrementada
