# agente-configuracao-acp Specification

## Purpose
Permite cadastrar um agente com campos de configuração do Agent Communication Protocol (ACP) — provedor, tipo de API, URL base e chave de API — para que o agente possa ser utilizado com ACP.

## Requirements

### Requirement: Agent can be registered with ACP configuration
O sistema SHALL allow an agent to be registered with ACP configuration fields (provider, API type, base URL, API key), in addition to the existing agent fields.

#### Scenario: Successful registration with full ACP configuration
- **WHEN** user submits the agent registration form with provider, API type, base URL and API key filled
- **THEN** system persists the agent with all ACP configuration fields populated

#### Scenario: Registration without ACP configuration
- **WHEN** user submits the agent registration form without filling any ACP field
- **THEN** system persists the agent with ACP fields null (optional, compatible with existing agents)

### Requirement: API key required when provider or base URL informed
O sistema SHALL require the API key when the provider or the base URL is provided.

#### Scenario: Provider informed without API key rejected
- **WHEN** user submits registration with provider filled but API key empty
- **THEN** system rejects with a validation error requiring the API key

#### Scenario: Base URL informed without API key rejected
- **WHEN** user submits registration with base URL filled but API key empty
- **THEN** system rejects with a validation error requiring the API key

### Requirement: Base URL must be a valid URI
O sistema SHALL validate that the base URL is a valid URI when provided.

#### Scenario: Invalid base URL rejected
- **WHEN** user submits registration with a base URL that is not a valid URI
- **THEN** system rejects with a validation error indicating the base URL is invalid

### Requirement: Provider and API type must be provided together
O sistema SHALL require the provider and the API type to be provided together (both or neither).

#### Scenario: Provider without API type rejected
- **WHEN** user submits registration with provider filled but API type empty
- **THEN** system rejects with a validation error

#### Scenario: API type without provider rejected
- **WHEN** user submits registration with API type filled but provider empty
- **THEN** system rejects with a validation error

### Requirement: API key treated as sensitive data
O sistema SHALL treat the API key as sensitive data: it must not be logged, exposed in string representations, or sent to telemetry.

#### Scenario: API key not exposed in agent string representation
- **WHEN** an agent with an API key is converted to string
- **THEN** system output does not contain the API key value
