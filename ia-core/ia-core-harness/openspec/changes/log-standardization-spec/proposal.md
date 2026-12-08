# Proposal: Log Standardization Specification for Biblia

## Why

The `Biblia` project currently lacks a standardized logging approach across its modules (`biblia-model`, `biblia-service`, `biblia-rest`, `biblia-view`, `biblia-grammar`, `biblia-nlp`, `biblia-service-model`, `biblia-test`). 

### Current State Analysis

- **Inconsistent log formats**: Different modules use different log formats (plain text, JSON, structured)
- **No unified schema**: No common log schema following OpenTelemetry or industry standards
- **Missing correlation IDs**: No trace/span ID propagation for distributed tracing
- **No structured logging framework**: Direct usage of SLF4J/Logback without structured output
- **Inconsistent severity levels**: Mixed usage of log levels across modules
- **No log sampling or aggregation strategy**: High-volume logging without cost control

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

### Existing Infrastructure: `LogOperation` (ia-core-security)

The `ia-core` framework already provides `LogOperation` entity and `LogOperationService` for **entity audit trail** (database):
- **Entity**: `LogOperation` (JPA) in `security.LOG_OPERATION` table — stores CREATE/UPDATE/DELETE with old/new JSON values, user, timestamp
- **Service**: `LogOperationService` auto-logs CRUD via listeners (BEFORE/AFTER_PERSIST/UPDATE/DELETE)
- **Integration**: Automatic via `SaveSecuredBaseService.performSave()` → `logBeforeSave`/`logAfterSave`
- **Context**: `ThreadLocal<Map<String,Object>>` for user/entity data
- **Usage**: Injected in service configs, works with any `CrudSecuredBaseService`

**Decision**: Use `LogOperation` **only for entity audit trail in database** (queryable, transactional). General application logging goes to **structured files (JSON Lines)** with OTel schema. Dual-write for compliance: `LogOperation` (DB) + `AUDIT_FILE` (immutable JSON Lines + HMAC).

## What Changes

### Core Specification Artifacts

1. **Log Data Model Specification** (`specs/log-standardization/log-data-model.md`)
   - Adopt OpenTelemetry Log Data Model as canonical schema
   - Define required/optional fields for Biblia context
   - Map to existing SLF4J/Logback infrastructure

2. **Structured Logging Implementation Guide** (`specs/log-standardization/implementation-guide.md`)
   - JSON log format with OTel semantic conventions
   - Correlation ID propagation (TraceId, SpanId)
   - Context enrichment (user, tenant, request metadata)

3. **Logging Patterns Catalog** (`specs/log-standardization/patterns.md`)
   - Standard Logging pattern (consistent format across services)
   - Audit Logging pattern (compliance, user actions)
   - Log Sampling pattern (cost control, head/tail sampling)

4. **Module-Specific Configurations** (`specs/log-standardization/module-configs/`)
   - `biblia-model`: Entity lifecycle, JPA operations
   - `biblia-service`: Business logic, rule evaluation, domain events
   - `biblia-rest`: HTTP request/response, webhook processing
   - `biblia-view`: UI interactions, Vaadin component events
   - `biblia-grammar`/`biblia-nlp`: NLP processing, LLM interactions

5. **LogOperation Integration** (`specs/log-standardization/logoperation-integration.md`)
   - Use existing `LogOperation` (ia-core-security-model) for entity audit trail in database
   - Extend `LogOperationService` for dual-write: DB (LogOperation) + File (AUDIT_FILE with HMAC)
   - Evolve `ThreadLocal<Map>` → type-safe `LogContext` in shared library
   - `@AuditLog` annotation triggers both persistence targets

6. **Migration Strategy** (`specs/log-standardization/migration.md`)
   - Phase 1: Add structured logging library (Logstash Logback Encoder / Log4j2 JSON)
   - Phase 2: Implement correlation ID filter/interceptor
   - Phase 3: Standardize log fields per module
   - Phase 4: Add audit logging for sensitive operations (dual-write LogOperation + AUDIT_FILE)
   - Phase 5: Implement log sampling for high-volume endpoints

7. **Testing & Validation** (`specs/log-standardization/testing.md`)
   - Log format validation tests
   - Correlation ID propagation tests
   - Performance benchmarks
   - Compliance verification

### Implementation Artifacts

- **Shared logging library** (`biblia-logging-common` or extend `ia-core-logging`)
- **Logback/Log4j2 configuration** with JSON encoder
- **Servlet/Filter/Interceptor** for correlation ID injection
- **MDC (Mapped Diagnostic Context)** utilities — evolves `ThreadLocal<Map>` from `LogOperationService`
- **Annotation-based audit logging** (`@AuditLog`) — dual-write: `LogOperation` (DB) + `AUDIT_FILE` (immutable JSON Lines + HMAC)
- **Log sampling configuration** (Resilience4j integration)
- **LogOperation evolution** (ia-core-security-service): type-safe context, dual-write support, AOP interceptor for `@AuditLog`

## Capabilities

### New Capabilities

- `log-structured-output`: JSON-structured logs with OTel schema
- `log-correlation`: TraceId/SpanId propagation across service boundaries
- `log-audit`: Tamper-evident audit trail for sensitive operations
- `log-sampling`: Configurable head/tail sampling for cost control
- `log-enrichment`: Automatic context enrichment (tenant, user, request)
- `log-validation`: Schema validation for log output

### Modified Capabilities

- `observability`: Enhanced with structured logs, correlation, sampling
- `debugging`: Improved with consistent fields, searchable attributes
- `compliance`: Audit logging for LGPD, canonical requirements
- `monitoring`: Better alerting with structured fields
- `ml-readiness`: Structured logs enable LogAI-style anomaly detection

## Impact

### `biblia-model`

- Add logging to entity lifecycle callbacks (`@PrePersist`, `@PostLoad`, etc.)
- Standardize JPA/Hibernate SQL logging format
- Add structured logging for entity validation
- **Entity audit trail**: Uses existing `LogOperation` (ia-core-security-model) automatically via `CrudSecuredBaseService` — no additional code needed for CREATE/UPDATE/DELETE audit

### `biblia-service`

- Business rule evaluation logging with rule codes (RN001, RN002)
- Domain event publishing logging
- Service validator logging
- LLM agent interaction logging (prompts, responses, tools)

### `biblia-rest`

- HTTP request/response logging with correlation IDs
- Webhook processing logging (idempotency, HMAC validation)
- Exception handling logging with structured error codes
- OpenAPI documentation for log formats

### `biblia-view`

- Vaadin component interaction logging
- User action logging (navigation, form submissions)
- UI performance logging

### `biblia-grammar` / `biblia-nlp`

- ANTLR parsing logging
- NLP pipeline step logging
- LLM agent skill/tool execution logging

### `biblia-service-model`

- DTO conversion logging
- Specification filter logging
- Translator key resolution logging

### `biblia-test`

- Test execution logging with correlation to test runs
- Fixture/builder logging
- Coverage reporting integration

### Infrastructure

- **Logback/Log4j2**: JSON encoder configuration
- **Spring Boot**: Actuator log endpoints, loggers endpoint
- **Kubernetes/Docker**: Structured log output for log aggregation (ELK, Loki, Datadog)
- **OpenTelemetry Collector**: Optional sidecar for log forwarding

### ADRs to Reference

ADR-003 (Translator), ADR-005 (Domain Events), ADR-011 (Exceptions), ADR-014 (Javadoc), ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-025 (Resilience4j), ADR-040 (CAMPOS), ADR-051 (HTTP Semantics), ADR-053 (CDU), ADR-054 (RN)

### New ADRs Needed

- **ADR-XXX**: Log Data Model Standardization (adopt OpenTelemetry)
- **ADR-XXX**: Structured Logging Implementation (JSON + OTel semantic conventions)
- **ADR-XXX**: Correlation ID Propagation (W3C Trace Context)
- **ADR-XXX**: Audit Logging Pattern (compliance, immutability)
- **ADR-XXX**: Log Sampling Strategy (head/tail, adaptive)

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

### Related OpenSpec Changes

- **`lgpd-spec`** (unified LGPD compliance for ia-core + Biblia): `openspec/changes/lgpd-spec/` — provides LGPD audit logging requirements, `LogAcessoDados` entity, 7-year retention, dual-write audit (DB + immutable file). This change's `AUDIT_FILE` appender and `@AuditLog` dual-write implement the LGPD audit requirements defined in `lgpd-spec`.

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