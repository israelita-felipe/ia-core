# Spec: Orquestrar-Sessao-Agentes

## Overview

Business rules for agent session orchestration in the ia-core LLM module.

## Requirements

### Requirement: Mensagem do Usuário Obrigatória (SES_001)

**Code**: SES_001
**Severity**: ERRO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: Garante que a mensagem do usuário não esteja vazia ou em branco

**Scenario: Mensagem obrigatória**
- WHEN a session orchestration is executed without userMessage
- THEN the validation fails with SES_001 error

**Scenario: Mensagem não vazia**
- WHEN a session orchestration is executed with userMessage containing only whitespace
- THEN the validation fails with SES_001 error

---

### Requirement: SessionId Preservado na Resposta (SES_002)

**Code**: SES_002
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: Garante que o sessionId seja preservado em todas as respostas

**Scenario: SessionId retornado**
- WHEN a session orchestration executes
- THEN the sessionId is returned in the response

**Scenario: Novo sessionId gerado**
- WHEN a new session is created
- THEN a new sessionId is generated and returned

---

### Requirement: Confirmação para Ações Sensíveis (SES_003)

**Code**: SES_003
**Severity**: AVISO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: Ações sensíveis exigem confirmação explícita do usuário

**Scenario: Ação sensível pendente**
- WHEN an action is marked as sensitive
- THEN pendingConfirmation=true and action awaits confirmation

**Scenario: Resposta após confirmação**
- WHEN user confirms the pending action
- THEN the final response is sent

---

### Requirement: Separação de Responsabilidades (SES_004)

**Code**: SES_004
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: Camada de sessão não deve executar regras de negócio de domínio

**Scenario: Orquestração agnóstica ao domínio**
- WHEN session orchestration executes
- THEN it is agnostic to the domain

**Scenario: Orquestração agnóstica à origem do agente**
- WHEN a session orchestrates both internal agents and ACP-backed agents
- THEN the session layer delegates to appropriate execution paths without domain logic

**Scenario: Regras de negócio na camada de serviço**
- WHEN business logic is needed
- THEN it is executed in the service layer

---

### Requirement: Falhas Rastreáveis Sem Exposição de Dados (SES_005)

**Code**: SES_005
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: Falhas são registradas com contexto sem expor dados sensíveis

**Scenario: Erros logados com correlationId**
- WHEN an error occurs during orchestration
- THEN the error is logged with correlationId

**Scenario: Mensagens genéricas ao usuário**
- WHEN an error occurs
- THEN generic messages are returned to the user

**Scenario: Stack traces preservadas internamente**
- WHEN an error occurs
- THEN stack traces are preserved only in internal logs

**Scenario: ACP protocol error handling**
- WHEN an ACP protocol error occurs during orchestration
- THEN the error is mapped to a domain exception, logged with correlationId, and a generic message is returned

---

### Requirement: Hybrid Session Orchestration (SES_006)

**Code**: SES_006
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: The system SHALL orchestrate sessions that can delegate to both internal agents and ACP-backed agents transparently.

**Scenario: Route to internal agent**
- WHEN a session step targets an internal agent
- THEN the system executes the internal agent via existing orchestration logic

**Scenario: Route to ACP agent**
- WHEN a session step targets an ACP-backed agent
- THEN the system sends the prompt via ACP protocol and streams the response

**Scenario: Mixed agent workflow**
- WHEN a workflow requires multiple agents (some internal, some ACP)
- THEN the system sequences or parallelizes execution based on workflow definition

---

### Requirement: ACP Session Context Propagation (SES_007)

**Code**: SES_007
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: The system SHALL propagate session context (history, variables, pending actions) to ACP sessions.

**Scenario: Continue ACP session with context**
- WHEN resuming an ACP session within an orchestration
- THEN the system loads the ACP session with previous context and continues

**Scenario: Share variables between internal and ACP agents**
- WHEN variables are set by an internal agent and needed by an ACP agent
- THEN the system includes variables in the ACP prompt context

---

### Requirement: ACP Session Lifecycle in Orchestration (SES_008)

**Code**: SES_008
**Severity**: INFO
**CDU**: CDU018-Orquestrar-Sessao-Agentes

**Description**: The system SHALL manage ACP session lifecycle (create, load, close) as part of orchestration workflows.

**Scenario: Create ACP session for orchestration**
- WHEN orchestration starts and requires ACP agent
- THEN the system creates a new ACP session with appropriate working directory and model

**Scenario: Close ACP session on orchestration end**
- WHEN orchestration completes or fails
- THEN the system closes associated ACP sessions to release resources