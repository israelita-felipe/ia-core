# Proposal: ia-core Business Intelligence Module

## Why

The `bi-specification` change (Phase 1) defined the complete specification for Business Intelligence capabilities across 9 implementation changes. However, the specification is currently scoped to the `Biblia` application. To enable reuse across multiple applications consuming `ia-core`, and to properly separate framework concerns from application concerns, the BI capabilities need to be implemented as a proper `ia-core` module following the established architecture (model, service, rest, view).

**Current State:**
- BI specification exists only in `Biblia` (`biblia-model`, `biblia-service`, `biblia-rest`, `biblia-view`)
- No reusable `ia-core-bi-*` modules exist
- BI entities, enums, value objects, service interfaces are application-specific
- Multi-agent orchestration, pattern discovery, conversational BI tied to Biblia

**Desired State:**
- `ia-core-bi-model` - Core BI entities, enums, value objects, base interfaces
- `ia-core-bi-service` - BI service implementations, business rules, validators
- `ia-core-bi-rest` - REST endpoints for BI capabilities
- `ia-core-bi-view` - Vaadin views for BI dashboards, agents, pipeline monitoring
- `Biblia` consumes these modules and extends with application-specific logic

## What Changes

### New Modules (ia-core)
1. **`ia-core-bi-model`** (new Maven module)
   - 23 enums: `EvolutionStage`, `DataType`, `AnalyticsCapability`, `LLMIntegrationPattern`, `ProcessingStage`, `SyntheticDataMethod`, `BusinessLogicComponent`, `AgentOrchestrationPattern`, `SecurityLayer`, `QueryProcessingStrategy`, `EvaluationDimension`, `DataMiningTechnique`, `TaxonomyInferenceMethod`, `AgentProtocol`, `DataScienceDimension`, `BusinessLogicLevel`, `SyntheticDataTarget`, `DocumentProcessingType`, `RetrievalStrategy`, `CacheVerificationDimension`, `ErrorCorrectionMode`, `VisualizationType`, `FineTuningStrategy`, `EvaluationMethodology`
   - 4 value objects: `BusinessLogicHierarchy`, `CacheVerification`, `AgentConfiguration`, `ProcessingCost`
   - 5 formal definitions as constants in `BiDefinitions`
   - Base interfaces: `BiPipelineService`, `BiPatternDiscoveryService`, `BiAnalyticalService`, `BiConversationalService`, `BiMultiAgentService`, `BiSyntheticDataService`, `BiEvaluationService`, `BiSecurityService`
   - `BaseBIEntity` abstract class extending `BaseEntity` with TSID, version, audit fields

2. **`ia-core-bi-service`** (new Maven module)
   - BI pipeline services: ingestion, validation, profiling, feature extraction
   - Pattern discovery: GPAR, BARM, MAB-ARM, RLAR, clustering, anomaly detection
   - Analytical: predictive, prescriptive, simulation
   - Conversational: NLU, routing, NL2SQL, HybridRAG, semantic cache
   - Multi-agent: 5 agents sequential (DataRetrieval, DataAnalysis, ReportAggregation, FollowUpQuestions, ChartConfig)
   - Synthetic data: GAN, Diffusion, LLM generators + evaluation
   - Evaluation: LLM-as-Judge, BusinessRealism, QuestionSQLAlignment, HallucinationDetector
   - Security: 4-layer defense (input validation, query guards, multi-tenant isolation, output validation)
   - Business rules, validators, mappers following ADR-001, ADR-018, ADR-019

3. **`ia-core-bi-rest`** (new Maven module)
   - REST endpoints for all BI capabilities
   - OpenAPI documentation (ADR-024)
   - Versioning via URL path
   - Exception handling (ADR-011)

4. **`ia-core-bi-view`** (new Maven module)
   - Vaadin views for BI dashboards
   - Agent orchestration UI
   - Pipeline monitoring
   - Conversational BI interface
   - Chart visualization (MCP integration)

### Biblia Adaptation
- Remove BI-specific code from `biblia-model`, `biblia-service`, `biblia-rest`, `biblia-view`
- Add dependencies on new `ia-core-bi-*` modules
- Extend base interfaces with application-specific logic
- Configure module-specific prefixes/schemas via existing Flyway multi-module config

## Capabilities

| Capability | Module | Description |
|------------|--------|-------------|
| `bi/specification` | ia-core-bi-model | Core enums, VOs, definitions, base interfaces |
| `bi/data-pipeline` | ia-core-bi-service | Ingestion, validation, profiling, feature extraction, taxonomy inference |
| `bi/pattern-discovery` | ia-core-bi-service | GPAR, BARM, MAB-ARM, RLAR, clustering, taxonomy, anomaly detection |
| `bi/conversational` | ia-core-bi-service | NLU, routing, NL2SQL, HybridRAG, semantic cache |
| `bi/multi-agent` | ia-core-bi-service | 5-agent orchestration, MCP chart integration |
| `bi/synthetic-data` | ia-core-bi-service | GAN, Diffusion, LLM generators, evaluation |
| `bi/evaluation` | ia-core-bi-service | LLM-as-Judge, realism, alignment, hallucination detection |
| `bi/security` | ia-core-bi-service | 4-layer defense, audit logging, GDPR/LGPD |

## Impact

### Affected Repositories
- **ia-core** (new modules): Primary implementation target
- **Biblia** (consumer): Remove BI code, add module dependencies, extend interfaces

### Migration Strategy
1. Create `ia-core` modules with core BI specification
2. Publish `ia-core` SNAPSHOT
3. Update `Biblia/pom.xml` to depend on `ia-core-bi-*`
4. Remove BI code from Biblia modules
5. Extend base interfaces in Biblia for app-specific logic
6. Run full test suite

### Breaking Changes
- Package changes: `com.ia.biblia.model.bussinessintelligence` → `com.ia.core.bi.model`
- Package changes: `com.ia.biblia.service.bi` → `com.ia.core.bi.service`
- Existing `BusinessIntelligenceSpec.java` in Biblia becomes deprecated
- `Biblia` DTOs/mappers for BI moved to `ia-core-bi-service-model`

## Scope Guards

**IN SCOPE:**
- ✅ Create 4 new `ia-core` modules (model, service, rest, view)
- ✅ Implement 23 enums, 4 VOs, 8 base interfaces, BaseBIEntity
- ✅ Implement all 8 BI capabilities as services
- ✅ REST endpoints with OpenAPI
- ✅ Vaadin views for dashboards, agents, pipeline, conversational
- ✅ Business rules, validators, mappers per ADRs
- ✅ Unit/integration tests ≥85% coverage
- ✅ Javadoc compliance (ADR-014)

**OUT OF SCOPE:**
- ❌ Biblia-specific business logic (remains in Biblia)
- ❌ LLM provider implementation (uses existing `ia-core-llm-service`)
- ❌ MCP server (uses existing `Antvis/mcp-server-chart`)
- ❌ Ollama/OpenAI infrastructure
- ❌ Testcontainers infrastructure (uses existing)
- ❌ Flyway migration for new tables (handled by existing multi-module config)

## Acceptance Criteria

1. **Module Structure**: 4 new Maven modules under `ia-core` with proper parent POM
2. **Compilation**: `mvn clean install` passes in `ia-core` with zero warnings
3. **Core Spec**: All 23 enums, 4 VOs, 8 interfaces, BaseBIEntity, BiDefinitions compile
4. **Capabilities**: All 8 BI capability services implement base interfaces
5. **Tests**: ≥85% coverage on all new modules (enums/VOs/interfaces ≥90%)
6. **Javadoc**: Zero doclint errors, all public elements documented
7. **Biblia Integration**: Biblia builds with `ia-core-bi-*` dependencies, BI code removed
8. **Runtime**: Application starts, BI endpoints accessible, views render
9. **No Regression**: Existing `ia-core` and `Biblia` tests still pass