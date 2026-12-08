# Sistema de Filas e Mensageria - Spec

## Change Proposal

**Change ID**: sistema-filas-mensageria
**Status**: Proposed
**Date**: 2026-11-06
**Author**: israel

## Problem Statement

O projeto Biblia necessita de um sistema robusto de filas e mensageria para:
- Processamento assíncrono de tarefas (envio de emails, notificações, integrações externas)
- Desacoplamento entre serviços
- Garantia de entrega e processamento confiável
- Escalabilidade e resiliência em cenários de alta carga

Atualmente, o ia-core possui:
- **Domain Events** (CORE-005): Comunicação desacoplada via Spring ApplicationEventPublisher (in-process)
- **Quartz Scheduler**: Agendamento de tarefas temporais
- **Resilience4j** (CORE-025): Circuit breaker, retry, rate limiter

No entanto, não existe um sistema de filas distribuídas para:
- Processamento assíncrono persistente
- Dead Letter Queues (DLQ)
- Retry com backoff exponencial
- Padrões de mensageria enterprise (Outbox, Inbox, Saga)

## Context & Research Summary

Baseado em análise de literatura estado da arte (2024-2026):
- **Convergência entre modelos**: RabbitMQ com Streams, Kafka com share groups
- **Transactional Outbox Pattern**: Atomicidade entre banco e mensagem
- **Inbox Pattern**: Processamento seguro de mensagens recebidas
- **Dead Letter Queues**: Classificação de falhas (transiente vs permanente)
- **Retry com Backoff Exponencial**: Jitter para evitar thundering herd

Referências principais:
- arXiv:2510.04404 - Next-Generation Event-Driven Architectures (2025)
- Vercel DLQ Guide (2026)
- Uber Engineering DLQ (2024)
- Roman Kudryashov - Event-driven architecture (2024)

## Proposed Solution

Implementar sistema de filas baseado em PostgreSQL (Fase 1) com arquitetura preparada para RabbitMQ/Kafka (Fase 2), seguindo padrões do ia-core.

### Module Structure (5-layer pattern)

```
biblia-messaging/
├── biblia-messaging-model/              # JPA entities (outbox, inbox, dlq)
├── biblia-messaging-service-model/      # DTOs para mensagens
├── biblia-messaging-service/            # Business logic, rules (ADR-018), validators (ADR-019)
├── biblia-messaging-rest/               # REST controllers para gestão
└── biblia-messaging-view/               # Vaadin views para monitoramento (opcional)
```

### Core Capabilities

1. **Transactional Outbox Pattern**
   - Publicação atômica com transação de banco
   - Correlation ID único para tracing
   - Validação de JSON payload
   - Limite de tamanho configurável
   - Status inicial PENDING
   - Headers customizados
   - Publicação de domain event (CORE-005)

2. **Inbox Pattern**
   - Persistência antes do processamento
   - Detecção de duplicatas por correlation ID
   - Idempotência de handlers
   - Timeout configurável por tipo
   - Isolamento de falhas
   - Processamento baseado em prioridade
   - Ciclo de vida de status

3. **Retry with Exponential Backoff**
   - Retry de falhas transitivas
   - DLQ imediato para falhas permanentes
   - Jitter para evitar thundering herd
   - Limite máximo configurável
   - Respeito a TTL
   - Classificação de falhas

4. **Dead Letter Queue**
   - Alerta threshold zero
   - Metadados completos de falha
   - Replay resetando retry count
   - Permissão específica
   - TTL configurável
   - Listagem e filtragem
   - Auditoria completa

## Scope

### In Scope (Fase 1 - MVP)
- Implementação de filas baseadas em PostgreSQL
- Transactional Outbox Pattern
- Inbox Pattern
- Dead Letter Queue básica
- Retry com backoff exponencial
- Monitoramento básico

### Out Scope (Fases 2-3)
- Padrão Saga (choreography)
- Prioridades de mensagens
- Delayed delivery
- Schema registry (CloudEvents)
- Observabilidade avançada (tracing, metrics)
- Adaptador para RabbitMQ
- Adaptador para Kafka
- Multi-broker support

## Requirements

### Transactional Outbox

#### Requirement: Message publication MUST be atomic with database transaction
The system SHALL persist messages in the outbox table within the same database transaction as business data updates.

#### Scenario: Successful atomic publication
- **WHEN** a service updates business data and publishes a message
- **THEN** both the data update and message persist in the same transaction
- **THEN** transaction rollback rolls back both data and message

#### Scenario: Transaction rollback prevents message persistence
- **WHEN** a database transaction fails after message insertion
- **THEN** the message is not persisted
- **THEN** the business data is not persisted

#### Requirement: Outbox message MUST have unique correlation ID
The system SHALL assign a unique correlation ID to each message for tracing and deduplication.

#### Scenario: Auto-generate correlation ID
- **WHEN** a message is published without a correlation ID
- **THEN** the system generates a UUID v4 correlation ID
- **THEN** the correlation ID is persisted with the message

#### Scenario: Preserve provided correlation ID
- **WHEN** a message is published with a correlation ID
- **THEN** the provided correlation ID is preserved
- **THEN** the correlation ID is used for tracing

#### Requirement: Outbox message MUST have valid JSON payload
The system SHALL validate that message payloads are valid JSON before persistence.

#### Scenario: Valid JSON payload accepted
- **WHEN** a message with valid JSON payload is published
- **THEN** the message is persisted successfully

#### Scenario: Invalid JSON payload rejected
- **WHEN** a message with invalid JSON payload is published
- **THEN** the system rejects the message
- **THEN** a validation error is returned
- **THEN** the transaction is rolled back

#### Requirement: Outbox message MUST not exceed maximum payload size
The system SHALL enforce a maximum payload size limit for messages.

#### Scenario: Payload within size limit accepted
- **WHEN** a message with payload under 1MB is published
- **THEN** the message is persisted successfully

#### Scenario: Payload exceeding size limit rejected
- **WHEN** a message with payload over 1MB is published
- **THEN** the system rejects the message
- **THEN** a validation error is returned
- **THEN** the transaction is rolled back

#### Requirement: Outbox message MUST have initial PENDING status
The system SHALL set the initial status of all published messages to PENDING.

#### Scenario: New message has PENDING status
- **WHEN** a message is published
- **THEN** the message status is set to PENDING
- **THEN** the message is available for processing

#### Requirement: Outbox message MUST support custom headers
The system SHALL allow custom headers to be attached to messages for routing and metadata.

#### Scenario: Publish message with headers
- **WHEN** a message is published with custom headers
- **THEN** the headers are persisted with the message
- **THEN** the headers are available for message processors

#### Requirement: Outbox message MUST publish domain event after persistence
The system SHALL publish a domain event after successfully persisting a message to the outbox.

#### Scenario: Domain event published on message persistence
- **WHEN** a message is successfully persisted in the outbox
- **THEN** a domain event is published
- **THEN** the event contains the message ID and correlation ID

### Inbox Pattern

#### Requirement: Message MUST be persisted before processing
The system SHALL persist received messages in the inbox table before any processing begins.

#### Scenario: Message persisted with RECEIVED status
- **WHEN** a message is received from the broker
- **THEN** the message is persisted in the inbox table
- **THEN** the message status is set to RECEIVED
- **THEN** the correlation ID is extracted from headers

#### Scenario: Processing failure does not lose message
- **WHEN** message processing fails after persistence
- **THEN** the message remains in the inbox table
- **THEN** the message is available for retry

#### Requirement: Inbox MUST detect duplicate messages by correlation ID
The system SHALL detect and handle messages with duplicate correlation IDs.

#### Scenario: Duplicate message marked as DUPLICATE
- **WHEN** a message with an existing correlation ID is received
- **THEN** the message is marked as DUPLICATE
- **THEN** the message is not processed
- **THEN** an informational log is recorded

#### Scenario: New correlation ID processed normally
- **WHEN** a message with a new correlation ID is received
- **THEN** the message is processed normally
- **THEN** the message status transitions to PROCESSING

#### Requirement: Message handler MUST be idempotent
The system SHALL require message handlers to be idempotent to safely process duplicate messages.

#### Scenario: Handler skips already processed message
- **WHEN** a handler receives a message with a processed correlation ID
- **THEN** the handler skips processing
- **THEN** the handler logs the skip
- **THEN** no side effects occur

#### Scenario: Handler processes new message
- **WHEN** a handler receives a message with a new correlation ID
- **THEN** the handler processes the message
- **THEN** the handler marks the correlation ID as processed

#### Requirement: Processing timeout MUST be configurable per message type
The system SHALL allow configurable processing timeouts for different message types.

#### Scenario: Default timeout applied
- **WHEN** a message type has no configured timeout
- **THEN** the default timeout (30 seconds) is applied
- **THEN** processing is interrupted if timeout is exceeded

#### Scenario: Custom timeout applied
- **WHEN** a message type has a configured timeout
- **THEN** the custom timeout is applied
- **THEN** processing is interrupted if custom timeout is exceeded

#### Scenario: Timeout interrupts processing
- **WHEN** processing exceeds the configured timeout
- **THEN** the processing is interrupted
- **THEN** the message status is set to FAILED
- **THEN** a timeout error is recorded

#### Requirement: Message processing failures MUST be isolated
The system SHALL isolate processing failures so one failed message does not block others.

#### Scenario: Single message failure does not block others
- **WHEN** processing a batch of messages and one fails
- **THEN** the failed message is marked as FAILED
- **THEN** other messages continue processing
- **THEN** the error is logged without stopping the batch

#### Scenario: Each message processed in separate transaction
- **WHEN** processing multiple messages
- **THEN** each message is processed in a separate transaction
- **THEN** failure in one transaction does not affect others

#### Requirement: Inbox MUST support priority-based processing
The system SHALL process messages with higher priority before lower priority messages.

#### Scenario: Higher priority messages processed first
- **WHEN** multiple messages are pending with different priorities
- **THEN** messages with higher priority are processed first
- **THEN** FIFO order is maintained within the same priority

#### Scenario: Same priority processed in FIFO order
- **WHEN** multiple messages have the same priority
- **THEN** messages are processed in FIFO order
- **THEN** received timestamp determines order

#### Requirement: Message status MUST track processing lifecycle
The system SHALL update message status through the processing lifecycle.

#### Scenario: Status transitions from RECEIVED to PROCESSING
- **WHEN** a message is selected for processing
- **THEN** the status is updated to PROCESSING
- **THEN** the processing started timestamp is recorded

#### Scenario: Status transitions from PROCESSING to COMPLETED
- **WHEN** a message is processed successfully
- **THEN** the status is updated to COMPLETED
- **THEN** the completed timestamp is recorded
- **THEN** the processing duration is calculated

#### Scenario: Status transitions from PROCESSING to FAILED
- **WHEN** a message processing fails
- **THEN** the status is updated to FAILED
- **THEN** the error message is recorded
- **THEN** the message is available for retry

### Retry with Backoff

#### Requirement: Transient failures MUST be retried with exponential backoff
The system SHALL automatically retry messages that fail due to transient errors using exponential backoff.

#### Scenario: First retry with 2x base delay
- **WHEN** a message fails with a transient error on first attempt
- **THEN** the retry delay is calculated as 2^1 * baseDelay
- **THEN** jitter of ±25% is applied to the delay
- **THEN** the message is retried after the calculated delay

#### Scenario: Second retry with 4x base delay
- **WHEN** a message fails with a transient error on second attempt
- **THEN** the retry delay is calculated as 2^2 * baseDelay
- **THEN** jitter of ±25% is applied to the delay
- **THEN** the message is retried after the calculated delay

#### Scenario: Fifth retry with 32x base delay
- **WHEN** a message fails with a transient error on fifth attempt
- **THEN** the retry delay is calculated as 2^5 * baseDelay
- **THEN** the delay is capped at the configured maximum
- **THEN** the message is retried after the capped delay

#### Requirement: Permanent failures MUST move to DLQ immediately
The system SHALL move messages with permanent failures directly to Dead Letter Queue without retry.

#### Scenario: Schema mismatch moves to DLQ
- **WHEN** a message fails with a schema validation error
- **THEN** the failure is classified as PERMANENT
- **THEN** the message is moved to DLQ immediately
- **THEN** no retry is attempted

#### Scenario: Authentication error moves to DLQ
- **WHEN** a message fails with an authentication error
- **THEN** the failure is classified as PERMANENT
- **THEN** the message is moved to DLQ immediately
- **THEN** an alert is sent

#### Scenario: Validation error moves to DLQ
- **WHEN** a message fails with a payload validation error
- **THEN** the failure is classified as PERMANENT
- **THEN** the message is moved to DLQ immediately

#### Requirement: Retry delay MUST include jitter to prevent thundering herd
The system SHALL add random jitter to retry delays to prevent synchronized retries.

#### Scenario: Jitter applied to base delay
- **WHEN** calculating retry delay
- **THEN** a random jitter of ±25% is added
- **THEN** the final delay varies between 75% and 125% of base
- **THEN** retries are distributed over time

#### Scenario: Jitter prevents synchronization
- **WHEN** multiple messages fail simultaneously
- **THEN** each message gets a different jitter value
- **THEN** retries are not synchronized
- **THEN** downstream system load is smoothed

#### Requirement: Maximum retry attempts MUST be configurable
The system SHALL allow configuration of maximum retry attempts per message type.

#### Scenario: Default max attempts applied
- **WHEN** a message type has no configured max attempts
- **THEN** the default max attempts (5) is applied
- **THEN** messages exceeding this limit move to DLQ

#### Scenario: Custom max attempts applied
- **WHEN** a message type has a configured max attempts
- **THEN** the custom max attempts is applied
- **THEN** messages exceeding this limit move to DLQ

#### Scenario: Exceeding max attempts moves to DLQ
- **WHEN** a message reaches the maximum retry attempts
- **THEN** the message is moved to DLQ
- **THEN** the reason "MAX_RETRIES_EXCEEDED" is recorded
- **THEN** an alert is sent

#### Requirement: Retry MUST respect message TTL
The system SHALL not retry messages that have exceeded their time-to-live.

#### Scenario: Expired message moves to DLQ
- **WHEN** a message's TTL has expired
- **THEN** the message is moved to DLQ
- **THEN** the reason "TTL_EXPIRED" is recorded
- **THEN** no retry is attempted regardless of retry count

#### Scenario: Valid message retries normally
- **WHEN** a message's TTL has not expired
- **THEN** the message is retried normally
- **THEN** retry count is checked against max attempts

#### Requirement: Retry count MUST be incremented on each attempt
The system SHALL increment the retry counter on each retry attempt.

#### Scenario: Retry count incremented
- **WHEN** a message is retried
- **THEN** the retry count is incremented by 1
- **THEN** the retry count is persisted
- **THEN** the retry count is checked against max attempts

#### Scenario: Retry count reset on successful processing
- **WHEN** a message is processed successfully after retry
- **THEN** the retry count is not reset (retained for audit)
- **THEN** the message status is set to COMPLETED

#### Requirement: Failure classification MUST distinguish transient from permanent
The system SHALL classify failures as transient or permanent to determine retry strategy.

#### Scenario: Network timeout classified as transient
- **WHEN** a TimeoutException occurs
- **THEN** the failure is classified as TRANSIENT
- **THEN** the message is retried with backoff

#### Scenario: Connection error classified as transient
- **WHEN** a ConnectException occurs
- **THEN** the failure is classified as TRANSIENT
- **THEN** the message is retried with backoff

#### Scenario: HTTP 503 classified as transient
- **WHEN** an HTTP 503 Service Unavailable occurs
- **THEN** the failure is classified as TRANSIENT
- **THEN** the message is retried with backoff

#### Scenario: JSON parse error classified as permanent
- **WHEN** a JsonProcessingException occurs
- **THEN** the failure is classified as PERMANENT
- **THEN** the message moves to DLQ

#### Scenario: Unknown failure treated as transient
- **WHEN** an unclassified exception occurs
- **THEN** the failure is treated as TRANSIENT by default
- **THEN** a warning log is recorded
- **THEN** the message is retried with backoff

### Dead Letter Queue

#### Requirement: DLQ MUST alert on any message arrival (threshold zero)
The system SHALL send an alert immediately when any message is moved to the Dead Letter Queue.

#### Scenario: Alert sent on first DLQ message
- **WHEN** a message is moved to DLQ
- **THEN** a critical alert is sent immediately
- **THEN** the alert contains message details (ID, type, correlation ID)
- **THEN** the alert contains error details (type, message)

#### Scenario: Alert sent on subsequent DLQ messages
- **WHEN** additional messages are moved to DLQ
- **THEN** a critical alert is sent for each message
- **THEN** no threshold tolerance is applied

#### Requirement: DLQ message MUST have complete failure metadata
The system SHALL record complete failure metadata for messages moved to DLQ.

#### Scenario: Failure type recorded
- **WHEN** a message is moved to DLQ
- **THEN** the failure type (TRANSIENT/PERMANENT) is recorded
- **THEN** the error message is recorded
- **THEN** the stack trace is recorded

#### Scenario: Retry count recorded
- **WHEN** a message is moved to DLQ
- **THEN** the retry count is recorded
- **THEN** the failed timestamp is recorded
- **THEN** the original message status is recorded

#### Scenario: Correlation ID preserved
- **WHEN** a message is moved to DLQ
- **THEN** the correlation ID is preserved
- **THEN** the correlation ID is used for tracing

#### Requirement: DLQ message replay MUST reset retry count
The system SHALL reset the retry count when replaying a message from DLQ.

#### Scenario: Replay resets retry count
- **WHEN** a message is replayed from DLQ
- **THEN** the message is moved back to inbox
- **THEN** the retry count is reset to 0
- **THEN** the status is reset to RECEIVED
- **THEN** the replay timestamp is recorded
- **THEN** the replaying user is recorded

#### Scenario: Replay count incremented
- **WHEN** a message is replayed from DLQ
- **THEN** the replay count is incremented
- **THEN** the replay count is tracked in DLQ before removal
- **THEN** the replay history is audited

#### Requirement: DLQ replay MUST require specific permission
The system SHALL require MESSAGE_DLQ_REPLAY permission to replay messages from DLQ.

#### Scenario: User with permission can replay
- **WHEN** a user with MESSAGE_DLQ_REPLAY permission requests replay
- **THEN** the replay is executed
- **THEN** the user is recorded as replayed_by

#### Scenario: User without permission denied
- **WHEN** a user without MESSAGE_DLQ_REPLAY permission requests replay
- **THEN** the request is denied
- **THEN** a 403 Forbidden error is returned
- **THEN** an audit log is recorded

#### Requirement: DLQ messages MUST have configurable TTL
The system SHALL support configurable time-to-live for messages in DLQ.

#### Scenario: Default TTL applied
- **WHEN** a message is moved to DLQ without configured TTL
- **THEN** the default TTL (90 days) is applied
- **THEN** the TTL expiration timestamp is calculated

#### Scenario: Custom TTL applied
- **WHEN** a message type has a configured TTL
- **THEN** the custom TTL is applied
- **THEN** the TTL expiration timestamp is calculated

#### Scenario: Expired messages purged
- **WHEN** the cleanup job runs
- **THEN** messages with expired TTL are removed
- **THEN** the number of purged messages is logged
- **THEN** non-expired messages are retained

#### Requirement: DLQ MUST support message listing and filtering
The system SHALL support listing DLQ messages with optional filtering.

#### Scenario: List all DLQ messages
- **WHEN** a request lists DLQ messages without filters
- **THEN** all DLQ messages are returned
- **THEN** failure metadata is included
- **THEN** results are paginated

#### Scenario: Filter by message type
- **WHEN** a request lists DLQ messages with a message type filter
- **THEN** only messages of that type are returned
- **THEN** the filter is applied efficiently

#### Scenario: Apply result limit
- **WHEN** a request lists DLQ messages with a limit
- **THEN** no more than the limit is returned
- **THEN** the limit is respected

#### Requirement: DLQ MUST audit all operations
The system SHALL audit all DLQ operations for compliance and debugging.

#### Scenario: Move to DLQ audited
- **WHEN** a message is moved to DLQ
- **THEN** the operation is logged
- **THEN** the timestamp is recorded
- **THEN** the message ID and correlation ID are logged

#### Scenario: Replay audited
- **WHEN** a message is replayed from DLQ
- **THEN** the operation is logged
- **THEN** the replaying user is recorded
- **THEN** the timestamp is recorded

#### Scenario: Purge audited
- **WHEN** messages are purged from DLQ
- **THEN** the operation is logged
- **THEN** the number of purged messages is recorded
- **THEN** the timestamp is recorded

#### Requirement: DLQ MUST support message removal
The system SHALL support manual removal of messages from DLQ.

#### Scenario: Remove single message
- **WHEN** a request removes a single DLQ message
- **THEN** the message is removed
- **THEN** the operation is audited
- **THEN** confirmation is returned

#### Scenario: Remove multiple messages
- **WHEN** a request removes multiple DLQ messages
- **THEN** all specified messages are removed
- **THEN** the operation is audited
- **THEN** the count of removed messages is returned

#### Requirement: DLQ MUST preserve original message payload
The system SHALL preserve the complete original message payload when moving to DLQ.

#### Scenario: Payload preserved on DLQ move
- **WHEN** a message is moved to DLQ
- **THEN** the original payload is preserved
- **THEN** the payload is not modified
- **THEN** the payload is available for inspection and replay

#### Scenario: Headers preserved on DLQ move
- **WHEN** a message is moved to DLQ
- **THEN** the original headers are preserved
- **THEN** the headers are available for replay
