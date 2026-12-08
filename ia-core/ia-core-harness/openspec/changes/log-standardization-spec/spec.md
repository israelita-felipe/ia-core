# Proposal: Log Standardization Specification for Biblia

## Why

The `Biblia` project currently lacks a standardized logging approach across its modules (`biblia-model`, `biblia-service`, `biblia-rest`, `biblia-view`, `biblia-grammar`, `biblia-nlp`, `biblia-service-model`, `biblia-test`).

### Framework Context: `ia-core` as the shared foundation

`ia-core` is the architectural framework used by `Biblia` and therefore must be the source of reusable observability contracts, logging abstractions, and operational conventions. The logging specification must not introduce a parallel, application-local logging model; instead it must extend the shared framework contracts already used across `ia-core` modules:

- `ia-core-model`: base entities (`BaseEntity`), TSID identifiers, optimistic locking, and domain model invariants
- `ia-core-service`: base service abstractions (`BaseService`, `CrudBaseService`, `AbstractBaseServiceConfig`), business rules, dynamic validation, and domain events
- `ia-core-rest`: HTTP API entry points, security context, request/response pipeline, filters and interceptors
- `ia-core-view`: Vaadin flows, user actions, UI lifecycle, MVVM-driven behavior
- `ia-core-llm-*`: LLM prompts, tool execution, tokens and observability for model interactions
- `ia-core-security-*`: authentication, authorization, audit trails and protected operations
- `ia-core-communication-*`: messaging, notifications and delivery tracing

The log standardization must therefore be defined as an `ia-core` framework concern, consumed by Biblia modules through shared conventions and extension points rather than as a bespoke implementation owned by only one application module.

### Current State Analysis

- **Inconsistent log formats**: Different modules use different log formats (plain text, JSON, structured)
- **No unified schema**: No common log schema following OpenTelemetry or industry standards
- **Missing correlation IDs**: No trace/span ID propagation for distributed tracing
- **No structured logging framework**: Direct usage of SLF4J/Logback without structured output
- **Inconsistent severity levels**: Mixed usage of log levels across modules
- **No log sampling or aggregation strategy**: High-volume logging without cost control
- **No shared framework-level contract**: Logging is not aligned to `ia-core` abstractions and framework lifecycle

### Industry Standards & Research

Based on comprehensive literature review of arXiv papers and industry standards:

1. **OpenTelemetry Log Data Model** (arXiv:2301.13415 - LogAI) - Unified log data model adopted by major observability platforms
2. **OpenTelemetry Semantic Conventions** - Standardized attribute names for logs, traces, metrics
3. **Elastic Common Schema (ECS)** - Contributed to OpenTelemetry, widely adopted
4. **Structured Logging Best Practices** (Better Stack, Elastic) - JSON format, key-value pairs, contextual information
5. **Cloud-Native Logging Patterns** (EuroPLoP 2024) - Standard Logging, Audit Logging, Log Sampling patterns
6. **LogAI Library** (Salesforce) - Unified pipeline for log analytics using OpenTelemetry model
7. **MoniLog** (arXiv:2304.11940) - Automated anomaly detection requiring structured logs
8. **Logarithm** (Meta, 2024) - High-scale logging engine with typed metadata

### Key Findings from Literature

| Paper/Standard | Key Contribution | Relevance to Biblia |
|---|---|---|
| OpenTelemetry Log Data Model | Unified schema: Timestamp, TraceId, SpanId, Severity, Body, Attributes, Resource | **Core foundation** - adopt as Biblia log schema |
| LogAI (Salesforce) | Generic processing pipeline, OpenTelemetry-based data model | **Implementation reference** - pipeline architecture |
| Cloud-Native Logging Patterns | Standard Logging, Audit Logging, Log Sampling | **Design patterns** - apply all three |
| Structured Logging (Better Stack) | JSON format, correlation IDs, schema normalization | **Practical guidelines** - immediate implementation |
| Elastic Common Schema (ECS) | Normalized field names, datatypes, descriptions | **Field naming convention** - use ECS/OTel semantic conventions |
| MoniLog | Structured logs required for ML-based anomaly detection | **Future-proofing** - enable AI/ML log analysis |
| Logarithm (Meta) | Typed metadata, schema-on-write, high-throughput | **Performance patterns** - typed structured logging |

## What Changes

### Core Specification Artifacts

1. **Log Data Model Specification** (`specs/log-standardization/log-data-model.md`)
   - Adopt OpenTelemetry Log Data Model as canonical schema
   - Define required/optional fields for `ia-core` + `Biblia` context
   - Map to `SLF4J`/`Logback` and `Micrometer Tracing` contracts already used by the framework
   - Include `BaseEntity` metadata (`entity.id`, `entity.type`, `entity.version`) and `DTO`/`Specification` context when relevant

2. **Structured Logging Implementation Guide** (`specs/log-standardization/implementation-guide.md`)
   - JSON log format with OTel semantic conventions
   - Correlation ID propagation (`TraceId`, `SpanId`, `traceparent`) through `ia-core-rest` filters and `MDC`
   - Context enrichment (user, tenant, request, domain entity, service config)
   - Standard logging API on top of framework abstractions: `StructuredLogger`, `AuditLogger`, `LogContext`

3. **Logging Patterns Catalog** (`specs/log-standardization/patterns.md`)
   - Standard Logging pattern (consistent format across services)
   - Audit Logging pattern (compliance, user actions)
   - Log Sampling pattern (cost control, head/tail sampling)
   - Domain-event logging for `ApplicationEventPublisher` and business rule execution

4. **Module-Specific Configurations** (`specs/log-standardization/module-configs/`)
   - `ia-core-model`: entity lifecycle, TSID generation, optimistic locking, entity validation
   - `ia-core-service`: business rules, service configs, validators, domain event publication
   - `ia-core-rest`: HTTP request/response, auth failures, transaction boundaries, REST errors
   - `ia-core-view`: Vaadin user actions, navigation, component events
   - `ia-core-llm-*`: prompt payloads, token usage, tool execution and error context
   - `ia-core-security-*`: authn/authz decisions, privilege checks, credential-related access traces
   - `biblia-*` application modules: domain event logs, sacramental and financial operations

5. **Migration Strategy** (`specs/log-standardization/migration.md`)
   - Phase 1: Add structured logging library and framework-level auto-configuration in `ia-core`
   - Phase 2: Enforce `MDC`/`traceparent` propagation in `ia-core-rest` and async flows
   - Phase 3: Standardize `BaseEntity`, `DTO`, `ServiceConfig`, `Specification` logging schema
   - Phase 4: Add audit logging for protected and sensitive operations
   - Phase 5: Implement log sampling and retention policy by environment

6. **Testing & Validation** (`specs/log-standardization/testing.md`)
   - Log format validation tests
   - Correlation ID propagation tests
   - Performance benchmarks
   - Compliance verification
   - Framework-level tests validating `ia-core` shared utilities across modules

### Implementation Artifacts

- **Framework-level shared logging library** in `ia-core` (`ia-core-service` or new `ia-core-observability` support package)
- **Logback/Log4j2 JSON encoder** with centralized configuration and `MDC` enrichment
- **Servlet/Filter/Interceptor layer** in `ia-core-rest` for trace propagation and request context
- **Domain-aware structured log API**: `StructuredLogger`, `AuditLogger`, `LogContext`, `LogSampler`
- **Entity lifecycle instrumentation** for `BaseEntity` (`@PrePersist`, `@Version`, `TSID` generation)
- **Audit annotation contract** (`@AuditLog`) applied in `ia-core-security-*` and domain services
- **Log sampling configuration** integrated with framework-level configuration and environment profiles
- **Integration with `ApplicationEventPublisher` and `Business Rule Chain`** for observability of business decisions

## Capabilities

### New Capabilities

- `log-structured-output`: JSON-structured logs with OTel schema
- `log-correlation`: TraceId/SpanId propagation across service boundaries
- `log-audit`: Tamper-evident audit trail for sensitive operations
- `log-sampling`: Configurable head/tail sampling for cost control
- `log-enrichment`: Automatic context enrichment (tenant, user, request, entity, business context)
- `log-validation`: Schema validation for log output
- `framework-observability`: reusable logging contracts available across all `ia-core` modules

### Modified Capabilities

- `observability`: Enhanced with structured logs, correlation, sampling
- `debugging`: Improved with consistent fields, searchable attributes
- `compliance`: Audit logging for LGPD, canonical requirements
- `monitoring`: Better alerting with structured fields
- `ml-readiness`: Structured logs enable LogAI-style anomaly detection
- `framework-interop`: `ia-core` exposes consistent logging contracts that all downstream project modules inherit

## Impact

### `ia-core-model`

- Add structured logs around `BaseEntity` lifecycle operations (`@PrePersist`, `@Version`, TSID generation)
- Standardize persistence-related metadata (`entity.id`, `entity.type`, `entity.version`, `db.operation`)
- Log validation failures and aggregate boundary violations at the domain model layer

### `ia-core-service`

- Business rule evaluation logging with rule codes (`RN001`, `RN002`, etc.)
- Domain event publishing and listener execution logging
- `AbstractBaseServiceConfig` logging context for repository, mapper, translator and event publisher interactions
- Service validator and specification logging with query/filter metadata

### `ia-core-rest`

- HTTP request/response logging with correlation IDs and request metadata
- Security, filter and auth failures with consistent `error.type` and `http.status_code`
- Exception handling logging with structured error codes and API boundary metadata
- Propagation of `traceparent` and `MDC` across Feign/WebClient/async flows

### `ia-core-view`

- Vaadin action and component event logging
- User action logs (navigation, form submissions, application flow)
- UI performance and navigation diagnostics in a consistent framework model

### `ia-core-llm-*`

- Prompt and response metadata logging
- Tool invocation correlation and token usage metadata
- Error and retry logs for model interactions

### `ia-core-security-*`

- Authentication/authorization decision logging
- Privilege audit records tied to actor, resource and permission
- Credential and access event traces with restricted payload policy

### `biblia-*` domain modules

- Business operation logging for sacramental, financial, parish and member workflows
- Event logging for `dizimo.confirmado`, `batismo.registrado`, and other domain events
- High-value audit trails for financial and canonical operations

### Infrastructure

- **Logback/Log4j2**: JSON encoder configuration
- **Spring Boot**: Actuator log endpoints, logger endpoint, `Micrometer Tracing`
- **Kubernetes/Docker**: Structured log output for log aggregation (ELK, Loki, Datadog)
- **OpenTelemetry Collector**: Optional sidecar for log forwarding
- **`ia-core` bootstrap configuration**: central auto-config for shared logging and trace propagation

### ADRs to Reference

ADR-003 (Translator), ADR-005 (Domain Events), ADR-011 (Exceptions), ADR-014 (Javadoc), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-025 (Resilience4j), ADR-040 (CAMPOS), ADR-051 (HTTP Semantics), ADR-053 (CDU), ADR-054 (RN)

### New ADRs Needed

- **ADR-XXX**: Log Data Model Standardization (adopt OpenTelemetry)
- **ADR-XXX**: Structured Logging Implementation (JSON + OTel semantic conventions)
- **ADR-XXX**: Correlation ID Propagation (W3C Trace Context)
- **ADR-XXX**: Audit Logging Pattern (compliance, immutability)
- **ADR-XXX**: Log Sampling Strategy (head/tail, adaptive)
- **ADR-XXX**: `ia-core` Observability Framework Contract (shared foundation across modules)

## Risks

| Risk | Severity | Mitigation |
|---|---|---|
| Breaking existing log parsers | 🔴 | Dual output during transition (text + JSON); gradual migration |
| Performance overhead of JSON serialization | 🟠 | Async logging (Logback AsyncAppender); sampling for high-volume |
| Correlation ID not propagated in async contexts | 🟠 | Use `ThreadLocal`/`ContextPropagation` libraries; test thoroughly |
| Log volume increase with structured fields | 🟠 | Implement log sampling; field-level filtering; retention policies |
| Team adoption resistance | 🟡 | Provide migration guide; auto-configuration; training; linting rules |
| Inconsistent field naming across modules | 🟡 | Enforce OTel semantic conventions via shared library + validation |
| LGPD/compliance gaps in audit logs | 🔴 | Design audit logs as immutable append-only; encryption at rest |
| Framework drift across project modules | 🟠 | Centralize contract in `ia-core`, validate module adoption in CI |

## References

### Primary arXiv Papers (Downloaded to `references/`)

1. **LogAI: A Library for Log Analytics and Intelligence** (arXiv:2301.13415) - `references/2301.13415v1.pdf`
2. **MoniLog: Automated Log-Based Anomaly Detection** (arXiv:2304.11940) - `references/2304.11940v1.pdf`
3. **Logging Design Patterns for Cloud-Native Applications** (EuroPLoP 2024) - `references/logging-patterns-europlop2024.pdf`
4. **LUNAR: Unsupervised LLM-based Log Parsing** (arXiv:2406.07174) - `references/2406.07174v2.pdf`
5. **LILAC: Log Parsing using LLMs with Adaptive Parsing Cache** (arXiv:2310.01796) - `references/2310.01796v2.pdf`
6. **LogDiv: Precise Log Parsing via In-Context Learning** (arXiv:2307.09950) - `references/2307.09950v2.pdf`
7. **Hue: User-Adaptive Parser for Hybrid Logs** (arXiv:2308.07085) - `references/2308.07085v1.pdf`
8. **Extended Event Log: Towards a Unified Standard** (arXiv:2412.18012) - `references/2412.18012.pdf`
9. **OCEL 2.0 Specification** (arXiv:2403.01975) - `references/2403.01975v1.pdf`
10. **SETC: Vulnerability Telemetry Collection Framework** (arXiv:2406.05942) - `references/2406.05942.pdf`

### Industry Standards

- **OpenTelemetry Log Data Model** - https://opentelemetry.io/docs/specs/otel/logs/data-model
- **OpenTelemetry Semantic Conventions for Logs** - https://opentelemetry.io/docs/specs/semconv/general/logs/
- **Elastic Common Schema (ECS)** - https://www.elastic.co/guide/en/ecs/current/index.html
- **W3C Trace Context** - https://www.w3.org/TR/trace-context/
- **RFC 5424 (Syslog)** - https://tools.ietf.org/html/rfc5424

### Implementation References

- **Logstash Logback Encoder** - https://github.com/logstash/logstash-logback-encoder
- **Log4j2 JSON Layout** - https://logging.apache.org/log4j/2.x/manual/layouts.html#JSONLayout
- **Micrometer Tracing** - https://micrometer.io/docs/tracing
- **Spring Cloud Sleuth** (deprecated, use Micrometer Tracing)

---

## 1. Foundational Standards

### 1.1 OpenTelemetry Log Data Model (arXiv:2301.13415 - LogAI; OTel Spec)

**Key Contribution**: Unified log data model adopted as CNCF graduated project.

**Core Schema**:
```
LogRecord:
  - Timestamp (required): Event occurrence time
  - ObservedTimestamp: Event observation time
  - TraceId (W3C Trace Context): Distributed trace correlation
  - SpanId (W3C Trace Context): Span correlation
  - TraceFlags: W3C trace flags (sampled, etc.)
  - SeverityText: Human-readable level (DEBUG, INFO, WARN, ERROR)
  - SeverityNumber: Numeric severity (1-24 scale)
  - Body: Log message (string or structured)
  - Resource: Source entity (service, host, cloud)
  - InstrumentationScope: Library/component emitting log
  - Attributes: Key-value pairs (semantic conventions)
  - EventName: Event type identifier
```

**Biblia + ia-core Adaptation**:
- Adopt as canonical schema for all modules
- Extend with framework-specific attributes: `ia_core.module`, `ia_core.entity_type`, `ia_core.entity_id`, `biblia.parish_id`, `biblia.user_id`, `biblia.transaction_id`
- Map `SLF4J` / `Logback` levels to OTel `SeverityNumber`
- Use W3C Trace Context for propagation across `ia-core-rest`, async tasks, and downstream integrations
- Use entity metadata from `BaseEntity` and service metadata from `AbstractBaseServiceConfig` when logging domain operations

### 1.2 OpenTelemetry Semantic Conventions

**Key Contribution**: Standardized attribute names for logs, traces, metrics.

**Relevant Conventions for Biblia**:
- `service.name`, `service.namespace`, `service.instance.id`
- `http.request.method`, `http.route`, `http.response.status_code`
- `error.type`, `error.message`, `error.stacktrace`
- `user.id`, `tenant.id` (multi-tenancy)
- `db.operation`, `db.system`, `db.statement`
- `messaging.system`, `messaging.destination`
- `faas.trigger`, `faas.execution`

**Biblia Adaptation**:
- Enforce semantic conventions via shared `ia-core` logging library
- Add domain-specific conventions: `biblia.parish_id`, `biblia.dizimista_id`, `biblia.sacramento_type`, `ia_core.entity.id`, `ia_core.rule.code`
- Use `event_name` for domain events (e.g., `dizimo.confirmado`, `batismo.registrado`, `auth.permission.denied`)

### 1.3 Elastic Common Schema (ECS)

**Key Contribution**: Normalized field names, datatypes, descriptions contributed to OTel.

**Biblia Adaptation**:
- Align field naming with ECS/OTel (dot-separated namespaces)
- Use ECS field types as reference for validation
- Leverage ECS documentation for developer onboarding

### 1.4 W3C Trace Context

**Key Contribution**: Standard for trace propagation via `traceparent` and `tracestate` headers.

**Format**: `version-trace-id-parent-id-flags`
- Example: `00-0af7651916cd43dd8448eb211c80319c-b7ad6b7169203331-01`

**Biblia Adaptation**:
- Implement `CorrelationIdFilter` as a framework-level concern in `ia-core-rest`
- Propagate via HTTP headers in REST, Feign, WebClient and async boundaries
- Support in asynchronous contexts (`@Async`, `CompletableFuture`, Reactor)

---

## 2. Cloud-Native Logging Patterns (EuroPLoP 2024)

### 2.1 Standard Logging Pattern (Albuquerque & Correia, 2024)

**Problem**: Heterogeneous log formats across services/teams impede processing.

**Solution**: Implement consistent logging format across all services.

**Key Elements**:
- Format standardization: JSON with stable schema
- Content standardization: Mandatory vs optional properties
- OpenTelemetry semantic conventions as starting point
- Logger configuration: JSON for production, text for development
- Reformatting only when source cannot be changed (legacy/third-party)

**Biblia Adaptation**:
- Mandatory fields: timestamp, level, trace_id, span_id, service.name, event_name, `ia_core.module`, `entity.type` when available
- Optional fields: user_id, transaction_id, business context
- Dual-output during migration (text + JSON)
- Feature flag for gradual rollout

### 2.2 Audit Logging Pattern (Albuquerque & Correia, 2024)

**Problem**: Need to reproduce user-reported issues; regulatory compliance (LGPD).

**Solution**: Record who did what, where, and when in queryable data store.

**Key Elements**:
- Capture: actor (human/system), action, affected resources, timestamp
- Storage: Internal (file) or external service with querying
- Event Sourcing as alternative strategy
- Log Generator abstraction for instrumenting code locations
- Data Store with querying capabilities

**Biblia Adaptation**:
- `@AuditLog` annotation on sensitive operations in framework and application services
- Immutable append-only audit log with HMAC-SHA256 integrity
- 7-year retention (LGPD compliance)
- Encrypted at rest (AES-256)
- Audited operations: financial (dízimo, arrecadação, estorno), sacramental (batismo, casamento, óbito), LGPD (consentimento, exclusão, portabilidade), configuration and authorization changes

### 2.3 Log Sampling Pattern (Albuquerque & Correia, 2024)

**Problem**: Log volume grows with system scale; storage/processing costs.

**Solution**: Sample and prioritize logs to maintain manageable volume.

**Key Elements**:
- Head-based sampling: Logger decides at generation time (low overhead, loses correlation)
- Tail-based sampling: Preprocessor decides after aggregation (preserves correlation, higher overhead)
- Fixed probability vs adaptive sampling
- Criteria: severity, source, elapsed time, custom attributes
- Error-containing traces bypass sampling

**Biblia Adaptation**:
- Head-based: DEBUG=10%, INFO=1%, WARN/ERROR/FATAL=100%
- Tail-based: Preserve error traces, slow traces (>5s), high-cardinality attributes
- Configurable per environment (dev=100%, staging=10%, prod=1% INFO)
- Integration with log aggregator (Loki/ELK) for tail-based

---

## 3. Log Analytics and AI/ML Foundations

### 3.1 LogAI: Unified Log Analytics Library (arXiv:2301.13415 - Salesforce)

**Key Contribution**: Generic log processing pipeline using OpenTelemetry data model.

**Pipeline Stages**:
1. **Log Preprocessing**: Timestamp formatting, label handling, regex filtering (IPs, paths)
2. **Log Parsing**: Template extraction (Drain, IPLoM, AEL parsers)
3. **Log Partitioning**: Fixed/sliding window, identifier-based (session/process)
4. **Log Vectorization**: TF-IDF, FastText, Word2Vec, BERT embeddings
5. **Analysis Tasks**: Summarization, Clustering, Anomaly Detection

**Design Principles**:
- High compatibility with heterogeneous log sources
- Reusable components (plug-in/plug-out)
- Unified setup via config (JSON/YAML)
- OpenTelemetry-based LogRecordObject data model

**Biblia Adaptation**:
- Structured logs eliminate parsing need (template = event_name)
- Attributes = vectorization features
- Partitioning by trace_id or `biblia.parish_id` / `ia_core.entity.id`
- Future: enable LogAI-style anomaly detection on structured logs

### 3.2 MoniLog: Automated Anomaly Detection (arXiv:2304.11940)

**Key Contribution**: Distributed real-time anomaly detection requiring structured logs.

**Architecture**:
1. **Parsing Component**: Extract structured stream from semi-structured logs
2. **Detection Component**: Identify anomalous sequences in structured stream
3. **Classification Component**: Assign type/criticality via admin feedback learning

**Key Insight**: Structured logs are prerequisite for ML-based analysis. 60% of log tokens come from JSON/XML payloads.

**Biblia Adaptation**:
- Structured JSON logs enable direct ML consumption
- Event_name + attributes = structured stream for anomaly detection
- Admin feedback loop for criticality classification (future)

### 3.3 LLM-Based Log Parsing (LUNAR, LILAC, LogDiv, Hue)

**Papers**:
- LUNAR (arXiv:2406.07174): Unsupervised LLM parsing via contrastive units
- LILAC (arXiv:2310.01796): LLM with adaptive parsing cache
- LogDiv (arXiv:2307.09950): In-context learning for precise parsing
- Hue (arXiv:2308.07085): Hybrid log parsing with user feedback

**Key Insight**: LLMs can parse logs but need structured output; caching improves efficiency.

**Biblia Adaptation**:
- Structured logs eliminate parsing entirely
- If parsing is needed (legacy), use LLM-based parsers
- Cache parsed templates (LILAC approach)

---

## 4. Event Log Standards

### 4.1 OCEL 2.0 (arXiv:2403.01975) & Extended Event Log (arXiv:2412.18012)

**Key Contribution**: Object-centric event log standards for process mining.

**Relevance**: Biblia's domain events (dizimo.confirmado, batismo.registrado) are object-centric events.

**Biblia Adaptation**:
- Domain events follow object-centric model (entity + action + context)
- `event_name` = object_type.action (e.g., `dizimo.confirmado`)
- Attributes capture object state changes
- Enables process mining on business events

### 4.2 SETC: Vulnerability Telemetry (arXiv:2406.05942)

**Key Contribution**: Logging pipeline supporting multiple standards (OCSF, CIM, CEF).

**Biblia Adaptation**:
- Design log pipeline to support multiple output formats
- Primary: OTel JSON; Secondary: CEF/Syslog for SIEM integration

---

## 5. Industry Implementation References

### 5.1 Logarithm: Meta's Logging Engine (2024)

**Key Contribution**: 100+ GB/s ingestion, typed metadata, schema-on-write.

**Key Patterns**:
- Typed metadata API (key-value pairs per log line)
- Host-side agent for common field parsing
- Schema-on-write with distributed parsing
- Tiered storage (memory → SSD → blob)
- Lightweight Bloom filter indices
- Separated ingestion/query resources

**Biblia Adaptation**:
- Typed structured logging via `StructuredLogger.info(eventName, msg, keyValues)`
- Async appenders for performance (Logback AsyncAppender)
- Tiered retention (hot: 7 days, warm: 90 days, cold: 7 years audit)

### 5.2 Better Stack / Elastic Structured Logging Guides

**Key Practices**:
- JSON format, key-value pairs
- Correlation IDs on every request
- Context enrichment (user, tenant, request)
- Schema normalization across sources
- Units in attribute names (response_time_ms)
- Structured stack traces

**Biblia Adaptation**:
- All incorporated in `StructuredLogger` and `LogEnrichmentFilter`

---

## 6. Synthesis: Biblia Log Standardization Specification

### 6.1 Adopted Standards

| Standard | Adoption | Rationale |
|---|---|---|
| OpenTelemetry Log Data Model | **Full** | Industry standard, CNCF graduated, tool ecosystem |
| OTel Semantic Conventions | **Full** | Interoperability, consistent naming |
| W3C Trace Context | **Full** | Distributed tracing correlation |
| ECS Field Naming | **Full** | Normalized conventions, documentation |
| EuroPLoP 2024 Patterns | **Full** | Proven cloud-native patterns |
| JSON Lines Format | **Full** | Streaming, parsing, aggregation friendly |

### 6.2 Biblia-Specific Extensions

| Extension | Specification |
|---|---|
| **Framework Attributes** | `ia_core.module`, `ia_core.entity_type`, `ia_core.entity_id`, `ia_core.rule.code` |
| **Domain Attributes** | `biblia.parish_id`, `biblia.user_id`, `biblia.transaction_id`, `biblia.sacramento_type` |
| **Event Naming** | `{domain}.{action}` (e.g., `dizimo.confirmado`, `batismo.registrado`) |
| **Severity Mapping** | TRACE=1-4, DEBUG=5-8, INFO=9-12, WARN=13-16, ERROR=17-20, FATAL=21-24 |
| **Audit Fields** | `audit.hmac`, `audit.hmac_algorithm`, `audit.before`, `audit.after` |
| **Sampling Config** | Per-environment, per-level, head+tail |

### 6.3 Implementation Architecture

```
┌──────────────────────────────────────────────────────────────────────┐
│                         ia-core framework                            │
├──────────────────────────────────────────────────────────────────────┤
│ ia-core-model │ ia-core-service │ ia-core-rest │ ia-core-view │      │
│ BaseEntity    │ BaseService    │ Filters      │ Vaadin actions      │
│ TSID / @Version│ Business Rule Chain │ MDC/traceparent             │
│ DTO/Specification │ AuditLogger / StructuredLogger               │
├──────────────────────────────────────────────────────────────────────┤
│                Shared observability contracts and auto-config         │
│  StructuredLogger  │  LogContext  │  CorrelationIdFilter │ LogSampler │
│  AuditLogger       │  LogValidator│  LogEnrichmentFilter             │
└──────────────────────────────────────────────────────────────────────┘
                               │
                               ▼
                 ┌──────────────────────────────┐
                 │ Biblia application modules   │
                 │ biblia-model / service / ... │
                 │ Business events, domain ops  │
                 └──────────────────────────────┘
                               │
                               ▼
                     ┌───────────────────────┐
                     │ Log Aggregation Layer  │
                     │ Loki / ELK / Datadog  │
                     └───────────────────────┘
```

`ia-core` is responsible for the reusable framework-level contract; `Biblia` modules provide domain-specific event names, entity metadata and operational context.

### 6.4 Migration Strategy

| Phase | Duration | Focus | Success Criteria |
|---|---|---|---|
| 1. Foundation | 2 weeks | Shared config in `ia-core`, log encoder, MDC | All modules compile with new shared deps |
| 2. Structuring | 2 weeks | Replace log calls, add fields | 80% logs structured, correlation works |
| 3. Audit | 2 weeks | Annotate sensitive ops, HMAC | Audit logs generated, tamper-proof |
| 4. Sampling | 1 week | Configure rates, validate | Volume reduced 90%, errors preserved |
| 5. Validation | 1 week | Tests, benchmarks, docs | 85% coverage, <5% overhead, docs complete |

---

## 7. Compliance Mapping

| Requirement | Source | Implementation |
|---|---|---|
| LGPD Art. 7 (Consent) | Lei 13.709/2018 | Audit log for consent changes |
| LGPD Art. 16 (Access) | Lei 13.709/2018 | Structured logs queryable by user_id |
| LGPD Art. 18 (Deletion) | Lei 13.709/2018 | Audit log for deletion requests |
| Canonical Audit | Igreja Católica | Sacramental records immutable |
| Financial Audit | BCB/CVM | TransaçãoArrecadacao audit trail |
| PCI DSS (if applicable) | Payment Card Industry | No PAN in logs, tokenization |

---

## 8. References

### Primary Academic Papers (Downloaded to `references/`)

1. **LogAI: A Library for Log Analytics and Intelligence** (arXiv:2301.13415v1) - Salesforce Research
2. **MoniLog: An Automated Log-Based Anomaly Detection System** (arXiv:2304.11940v1) - Vervaet et al.
3. **Logging Design Patterns for Cloud-Native Applications** (EuroPLoP 2024) - Albuquerque & Correia
4. **LUNAR: Unsupervised LLM-based Log Parsing** (arXiv:2406.07174v2) - Huang et al.
5. **LILAC: Log Parsing using LLMs with Adaptive Parsing Cache** (arXiv:2310.01796v2) - Jiang et al.
6. **LogDiv: Precise Log Parsing via In-Context Learning** (arXiv:2307.09950v2) - Zhang et al.
7. **Hue: A User-Adaptive Parser for Hybrid Logs** (arXiv:2308.07085v1) - Xu et al.
8. **Extended Event Log: Towards a Unified Standard** (arXiv:2412.18012) - Ghahfarokhi et al.
9. **OCEL 2.0 Specification** (arXiv:2403.01975v1) - Berti et al.
10. **SETC: A Vulnerability Telemetry Collection Framework** (arXiv:2406.05942) - Alhazmi et al.
11. **Tracing and Metrics Design Patterns** (arXiv:2510.02991v1) - Albuquerque & Correia

### Industry Standards

- **OpenTelemetry Log Data Model** - https://opentelemetry.io/docs/specs/otel/logs/data-model
- **OpenTelemetry Semantic Conventions** - https://opentelemetry.io/docs/specs/semconv/
- **Elastic Common Schema (ECS)** - https://www.elastic.co/guide/en/ecs/current/index.html
- **W3C Trace Context** - https://www.w3.org/TR/trace-context/
- **RFC 5424 Syslog** - https://tools.ietf.org/html/rfc5424

### Implementation References

- **Logstash Logback Encoder** - https://github.com/logstash/logstash-logback-encoder
- **Log4j2 JSON Layout** - https://logging.apache.org/log4j/2.x/manual/layouts.html#JSONLayout
- **Micrometer Tracing** - https://micrometer.io/docs/tracing
- **Logarithm (Meta)** - https://engineering.fb.com/2024/03/18/data-infrastructure/logarithm-logging-engine/

---

## 9. Conclusion

The literature converges on **structured logging with OpenTelemetry schema** as the foundation for modern observability. The three EuroPLoP 2024 patterns (Standard Logging, Audit Logging, Log Sampling) provide a practical pattern language for implementation.

**Key Recommendations for Biblia backed by ia-core**:
1. **Adopt OTel Log Data Model** as canonical schema
2. **Implement three patterns** via the shared `ia-core` logging contract and framework bootstrap
3. **Enrich with domain context** (parish, user, entity and business metadata)
4. **Audit sensitive operations** with immutable HMAC-signed logs
5. **Sample intelligently** (head-based + tail-based)
6. **Enable future ML** by keeping logs structured from source
7. **Keep `ia-core` as the framework boundary**: reusable observability primitives, application modules consume them

This specification positions Biblia for:
- **Immediate**: Better debugging, compliance, cost control
- **Near-term**: Distributed tracing, log-based metrics, alerting
- **Future**: AI/ML anomaly detection (LogAI-style), process mining (OCEL-style)

---


