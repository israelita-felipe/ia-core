# Spec Delta

## Purpose

Enables safe message consumption with persistence before processing and duplicate detection.

## ADDED Requirements

### Requirement: Message MUST be persisted before processing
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

### Requirement: Inbox MUST detect duplicate messages by correlation ID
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

### Requirement: Message handler MUST be idempotent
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

### Requirement: Processing timeout MUST be configurable per message type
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

### Requirement: Message processing failures MUST be isolated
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

### Requirement: Inbox MUST support priority-based processing
The system SHALL process messages with higher priority before lower priority messages.

#### Scenario: Higher priority messages processed first
- **WHEN** multiple messages are pending with different priorities
- **THEN** messages with higher priority are processed first
- **THEN** FIFO order is maintained within the same priority

#### Scenario: Same priority processed in FIFO order
- **WHEN** multiple messages have the same priority
- **THEN** messages are processed in FIFO order
- **THEN** received timestamp determines order

### Requirement: Message status MUST track processing lifecycle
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
