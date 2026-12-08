# Spec: Manter-Agente

## Purpose

Business rules for the Agente entity in the ia-core LLM module.

## Requirements

### Requirement: Identificador de Agente Válido (AGT_001)

The system SHALL ensure that the agent identifier is unique and has a valid format.

**Code**: AGT_001
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

#### Scenario: Identificador obrigatório
- **WHEN** a AgenteDTO is created without an identificador
- **THEN** the validation fails with AGT_001 error

#### Scenario: Identificador tamanho válido
- **WHEN** a AgenteDTO has identificador with less than 2 or more than 100 characters
- **THEN** the validation fails with AGT_001 error

#### Scenario: Identificador único
- **WHEN** a AgenteDTO has identificador that already exists in the system
- **THEN** the validation fails with AGT_001 error

---

### Requirement: Título de Agente Válido (AGT_002)

The system SHALL ensure that the agent title is valid.

**Code**: AGT_002
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

#### Scenario: Título obrigatório
- **WHEN** a AgenteDTO is created without a titulo
- **THEN** the validation fails with AGT_002 error

#### Scenario: Título tamanho válido
- **WHEN** a AgenteDTO has titulo with less than 2 or more than 200 characters
- **THEN** the validation fails with AGT_002 error

---

### Requirement: Descrição de Agente Válida (AGT_003)

The system SHALL ensure that the agent description does not exceed the limit.

**Code**: AGT_003
**Severity**: AVISO
**CDU**: CDU002-Manter-Agente

#### Scenario: Descrição tamanho máximo
- **WHEN** a AgenteDTO has descricao with more than 1000 characters
- **THEN** the validation fails with AGT_003 warning

---

### Requirement: Modelo LLM Válido (AGT_004)

The system SHALL ensure that the configured LLM model is valid.

**Code**: AGT_004
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

#### Scenario: Modelo tamanho válido
- **WHEN** a AgenteDTO has modelo with more than 100 characters
- **THEN** the validation fails with AGT_004 error

#### Scenario: Modelo compatível
- **WHEN** a AgenteDTO has modelo not compatible with configured provider
- **THEN** the validation fails with AGT_004 error

---

### Requirement: Temperature Válida (AGT_005)

The system SHALL ensure that the temperature parameter is within the valid range.

**Code**: AGT_005
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

#### Scenario: Temperature intervalo válido
- **WHEN** a AgenteDTO has temperature outside 0.0 to 2.0 range
- **THEN** the validation fails with AGT_005 error

---

### Requirement: MaxTokens Válido (AGT_006)

The system SHALL ensure that the maxTokens parameter is positive.

**Code**: AGT_006
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

#### Scenario: MaxTokens positivo
- **WHEN** a AgenteDTO has maxTokens that is not positive
- **THEN** the validation fails with AGT_006 error

#### Scenario: MaxTokens limite do modelo
- **WHEN** a AgenteDTO has maxTokens exceeding model limit
- **THEN** the validation fails with AGT_006 error

---

### Requirement: Agente possui ferramenta ou skill (AGT_007)
**MODIFIED**: O sistema SHALL garantir que um agente tenha pelo menos uma ferramenta ou habilidade associada, incluindo skills descobertas via ACP.

- **Critérios Atualizados**:
  - Agente deve ter pelo menos uma ferramenta OU habilidade OU skill ACP
  - Skills ACP são descobertas dinamicamente via protocolo ACP na inicialização
  - Validação ocorre no momento do cadastro e na inicialização da sessão ACP
- **Severidade**: ERRO
- **Referência CDU**: CDU002-Manter-Agente

#### Scenario: Agent with only ACP skills
- **WHEN** an agent is registered with no internal tools/skills but has ACP-discovered skills
- **THEN** the validation passes as the agent has capabilities via ACP

#### Scenario: Agent without any capabilities
- **WHEN** an agent is registered with no internal tools, no internal skills, and no ACP skills available
- **THEN** the validation fails with AGT_007 error

### Requirement: Agente em uso não pode ser excluído (AGT_008)
**MODIFIED**: O sistema SHALL impedir a exclusão de agentes que estão ativos em sessões, incluindo sessões ACP.

- **Critérios Atualizados**:
  - Agente não pode ser excluído se possuir sessões de chat ativas (internas)
  - Agente não pode ser excluído se estiver sendo usado por outros processos
  - Agente não pode ser excluído se possuir sessões ACP ativas
- **Severidade**: ERRO
- **Referência CDU**: CDU002-Manter-Agente

#### Scenario: Agent with active ACP sessions
- **WHEN** deletion is requested for an agent with active ACP sessions
- **THEN** the deletion is rejected with AGT_008 error

### Requirement: ACP Agent Registration Metadata (AGT_009)

The system SHALL store ACP-specific metadata when registering agents that are backed by KiloCode ACP sessions.

**Code**: AGT_009
**Severity**: INFO
**CDU**: CDU002-Manter-Agente

#### Scenario: Register ACP-backed agent
- **WHEN** an agent is registered with `acpSessionMode` and `acpModel` configuration
- **THEN** the system stores ACP metadata alongside internal agent data

#### Scenario: Update ACP agent configuration
- **WHEN** an ACP-backed agent's model or mode is updated
- **THEN** the system updates the ACP metadata and propagates to active sessions

---

### Requirement: ACP Skill Discovery for Agents (AGT_010)

The system SHALL discover and cache skills from KiloCode via ACP for registered agents.

**Code**: AGT_010
**Severity**: INFO
**CDU**: CDU002-Manter-Agente

#### Scenario: Discover skills on agent registration
- **WHEN** an ACP-backed agent is registered
- **THEN** the system initializes ACP connection, discovers skills, and associates them with the agent

#### Scenario: Refresh skills periodically
- **WHEN** the skill cache TTL expires
- **THEN** the system re-discovers skills from KiloCode via ACP

### Requirement: ACP agent registration metadata
The system SHALL store ACP-specific metadata when registering agents that are backed by KiloCode ACP sessions.

#### Scenario: Register ACP-backed agent
- **WHEN** an agent is registered with `acpSessionMode` and `acpModel` configuration
- **THEN** the system stores ACP metadata alongside internal agent data

#### Scenario: Update ACP agent configuration
- **WHEN** an ACP-backed agent's model or mode is updated
- **THEN** the system updates the ACP metadata and propagates to active sessions

### Requirement: ACP skill discovery for agents
The system SHALL discover and cache skills from KiloCode via ACP for registered agents.

#### Scenario: Discover skills on agent registration
- **WHEN** an ACP-backed agent is registered
- **THEN** the system initializes ACP connection, discovers skills, and associates them with the agent

#### Scenario: Refresh skills periodically
- **WHEN** the skill cache TTL expires
- **THEN** the system re-discovers skills from KiloCode via ACP
