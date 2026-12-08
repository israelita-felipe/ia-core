# Spec Delta

## Purpose

Enables automatic retry of transient failures with exponential backoff to recover from temporary errors.

## ADDED Requirements

### Requirement: Transient failures MUST be retried with exponential backoff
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

### Requirement: Permanent failures MUST move to DLQ immediately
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

### Requirement: Retry delay MUST include jitter to prevent thundering herd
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

### Requirement: Maximum retry attempts MUST be configurable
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

### Requirement: Retry MUST respect message TTL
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

### Requirement: Retry count MUST be incremented on each attempt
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

### Requirement: Failure classification MUST distinguish transient from permanent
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
