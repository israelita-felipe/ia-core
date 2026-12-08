# Spec Delta

## Purpose

Enables management of failed messages with inspection, replay, and automatic alerting.

## ADDED Requirements

### Requirement: DLQ MUST alert on any message arrival (threshold zero)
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

### Requirement: DLQ message MUST have complete failure metadata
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

### Requirement: DLQ message replay MUST reset retry count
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

### Requirement: DLQ replay MUST require specific permission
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

### Requirement: DLQ messages MUST have configurable TTL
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

### Requirement: DLQ MUST support message listing and filtering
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

### Requirement: DLQ MUST audit all operations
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

### Requirement: DLQ MUST support message removal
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

### Requirement: DLQ MUST preserve original message payload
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
