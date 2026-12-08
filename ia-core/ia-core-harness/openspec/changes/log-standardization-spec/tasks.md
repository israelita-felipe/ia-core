# Tasks: Log Standardization Specification for Biblia

## 1. Decisões de Arquitetura e Preparação (Pré-requisitos)

- [ ] 1.1 Confirmar adoção do OpenTelemetry Log Data Model como schema canônico
- [ ] 1.2 Ler ADRs aplicáveis: ADR-003, ADR-005, ADR-011, ADR-014, ADR-018, ADR-019, ADR-025, ADR-040, ADR-051, ADR-053, ADR-054
- [ ] 1.3 Criar ADRs novos: Log Data Model Standardization, Structured Logging Implementation, Correlation ID Propagation, Audit Logging Pattern, Log Sampling Strategy
- [ ] 1.4 Definir estratégia de migração: dual-output (texto + JSON) por 3 sprints com feature flag
- [ ] 1.5 Decidir entre novo módulo `biblia-logging-common` vs estender `ia-core-logging`
- [ ] 1.6 Definir chaves HMAC para auditoria (rotação, armazenamento seguro em Vault/K8s secrets)
- [ ] 1.7 Definir taxas de amostragem por ambiente (dev: 100%, staging: 10%, prod: 1% INFO)

## 2. Módulo `biblia-logging-common` (Novo ou ia-core)

### 2.1 Estrutura Base

- [ ] 2.1.1 Criar `biblia-logging-common/pom.xml` com dependências (Logback, Logstash Encoder, Micrometer Tracing, Jackson)
- [ ] 2.1.2 Criar `StructuredLogger` wrapper com métodos tipados (info, warn, error, debug, trace)
- [ ] 2.1.3 Criar `LogContext` utilitário type-safe para MDC (traceId, spanId, parishId, userId, correlationId)
- [ ] 2.1.4 Criar `LogEnrichmentFilter` (Servlet/Reactive) para injeção automática de contexto
- [ ] 2.1.5 Criar `CorrelationIdFilter` com extração/geração W3C Trace Context

### 2.2 Auditoria

- [ ] 2.2.1 Criar `AuditLogger` com HMAC-SHA256 signing
- [ ] 2.2.2 Criar annotation `@AuditLog` com parâmetros (eventType, entityType, action, captureBefore/After)
- [ ] 2.2.3 Criar `AuditEvent` DTO com before/after state, metadata
- [ ] 2.2.4 Implementar `HmacSigner` com rotação de chaves
- [ ] 2.2.5 Configurar appender `AUDIT_FILE` separado no Logback

### 2.3 Amostragem

- [ ] 2.3.1 Criar `LogSampler` interface + implementações `HeadSampler`, `TailSampler`
- [ ] 2.3.2 Integrar com `StructuredLogger` para decisão de log/no-log
- [ ] 2.3.3 Configuração via `application.yml` (rates por nível, preserve errors/slow)

### 2.4 Validação e Testes

- [ ] 2.4.1 Criar `LogValidator` para validação de schema JSON em testes
- [ ] 2.4.2 Testes unitários: `StructuredLogger`, `LogContext`, `CorrelationIdFilter`, `AuditLogger`, `LogSampler`
- [ ] 2.4.3 Testes de integração: propagação trace_id em @Async, WebFlux, Feign
- [ ] 2.4.4 Benchmark: throughput sync vs async, overhead JSON vs texto

### 2.5 Configuração Logback/Programática

- [ ] 2.5.1 `LogbackConfigurer` programático para JSON + Async appenders
- [ ] 2.5.2 Perfis: `dev` (console colorido), `prod` (JSON file + async), `test` (memory appender)
- [ ] 2.5.3 Documentar variáveis de ambiente: `LOG_PATH`, `SERVICE_NAME`, `LOG_LEVEL`

## 3. Integração nos Módulos Existentes

### 3.1 `biblia-model`

- [ ] 3.1.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.1.2 Instrumentar entity listeners (`@PrePersist`, `@PostLoad`, etc.) com `StructuredLogger`
- [ ] 3.1.3 Configurar logging JPA/Hibernate: slow queries (>100ms), deadlocks
- [ ] 3.1.4 Adicionar `@AuditLog` em entidades sensíveis: `Dizimista`, `TransacaoArrecadacao`, `Sacramento`, `Usuario`
- [ ] 3.1.5 Testes: entity lifecycle logs, audit logs em persist/merge/remove

### 3.2 `biblia-service`

- [ ] 3.2.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.2.2 Instrumentar `BusinessRuleChain`: log código RN, resultado (PASS/FAIL), contexto
- [ ] 3.2.3 Instrumentar `DomainEventPublisher`: log event type, payload summary
- [ ] 3.2.4 Instrumentar `ServiceValidator`: log validator name, violations
- [ ] 3.2.5 Instrumentar LLM Agents: agent_name, prompt/completion tokens, tool_calls, latency
- [ ] 3.2.6 Adicionar `@AuditLog` em services críticos: `DizimoService`, `ArrecadacaoService`, `SacramentoService`, `UsuarioService`
- [ ] 3.2.7 Testes: rule evaluation logs, event publishing, audit trail

### 3.3 `biblia-rest`

- [ ] 3.3.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.3.2 Configurar `CorrelationIdFilter` (já em `biblia-logging-common`)
- [ ] 3.3.3 Instrumentar controllers: request/response logging com `StructuredLogger`
- [ ] 3.3.4 Instrumentar webhook handlers: gateway, event_type, idempotency_key, hmac_valid
- [ ] 3.3.5 Instrumentar exception handlers: structured error logging com error.type, error.message
- [ ] 3.3.6 Configurar sampling head-based para endpoints de alta volume
- [ ] 3.3.7 OpenAPI: documentar headers de correlação (`traceparent`, `x-correlation-id`)
- [ ] 3.3.8 Testes: MockMvc com validação de headers, correlation ID propagation, sampling

### 3.4 `biblia-view` (Vaadin)

- [ ] 3.4.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.4.2 Instrumentar navigation: view transitions, duration
- [ ] 3.4.3 Instrumentar form interactions: submit, validate, cancel, field changes
- [ ] 3.4.4 Instrumentar component interactions: clicks, value changes (seletivo)
- [ ] 3.4.5 Adicionar `@AuditLog` em views sensíveis: `TransacaoArrecadacaoPageView`, `SacramentoPageView`, `UsuarioPageView`
- [ ] 3.4.6 Testes: SpringUIUnitTest com validação de logs estruturados

### 3.5 `biblia-grammar` / `biblia-nlp`

- [ ] 3.5.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.5.2 Instrumentar ANTLR parsing: grammar, rule, input_length, parse_tree_depth, duration
- [ ] 3.5.3 Instrumentar NLP pipeline: stage, duration_ms, input/output summary
- [ ] 3.5.4 Instrumentar LLM Skills/Tools: skill_name, tokens, confidence, latency
- [ ] 3.5.5 Testes: parsing logs, pipeline logs, LLM interaction logs

### 3.6 `biblia-service-model`

- [ ] 3.6.1 Adicionar dependência `biblia-logging-common`
- [ ] 3.6.2 Instrumentar DTO mappers: conversion, validation
- [ ] 3.6.3 Instrumentar Specification builders: filter construction
- [ ] 3.6.4 Instrumentar Translator: key resolution, fallback

### 3.7 `biblia-test`

- [ ] 3.7.1 Adicionar `LogCaptureExtension` (JUnit 5) para capturar/validar logs em testes
- [ ] 3.7.2 Fixtures/builders para `AuditEvent`, `StructuredLogEntry`
- [ ] 3.7.3 Testes de cobertura: validar que todas as regras RN geram logs estruturados

## 4. Configuração e Deploy

### 4.1 Application.yml Base

- [ ] 4.1.1 `logging.structured.enabled=true`
- [ ] 4.1.2 `logging.json.enabled=true` (prod) / `false` (dev)
- [ ] 4.1.3 `logging.audit.enabled=true`
- [ ] 4.1.4 `logging.sampling.head.enabled=true` com rates por nível
- [ ] 4.1.5 `logging.sampling.tail.enabled=true` com preserve rules
- [ ] 4.1.6 `logging.enrichment.enabled=true` (tenant, user, request context)
- [ ] 4.1.7 Variáveis de ambiente: `LOG_PATH`, `SERVICE_NAME`, `HMAC_KEY_ID`, `HMAC_KEY_SECRET`

### 4.2 Kubernetes/Docker

- [ ] 4.2.1 Configurar stdout/stderr JSON para log aggregation (Loki/ELK/Datadog)
- [ ] 4.2.2 Sidecar OpenTelemetry Collector (opcional) para forwarding
- [ ] 4.2.3 Resource limits: memory para async appenders queue
- [ ] 4.2.4 Log rotation via k8s (não Logback) em produção

### 4.3 Observabilidade

- [ ] 4.3.1 Dashboards: log volume by level/service, error rate, latency p99
- [ ] 4.3.2 Alertas: error rate spike, audit log gaps, sampling effectiveness
- [ ] 4.3.3 Log-based metrics: business events (dizimo.confirmado, arrecadacao.pix.received)

## 5. Regras de Negócio (RN) - Conforme ADR-054

**Prefixo**: `LOG_`

- [ ] 5.1 `LOG_STRUCTURED_FORMAT_RN001` — Todos os logs em produção DEVEM ser JSON estruturado seguindo OTel schema
- [ ] 5.2 `LOG_CORRELATION_ID_RN002` — Todo request HTTP DEVE propagar trace_id/span_id via W3C Trace Context
- [ ] 5.3 `LOG_TENANT_CONTEXT_RN003` — Todo log DEVE conter parish_id (ou diocese_id para escopo diocesano)
- [ ] 5.4 `LOG_USER_CONTEXT_RN004` — Todo log em contexto autenticado DEVE conter user_id
- [ ] 5.5 `LOG_SEVERITY_MAPPING_RN005` — Níveis de log DEVEM mapear para OTel SeverityNumber (TRACE=1-4, DEBUG=5-8, INFO=9-12, WARN=13-16, ERROR=17-20, FATAL=21-24)
- [ ] 5.6 `LOG_AUDIT_IMMUTABLE_RN006` — Logs de auditoria DEVEM ser append-only com HMAC-SHA256, retenção 7 anos
- [ ] 5.7 `LOG_AUDIT_SENSITIVE_OPS_RN007` — Operações LGPD, financeiras, sacramentais DEVEM gerar audit log
- [ ] 5.8 `LOG_SAMPLING_HEAD_RN008` — Sampling head-based DEVE preservar 100% WARN/ERROR/FATAL, taxas configuráveis para DEBUG/INFO
- [ ] 5.9 `LOG_SAMPLING_TAIL_RN009` — Sampling tail-based DEVE preservar traces com erro e traces lentos (>5s)
- [ ] 5.10 `LOG_NO_PII_RN010` — Logs NÃO DEVEM conter PII (CPF, email, telefone) — usar hash ou tokenização
- [ ] 5.11 `LOG_NO_SECRETS_RN011` — Logs NÃO DEVEM conter secrets (senhas, tokens, chaves API) — sanitização obrigatória
- [ ] 5.12 `LOG_EVENT_NAME_RN012` — Todo log de negócio DEVE ter event_name padronizado (domínio.ação, ex: dizimo.confirmado)

## 6. Casos de Uso (CDU) - Conforme ADR-053

- [ ] 6.1 `CDU090-EmitirLogEstruturado` — Emitir log JSON com schema OTel
- [ ] 6.2 `CDU091-PropagarCorrelationId` — Propagar trace_id/span_id across service boundaries
- [ ] 6.3 `CDU092-EnriquecerContextoLog` — Injetar tenant, user, request context automaticamente
- [ ] 6.4 `CDU093-AuditarOperacaoSensivel` — Registrar audit log imutável para operações sensíveis
- [ ] 6.5 `CDU094-AmostrarLogs` — Aplicar sampling head/tail baseado em configuração
- [ ] 6.6 `CDU095-ValidarSchemaLog` — Validar conformidade do log com schema OTel
- [ ] 6.7 `CDU096-SanitizarLog` — Remover PII/secrets antes de emitir log

## 7. Testes de Isolamento e Validação

- [ ] 7.1 Teste: trace_id propagado em chamada REST síncrona (biblia-rest → biblia-service)
- [ ] 7.2 Teste: trace_id propagado em @Async / CompletableFuture
- [ ] 7.3 Teste: trace_id propagado em WebClient/Feign client
- [ ] 7.4 Teste: trace_id propagado em WebFlux (reativo)
- [ ] 7.5 Teste: usuário PAROQUIAL vê apenas logs da sua paróquia (via agregador)
- [ ] 7.6 Teste: usuário DIOCESANO vê logs consolidados da diocese
- [ ] 7.7 Teste: audit log gerado para operação financeira (confirmação dízimo, estorno)
- [ ] 7.8 Teste: audit log gerado para operação LGPD (consentimento, exclusão)
- [ ] 7.9 Teste: audit log gerado para operação sacramental (batismo, casamento, óbito)
- [ ] 7.10 Teste: HMAC válido em audit log; tampering detectado
- [ ] 7.11 Teste: sampling head-based reduz volume INFO/DEBUG em 99%
- [ ] 7.12 Teste: sampling tail-based preserva 100% traces com erro
- [ ] 7.13 Teste: PII não presente em logs (CPF, email, telefone hashados)
- [ ] 7.14 Teste: Secrets não presentes em logs (sanitização funcionando)
- [ ] 7.15 Teste: Performance — overhead < 5% com async appender
- [ ] 7.16 Teste: Schema validation — todos logs passam validação OTel

## 8. Documentação

- [ ] 8.1 Criar `specs/log-standardization/log-data-model.md` (schema OTel + extensões Biblia)
- [ ] 8.2 Criar `specs/log-standardization/implementation-guide.md` (como usar StructuredLogger, AuditLogger)
- [ ] 8.3 Criar `specs/log-standardization/patterns.md` (Standard, Audit, Sampling patterns)
- [ ] 8.4 Criar `specs/log-standardization/module-configs/` (config por módulo)
- [ ] 8.5 Criar `specs/log-standardization/migration.md` (guia de migração 4 fases)
- [ ] 8.6 Criar `specs/log-standardization/testing.md` (validação, benchmarks)
- [ ] 8.7 Atualizar `README.md` de cada módulo com seção "Logging"
- [ ] 8.8 Criar `docs/logging-migration-guide.md` para desenvolvedores
- [ ] 8.9 Registrar CDUs em `openspec/specs/log-standardization/cdus/`
- [ ] 8.10 Registrar RNs em `openspec/specs/log-standardization/rns/`

## 9. Verificação Final

- [ ] 9.1 `mvn clean install` sem erros em todos os módulos
- [ ] 9.2 `mvn test jacoco:report` com cobertura ≥ 85% em `biblia-logging-common` e módulos tocados
- [ ] 9.3 Validar logs JSON em ambiente de staging com agregador (Loki/ELK)
- [ ] 9.4 Verificar correlação end-to-end: UI → REST → Service → Model → DB
- [ ] 9.5 Verificar audit logs: integridade HMAC, retenção, acesso controlado
- [ ] 9.6 Verificar sampling: volume reduzido, errors preservados, traces lentos preservados
- [ ] 9.7 Verificar LGPD: zero PII/secrets em logs, audit trail completo
- [ ] 9.8 Revisão de código segundo ADR-035 (Code Review Guidelines)
- [ ] 9.9 Atualizar `openspec/specs/log-standardization-spec/spec.md` ao arquivar a change

## 10. Referências PDF (em `references/`)

- [ ] 10.1 Baixar: `2301.13415v1.pdf` (LogAI)
- [ ] 10.2 Baixar: `2304.11940v1.pdf` (MoniLog)
- [ ] 10.3 Baixar: `logging-patterns-europlop2024.pdf` (Cloud-Native Logging Patterns)
- [ ] 10.4 Baixar: `2406.07174v2.pdf` (LUNAR)
- [ ] 10.5 Baixar: `2310.01796v2.pdf` (LILAC)
- [ ] 10.6 Baixar: `2307.09950v2.pdf` (LogDiv)
- [ ] 10.7 Baixar: `2308.07085v1.pdf` (Hue)
- [ ] 10.8 Baixar: `2412.18012.pdf` (Extended Event Log)
- [ ] 10.9 Baixar: `2403.01975v1.pdf` (OCEL 2.0)
- [ ] 10.10 Baixar: `2406.05942.pdf` (SETC)

---

## 11. Integração e Evolução do `LogOperation` (ia-core-security)

### 11.1 Entender e Documentar Uso Atual

- [ ] 11.1.1 Mapear todos os services que usam `LogOperationService` via `CrudSecuredBaseServiceConfig`
- [ ] 11.1.2 Documentar fluxo automático: `SaveSecuredBaseService.performSave` → `logBeforeSave`/`logAfterSave`
- [ ] 11.1.3 Verificar entidades auditadas: quais DTOs passam por `logInsert`/`logUpdate`/`logDelete`
- [ ] 11.1.4 Validar que `LogOperation` já atende auditoria transacional de entidades (CREATE/UPDATE/DELETE)

### 11.2 Evolução do `LogOperationService` (ia-core-security-service)

- [ ] 11.2.1 Substituir `ThreadLocal<Map<String,Object>> context` por `LogContext` type-safe (novo módulo `ia-core-logging`)
- [ ] 11.2.2 Adicionar suporte a dual-write: método `saveWithDualWrite(LogOperationDTO, AuditEvent)` 
- [ ] 11.2.3 Implementar `@AuditLog` AOP interceptor que chama `AuditLogger.log()` (dual-write DB + File)
- [ ] 11.2.4 Adicionar campos OTel em `LogOperationDTO`: `traceId`, `spanId`, `eventName`, `severityNumber`
- [ ] 11.2.5 Manter compatibilidade: `LogOperation` continua funcionando para auditoria de entidades sem mudanças breaking

### 11.3 Integração com Novo Sistema de Logging

- [ ] 11.3.1 `StructuredLogger` usa `LogContext` (mesmo MDC que `LogOperationService` evoluído)
- [ ] 11.3.2 `AuditLogger` faz dual-write: `logOperationService.save()` + `AUDIT_FILE` appender
- [ ] 11.3.3 `@AuditLog` annotation processada por interceptor que enriquece com contexto OTel
- [ ] 11.3.4 Testes: auditoria de entidade gera `LogOperation` no banco E linha JSON no `AUDIT_FILE`

### 11.4 Migração de Logs de Entidade para Formato Estruturado

- [ ] 11.4.1 Logs de `LogOperationService.log.info("{}", saved)` → usar `StructuredLogger` com event_name
- [ ] 11.4.2 Adicionar `event_name` padrão: `entity.{operation}.{type}` (ex: `entity.create.Dizimista`)
- [ ] 11.4.3 Garantir que `trace_id`/`span_id` sejam incluídos nos logs de auditoria via MDC