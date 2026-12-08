# ia-core/ia-core/llm/acp-integration Specification

## Purpose
Provides bidirectional integration with KiloCode via Agent Context Protocol (ACP), enabling the ia-core-llm system to discover and invoke KiloCode skills, manage agent sessions, and stream responses through a standardized protocol.

## Requirements

### Requirement: ACP client connection management
The system SHALL establish and maintain an ACP connection to a KiloCode server process via ndjson over stdio, with an internal HTTP backend for skill execution.

#### Scenario: Successful connection initialization
- **WHEN** the ACP client starts with valid KiloCode CLI path and working directory
- **THEN** the system spawns the KiloCode ACP server process and establishes ndjson communication channel

#### Scenario: Connection failure handling
- **WHEN** the KiloCode CLI is not found or fails to start
- **THEN** the system logs the error and makes ACP capabilities unavailable without crashing the application

### Requirement: Agent session lifecycle via ACP
The system SHALL create, load, list, and close agent sessions through the ACP protocol.

#### Scenario: Create new session
- **WHEN** a new agent session is requested with working directory and optional model configuration
- **THEN** the system sends `newSession` request via ACP and returns session ID and metadata

#### Scenario: Load existing session
- **WHEN** a session ID is provided to resume a previous conversation
- **THEN** the system sends `loadSession` request via ACP and restores session context

#### Scenario: List sessions
- **WHEN** sessions are listed for a working directory
- **THEN** the system sends `listSessions` request via ACP and returns session summaries

### Requirement: Skill discovery and invocation via ACP
The system SHALL discover available KiloCode skills/tools and invoke them through the ACP protocol.

#### Scenario: List available skills
- **WHEN** skill discovery is requested
- **THEN** the system retrieves skill manifests from KiloCode via ACP initialization and caches them

#### Scenario: Invoke skill/tool
- **WHEN** a skill is invoked with input parameters
- **THEN** the system sends tool invocation via ACP prompt and streams tool call updates and results

### Requirement: Streaming response handling
The system SHALL handle streaming responses from KiloCode including text chunks, tool calls, and reasoning.

#### Scenario: Text streaming
- **WHEN** KiloCode streams agent message chunks
- **THEN** the system delivers chunks to consumers in real-time via callback or reactive stream

#### Scenario: Tool call streaming
- **WHEN** KiloCode executes tools with pending/running/completed/failed states
- **THEN** the system emits tool call lifecycle events for observability

#### Scenario: Reasoning streaming
- **WHEN** KiloCode streams agent thoughts/reasoning
- **THEN** the system makes reasoning available for debugging and audit trails

### Requirement: ACP configuration management
The system SHALL configure ACP connection parameters via Spring Boot configuration.

#### Scenario: Configure KiloCode CLI path
- **WHEN** `ia.llm.acp.kilocode.cli-path` is set in application.yml
- **THEN** the system uses the specified path to launch the ACP server

#### Scenario: Configure working directory
- **WHEN** `ia.llm.acp.working-directory` is set
- **THEN** the system uses the specified directory as the ACP session working directory

#### Scenario: Configure model selection
- **WHEN** `ia.llm.acp.default-model` is set
- **THEN** the system passes the model configuration to new ACP sessions

### Requirement: Error mapping and resilience
The system SHALL map ACP protocol errors to domain exceptions and apply resilience patterns.

#### Scenario: Authentication error
- **WHEN** ACP returns authentication required error
- **THEN** the system throws a mapped authentication exception for proper handling

#### Scenario: Session not found
- **WHEN** ACP returns session not found for load/resume
- **THEN** the system throws a session not found exception with the session ID

#### Scenario: Tool execution failure
- **WHEN** a tool invocation fails in KiloCode
- **THEN** the system captures the error details and throws a tool execution exception
