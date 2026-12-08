# Spec Delta

## Purpose

Enables reliable asynchronous message publication with atomic database transactions.

## ADDED Requirements

### Requirement: Message publication MUST be atomic with database transaction
The system SHALL persist messages in the outbox table within the same database transaction as business data updates.

#### Scenario: Successful atomic publication
- **WHEN** a service updates business data and publishes a message
- **THEN** both the data update and message persist in the same transaction
- **THEN** transaction rollback rolls back both data and message

#### Scenario: Transaction rollback prevents message persistence
- **WHEN** a database transaction fails after message insertion
- **THEN** the message is not persisted
- **THEN** the business data is not persisted

### Requirement: Outbox message MUST have unique correlation ID
The system SHALL assign a unique correlation ID to each message for tracing and deduplication.

#### Scenario: Auto-generate correlation ID
- **WHEN** a message is published without a correlation ID
- **THEN** the system generates a UUID v4 correlation ID
- **THEN** the correlation ID is persisted with the message

#### Scenario: Preserve provided correlation ID
- **WHEN** a message is published with a correlation ID
- **THEN** the provided correlation ID is preserved
- **THEN** the correlation ID is used for tracing

### Requirement: Outbox message MUST have valid JSON payload
The system SHALL validate that message payloads are valid JSON before persistence.

#### Scenario: Valid JSON payload accepted
- **WHEN** a message with valid JSON payload is published
- **THEN** the message is persisted successfully

#### Scenario: Invalid JSON payload rejected
- **WHEN** a message with invalid JSON payload is published
- **THEN** the system rejects the message
- **THEN** a validation error is returned
- **THEN** the transaction is rolled back

### Requirement: Outbox message MUST not exceed maximum payload size
The system SHALL enforce a maximum payload size limit for messages.

#### Scenario: Payload within size limit accepted
- **WHEN** a message with payload under 1MB is published
- **THEN** the message is persisted successfully

#### Scenario: Payload exceeding size limit rejected
- **WHEN** a message with payload over 1MB is published
- **THEN** the system rejects the message
- **THEN** a validation error is returned
- **THEN** the transaction is rolled back

### Requirement: Outbox message MUST have initial PENDING status
The system SHALL set the initial status of all published messages to PENDING.

#### Scenario: New message has PENDING status
- **WHEN** a message is published
- **THEN** the message status is set to PENDING
- **THEN** the message is available for processing

### Requirement: Outbox message MUST support custom headers
The system SHALL allow custom headers to be attached to messages for routing and metadata.

#### Scenario: Publish message with headers
- **WHEN** a message is published with custom headers
- **THEN** the headers are persisted with the message
- **THEN** the headers are available for message processors

### Requirement: Outbox message MUST publish domain event after persistence
The system SHALL publish a domain event after successfully persisting a message to the outbox.

#### Scenario: Domain event published on message persistence
- **WHEN** a message is successfully persisted in the outbox
- **THEN** a domain event is published
- **THEN** the event contains the message ID and correlation ID
