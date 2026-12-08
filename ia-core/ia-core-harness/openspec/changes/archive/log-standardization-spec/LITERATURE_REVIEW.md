# Literature Review: Log Standardization for Biblia

## Executive Summary

This literature review synthesizes findings from 11 key academic papers and industry standards to define a log standardization specification for the `Biblia` project. The review covers structured logging, log data models, cloud-native logging patterns, log parsing/analysis, and observability standards.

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

**Biblia Adaptation**:
- Adopt as canonical schema for all modules
- Extend with `biblia.*` attributes for domain context (parish_id, user_id, transaction_id)
- Map SLF4J levels to OTel SeverityNumber (TRACE=1-4, DEBUG=5-8, INFO=9-12, WARN=13-16, ERROR=17-20, FATAL=21-24)
- Use W3C Trace Context for correlation ID propagation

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
- Enforce semantic conventions via shared library
- Add domain-specific conventions: `biblia.parish_id`, `biblia.dizimista_id`, `biblia.sacramento_type`
- Use `event_name` for domain events (e.g., `dizimo.confirmado`, `batismo.registrado`)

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
- Implement `CorrelationIdFilter` to extract/generate traceparent
- Propagate via HTTP headers in REST, Feign, WebClient
- Support in async contexts (@Async, CompletableFuture, Reactor)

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
- Mandatory fields: timestamp, level, trace_id, span_id, service.name, event_name, parish_id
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
- `@AuditLog` annotation on sensitive operations
- Immutable append-only audit log with HMAC-SHA256 integrity
- 7-year retention (LGPD compliance)
- Encrypted at rest (AES-256)
- Audited operations: financial (dízimo, arrecadação, estorno), sacramental (batismo, casamento, óbito), LGPD (consentimento, exclusão, portabilidade), configuração (gateway, paróquia, usuário)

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
- Partitioning by trace_id (distributed traces) or parish_id (tenant)
- Future: Enable LogAI-style anomaly detection on structured logs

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
- If parsing needed (legacy), use LLM-based parsers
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
| **Domain Attributes** | `biblia.parish_id`, `biblia.user_id`, `biblia.transaction_id`, `biblia.sacramento_type` |
| **Event Naming** | `{domain}.{action}` (e.g., `dizimo.confirmado`, `batismo.registrado`) |
| **Severity Mapping** | TRACE=1-4, DEBUG=5-8, INFO=9-12, WARN=13-16, ERROR=17-20, FATAL=21-24 |
| **Audit Fields** | `audit.hmac`, `audit.hmac_algorithm`, `audit.before`, `audit.after` |
| **Sampling Config** | Per-environment, per-level, head+tail |

### 6.3 Implementation Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    biblia-logging-common                     │
├─────────────────────────────────────────────────────────────┤
│  StructuredLogger  │  LogContext  │  CorrelationIdFilter    │
│  AuditLogger       │  LogSampler    │  LogValidator         │
│  LogEnrichmentFilter                                              │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ biblia-model  │    │ biblia-service│    │ biblia-rest   │
│ @EntityLifecycle│    │ @BusinessRule │    │ @Controller   │
│ @AuditLog     │    │ @DomainEvent  │    │ @Webhook      │
└───────────────┘    └───────────────┘    └───────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ biblia-view   │    │biblia-grammar │    │biblia-nlp     │
│ @Navigation   │    │ @Parsing      │    │ @Pipeline     │
│ @FormAction   │    │ @LLM-Skill    │    │ @LLM-Agent    │
└───────────────┘    └───────────────┘    └───────────────┘
                              │
                              ▼
                    ┌───────────────────┐
                    │  Log Aggregation  │
                    │  (Loki/ELK/Datadog)│
                    └───────────────────┘
```

### 6.4 Migration Strategy

| Phase | Duration | Focus | Success Criteria |
|---|---|---|---|
| 1. Foundation | 2 weeks | Library, config, filters | All modules compile with new deps |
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

**Key Recommendations for Biblia**:
1. **Adopt OTel Log Data Model** as canonical schema
2. **Implement three patterns** via shared library (`biblia-logging-common`)
3. **Enrich with domain context** (parish, user, business entities)
4. **Audit sensitive operations** with immutable HMAC-signed logs
5. **Sample intelligently** (head-based + tail-based)
6. **Enable future ML** by keeping logs structured from source

This specification positions Biblia for:
- **Immediate**: Better debugging, compliance, cost control
- **Near-term**: Distributed tracing, log-based metrics, alerting
- **Future**: AI/ML anomaly detection (LogAI-style), process mining (OCEL-style)

---