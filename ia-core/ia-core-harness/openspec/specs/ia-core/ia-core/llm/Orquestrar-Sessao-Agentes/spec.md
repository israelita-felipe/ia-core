# Spec: Orquestrar-Sessao-Agentes

## Purpose

Business rules for agent session orchestration in the ia-core LLM module.

## Requirements

### Requirement: Mensagem do Usuário Obrigatória (SES_001)

The system SHALL ensure that the user message is not empty or blank.

**Code**: SES_001
**Severity**: ERRO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Mensagem obrigatória
- **WHEN** a session orchestration is executed without userMessage
- **THEN** the validation fails with SES_001 error

#### Scenario: Mensagem não vazia
- **WHEN** a session orchestration is executed with userMessage containing only whitespace
- **THEN** the validation fails with SES_001 error

---

### Requirement: SessionId Preservado na Resposta (SES_002)

The system SHALL preserve the sessionId in all responses.

**Code**: SES_002
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: SessionId retornado
- **WHEN** a session orchestration executes
- **THEN** the sessionId is returned in the response

#### Scenario: Novo sessionId gerado
- **WHEN** a new session is created
- **THEN** a new sessionId is generated and returned

---

### Requirement: Confirmação para Ações Sensíveis (SES_003)

The system SHALL require explicit user confirmation for sensitive actions.

**Code**: SES_003
**Severity**: AVISO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Ação sensível pendente
- **WHEN** an action is marked as sensitive
- **THEN** pendingConfirmation=true and action awaits confirmation

#### Scenario: Resposta após confirmação
- **WHEN** user confirms the pending action
- **THEN** the final response is sent

---

### Requirement: Separação de Responsabilidades (SES_004)
**MODIFIED**: O sistema SHALL manter a camada de sessão agnóstica ao domínio e à origem do agente (interno vs ACP), não executando regras de negócio de domínio.

- **Critérios Atualizados**:
  - Orquestração de sessão é agnóstica ao domínio
  - Orquestração de sessão é agnóstica à origem do agente (interno vs ACP)
  - Regras de negócio são executadas nas camadas de serviço
  - Fallback lida com falhas de serviço (internas ou ACP)
- **Severidade**: INFO
- **Referência CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Hybrid orchestration with internal and ACP agents
- **WHEN** a session orchestrates both internal agents and ACP-backed agents
- **THEN** the session layer delegates to appropriate execution paths without domain logic

### Requirement: Falhas Rastreáveis Sem Exposição de Dados (SES_005)
**MODIFIED**: O sistema SHALL registrar falhas com contexto sem expor dados sensíveis, incluindo erros do protocolo ACP.

- **Critérios Atualizados**:
  - Erros são logados com correlationId
  - Erros ACP (session not found, auth required, tool execution failed) são mapeados e logados
  - Mensagens retornadas ao usuário são genéricas
  - Stack traces são preservadas apenas nos logs internos
- **Severidade**: INFO
- **Referência CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: ACP protocol error handling
- **WHEN** an ACP protocol error occurs during orchestration
- **THEN** the error is mapped to a domain exception, logged with correlationId, and a generic message is returned

### Requirement: Hybrid session orchestration (SES_006)

The system SHALL orchestrate sessions that can delegate to both internal agents and ACP-backed agents transparently.

**Code**: SES_006
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Route to internal agent
- **WHEN** a session step targets an internal agent
- **THEN** the system executes the internal agent via existing orchestration logic

#### Scenario: Route to ACP agent
- **WHEN** a session step targets an ACP-backed agent
- **THEN** the system sends the prompt via ACP protocol and streams the response

#### Scenario: Mixed agent workflow
- **WHEN** a workflow requires multiple agents (some internal, some ACP)
- **THEN** the system sequences or parallelizes execution based on workflow definition

---

### Requirement: ACP session context propagation (SES_007)

The system SHALL propagate session context (history, variables, pending actions) to ACP sessions.

**Code**: SES_007
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Continue ACP session with context
- **WHEN** resuming an ACP session within an orchestration
- **THEN** the system loads the ACP session with previous context and continues

#### Scenario: Share variables between internal and ACP agents
- **WHEN** variables are set by an internal agent and needed by an ACP agent
- **THEN** the system includes variables in the ACP prompt context

---

### Requirement: ACP session lifecycle in orchestration (SES_008)

The system SHALL manage ACP session lifecycle (create, load, close) as part of orchestration workflows.

**Code**: SES_008
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

#### Scenario: Create ACP session for orchestration
- **WHEN** orchestration starts and requires ACP agent
- **THEN** the system creates a new ACP session with appropriate working directory and model

#### Scenario: Close ACP session on orchestration end
- **WHEN** orchestration completes or fails
- **THEN** the system closes associated ACP sessions to release resources

### Requirement: Hybrid session orchestration
The system SHALL orchestrate sessions that can delegate to both internal agents and ACP-backed agents transparently.

#### Scenario: Route to internal agent
- **WHEN** a session step targets an internal agent
- **THEN** the system executes the internal agent via existing orchestration logic

#### Scenario: Route to ACP agent
- **WHEN** a session step targets an ACP-backed agent
- **THEN** the system sends the prompt via ACP protocol and streams the response

#### Scenario: Mixed agent workflow
- **WHEN** a workflow requires multiple agents (some internal, some ACP)
- **THEN** the system sequences or parallelizes execution based on workflow definition

### Requirement: ACP session context propagation
The system SHALL propagate session context (history, variables, pending actions) to ACP sessions.

#### Scenario: Continue ACP session with context
- **WHEN** resuming an ACP session within an orchestration
- **THEN** the system loads the ACP session with previous context and continues

#### Scenario: Share variables between internal and ACP agents
- **WHEN** variables are set by an internal agent and needed by an ACP agent
- **THEN** the system includes variables in the ACP prompt context

### Requirement: ACP session lifecycle in orchestration
The system SHALL manage ACP session lifecycle (create, load, close) as part of orchestration workflows.

#### Scenario: Create ACP session for orchestration
- **WHEN** orchestration starts and requires ACP agent
- **THEN** the system creates a new ACP session with appropriate working directory and model

#### Scenario: Close ACP session on orchestration end
- **WHEN** orchestration completes or fails
- **THEN** the system closes associated ACP sessions to release resources
