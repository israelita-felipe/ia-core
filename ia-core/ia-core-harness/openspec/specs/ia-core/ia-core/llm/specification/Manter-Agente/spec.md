# Spec: Manter-Agente

## Overview

Business rules for the Agente entity in the ia-core LLM module.

## Requirements

### Requirement: Identificador de Agente Válido (AGT_001)

**Code**: AGT_001
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que o identificador do agente seja único e tenha formato válido

**Scenario: Identificador obrigatório**
- WHEN a AgenteDTO is created without an identificador
- THEN the validation fails with AGT_001 error

**Scenario: Identificador tamanho válido**
- WHEN a AgenteDTO has identificador with less than 2 or more than 100 characters
- THEN the validation fails with AGT_001 error

**Scenario: Identificador único**
- WHEN a AgenteDTO has identificador that already exists in the system
- THEN the validation fails with AGT_001 error

---

### Requirement: Título de Agente Válido (AGT_002)

**Code**: AGT_002
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que o título do agente seja válido

**Scenario: Título obrigatório**
- WHEN a AgenteDTO is created without a titulo
- THEN the validation fails with AGT_002 error

**Scenario: Título tamanho válido**
- WHEN a AgenteDTO has titulo with less than 2 or more than 200 characters
- THEN the validation fails with AGT_002 error

---

### Requirement: Descrição de Agente Válida (AGT_003)

**Code**: AGT_003
**Severity**: AVISO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que a descrição do agente não exceda o limite

**Scenario: Descrição tamanho máximo**
- WHEN a AgenteDTO has descricao with more than 1000 characters
- THEN the validation fails with AGT_003 warning

---

### Requirement: Modelo LLM Válido (AGT_004)

**Code**: AGT_004
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que o modelo LLM configurado seja válido

**Scenario: Modelo tamanho válido**
- WHEN a AgenteDTO has modelo with more than 100 characters
- THEN the validation fails with AGT_004 error

**Scenario: Modelo compatível**
- WHEN a AgenteDTO has modelo not compatible with configured provider
- THEN the validation fails with AGT_004 error

---

### Requirement: Temperature Válida (AGT_005)

**Code**: AGT_005
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que o parâmetro temperature esteja no intervalo válido

**Scenario: Temperature intervalo válido**
- WHEN a AgenteDTO has temperature outside 0.0 to 2.0 range
- THEN the validation fails with AGT_005 error

---

### Requirement: MaxTokens Válido (AGT_006)

**Code**: AGT_006
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que o parâmetro maxTokens seja positivo

**Scenario: MaxTokens positivo**
- WHEN a AgenteDTO has maxTokens that is not positive
- THEN the validation fails with AGT_006 error

**Scenario: MaxTokens limite do modelo**
- WHEN a AgenteDTO has maxTokens exceeding model limit
- THEN the validation fails with AGT_006 error

---

### Requirement: Agente Possui Ferramenta ou Skill (AGT_007)

**Code**: AGT_007
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Garante que um agente tenha pelo menos uma ferramenta ou habilidade associada

**Scenario: Agente com ferramentas ou skills**
- WHEN an agent has at least one tool OR skill
- THEN the validation passes

**Scenario: Agente com skills ACP**
- WHEN an agent has no internal tools/skills but has ACP-discovered skills
- THEN the validation passes as the agent has capabilities via ACP

**Scenario: Agente sem capacidades**
- WHEN an agent is registered with no internal tools, no internal skills, and no ACP skills available
- THEN the validation fails with AGT_007 error

---

### Requirement: Agente em Uso Não Pode Ser Excluído (AGT_008)

**Code**: AGT_008
**Severity**: ERRO
**CDU**: CDU002-Manter-Agente

**Description**: Impede a exclusão de agentes que estão ativos em sessões

**Scenario: Agente com sessões de chat ativas**
- WHEN deletion is requested for an agent with active chat sessions
- THEN the deletion is rejected with AGT_008 error

**Scenario: Agente em uso por outros processos**
- WHEN deletion is requested for an agent being used by other processes
- THEN the deletion is rejected with AGT_008 error

**Scenario: Agente com sessões ACP ativas**
- WHEN deletion is requested for an agent with active ACP sessions
- THEN the deletion is rejected with AGT_008 error

---

### Requirement: ACP Agent Registration Metadata (AGT_009)

**Code**: AGT_009
**Severity**: INFO
**CDU**: CDU002-Manter-Agente

**Description**: The system SHALL store ACP-specific metadata when registering agents that are backed by KiloCode ACP sessions.

**Scenario: Register ACP-backed agent**
- WHEN an agent is registered with `acpSessionMode` and `acpModel` configuration
- THEN the system stores ACP metadata alongside internal agent data

**Scenario: Update ACP agent configuration**
- WHEN an ACP-backed agent's model or mode is updated
- THEN the system updates the ACP metadata and propagates to active sessions

---

### Requirement: ACP Skill Discovery for Agents (AGT_010)

**Code**: AGT_010
**Severity**: INFO
**CDU**: CDU002-Manter-Agente

**Description**: The system SHALL discover and cache skills from KiloCode via ACP for registered agents.

**Scenario: Discover skills on agent registration**
- WHEN an ACP-backed agent is registered
- THEN the system initializes ACP connection, discovers skills, and associates them with the agent

**Scenario: Refresh skills periodically**
- WHEN the skill cache TTL expires
- THEN the system re-discovers skills from KiloCode via ACP