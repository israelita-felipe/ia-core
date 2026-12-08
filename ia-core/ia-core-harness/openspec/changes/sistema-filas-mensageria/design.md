# Design: Sistema de Filas e Mensageria

## Arquitetura

### Estrutura de Módulos (5-layer pattern)

```
biblia-messaging/
├── biblia-messaging-model/              # JPA entities (outbox, inbox, dlq)
│   ├── MessageOutboxEntity
│   ├── MessageInboxEntity
│   ├── MessageDLQEntity
│   ├── MessageOutboxHeaderEntity
│   ├── MessageInboxHeaderEntity
│   └── MessageDLQHeaderEntity
├── biblia-messaging-service-model/      # DTOs e requests
│   ├── MessageOutboxDTO
│   ├── MessageInboxDTO
│   ├── MessageDLQDTO
│   ├── PublishMessageRequest
│   ├── ReplayMessageRequest
│   └── mappers (MapStruct)
├── biblia-messaging-service/            # Business logic
│   ├── MessageOutboxService
│   ├── MessageInboxService
│   ├── MessageRetryService
│   ├── DeadLetterQueueService
│   ├── validators/ (Service Validator Pattern - ADR-019)
│   └── rules/ (Business Rule Chain - ADR-018)
├── biblia-messaging-rest/               # REST controllers
│   ├── MessageOutboxController
│   ├── MessageInboxController
│   ├── MessageRetryController
│   └── DeadLetterQueueController
└── biblia-messaging-view/               # Vaadin views (opcional, Fase 2)
    ├── OutboxMonitorView
    ├── InboxMonitorView
    └── DLQManagementView
```

### Diagrama de Fluxo

```mermaid
graph TD
    A[Service de Negócio] -->|Publica| B[MessageOutbox]
    B -->|Transactional| C[Banco de Dados]
    B -->|Domain Event| D[Outbox Processor]
    D -->|Lê| B
    D -->|Envia| E[Broker/Fila]
    E -->|Consome| F[MessageInbox]
    F -->|Persiste| C
    F -->|Processa| G[Message Handler]
    G -->|Falha| H[Retry Service]
    H -->|Transient| I[Backoff Exponencial]
    H -->|Permanent| J[Dead Letter Queue]
    J -->|Alerta| K[Alerting System]
    J -->|Replay| F
```

## Componentes Principais

### 1. Transactional Outbox Pattern

**Objetivo**: Garantir atomicidade entre atualização de dados e publicação de mensagem.

**Implementação**:
- Tabela `message_outbox` com campos: id, message_type, payload, status, correlation_id, created_at, processed_at, retry_count, priority, ttl
- Tabela `message_outbox_header` para headers customizados
- Service `MessageOutboxService` com método `publishMessage(messageType, payload, headers)`
- Publicação de domain event após persistência (CORE-005)

**Transação**:
- Mensagem inserida na mesma transação dos dados de negócio
- Rollback de dados rollbacka mensagem
- Commit de dados commita mensagem

### 2. Inbox Pattern

**Objetivo**: Processamento seguro de mensagens recebidas.

**Implementação**:
- Tabela `message_inbox` com campos: id, message_type, payload, status, correlation_id, received_at, processing_started_at, completed_at, retry_count, error_message, priority, handler_class
- Tabela `message_inbox_header` para headers
- Service `MessageInboxService` com métodos `consumeMessage()` e `processPendingMessages()`
- Interface `MessageHandler<T>` para handlers customizados

**Idempotência**:
- Verificação de correlation ID antes do processamento
- Mensagens duplicadas marcadas como DUPLICATE
- Handlers devem ser idempotentes

### 3. Retry com Backoff Exponencial

**Objetivo**: Recuperar automaticamente de falhas transitivas.

**Implementação**:
- Service `MessageRetryService` com método `processFailedMessages()`
- Interface `ErrorClassifier` para classificar falhas (TRANSIENT/PERMANENT)
- Cálculo de delay: `2^retry_count * baseDelay + jitter(±25%)`
- Configuração por tipo de mensagem

**Classificação de Falhas**:
- Transiente: TimeoutException, ConnectException, HTTP 503
- Permanente: JsonProcessingException, AuthenticationException, ValidationException

### 4. Dead Letter Queue

**Objetivo**: Gerenciar mensagens que não puderam ser processadas.

**Implementação**:
- Tabela `message_dlq` com campos: id, message_type, payload, correlation_id, failed_at, retry_count, error_type, error_message, stack_trace, ttl, replay_count, replayed_at, replayed_by
- Service `DeadLetterQueueService` com métodos `moveToDLQ()`, `replayMessage()`, `listMessages()`, `purgeExpiredMessages()`
- Alerta imediato (threshold zero) ao mover para DLQ

**Replay**:
- Reset de retry_count para 0
- Move de volta para inbox
- Requer permissão MESSAGE_DLQ_REPLAY
- Auditoria completa

## Padrões Aplicados

### ADRs do ia-core

- **ADR-005**: Domain Events - Publicação de eventos após persistência
- **ADR-018**: Business Rule Chain Pattern - Validação de regras de negócio
- **ADR-019**: Service Validator Pattern - Validação dinâmica de DTOs
- **ADR-015**: TSID para Identidade - IDs de entidades
- **ADR-020**: SuperBuilder para JPA - Construção de entidades
- **ADR-012**: Testing Patterns - Estrutura de testes
- **ADR-002**: Specification para Filtros - Filtros dinâmicos
- **ADR-003**: Translator para i18n - Internacionalização

### Padrões de Design

- **Service Layer Pattern**: Serviços com @Transactional
- **Repository Pattern**: Abstração de acesso a dados
- **Strategy Pattern**: Classificação de falhas, handlers customizados
- **Observer Pattern**: Listeners de eventos de mensagem
- **Template Method**: AbstractCrudService base

## Configuração

### application.yml

```yaml
messaging:
  outbox:
    enabled: true
    max-payload-size: 1048576  # 1MB
  inbox:
    enabled: true
    batch-size: 50
    default-timeout: 30000  # 30s
  retry:
    enabled: true
    base-delay-ms: 1000
    max-delay-ms: 60000
    max-attempts: 5
    jitter-percent: 25
  dlq:
    enabled: true
    ttl-days: 90
    alert-threshold: 0
```

## Migrações de Banco (Flyway)

### V1__Create_Message_Outbox.sql
```sql
CREATE TABLE message_outbox (
    id BIGSERIAL PRIMARY KEY,
    message_type VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    correlation_id VARCHAR(255) UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    retry_count INTEGER DEFAULT 0,
    error_message TEXT,
    priority INTEGER DEFAULT 0,
    ttl TIMESTAMP
);

CREATE TABLE message_outbox_header (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT NOT NULL REFERENCES message_outbox(id) ON DELETE CASCADE,
    header_key VARCHAR(255) NOT NULL,
    header_value TEXT,
    UNIQUE(message_id, header_key)
);

CREATE INDEX idx_outbox_status ON message_outbox(status);
CREATE INDEX idx_outbox_created_at ON message_outbox(created_at);
```

### V2__Create_Message_Inbox.sql
```sql
CREATE TABLE message_inbox (
    id BIGSERIAL PRIMARY KEY,
    message_type VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'RECEIVED',
    correlation_id VARCHAR(255),
    received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processing_started_at TIMESTAMP,
    completed_at TIMESTAMP,
    retry_count INTEGER DEFAULT 0,
    error_message TEXT,
    error_type VARCHAR(50),
    next_retry_at TIMESTAMP,
    priority INTEGER DEFAULT 0,
    handler_class VARCHAR(255)
);

CREATE TABLE message_inbox_header (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT NOT NULL REFERENCES message_inbox(id) ON DELETE CASCADE,
    header_key VARCHAR(255) NOT NULL,
    header_value TEXT,
    UNIQUE(message_id, header_key)
);

CREATE INDEX idx_inbox_status ON message_inbox(status);
CREATE INDEX idx_inbox_correlation_id ON message_inbox(correlation_id);
CREATE INDEX idx_inbox_next_retry_at ON message_inbox(next_retry_at);
```

### V3__Create_Message_DLQ.sql
```sql
CREATE TABLE message_dlq (
    id BIGSERIAL PRIMARY KEY,
    message_type VARCHAR(255) NOT NULL,
    payload TEXT NOT NULL,
    correlation_id VARCHAR(255),
    failed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    retry_count INTEGER DEFAULT 0,
    error_type VARCHAR(50),
    error_message TEXT,
    stack_trace TEXT,
    original_status VARCHAR(50),
    ttl TIMESTAMP,
    replay_count INTEGER DEFAULT 0,
    replayed_at TIMESTAMP,
    replayed_by VARCHAR(255)
);

CREATE TABLE message_dlq_header (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT NOT NULL REFERENCES message_dlq(id) ON DELETE CASCADE,
    header_key VARCHAR(255) NOT NULL,
    header_value TEXT,
    UNIQUE(message_id, header_key)
);

CREATE INDEX idx_dlq_failed_at ON message_dlq(failed_at);
CREATE INDEX idx_dlq_ttl ON message_dlq(ttl);
```

## Considerações de Performance

### Throughput
- Alvo: > 10K msgs/sec (Fase 1 com PostgreSQL)
- Limitação: I/O do banco de dados
- Otimização: Batch processing, índices apropriados

### Latência
- Alvo: < 100ms p95 para publicação
- Alvo: < 100ms p95 para consumo
- Otimização: Processamento assíncrono, pool de threads

### Escalabilidade
- Escalabilidade vertical (mais conexões DB, mais threads)
- Fase 2: Escalabilidade horizontal com RabbitMQ/Kafka

## Segurança

### Permissões
- MESSAGE_OUTBOX_PUBLISH - Publicar mensagens
- MESSAGE_INBOX_CONSUME - Consumir mensagens
- MESSAGE_DLQ_REPLAY - Replay de DLQ
- MESSAGE_DLQ_PURGE - Purge de DLQ

### Auditoria
- Todas as operações em DLQ são auditadas
- Timestamp e usuário registrados
- Stack traces preservados

## Observabilidade

### Métricas
- `message.outbox.count` - Mensagens no outbox
- `message.inbox.count` - Mensagens no inbox
- `message.dlq.count` - Mensagens na DLQ
- `message.processing.duration` - Tempo de processamento
- `message.retry.count` - Contagem de retries

### Logs
- TRACE: Detalhes de processamento
- INFO: Operações normais
- WARN: Retries, duplicatas
- ERROR: Falhas, DLQ

### Tracing
- Correlation ID propagado em todos os logs
- OpenTelemetry integration (Fase 2)
