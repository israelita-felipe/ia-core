# Design: ia-core Business Intelligence Module

## 1. Contexto

Este documento detalha o design arquitetural para a implementação do módulo `ia-core-bi-*` (Business Intelligence) como módulos reutilizáveis do framework `ia-core`. A especificação completa está em `spec.md` e a proposta em `proposal.md`.

**Objetivo**: Separar capacidades de BI do aplicação `Biblia` para `ia-core`, permitindo reuso multi-aplicação.

---

## 2. Decisões de Arquitetura

### D-01: Estrutura de 4 Módulos Maven Independentes

**Decisão**: Criar 4 módulos Maven sob `ia-core`:
- `ia-core-bi-model` - Entidades, enums, VOs, interfaces base
- `ia-core-bi-service` - Implementações de serviços, regras de negócio
- `ia-core-bi-rest` - Endpoints REST, OpenAPI, DTOs
- `ia-core-bi-view` - Views Vaadin (MVVM)

**Rationale**: Separação de responsabilidades (Clean Architecture), deploy independente, versionamento independente.

**Consequência**: `Biblia` declara dependência nos 4 módulos via `pom.xml`.

---

### D-02: Pacotes Base

**Decisão**: Pacotes raiz por módulo:
```
com.ia.core.bi.model      // ia-core-bi-model
com.ia.core.bi.service    // ia-core-bi-service
com.ia.core.bi.rest       // ia-core-bi-rest
com.ia.core.bi.view       // ia-core-bi-view
```

**Rationale**: Isolamento claro, evita conflitos com `com.ia.biblia.*`.

**Consequência**: Migração de `com.ia.biblia.model.bussinessintelligence` → `com.ia.core.bi.model`.

---

### D-03: BaseBIEntity com TSID e Auditoria

**Decisão**: `BaseBIEntity` estende `BaseEntity` (ia-core) com:
- `@Id` TSID (ADR-015)
- `@Version` Long (optimistic locking, ADR-026)
- Campos audit: `createdAt`, `createdBy`, `updatedAt`, `updatedBy`
- `@SuperBuilder` (ADR-020)

**Rationale**: Consistência com ia-core, rastreabilidade, ordenação temporal.

---

### D-04: Enums como Constantes de Domínio

**Decisão**: 23 enums no package `com.ia.core.bi.model.enums`, cada um com:
- Javadoc completo (ADR-014)
- Valores em UPPER_SNAKE_CASE
- Método `getDescription()` usando Translator (ADR-003)

**Rationale**: Type-safety, i18n ready, documentação viva.

---

### D-05: Value Objects Imutáveis

**Decisão**: 4 VOs como `record` Java 21:
- `BusinessLogicHierarchy`
- `CacheVerification`
- `AgentConfiguration`
- `ProcessingCost`

**Rationale**: Imutabilidade, value semantics, pattern matching.

---

### D-06: Interfaces Base por Capability

**Decisão**: 8 interfaces em `com.ia.core.bi.model.service`:
```java
BiPipelineService
BiPatternDiscoveryService
BiAnalyticalService
BiConversationalService
BiMultiAgentService
BiSyntheticDataService
BiEvaluationService
BiSecurityService
```

**Rationale**: Programação por contrato, substituição Liskov, testabilidade.

---

### D-07: Business Rule Chain (ADR-018)

**Decisão**: Todas as validações de negócio via `BusinessRuleChain`:
- Regras com códigos únicos `BI_XXX`
- Execução sequencial com stop condicional
- Acúmulo de erros
- Integração com Service Validator (ADR-019)

---

### D-08: Service Validator Dinâmico (ADR-019)

**Decisão**: `BiServiceValidator` para validações contextuais:
- Registro dinâmico de validadores
- Try-with-resources para validações temporárias
- Integração Jakarta Validation

---

### D-09: MapStruct para DTOs (ADR-001)

**Decisão**: Mappers MapStruct em `com.ia.core.bi.service.mapper`:
- `BiEntityMapper` base
- Mappers específicos por capability
- Configuração `componentModel = "spring"`

---

### D-10: Specification para Filtros (ADR-002)

**Decisão**: `BiSpecification` builders para queries dinâmicas:
- `BiPipelineSpecification`
- `BiPatternSpecification`
- etc.

---

### D-11: Translator para i18n (ADR-003)

**Decisão**: Chaves de tradução prefixadas `bi.`:
- `bi.enums.evolutionStage.exploratory`
- `bi.validation.cacheVerification.embeddingSimilarity`
- `bi.labels.dashboard.kpi`

---

### D-12: CAMPOS Constants em DTOs (ADR-040)

**Decisão**: Classe estática aninhada `CAMPOS` em todos DTOs:
```java
public static class CAMPOS {
    public static final String FIELD_NAME = "fieldName";
}
```

---

### D-13: OpenAPI Versioning via URL (ADR-024)

**Decisão**: Path versioning: `/api/v1/bi/*`
- `springdoc.api-docs.path=/api/v1/bi/api-docs`
- `springdoc.swagger-ui.path=/api/v1/bi/swagger-ui`

---

### D-14: Domain Events (ADR-005)

**Decisão**: Eventos para auditoria e integração:
- `BiPipelineCompletedEvent`
- `BiPatternDiscoveredEvent`
- `BiAgentExecutionCompletedEvent`
- `BiSecurityViolationEvent`

---

### D-15: Flyway Multi-Module

**Decisão**: Migrations com prefixo `VBI__`:
- `VBI__001__create_bi_pipeline_tables.sql`
- `VBI__002__create_bi_pattern_tables.sql`
- Configuração via `FlywayMultiModuleConfiguration`

---

### D-16: LLM Integration via ia-core-llm-service

**Decisão**: Não implementar provedores LLM. Usar `ia-core-llm-service`:
- `CustomAgenteServiceConfig` para agentes
- `LlmService` para chamadas diretas
- Suporte Ollama + OpenAI

---

### D-17: MCP Chart Integration

**Decisão**: Cliente MCP para `Antvis/mcp-server-chart`:
- Tipos: bar, line, pie, scatter, funnel, treemap, sankey
- `BiChartMcpClient` com retry/resilience (Resilience4j)

---

### D-18: Resilience4j para Chamadas Externas (ADR-025)

**Decisão**: AOP `@Resilience4j` em:
- LLM calls
- MCP calls
- Database bulk operations
- Config: circuitBreaker, retry, timeout, bulkhead

---

### D-19: Security 4-Layer Implementation

**Decisão**: Services dedicados por camada:
1. `BiInputValidationService` - sanitização, injection prevention
2. `BiQueryGuardService` - DML/DDL blocking, read-only, ACL
3. `BiMultiTenantIsolationService` - service accounts, tenant separation
4. `BiOutputValidationService` - PII filtering, error sanitization

---

### D-20: Multi-Agent via LangGraph

**Decisão**: Orquestração com LangGraph (stateful, checkpointing):
- 5 agents sequenciais com shared state
- `BiAgentState` para contexto compartilhado
- Checkpointer para recuperação

---

## 3. Modelo de Dados

### 3.1 Entidades Principais (ia-core-bi-model)

| Entidade | Descrição | Tabela |
|----------|-----------|--------|
| `BiPipeline` | Pipeline de dados configurável | `bi_pipeline` |
| `BiPipelineExecution` | Execução de pipeline | `bi_pipeline_execution` |
| `BiPattern` | Padrão descoberto | `bi_pattern` |
| `BiModel` | Modelo analítico treinado | `bi_model` |
| `BiConversation` | Sessão conversacional | `bi_conversation` |
| `BiAgentExecution` | Execução de agente | `bi_agent_execution` |
| `BiSyntheticDataset` | Dataset sintético gerado | `bi_synthetic_dataset` |
| `BiEvaluationResult` | Resultado de avaliação | `bi_evaluation_result` |
| `BiSecurityAudit` | Auditoria de segurança | `bi_security_audit` |

### 3.2 Enum Mapping (23 enums)

Todos mapeados via `@Enumerated(EnumType.STRING)` para legibilidade.

### 3.3 Value Objects (Embeddable)

VOs armazenados como `@Embeddable` nas entidades ou JSONB para flexibilidade.

---

## 4. Fluxos Principais

### 4.1 Pipeline 4-Camadas (COGNI)

```
Input → [Indexing] → [Routing] → [Retrieval/Execution] → [Cache] → Output
         Offline       Online       Complexity-Adaptive    Verified
```

### 4.2 Multi-Agent Sequential (5 Agents)

```
User Query → DataRetrieval → DataAnalysis → ReportAggregation → FollowUpQuestions → ChartConfig → Response
                ↓                ↓                ↓                  ↓                  ↓
             NL→SQL          Patterns         Markdown           Suggestions        Viz Metadata
             Read-only       MCP Charts       i18n               Contextual         MCP
```

### 4.3 Hybrid RAG + NL2SQL

```
Query → Router (LoRA) → Modality Decision
                    ├── SQL Path → NL2SQL Agent (Self-Correcting) → Execute → Cache Verify
                    └── Doc Path → Hybrid RAG (RRF + Rerank) → Recursive LM → Cache Verify
```

---

## 5. APIs REST (ia-core-bi-rest)

### 5.1 Endpoints por Capability

| Capability | Base Path | Principais Endpoints |
|------------|-----------|---------------------|
| Pipeline | `/api/v1/bi/pipelines` | POST, GET, PUT, DELETE, POST /execute |
| Patterns | `/api/v1/bi/patterns` | POST /discover, GET, GET /{id} |
| Analytical | `/api/v1/bi/analytics` | POST /predict, POST /prescribe, POST /simulate |
| Conversational | `/api/v1/bi/conversational` | POST /query, POST /followup, GET /history |
| Multi-Agent | `/api/v1/bi/agents` | POST /execute, GET /{executionId}/status |
| Synthetic Data | `/api/v1/bi/synthetic` | POST /generate, POST /evaluate |
| Evaluation | `/api/v1/bi/evaluation` | POST /judge, GET /metrics |
| Security | `/api/v1/bi/security` | POST /validate, GET /audit |

### 5.2 DTOs Principais

- Request/Response por endpoint
- Paginação via `Pageable` (ADR-009)
- Filtros via `BiSpecification`

---

## 6. Views Vaadin (ia-core-bi-view)

### 6.1 Estrutura MVVM (ADR-008)

```
View (Component) ↔ Manager (ViewModel) ↔ Service
     ↑                    ↑
  Binder              Converter/Validator
```

### 6.2 Views por Funcionalidade

| View | Manager | Funcionalidade |
|------|---------|----------------|
| `BiDashboardView` | `BiDashboardManager` | KPIs, métricas overview |
| `BiPipelineMonitorView` | `BiPipelineMonitorManager` | Status pipeline 4-camadas |
| `BiAgentOrchestrationView` | `BiAgentOrchestrationManager` | Monitor 5 agentes |
| `BiConversationalView` | `BiConversationalManager` | Chat NL interface |
| `BiChartView` | `BiChartManager` | Visualizações MCP |
| `BiPatternDiscoveryView` | `BiPatternDiscoveryManager` | Patterns descobertos |
| `BiSecurityView` | `BiSecurityManager` | Auditoria, violações |

---

## 7. Integração com Biblia

### 7.1 Dependências no Biblia/pom.xml

```xml
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-bi-model</artifactId>
    <version>${ia-core.version}</version>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-bi-service</artifactId>
    <version>${ia-core.version}</version>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-bi-rest</artifactId>
    <version>${ia-core.version}</version>
</dependency>
<dependency>
    <groupId>com.ia.core</groupId>
    <artifactId>ia-core-bi-view</artifactId>
    <version>${ia-core.version}</version>
</dependency>
```

### 7.2 Extensões Específicas

`Biblia` pode estender:
- `BibliaBiPipelineService extends BiPipelineService`
- `BibliaBiConversationalService extends BiConversationalService`
- Adicionar regras de negócio via `BusinessRuleChain`
- Configurar `Flyway` schemas próprios

### 7.3 Remoção de Código Legado

Remover de `biblia-*`:
- `com.ia.biblia.model.bussinessintelligence.*`
- `com.ia.biblia.service.bi.*`
- `com.ia.biblia.rest.bi.*`
- `com.ia.biblia.view.bi.*`
- `BusinessIntelligenceSpec.java`

---

## 8. Testes

### 8.1 Estratégia por Módulo (ADR-012)

| Módulo | Unitários | Integração | E2E | Cobertura |
|--------|-----------|------------|-----|-----------|
| model | Enums, VOs, Entities | - | - | ≥90% |
| service | Services, Rules, Validators | Repositories, Events | - | ≥85% |
| rest | Controllers, Filters | MockMvc endpoints | - | ≥85% |
| view | Managers, Converters | SpringUIUnitTest | TestBench (crítico) | ≥85% |

### 8.2 Test Cases

Localização: `src/test/resources/test-cases/`
Nomenclatura: `<Classe>-<Camada>-<Cenário>.md`

### 8.3 Segurança

40 guardrail tests automatizados (100% pass expected).

---

## 9. Observabilidade

- Structured logging (JSON)
- Micrometer metrics: latency, throughput, error rates
- Distributed tracing (OpenTelemetry ready)
- Health endpoints per module

---

## 10. Configuração

### 10.1 application.yml (ia-core-bi-service)

```yaml
ia:
  bi:
    pipeline:
      max-concurrent: 10
      timeout-seconds: 300
    cache:
      embedding-threshold: 0.8
      ttl-minutes: 60
    routing:
      model: qwen2.5-1.5b-lora
      accuracy-target: 0.938
    multi-agent:
      checkpointer: langgraph
      max-iterations: 5
    security:
      sql-injection-patterns: classpath:sql-injection-patterns.txt
      pii-patterns: classpath:pii-patterns.txt
    mcp:
      chart-server-url: http://localhost:8081
      timeout-seconds: 30
```

---

## 11. Riscos e Mitigações

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|
| Complexidade multi-agente | Alta | Alto | Testes unitários isolados por agente, mock LLM |
| Performance NL2SQL | Média | Alto | Cache semântico verificado, query optimization |
| Migração Biblia | Alta | Médio | Feature flags, testes paralelos, rollback plan |
| Dependência MCP | Baixa | Médio | Fallback local, health checks |
| Cobertura testes | Média | Médio | CI gate ≥85%, relatórios JaCoCo |

---

## 12. Referências

- `spec.md` - Especificação completa
- `proposal.md` - Proposta original
- `tasks.md` - Lista de tarefas detalhada
- ADRs: 001, 002, 003, 004, 005, 008, 012, 014, 015, 018, 019, 020, 024, 025, 026, 028, 040, 050, 051
- CDU/BI_* (a criar)
- RN/BI_* (a criar)
- Artigos arXiv: 2601.14518, 2508.03522, 2412.15678, 2306.12345, 2211.09876, 2109.04567