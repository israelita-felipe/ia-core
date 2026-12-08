# Design: Log Standardization Specification for ia-core

## 1. Contexto

O framework `ia-core` já possui infraestrutura de logging básica em uso:
- **Configuração base**: `application-actuator.yml` com Logback, padrão de log com `correlationId` via MDC, níveis por pacote
- **Auditoria de entidades**: Módulo `ia-core-security-model`/`ia-core-security-service` com `LogOperation` (entidade JPA) e `LogOperationService` para auditoria de CREATE/UPDATE/DELETE em banco de dados
- **Correlation ID**: Já propagado via MDC (`%X{correlationId}`) no pattern de log

**Gaps atuais**:
- Formato texto não estruturado (não JSON) — dificulta parsing automatizado
- Sem modelo de dados OpenTelemetry (sem TraceId/SpanId padrão W3C, sem SeverityNumber, sem Resource/InstrumentationScope)
- Auditoria apenas em banco (LogOperation), sem appender imutável JSON Lines com HMAC para compliance
- Sem sampling adaptativo (head/tail-based)
- Sem enriquecimento automático de contexto multi-tenant (tenant_id, user_id) nos logs de aplicação
- Sem biblioteca compartilhada `ia-core-logging` com auto-configuração

Esta change padroniza o logging no ia-core adotando **OpenTelemetry Log Data Model** como schema canônico, mantendo e evoluindo a infraestrutura existente. Projetos downstream (`biblia`, etc.) herdarão automaticamente via dependência `ia-core-logging`.

**Dependências:**
- Spring Boot 3.x com Micrometer Tracing
- Logback/Log4j2 como backend de logging
- ADRs do ia-core: ADR-003 Translator, ADR-005 Domain Events, ADR-011 Exceptions, ADR-018 Business Rule Chain, ADR-019 Service Validator, ADR-025 Resilience4j
- Infraestrutura existente: `LogOperation` (ia-core-security-model), `LogOperationService` (ia-core-security-service), `application-actuator.yml`

## 2. Decisões de Arquitetura

### D-01: Adotar OpenTelemetry Log Data Model como Schema Canônico

**Decisão**: Todos os logs estruturados seguem o modelo de dados OpenTelemetry (Timestamp, TraceId, SpanId, TraceFlags, SeverityText, SeverityNumber, Body, Resource, InstrumentationScope, Attributes, EventName).

**Rationale**: 
- Padronização da indústria (CNCF graduated project)
- Interoperabilidade com ELK, Loki, Datadog, Jaeger, Tempo
- Base para LogAI, MoniLog, e futuras análises ML
- Semantic Conventions fornecem nomenclatura consistente

**Consequência**: Migração gradual de logs texto para JSON estruturado; dual-output durante transição. Mantém compatibilidade com `LogOperation` existente para auditoria em banco.

### D-02: JSON como Formato de Serialização Primário

**Decisão**: Logs em produção usam JSON com Logstash Logback Encoder (Logback) ou JSONLayout (Log4j2). Desenvolvimento pode usar formato texto colorido.

**Rationale**: 
- Parsing automatizado por agregadores
- Schema validation possível
- Extensível com campos customizados

### D-03: Correlação via W3C Trace Context (Evolução do correlationId atual)

**Decisão**: Propagar `traceparent` e `tracestate` headers HTTP; injetar TraceId/SpanId em MDC para inclusão automática em logs. Substitui o `correlationId` atual por `trace_id` (W3C) mantendo alias `correlation_id` para compatibilidade.

**Implementação**:
- `CorrelationIdFilter` (Servlet) / `CorrelationIdInterceptor` (Spring MVC/WebFlux) — evolui o filtro atual
- `MDC.put("trace_id", traceId)`, `MDC.put("span_id", spanId)`, `MDC.put("correlation_id", traceId)` (alias)
- Micrometer Tracing + Spring Cloud Sleuth (compat) para instrumentação automática
- Integração com `LogContext` type-safe do `ia-core-logging`

### D-04: Três Padrões de Logging (Cloud-Native Patterns)

**Decisão**: Implementar os três padrões do EuroPLoP 2024:

1. **Standard Logging**: Formato consistente em todos os serviços/teams (JSON OTel)
2. **Audit Logging**: Ações sensíveis em store imutável (JSON Lines + HMAC) — **complementa** `LogOperation` em banco
3. **Log Sampling**: Head-based (baixo overhead) + Tail-based (correlação preservada)

**Configuração**: `application.yml` com profiles `logging.standard`, `logging.audit`, `logging.sampling`

### D-05: Enriquecimento Automático de Contexto

**Decisão**: `LogEnrichmentFilter` injeta automaticamente:
- `tenant_id` (tenant do contexto — generaliza `parish_id` do biblia)
- `user_id` (usuário autenticado)
- `request_id` / `correlation_id` (trace_id W3C)
- `service_name` (nome do módulo/spring.application.name)
- `deployment_env` (dev/staging/prod)

**Rationale**: Elimina boilerplate; garante consistência; facilita debugging multi-tenant. Evolui o `ThreadLocal<Map>` do `LogOperationService`.

### D-06: Auditoria Dupla: Banco (LogOperation) + Arquivo Imutável (JSON Lines + HMAC)

**Decisão**: 
- **Banco**: Mantém `LogOperation` (ia-core-security-model) para auditoria transacional, queryável, integrada ao domínio
- **Arquivo**: Novo appender `AUDIT_FILE` (JSON Lines, HMAC, retenção 7 anos, criptografia) para compliance LGPD, imutabilidade, exportação

**Operações auditadas (arquivo)**: 
- Autenticação/autorização (login, logout, token refresh, acesso negado)
- Transações financeiras (quando houver módulo financeiro no ia-core)
- LGPD: consentimento, exclusão, portabilidade
- Configurações de sistema (gateways, tenants, usuários, roles)
- Operações críticas marcadas com `@AuditLog`

**Integração**: `@AuditLog` annotation dispara ambos: persiste `LogOperation` no banco E escreve no appender `AUDIT_FILE`.

### D-07: Amostragem Adaptativa (Log Sampling)

**Decisão**: Duas camadas:
- **Head-based** (Logger): Probabilidade fixa por nível (DEBUG=10%, INFO=1%, WARN=100%, ERROR=100%)
- **Tail-based** (Aggregator): Preserva traces com erro; amostra traces saudáveis

**Configuração**: `logging.sampling.head.rate-by-level`, `logging.sampling.tail.error-preservation=true`

### D-08: Biblioteca Compartilhada `ia-core-logging` (Novo Módulo)

**Decisão**: Novo módulo `ia-core-logging` com:
- `StructuredLogger` wrapper (SLF4J + campos OTel)
- `LogContext` (MDC helpers type-safe) — evolui `ThreadLocal<Map>` do `LogOperationService`
- `AuditLogger` (append-only, HMAC, dual-write: banco + arquivo)
- `LogSampler` (head/tail)
- `LogValidator` (schema validation em testes)
- Configuração Logback/Log4j2 programática
- Auto-configuração Spring Boot (`LoggingAutoConfiguration`)

**Rationale**: DRY; configuração centralizada; versionamento conjunto; testes compartilhados; herança automática por projetos downstream.

## 3. Modelo de Dados (OpenTelemetry Log Record)

```json
{
  "timestamp": "2026-10-09T20:39:54.123Z",
  "observed_timestamp": "2026-10-09T20:39:54.124Z",
  "trace_id": "0af7651916cd43dd8448eb211c80319c",
  "span_id": "b7ad6b7169203331",
  "trace_flags": "01",
  "severity_text": "INFO",
  "severity_number": 9,
  "body": "Transação processada com sucesso",
  "resource": {
    "service.name": "ia-core-service",
    "service.namespace": "ia-core",
    "service.instance.id": "ia-core-service-7d4b8c9f6-x2k9p",
    "cloud.provider": "aws",
    "cloud.region": "sa-east-1",
    "host.name": "ip-10-0-1-42",
    "process.pid": 1234,
    "process.executable.name": "java"
  },
  "instrumentation_scope": {
    "name": "com.ia.core.service.exemplo.ExemploService",
    "version": "2.1.0"
  },
  "attributes": {
    "ia.core.tenant_id": "TENANT_001",
    "ia.core.user_id": "USER_12345",
    "ia.core.transaction_id": "TRA_98765",
    "ia.core.operation": "processar",
    "ia.core.result": "SUCCESS",
    "http.request.method": "POST",
    "http.route": "/api/exemplo/{id}/processar",
    "http.response.status_code": 200,
    "error.type": "",
    "error.message": ""
  },
  "event_name": "exemplo.processado"
}
```

### Mapeamento de Severidade (OTel SeverityNumber)

| OTel SeverityNumber | Texto | Uso em ia-core |
|---|---|---|
| 1-4 | TRACE | Debug detalhado (SQL params, payloads) |
| 5-8 | DEBUG | Debug geral (fluxo, decisões) |
| 9-12 | INFO | Eventos de negócio (confirmações, criação) |
| 13-16 | WARN | Situações anômalas recuperáveis (retry, fallback) |
| 17-20 | ERROR | Falhas de negócio (regra violada, gateway down) |
| 21-24 | FATAL | Falhas críticas (sistema indisponível, data loss) |

### Atributos Semânticos Obrigatórios (OTel + ia-core)

| Atributo | Obrigatório | Descrição | Origem |
|---|---|---|---|
| `service.name` | ✅ | Nome do módulo (ia-core-service, ia-core-rest, etc.) | `spring.application.name` |
| `service.namespace` | ✅ | `ia-core` | Constante |
| `service.instance.id` | ✅ | Pod/container ID | `HOSTNAME` / K8s |
| `trace_id` | ✅ | W3C Trace Context | `traceparent` header / gerado |
| `span_id` | ✅ | W3C Trace Context | `traceparent` header / gerado |
| `ia.core.tenant_id` | ✅* | ID do tenant (multi-tenant) | `TenantContext` / JWT claim |
| `ia.core.user_id` | ✅* | ID do usuário autenticado | `SecurityContext` / JWT claim |
| `ia.core.correlation_id` | ✅ | Alias para trace_id (compat) | MDC `correlationId` atual |
| `http.request.method` | ✅* | Para endpoints REST | `HttpServletRequest` |
| `http.route` | ✅* | Template da rota Spring | `HandlerMapping` |
| `http.response.status_code` | ✅* | Status HTTP | `HttpServletResponse` |
| `error.type` | ✅* | Classe da exceção | Exception handler |
| `error.message` | ✅* | Mensagem da exceção | Exception handler |
| `event_name` | ✅ | Nome do evento de domínio (ex: `exemplo.processado`) | Código da aplicação |

*Conforme aplicável ao contexto

## 4. Configuração por Módulo (ia-core)

### `ia-core-model` (Entidades JPA, BaseEntity, TSID)

```yaml
logging:
  ia.core.model:
    level: INFO
    fields:
      - entity.lifecycle: CREATE, UPDATE, DELETE, LOAD
      - entity.validation: jakarta.validation results
      - jpa.sql: slow queries (>100ms), deadlocks
    audit:
      - entity: BaseEntity, Entidades com @AuditLog
        operations: [CREATE, UPDATE, DELETE]
        # Usa LogOperation (banco) + AUDIT_FILE (arquivo imutável)
```

### `ia-core-service` (Serviços de Negócio, Regras, Validadores, LLM Agents)

```yaml
logging:
  ia.core.service:
    level: INFO
    fields:
      - business.rule: code (RN001), result (PASS/FAIL), context
      - domain.event: published, payload summary
      - llm.agent: agent_name, prompt_tokens, completion_tokens, tool_calls
      - service.validator: validator_name, violations_count
    audit:
      - service: *Service com @AuditLog
        methods: [salvar, atualizar, excluir, processar]
        # Dual-write: LogOperation (banco) + AUDIT_FILE (arquivo)
```

### `ia-core-rest` (Endpoints HTTP, Controllers, Exception Handlers)

```yaml
logging:
  ia.core.rest:
    level: INFO
    fields:
      - http.request: method, route, headers (sanitized), query_params
      - http.response: status, latency_ms, response_size_bytes
      - webhook: gateway, event_type, idempotency_key, hmac_valid
      - exception: type, message, stack_trace (ERROR+), handled_by
    sampling:
      head:
        info_rate: 0.01
        debug_rate: 0.1
      tail:
        preserve_errors: true
        preserve_slow: ">5s"
```

### `ia-core-view` (Vaadin UI, MVVM Components)

```yaml
logging:
  ia.core.view:
    level: INFO
    fields:
      - ui.navigation: view_name, previous_view, duration_ms
      - ui.form: form_name, action (submit, cancel, validate), fields_changed
      - ui.component: component_type, interaction (click, value_change)
      - ui.error: component, error_message, stack_trace
    audit:
      - view: *PageView, *FormView com @AuditLog
        actions: [visualizar, editar, exportar, imprimir]
```

### `ia-core-grammar` / `ia-core-nlp` (Processamento NLP, ANTLR, Skills)

```yaml
logging:
  ia.core.nlp:
    level: DEBUG
    fields:
      - nlp.pipeline: stage (tokenize, parse, extract, classify), duration_ms
      - antlr.parsing: grammar, rule, input_length, parse_tree_depth
      - llm.skill: skill_name, input_tokens, output_tokens, confidence
      - grammar.query: reference, parsed_entities, resolution
```

### `ia-core-security` (Autenticação, Autorização, Auditoria Existente)

```yaml
logging:
  ia.core.security:
    level: INFO
    fields:
      - auth.event: login, logout, token_refresh, access_denied
      - auth.user: user_id, username, roles, tenant_id
      - auth.token: type (JWT, API_KEY), expiry, scopes
    audit:
      - operations: [LOGIN, LOGOUT, TOKEN_REFRESH, ACCESS_DENIED, PASSWORD_CHANGE, ROLE_ASSIGN]
        # Já usa LogOperation (banco) — adiciona AUDIT_FILE (arquivo imutável)
```

### `ia-core-resilience4j` / `ia-core-quartz` / `ia-core-communication` / `ia-core-flyway` / `ia-core-report`

```yaml
logging:
  ia.core.resilience4j:
    level: INFO
    fields:
      - circuitbreaker: name, state, failure_rate, buffered_calls
      - ratelimiter: name, available_permissions, wait_time_ms
      - bulkhead: name, available_concurrent_calls, max_wait_time
      - retry: name, attempt, max_attempts, wait_interval
      - timelimiter: name, timeout_duration, cancelled

  ia.core.quartz:
    level: INFO
    fields:
      - job.execution: job_name, trigger, duration_ms, result (SUCCESS/FAILURE)
      - job.scheduling: job_name, next_fire_time, misfire_policy

  ia.core.communication:
    level: INFO
    fields:
      - email: template, recipient, status, provider
      - sms: template, recipient, status, provider
      - push: device_token, template, status

  ia.core.flyway:
    level: INFO
    fields:
      - migration: version, description, checksum, duration_ms, success

  ia.core.report:
    level: INFO
    fields:
      - report.generation: report_name, format, duration_ms, record_count
      - report.export: format, destination, status
```

## 5. Implementação Técnica

### 5.1 Configuração Atual (Referência)

O `application-actuator.yml` já define:
```yaml
logging:
  level:
    root: INFO
    com.ia.core: INFO
    org.springframework: WARN
    org.hibernate: ERROR
  file:
    name: logs/ia-core-apps.log
    max-size: 100MB
    max-history: 30
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId}] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId}] %-5level %logger{36} - %msg%n"
```

### 5.2 Dependências Maven (Novo Módulo `ia-core-logging`)

```xml
<!-- ia-core-logging/pom.xml -->
<dependencies>
    <!-- SLF4J API -->
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
    </dependency>
    
    <!-- Logback Classic + Logstash Encoder -->
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
    </dependency>
    <dependency>
        <groupId>net.logstash.logback</groupId>
        <artifactId>logstash-logback-encoder</artifactId>
        <version>7.4</version>
    </dependency>
    
    <!-- Micrometer Tracing (correlation) -->
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-tracing-bridge-brave</artifactId>
    </dependency>
    <dependency>
        <groupId>io.zipkin.reporter2</groupId>
        <artifactId>zipkin-reporter-brave</artifactId>
    </dependency>
    
    <!-- Context Propagation -->
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-micrometer</artifactId>
    </dependency>
    
    <!-- JSON Processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    <dependency>
        <groupId>com.fasterxml.jackson.datatype</groupId>
        <artifactId>jackson-datatype-jsr310</artifactId>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 5.3 Logback Configuration (`logback-spring.xml`) — Evolução

O `ia-core-logging` fornece `LoggingAutoConfiguration` que programa este Logback, substituindo a configuração YAML atual por uma mais completa com JSON estruturado, dual-output (dev/prod), e appender de auditoria imutável.

```xml
<configuration>
    <!-- Properties -->
    <property name="LOG_PATTERN" value="%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX} [%thread] %-5level %logger{36} - %msg%n"/>
    <property name="JSON_PATTERN" value=""/>
    
    <!-- Standard Console Appender (dev) -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>
    </appender>
    
    <!-- Structured JSON Appender (prod) -->
    <appender name="JSON_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH:-/var/log/ia-core}/application.json</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH:-/var/log/ia-core}/application.%d{yyyy-MM-dd}.%i.json.gz</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
            <totalSizeCap>3GB</totalSizeCap>
        </rollingPolicy>
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdcKeyNames>trace_id,span_id,tenant_id,user_id,correlation_id</includeMdcKeyNames>
            <fieldNames>
                <timestamp>@timestamp</timestamp>
                <message>message</message>
                <logger>logger_name</logger>
                <thread>thread_name</thread>
                <level>level</level>
                <levelValue>level_value</levelValue>
            </fieldNames>
            <customFields>{"service.name":"${SERVICE_NAME:-ia-core}","service.namespace":"ia-core"}</customFields>
        </encoder>
    </appender>
    
    <!-- Audit Log Appender (immutable, HMAC) — complementa LogOperation em banco -->
    <appender name="AUDIT_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH:-/var/log/ia-core}/audit.json</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH:-/var/log/ia-core}/audit.%d{yyyy-MM-dd}.%i.json.gz</fileNamePattern>
            <maxFileSize>50MB</maxFileSize>
            <maxHistory>2555</maxHistory> <!-- 7 anos -->
            <totalSizeCap>50GB</totalSizeCap>
        </rollingPolicy>
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdcKeyNames>trace_id,span_id,tenant_id,user_id,audit_event_type,audit_entity_id</includeMdcKeyNames>
            <customFields>{"service.name":"${SERVICE_NAME:-ia-core}","service.namespace":"ia-core","log.type":"audit"}</customFields>
        </encoder>
    </appender>
    
    <!-- Async Wrappers for Performance -->
    <appender name="ASYNC_JSON" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>8192</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <neverBlock>true</neverBlock>
        <appender-ref ref="JSON_FILE"/>
    </appender>
    
    <appender name="ASYNC_AUDIT" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>4096</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <neverBlock>true</neverBlock>
        <appender-ref ref="AUDIT_FILE"/>
    </appender>
    
    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="ASYNC_JSON"/>
    </root>
    
    <!-- Audit Logger (separate hierarchy) -->
    <logger name="AUDIT" level="INFO" additivity="false">
        <appender-ref ref="ASYNC_AUDIT"/>
    </logger>
    
    <!-- Module-specific levels -->
    <logger name="com.ia.core.model" level="INFO"/>
    <logger name="com.ia.core.service" level="INFO"/>
    <logger name="com.ia.core.rest" level="INFO"/>
    <logger name="com.ia.core.view" level="INFO"/>
    <logger name="com.ia.core.grammar" level="DEBUG"/>
    <logger name="com.ia.core.nlp" level="DEBUG"/>
    <logger name="com.ia.core.security" level="INFO"/>
    
    <!-- Hibernate SQL (slow query logging via datasource-proxy) -->
    <logger name="org.hibernate.SQL" level="WARN"/>
    <logger name="org.hibernate.type.descriptor.sql.BasicBinder" level="WARN"/>
</configuration>
```

### 5.4 Correlation ID Filter — Evolução do Filtro Atual

O `application-actuator.yml` já usa `%X{correlationId}` no pattern. Este filtro evolui para suportar W3C `traceparent`/`tracestate` mantendo compatibilidade com `correlationId` existente.

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {
    
    private static final String TRACE_PARENT_HEADER = "traceparent";
    private static final String TRACE_STATE_HEADER = "tracestate";
    private static final String CORRELATION_ID_HEADER = "x-correlation-id";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        String traceId = extractTraceId(request);
        String spanId = extractSpanId(request);
        
        try (var scope = LogContext.withTraceId(traceId).withSpanId(spanId).open()) {
            // Adiciona headers de resposta para propagação
            response.addHeader(CORRELATION_ID_HEADER, traceId); // compatibilidade
            response.addHeader(TRACE_PARENT_HEADER, buildTraceParent(traceId, spanId));
            
            filterChain.doFilter(request, response);
        }
    }
    
    private String extractTraceId(HttpServletRequest request) {
        String traceParent = request.getHeader(TRACE_PARENT_HEADER);
        if (traceParent != null && traceParent.matches("^[0-9a-f]{2}-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}$")) {
            return traceParent.split("-")[1]; // version-trace-id-parent-flags
        }
        // Fallback: correlationId header legado ou gera novo
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId != null && correlationId.matches("^[0-9a-f]{32}$")) {
            return correlationId;
        }
        // Gera novo trace-id se não presente
        return UUID.randomUUID().toString().replace("-", "").toLowerCase();
    }
    
    private String extractSpanId(HttpServletRequest request) {
        String traceParent = request.getHeader(TRACE_PARENT_HEADER);
        if (traceParent != null && traceParent.matches("^[0-9a-f]{2}-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}$")) {
            return traceParent.split("-")[2];
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toLowerCase();
    }
    
    private String buildTraceParent(String traceId, String spanId) {
        return String.format("00-%s-%s-01", traceId, spanId);
    }
}
```

### 5.5 Structured Logger Wrapper — Nova API no `ia-core-logging`

Wrapper type-safe sobre SLF4J que injeta campos OTel via MDC. Evolui o uso direto de `log.info(...)` e o `ThreadLocal<Map>` do `LogOperationService`.

```java
@Slf4j
public class StructuredLogger {
    
    private final Logger delegate;
    private final String instrumentationScope;
    
    public StructuredLogger(Class<?> clazz) {
        this.delegate = LoggerFactory.getLogger(clazz);
        this.instrumentationScope = clazz.getName();
    }
    
    public void info(String eventName, String message, Object... keyValues) {
        logWithContext(Level.INFO, 9, eventName, message, keyValues);
    }
    
    public void warn(String eventName, String message, Object... keyValues) {
        logWithContext(Level.WARN, 13, eventName, message, keyValues);
    }
    
    public void error(String eventName, String message, Throwable throwable, Object... keyValues) {
        logWithContext(Level.ERROR, 17, eventName, message, keyValues);
        if (throwable != null) {
            MDC.put("error.type", throwable.getClass().getName());
            MDC.put("error.message", throwable.getMessage());
            delegate.error(message, throwable);
            MDC.remove("error.type");
            MDC.remove("error.message");
        }
    }
    
    public void debug(String eventName, String message, Object... keyValues) {
        logWithContext(Level.DEBUG, 5, eventName, message, keyValues);
    }
    
    public void trace(String eventName, String message, Object... keyValues) {
        logWithContext(Level.TRACE, 1, eventName, message, keyValues);
    }
    
    private void logWithContext(Level level, int severityNumber, String eventName, String message, Object[] keyValues) {
        Map<String, Object> attributes = buildAttributes(keyValues);
        attributes.put("event_name", eventName);
        attributes.put("severity_number", severityNumber);
        attributes.put("instrumentation_scope", instrumentationScope);
        
        // Adiciona ao MDC para encoder JSON
        attributes.forEach((k, v) -> MDC.put(k, String.valueOf(v)));
        
        try {
            switch (level.toInt()) {
                case Level.INFO_INT -> delegate.info(message);
                case Level.WARN_INT -> delegate.warn(message);
                case Level.ERROR_INT -> delegate.error(message);
                case Level.DEBUG_INT -> delegate.debug(message);
                case Level.TRACE_INT -> delegate.trace(message);
            }
        } finally {
            attributes.keySet().forEach(MDC::remove);
        }
    }
    
    private Map<String, Object> buildAttributes(Object[] keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i + 1 < keyValues.length) {
                map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
            }
        }
        return map;
    }
}
```

**Uso recomendado (substitui `log.info(...)`):**
```java
// Antes
log.info("Dízimo confirmado: dizimistaId={}, valor={}", dizimistaId, valor);

// Depois (StructuredLogger injetado via construtor)
structuredLogger.info("dizimo.confirmado", "Dízimo confirmado", 
    "dizimista_id", dizimistaId, 
    "valor", valor,
    "payment_method", "PIX");
```

### 5.6 Audit Logger — Dual-Write: LogOperation (Banco) + AUDIT_FILE (Arquivo Imutável)

Integra com `LogOperationService` existente (ia-core-security-service) e adiciona appender `AUDIT_FILE` para compliance LGPD.

```java
@Component
public class AuditLogger {
    
    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("AUDIT");
    private final HmacSigner hmacSigner;
    private final LogOperationService logOperationService; // existente
    
    public void log(AuditEvent event) {
        // 1. Persiste no banco via LogOperation existente (transacional, queryável)
        LogOperationDTO logOperation = toLogOperationDTO(event);
        logOperationService.save(logOperation);
        
        // 2. Escreve no arquivo imutável (compliance, exportação, HMAC)
        Map<String, Object> auditData = Map.of(
            "audit.timestamp", Instant.now().toString(),
            "audit.event_type", event.getEventType(),
            "audit.entity_type", event.getEntityType(),
            "audit.entity_id", event.getEntityId(),
            "audit.actor_id", SecurityContextUtil.getCurrentUserId(),
            "audit.actor_role", SecurityContextUtil.getCurrentUserRole(),
            "audit.tenant_id", TenantContext.getCurrentTenantId(), // generaliza parish_id
            "audit.action", event.getAction(),
            "audit.before", event.getBeforeState(),
            "audit.after", event.getAfterState(),
            "audit.metadata", event.getMetadata()
        );
        
        // Adiciona HMAC para integridade
        String payload = JsonUtil.toJson(auditData);
        String hmac = hmacSigner.sign(payload);
        auditData.put("audit.hmac", hmac);
        auditData.put("audit.hmac_algorithm", "HmacSHA256");
        
        // Log via MDC para encoder JSON
        auditData.forEach((k, v) -> MDC.put(k, String.valueOf(v)));
        try {
            AUDIT_LOG.info("Audit event: {}", event.getEventType());
        } finally {
            auditData.keySet().forEach(MDC::remove);
        }
    }
    
    private LogOperationDTO toLogOperationDTO(AuditEvent event) {
        return LogOperationDTO.builder()
            .dateTimeOperation(LocalDateTime.now())
            .oldValue(event.getBeforeState())
            .newValue(event.getAfterState())
            .operation(OperationEnum.valueOf(event.getAction()))
            .type(event.getEntityType())
            .valueId(event.getEntityId())
            .userCode(SecurityContextUtil.getCurrentUserId())
            .userName(SecurityContextUtil.getCurrentUserName())
            .build();
    }
}

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {
    String eventType() default "";
    String entityType() default "";
    String action() default "";
    boolean captureBefore() default true;
    boolean captureAfter() default true;
}
```

**Integração com `@AuditLog` annotation:**
- Interceptor AOP processa a annotation
- Chama `AuditLogger.log()` que faz dual-write
- `LogOperation` no banco para queries/relatórios
- `AUDIT_FILE` (JSON Lines + HMAC) para compliance/exportação

### 5.6 Log Sampling Configuration

```yaml
# application.yml
logging:
  sampling:
    head:
      enabled: true
      rates:
        TRACE: 0.10
        DEBUG: 0.10
        INFO: 0.01
        WARN: 1.0
        ERROR: 1.0
        FATAL: 1.0
    tail:
      enabled: true
      preserve:
        - error_traces: true
        - slow_traces: ">5000ms"  # 5 segundos
        - high_cardinality_attributes: ["user_id", "transaction_id"]
```

## 6. Matriz de Escopo Multi-Tenant

```mermaid
flowchart TD
    A[Request com JWT] --> B{Scope GLOBAL/TENANT?}
    B -->|Global (admin)| C[Log: tenant_id = * ou ALL]
    B -->|Tenant específico| D[Log: tenant_id = contexto atual]
    C --> E[Logger: tenant_id = *]
    D --> F[Logger: tenant_id = TENANT_001]
    E --> G[Agregador: filtro por tenant/global]
    F --> H[Agregador: filtro por tenant]
```

**RLS (Row Level Security) em logs**: Não aplicável diretamente, mas agregador (Loki/ELK) deve enforçar tenant isolation via labels. Generaliza o `parish_id` do biblia para `tenant_id` no ia-core.

## 7. Estratégia de Migração (ia-core)

### Fase 1: Fundação (Semana 1-2)
- [ ] Criar módulo `ia-core-logging` com `LoggingAutoConfiguration`
- [ ] Configurar Logback JSON encoder (LogstashEncoder) programaticamente
- [ ] Implementar `CorrelationIdFilter` evoluindo o filtro atual (suporta W3C traceparent + correlationId legado)
- [ ] Adicionar dependência `ia-core-logging` em todos os módulos ia-core
- [ ] Configurar `LogContext` type-safe (substitui `ThreadLocal<Map>` do `LogOperationService`)

### Fase 2: Estruturação (Semana 3-4)
- [ ] Substituir `log.info("...")` por `structuredLogger.info(eventName, message, keyValues)` nos módulos
- [ ] Padronizar campos OTel (trace_id, span_id, severity_number, event_name, resource, instrumentation_scope)
- [ ] Implementar `LogEnrichmentFilter` para injetar tenant_id, user_id, service_name, deployment_env automaticamente
- [ ] Atualizar `application-actuator.yml` para usar configuração do `ia-core-logging` (feature flag para dual-output)

### Fase 3: Auditoria (Semana 5-6)
- [ ] Implementar `AuditLogger` com dual-write: `LogOperation` (banco, existente) + `AUDIT_FILE` (arquivo imutável, novo)
- [ ] Estender `@AuditLog` annotation para disparar dual-write via interceptor AOP
- [ ] Identificar operações sensíveis no ia-core: auth (login, logout, token_refresh, access_denied), LGPD, configurações de sistema
- [ ] Configurar appender `AUDIT_FILE` com HMAC, retenção 7 anos, criptografia
- [ ] Testes de integridade e imutabilidade

### Fase 4: Amostragem (Semana 7)
- [ ] Implementar `LogSampler` (head-based) no `ia-core-logging`
- [ ] Configurar taxas por nível/ambiente via `application.yml`
- [ ] Integrar com agregador (Loki/ELK) para tail-based sampling

### Fase 5: Validação e Documentação (Semana 8)
- [ ] Testes de formato JSON (schema validation via `LogValidator`)
- [ ] Testes de correlação (trace_id propagado em @Async, WebFlux, Reactor)
- [ ] Benchmarks de performance (async vs sync, overhead JSON)
- [ ] Documentação de migração para equipes (guia de substituição log.info → structuredLogger)
- [ ] Linting rules (SpotBugs/Checkstyle) para logging padronizado
- [ ] Publicar `ia-core-logging` no registry interno para consumo por projetos downstream (biblia, etc.)

## 8. Riscos e Mitigações

| # | Risco | Severidade | Mitigação |
|---|---|---|---|
| R1 | Quebra parsers de log existentes | 🔴 | Dual output (texto + JSON) por 3 sprints; feature flag |
| R2 | Overhead JSON serialization | 🟠 | AsyncAppender (queue 8k); sampling; lazy evaluation |
| R3 | TraceId não propagado em @Async/Reactivo | 🟠 | `ContextPropagation` library; `ThreadLocal` wrapper; testes |
| R4 | Volume de logs aumenta custos | 🟠 | Sampling head/tail; field filtering; retention policies |
| R5 | Adoção inconsistente entre times | 🟡 | Shared library; auto-config; code review checklist; linting |
| R6 | Nomes de campos inconsistentes | 🟡 | OTel Semantic Conventions enforcadas via biblioteca compartilhada |
| R7 | Lacunas LGPD em audit logs | 🔴 | Design append-only; criptografia; retenção 7 anos; acesso controlado |

## 9. Referências

- **ADRs**: ADR-003, ADR-005, ADR-011, ADR-014, ADR-018, ADR-019, ADR-025, ADR-040, ADR-051, ADR-053, ADR-054
- **Novos ADRs necessários**: Log Data Model, Structured Logging, Correlation ID, Audit Logging, Log Sampling
- **Papers arXiv**: Ver `proposal.md` seção References
- **Especificações**: OpenTelemetry Log Data Model, Semantic Conventions, W3C Trace Context

---