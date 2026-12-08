# Especificação ia-core-llm*

## Visão Geral

The ia-core-llm* modules provide comprehensive LLM (Large Language Model) integration with Spring AI, supporting Ollama, OpenAI, and custom models. The system includes multi-agent orchestration, custom tools, skills, MCP (Model Context Protocol) server, and session auditing. This is the largest module in ia-core with 496 files in the service layer.

## Estrutura do Módulo

```
ia-core-llm-view (Vaadin UI)
    ↓
ia-core-llm-rest (REST endpoints)
    ↓
ia-core-llm-service-model (DTOs)
    ↓
ia-core-llm-service (Business logic - 496 files)
    ↓
ia-core-llm-model (Entities)
```

## Dependências do Módulo

```mermaid
graph TD
    A[ia-core-llm-view] --> B[ia-core-llm-service-model]
    B --> C[ia-core-llm-service]
    C --> D[ia-core-llm-model]
    C --> E[ia-core-service]
    D --> F[ia-core-model]
    A --> G[ia-core-view]
    C --> H[Spring AI]
    C --> I[Ollama]
    C --> J[OpenAI]
```

## Modelo de Entidade

### Entidades Principais

1. **Agente** - AI Agent
   - Agent name and description
   - Agent type (conversational, ontology builder, etc.)
   - Agent configuration
   - Associated skills and tools

2. **ChatSession** - Chat conversation session
   - Session ID
   - User ID
   - Session status (ACTIVE, CLOSED, ARCHIVED)
   - Creation timestamp
   - Message history

3. **Ferramenta** - Custom tools for agents
   - Tool name and description
   - Tool type (FUNCTION, DATABASE, API, etc.)
   - Tool configuration
   - Tool parameters

4. **Prompt** - Prompt templates
   - Prompt content
   - Prompt purpose (SYSTEM, USER, ASSISTANT)
   - Prompt variables
   - Prompt metadata

5. **Skill** - Agent skills
   - Skill name and description
   - Skill type
   - Skill configuration
   - Skill parameters

6. **Template** - Message templates
   - Template content
   - Template parameters
   - Template type

7. **Ontologia** - Ontology for knowledge representation
   - Ontology format (OWL, RDF, etc.)
   - Ontology content
   - Ontology metadata

8. **AgentSession** - Agent execution session
   - Session ID
   - Agent ID
   - Session status
   - Execution context

### Enums

- **ChatSessionStatus** - ACTIVE, CLOSED, ARCHIVED
- **TipoFerramentaEnum** - FUNCTION, DATABASE, API, FILE, WEB
- **FinalidadePromptEnum** - SYSTEM, USER, ASSISTANT
- **SkillTipo** - Various skill types
- **TemplateParameterEnum** - Various parameter types
- **OntologyFormat** - OWL, RDF, TURTLE, etc.

## Arquitetura Diagram

```mermaid
classDiagram
    class Agente {
        +String nome
        +String descricao
        +AgenteTipo tipo
        +Set~Skill~ skills
        +Set~Ferramenta~ ferramentas
    }

    class ChatSession {
        +String sessionId
        +String userId
        +ChatSessionStatus status
        +LocalDateTime createdAt
        +List~ChatMessage~ messages
    }

    class Ferramenta {
        +String nome
        +String descricao
        +TipoFerramentaEnum tipo
        +String configuracao
    }

    class Prompt {
        +String conteudo
        +FinalidadePromptEnum finalidade
        +Map~String,String~ variaveis
    }

    class Skill {
        +String nome
        +String descricao
        +SkillTipo tipo
        +String configuracao
    }

    class Template {
        +String conteudo
        +List~TemplateParameter~ parametros
    }

    class Ontologia {
        +String nome
        +OntologyFormat formato
        +String conteudo
    }

    class AgentSession {
        +String sessionId
        +Agente agente
        +SessionStatus status
        +ContextoConversacao contexto
    }

    Agente "1" --> "*" Skill : possui
    Agente "1" --> "*" Ferramenta : usa
    Agente "1" --> "*" AgentSession : executa
    ChatSession "1" --> "*" ChatMessage : contem
    Agente "1" --> "*" Prompt : usa
```

## Componentes Chave

### Agent Services

**AgentOrchestratorService**
- Multi-agent orchestration
- Agent selection and routing
- Agent collaboration
- Task distribution

**AgenteService**
- CRUD operations for agents
- Agent configuration management
- Agent lifecycle management

**ConversationalAgentService**
- Conversational agent implementation
- Chat session management
- Context management

**AgenteConversacionalOntologiaService**
- Ontology-based conversational agent
- Knowledge graph integration
- Context-aware responses

**AgenteConstrutorOntologiaService**
- Ontology builder agent
- Automatic ontology generation
- Knowledge extraction

**AgentSessionService**
- Agent session management
- Session tracking
- Session auditing

**ContextoConversacaoService**
- Conversation context management
- Context persistence
- Context retrieval

### Chat Services

**ChatService**
- Chat conversation management
- Message handling
- Session management

**ChatOrchestrator**
- Chat orchestration
- Message routing
- Response aggregation

**ChatSessionService**
- Chat session CRUD
- Session lifecycle
- Session history

**ChatApplicationService**
- Chat application logic
- Business rules
- Validation

**ChatContextResolver**
- Context resolution for chats
- Context injection
- Context validation

### Tool Services

**FerramentaDiscoveryService**
- Tool discovery
- Tool registration
- Tool validation

**FerramentaService**
- Tool CRUD operations
- Tool configuration
- Tool execution

### Prompt Services

**PromptService**
- Prompt template management
- Prompt rendering
- Prompt validation

**TemplateService**
- Template management
- Template rendering
- Template variable substitution

### Skill Services

**SkillService**
- Skill CRUD operations
- Skill configuration
- Skill execution

### Ontology Services

**OntologyBuilderService**
- Ontology construction
- Ontology validation
- Ontology export

**ContextOntologyService**
- Context-based ontology
- Knowledge graph
- Semantic search

### MCP Server

**McpServer**
- Model Context Protocol server
- Tool exposure
- Resource management

### Configuration

**LlmConfigurationProvider**
- LLM configuration
- Model selection
- API key management

**SpringAiProperties**
- Spring AI properties
- Ollama configuration
- OpenAI configuration

**LlmModuleProperties**
- Module-specific properties
- Feature flags

## Fluxos

### 1. Chat Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Chat as ChatService
    participant Agent as AgentOrchestratorService
    participant LLM as LLM API (Ollama/OpenAI)
    participant DB as Database

    UI->>Chat: sendMessage(sessionId, userMessage)
    Chat->>Chat: Validate message
    Chat->>DB: Load ChatSession
    Chat->>Chat: Resolve context
    Chat->>Agent: selectAgent(context)
    Agent->>Agent: Load agent configuration
    Agent->>Agent: Load agent skills
    Agent->>Agent: Load agent tools
    Agent->>LLM: sendPrompt(systemPrompt + userMessage)
    LLM-->>Agent: LLM response
    Agent->>Agent: Process response
    Agent->>Agent: Execute tools if needed
    Agent-->>Chat: Processed response
    Chat->>DB: Save ChatMessage
    Chat-->>UI: Response
```

### 2. Agent Orchestration Flow

```mermaid
flowchart TD
    A[Start: Task Received] --> B{Task Type?}
    B -->|Simple| C[Select Single Agent]
    B -->|Complex| D[Select Multiple Agents]
    B -->|Multi-step| E[Orchestrate Agent Chain]

    C --> F[Execute Agent]
    D --> G[Execute Agents in Parallel]
    E --> H[Execute Agents Sequentially]

    F --> I[Collect Results]
    G --> I
    H --> I

    I --> J{Results Valid?}
    J -->|No| K[Retry with Different Agent]
    J -->|Yes| L[Aggregate Results]
    L --> M[Return Final Result]

    K --> F

    style M fill:#ccffcc
```

### 3. Tool Execution Flow

```mermaid
sequenceDiagram
    participant Agent as Agent
    participant Tool as FerramentaService
    participant DB as Database
    participant API as External API

    Agent->>Tool: executeTool(toolId, parameters)
    Tool->>Tool: Validate tool
    Tool->>Tool: Validate parameters
    Tool->>Tool: Load tool configuration
    Tool->>Tool: Execute tool logic

    alt Tool Type: DATABASE
        Tool->>DB: Query database
        DB-->>Tool: Query result
    else Tool Type: API
        Tool->>API: Call external API
        API-->>Tool: API response
    else Tool Type: FUNCTION
        Tool->>Tool: Execute function
        Tool-->>Tool: Function result
    end

    Tool->>Tool: Process result
    Tool-->>Agent: Tool result
    Agent->>Agent: Incorporate result into context
```

### 4. Prompt Rendering Flow

```mermaid
flowchart TD
    A[Start: Render Prompt] --> B[Load Prompt Template]
    B --> C[Extract Variables]
    C --> D[Get Variable Values from Context]
    D --> E{All Variables Provided?}
    E -->|No| F[Throw ValidationException]
    E -->|Yes| G[Substitute Variables]
    G --> H[Apply Formatting]
    H --> I[Validate Rendered Prompt]
    I --> J{Prompt Valid?}
    J -->|No| K[Throw ValidationException]
    J -->|Yes| L[Return Rendered Prompt]

    style F fill:#ffcccc
    style K fill:#ffcccc
    style L fill:#ccffcc
```

### 5. MCP Server Flow

```mermaid
sequenceDiagram
    participant Client as MCP Client
    participant Server as McpServer
    participant Tool as FerramentaService
    participant LLM as LLM API

    Client->>Server: List tools
    Server->>Tool: getAllTools
    Tool-->>Server: Tool list
    Server-->>Client: Tool definitions

    Client->>Server: Call tool(toolId, params)
    Server->>Tool: executeTool(toolId, params)
    Tool-->>Server: Tool result
    Server-->>Client: Tool result

    Client->>Server: Get resource(resourceId)
    Server->>Server: Load resource
    Server-->>Client: Resource data
```

## Preocupações de Segurança

### Critical Vulnerabilities

1. **Prompt Injection Attacks**
   - Location: ChatService, Prompt rendering
   - Issue: User-controlled input in prompts without sanitization
   - Impact: LLM can be manipulated to execute unintended actions
   - Fix: Implement prompt sanitization, input validation, and output filtering

2. **LLM API Key Exposure**
   - Location: LlmConfigurationProvider
   - Issue: API keys in configuration files
   - Impact: Unauthorized LLM usage, cost escalation
   - Fix: Use secret management system, rotate keys regularly

3. **Tool Execution Without Authorization**
   - Location: FerramentaService
   - Issue: Tools can be executed without proper authorization
   - Impact: Unauthorized data access, system manipulation
   - Fix: Implement tool-level authorization, validate permissions

### High Vulnerabilities

4. **No Rate Limiting on LLM Calls**
   - Location: ChatService, AgentOrchestratorService
   - Issue: No limit on LLM API calls
   - Impact: Cost escalation, API quota exhaustion, DoS
   - Fix: Implement rate limiting with Resilience4j

5. **No Content Filtering on LLM Responses**
   - Location: ChatService
   - Issue: No filtering of LLM responses
   - Impact: Malicious content, inappropriate responses
   - Fix: Implement content filtering, response validation

6. **No Session Timeout**
   - Location: ChatSessionService
   - Issue: Sessions never expire
   - Impact: Memory exhaustion, unauthorized access to old sessions
   - Fix: Implement session timeout, automatic cleanup

7. **No Prompt Template Validation**
   - Location: PromptService
   - Issue: No validation of prompt templates
   - Impact: Malicious templates, injection attacks
   - Fix: Implement template validation, whitelist approved templates

8. **No Tool Parameter Validation**
   - Location: FerramentaService
   - Issue: Tool parameters not validated
   - Impact: SQL injection, command injection, unauthorized access
   - Fix: Implement parameter validation, type checking

### Medium Vulnerabilities

9. **No LLM Response Size Limits**
   - Location: ChatService
   - Issue: No limit on response size
   - Impact: Memory exhaustion, cost escalation
   - Fix: Implement response size limits

10. **No Conversation History Limits**
    - Location: ChatSession
    - Issue: Unlimited conversation history
    - Impact: Memory exhaustion, cost escalation
    - Fix: Implement history truncation, sliding window

11. **No Agent Execution Timeout**
    - Location: AgentOrchestratorService
    - Issue: No timeout on agent execution
    - Impact: Hanging agents, resource exhaustion
    - Fix: Implement execution timeout

12. **No MCP Server Authentication**
    - Location: McpServer
    - Issue: No authentication on MCP server
    - Impact: Unauthorized tool access
    - Fix: Implement MCP authentication

13. **No Skill Validation**
    - Location: SkillService
    - Issue: Skills not validated before use
    - Impact: Malicious skills, system manipulation
    - Fix: Implement skill validation, sandboxing

### Low Vulnerabilities

14. **No Audit Logging for LLM Calls**
    - Location: All LLM services
    - Issue: No audit trail of LLM interactions
    - Impact: Difficult to track usage, detect abuse
    - Fix: Implement comprehensive audit logging

15. **No Cost Tracking**
    - Location: LLM services
    - Issue: No tracking of LLM API costs
    - Impact: Unexpected costs, budget overruns
    - Fix: Implement cost tracking, budget alerts

16. **No Model Versioning**
    - Location: LlmConfigurationProvider
    - Issue: No versioning of LLM models
    - Impact: Inconsistent responses, difficult debugging
    - Fix: Implement model versioning, rollback capability

## Lista de Verificação para Caça a Bugs

### Chat Services

- [ ] Verificar user input is sanitized before LLM (CRÍTICA)
- [ ] Verificar prompt injection is prevented (CRÍTICA)
- [ ] Verificar rate limiting is implemented (ALTA)
- [ ] Verificar content filtering is implemented (ALTA)
- [ ] Verificar session timeout is enforced (MÉDIA)
- [ ] Verificar conversation history is limited (MÉDIA)
- [ ] Verificar response size is limited (MÉDIA)
- [ ] Verificar audit logging is implemented (BAIXA)
- [ ] Verificar cost tracking is implemented (BAIXA)

### Agent Services

- [ ] Verificar agent selection is secure
- [ ] Verificar agent execution is authorized
- [ ] Verificar agent execution timeout is enforced (MÉDIA)
- [ ] Verificar agent collaboration is secure
- [ ] Verificar agent configuration is validated
- [ ] Verificar agent skills are validated (MÉDIA)
- [ ] Verificar agent tools are validated (ALTA)

### Tool Services

- [ ] Verificar tool execution is authorized (CRÍTICA)
- [ ] Verificar tool parameters are validated (ALTA)
- [ ] Verificar tool configuration is secured
- [ ] Verificar tool results are sanitized
- [ ] Verificar tool access is logged

### Prompt Services

- [ ] Verificar prompt templates are validated (ALTA)
- [ ] Verificar prompt variables are validated
- [ ] Verificar prompt rendering is safe
- [ ] Verificar prompt access is authorized
- [ ] Verificar prompt injection is prevented (CRÍTICA)

### MCP Server

- [ ] Verificar MCP server is authenticated (MÉDIA)
- [ ] Verificar MCP tools are authorized
- [ ] Verificar MCP resources are secured
- [ ] Verificar MCP requests are validated
- [ ] Verificar MCP responses are sanitized

### Configuration

- [ ] Verificar LLM API keys are secured (CRÍTICA)
- [ ] Verificar API keys are rotated regularly
- [ ] Verificar configuration is validated
- [ ] Verificar sensitive config is not logged
- [ ] Verificar model versioning is implemented (BAIXA)

### General

- [ ] Verificar all services use Service Validator Pattern
- [ ] Verificar all services use Business Rule Chain Pattern
- [ ] Verificar retry logic uses Resilience4j correctly
- [ ] Verificar failed operations are logged
- [ ] Verificar sensitive data is not logged
- [ ] Verificar operations are transactional
- [ ] Verificar concurrent operations are handled correctly

## Especificações de Componentes

### AgentOrchestratorService

**Responsibilities:**
- Multi-agent orchestration
- Agent selection and routing
- Agent collaboration
- Task distribution

**Key Methods:**
- `orchestrate(TaskDTO)` - Orchestrate task across agents
- `selectAgent(Context)` - Select appropriate agent
- `executeAgent(Agent, Task)` - Execute single agent
- `collaborateAgents(List~Agent~, Task)` - Collaborate multiple agents

**Security Concerns:**
- **ALTA:** No agent execution authorization
- **MÉDIA:** No agent execution timeout
- **MÉDIA:** No agent skill validation

### ChatService

**Responsibilities:**
- Chat conversation management
- Message handling
- Session management

**Key Methods:**
- `sendMessage(ChatRequestDTO)` - Send message
- `createSession(UserDTO)` - Create chat session
- `getSession(String sessionId)` - Get session
- `closeSession(String sessionId)` - Close session

**Security Concerns:**
- **CRÍTICA:** Prompt injection risk
- **ALTA:** No rate limiting
- **ALTA:** No content filtering
- **MÉDIA:** No session timeout
- **MÉDIA:** No history limits

### FerramentaService

**Responsibilities:**
- Tool CRUD operations
- Tool configuration
- Tool execution

**Key Methods:**
- `save(FerramentaDTO)` - Save tool
- `execute(String toolId, Map params)` - Execute tool
- `findById(Long)` - Find tool by ID
- `findAll(SearchRequestDTO)` - Search tools

**Security Concerns:**
- **CRÍTICA:** No tool execution authorization
- **ALTA:** No parameter validation
- **MÉDIA:** No tool validation

### PromptService

**Responsibilities:**
- Prompt template management
- Prompt rendering
- Prompt validation

**Key Methods:**
- `save(PromptDTO)` - Save prompt
- `render(Long promptId, Map variables)` - Render prompt
- `validate(String content)` - Validate prompt
- `findById(Long)` - Find prompt by ID

**Security Concerns:**
- **CRÍTICA:** Prompt injection risk
- **ALTA:** No template validation
- **MÉDIA:** No variable validation

### SkillService

**Responsibilities:**
- Skill CRUD operations
- Skill configuration
- Skill execution

**Key Methods:**
- `save(SkillDTO)` - Save skill
- `execute(String skillId, Map params)` - Execute skill
- `findById(Long)` - Find skill by ID
- `findAll(SearchRequestDTO)` - Search skills

**Security Concerns:**
- **MÉDIA:** No skill validation
- **MÉDIA:** No skill sandboxing
- **BAIXA:** No skill audit logging

### McpServer

**Responsibilities:**
- MCP protocol implementation
- Tool exposure
- Resource management

**Key Methods:**
- `listTools()` - List available tools
- `callTool(String toolId, Map params)` - Call tool
- `getResource(String resourceId)` - Get resource

**Security Concerns:**
- **MÉDIA:** No MCP authentication
- **ALTA:** No tool authorization
- **MÉDIA:** No request validation

### LlmConfigurationProvider

**Responsibilities:**
- LLM configuration
- Model selection
- API key management

**Key Configuration:**
- Ollama base URL
- OpenAI API key
- Model selection
- Temperature, max tokens, etc.

**Security Concerns:**
- **CRÍTICA:** API key exposure
- **BAIXA:** No model versioning
- **BAIXA:** No cost tracking

## Pontos de Integração

### External Systems

1. **Ollama**
   - Local LLM inference
   - Configuration via Spring AI
   - HTTP API communication

2. **OpenAI**
   - Cloud LLM inference
   - Configuration via Spring AI
   - API key authentication

3. **Custom LLM APIs**
   - Extensible to other providers
   - Spring AI integration
   - Custom adapters

### Internal Systems

1. **ia-core-security**
   - User authentication
   - Authorization checks
   - Session management

2. **ia-core-communication**
   - Email notifications
   - SMS alerts
   - Webhook notifications

## Estratégia de Testes

### Unit Tests
- Test agent logic without LLM calls
- Mock LLM API responses
- Test tool execution logic
- Test prompt rendering

### Integration Tests
- Test with real Ollama (local)
- Test with OpenAI sandbox
- Test MCP server
- Test agent orchestration

### E2E Tests
- Test complete chat flow
- Test multi-agent collaboration
- Test tool execution
- Test MCP integration

## Considerações de Performance

### LLM Call Optimization
- Cache frequent prompts
- Batch LLM calls when possible
- Use streaming responses
- Implement request queuing

### Session Management
- Limit session history size
- Implement session cleanup
- Use efficient serialization
- Cache session context

### Agent Orchestration
- Parallel agent execution when possible
- Implement agent pooling
- Cache agent configurations
- Optimize agent selection

## Monitoramento

### Metrics to Track
- LLM API calls per model
- LLM response times
- Agent execution times
- Tool execution counts
- Session counts
- Error rates
- Cost per model

### Alerts
- High error rate
- Slow response times
- High cost
- API quota exceeded
- Unusual agent behavior

## Gerenciamento de Custos

### Cost Tracking
- Track tokens per model
- Track cost per session
- Track cost per user
- Implement budget limits

### Cost Optimization
- Use cheaper models when appropriate
- Implement caching
- Limit response size
- Implement rate limiting

## Melhorias Futuras

### Planned Features
- RAG (Retrieval-Augmented Generation)
- Vector database integration
- Multi-modal support (images, audio)
- Agent training and fine-tuning
- Advanced prompt engineering
- Knowledge graph integration
