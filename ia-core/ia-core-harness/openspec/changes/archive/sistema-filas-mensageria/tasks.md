# Tasks: Sistema de Filas e Mensageria

## Fase 1: Infraestrutura Base

### Task 1.1: Criar módulos Maven
- [ ] Criar `biblia-messaging-model/pom.xml`
- [ ] Criar `biblia-messaging-service-model/pom.xml`
- [ ] Criar `biblia-messaging-service/pom.xml`
- [ ] Criar `biblia-messaging-rest/pom.xml`
- [ ] Atualizar `pom.xml` pai com novos módulos
- [ ] Configurar dependências ia-core

### Task 1.2: Configurar Flyway Migrations
- [ ] Criar `V1__Create_Message_Outbox.sql`
- [ ] Criar `V2__Create_Message_Inbox.sql`
- [ ] Criar `V3__Create_Message_DLQ.sql`
- [ ] Criar índices para performance
- [ ] Testar migrações com Testcontainers

## Fase 2: Camada Model

### Task 2.1: Criar Entidades JPA
- [ ] Criar `MessageOutboxEntity` com @SuperBuilder (ADR-020)
- [ ] Criar `MessageInboxEntity` com @SuperBuilder
- [ ] Criar `MessageDLQEntity` com @SuperBuilder
- [ ] Criar `MessageOutboxHeaderEntity`
- [ ] Criar `MessageInboxHeaderEntity`
- [ ] Criar `MessageDLQHeaderEntity`
- [ ] Usar TSID para IDs (ADR-015)
- [ ] Estender BaseEntity (ADR-007)

### Task 2.2: Criar Repositories
- [ ] Criar `MessageOutboxRepository`
- [ ] Criar `MessageInboxRepository`
- [ ] Criar `MessageDLQRepository`
- [ ] Criar `MessageOutboxHeaderRepository`
- [ ] Criar `MessageInboxHeaderRepository`
- [ ] Criar `MessageDLQHeaderRepository`
- [ ] Implementar métodos customizados com @Query

### Task 2.3: Criar Enums
- [ ] Criar `MessageStatus` (PENDING, PROCESSING, COMPLETED, FAILED, DLQ, DUPLICATE)
- [ ] Criar `FailureType` (TRANSIENT, PERMANENT)
- [ ] Criar `MessagePriority` (LOW, NORMAL, HIGH, URGENT)

## Fase 3: Camada Service Model

### Task 3.1: Criar DTOs
- [ ] Criar `MessageOutboxDTO`
- [ ] Criar `MessageInboxDTO`
- [ ] Criar `MessageDLQDTO`
- [ ] Criar `PublishMessageRequest`
- [ ] Criar `ReplayMessageRequest`
- [ ] Criar `MessageHeaderDTO`

### Task 3.2: Criar Mappers (MapStruct - ADR-001)
- [ ] Criar `MessageOutboxMapper`
- [ ] Criar `MessageInboxMapper`
- [ ] Criar `MessageDLQMapper`
- [ ] Testar mappers com testes unitários

## Fase 4: Camada Service

### Task 4.1: Implementar MessageOutboxService
- [ ] Criar `MessageOutboxService` estendendo AbstractCrudService
- [ ] Implementar `publishMessage(messageType, payload, headers)`
- [ ] Implementar atomicidade com @Transactional
- [ ] Publicar domain event após persistência (CORE-005)
- [ ] Validar JSON payload
- [ ] Validar tamanho máximo
- [ ] Gerar correlation ID automático
- [ ] Criar validators (Service Validator Pattern - ADR-019)
- [ ] Criar business rules (Business Rule Chain - ADR-018)

### Task 4.2: Implementar MessageInboxService
- [ ] Criar `MessageInboxService`
- [ ] Implementar `consumeMessage(message)`
- [ ] Implementar `processPendingMessages(batchSize)`
- [ ] Detectar duplicatas por correlation ID
- [ ] Implementar idempotência de handlers
- [ ] Implementar timeout configurável
- [ ] Implementar isolamento de falhas
- [ ] Implementar processamento por prioridade
- [ ] Criar interface `MessageHandler<T>`
- [ ] Criar validators e business rules

### Task 4.3: Implementar MessageRetryService
- [ ] Criar `MessageRetryService`
- [ ] Implementar `processFailedMessages()`
- [ ] Criar interface `ErrorClassifier`
- [ ] Implementar classificação de falhas (TRANSIENT/PERMANENT)
- [ ] Implementar cálculo de backoff exponencial
- [ ] Implementar jitter (±25%)
- [ ] Implementar limite máximo de retry
- [ ] Implementar respeito a TTL
- [ ] Mover para DLQ ao exceder limite
- [ ] Criar validators e business rules

### Task 4.4: Implementar DeadLetterQueueService
- [ ] Criar `DeadLetterQueueService`
- [ ] Implementar `moveToDLQ(messageId, errorType, errorMessage, stackTrace)`
- [ ] Implementar `replayMessage(messageId, replayedBy)`
- [ ] Implementar `listMessages(messageType, limit)`
- [ ] Implementar `purgeExpiredMessages()`
- [ ] Implementar alerta threshold zero
- [ ] Implementar verificação de permissão MESSAGE_DLQ_REPLAY
- [ ] Implementar auditoria completa
- [ ] Criar validators e business rules

### Task 4.5: Implementar Outbox Processor
- [ ] Criar `OutboxProcessor` (scheduled job)
- [ ] Ler mensagens PENDING do outbox
- [ ] Enviar para broker/fila
- [ ] Atualizar status para PROCESSED
- [ ] Tratar falhas e retry
- [ ] Usar Quartz Scheduler

### Task 4.6: Implementar Inbox Processor
- [ ] Criar `InboxProcessor` (scheduled job)
- [ ] Ler mensagens RECEIVED do inbox
- [ ] Invocar handlers apropriados
- [ ] Atualizar status
- [ ] Tratar falhas e delegar para retry service
- [ ] Usar Quartz Scheduler

## Fase 5: Camada REST

### Task 5.1: Criar MessageOutboxController
- [ ] Criar endpoints CRUD
- [ ] Criar endpoint `POST /api/messages/publish`
- [ ] Criar endpoint `GET /api/messages/outbox`
- [ ] Criar endpoint `GET /api/messages/outbox/{id}`
- [ ] Documentar com OpenAPI
- [ ] Implementar segurança (MESSAGE_OUTBOX_PUBLISH)

### Task 5.2: Criar MessageInboxController
- [ ] Criar endpoints CRUD
- [ ] Criar endpoint `GET /api/messages/inbox`
- [ ] Criar endpoint `GET /api/messages/inbox/{id}`
- [ ] Criar endpoint `POST /api/messages/inbox/process`
- [ ] Documentar com OpenAPI
- [ ] Implementar segurança (MESSAGE_INBOX_CONSUME)

### Task 5.3: Criar MessageRetryController
- [ ] Criar endpoint `POST /api/messages/retry/{id}`
- [ ] Criar endpoint `POST /api/messages/retry/all`
- [ ] Documentar com OpenAPI

### Task 5.4: Criar DeadLetterQueueController
- [ ] Criar endpoint `GET /api/messages/dlq`
- [ ] Criar endpoint `POST /api/messages/dlq/{id}/replay`
- [ ] Criar endpoint `DELETE /api/messages/dlq/{id}`
- [ ] Criar endpoint `POST /api/messages/dlq/purge`
- [ ] Documentar com OpenAPI
- [ ] Implementar segurança (MESSAGE_DLQ_REPLAY, MESSAGE_DLQ_PURGE)

## Fase 6: Configuração

### Task 6.1: Configurar application.yml
- [ ] Configurar `messaging.outbox.*`
- [ ] Configurar `messaging.inbox.*`
- [ ] Configurar `messaging.retry.*`
- [ ] Configurar `messaging.dlq.*`
- [ ] Criar `MessagingConfiguration` class

### Task 6.2: Configurar Quartz Jobs
- [ ] Configurar OutboxProcessor schedule
- [ ] Configurar InboxProcessor schedule
- [ ] Configurar DLQ cleanup schedule
- [ ] Configurar thread pool

### Task 6.3: Configurar Permissões de Segurança
- [ ] Criar roles MESSAGE_OUTBOX_PUBLISH
- [ ] Criar roles MESSAGE_INBOX_CONSUME
- [ ] Criar roles MESSAGE_DLQ_REPLAY
- [ ] Criar roles MESSAGE_DLQ_PURGE
- [ ] Configurar Spring Security

## Fase 7: Testes

### Task 7.1: Testes Unitários (Model)
- [ ] Testar entidades JPA
- [ ] Testar repositories
- [ ] Testar mappers
- [ ] Cobertura: 85%+ (ADR-012)

### Task 7.2: Testes Unitários (Service)
- [ ] Testar MessageOutboxService
- [ ] Testar MessageInboxService
- [ ] Testar MessageRetryService
- [ ] Testar DeadLetterQueueService
- [ ] Testar validators
- [ ] Testar business rules
- [ ] Cobertura: 85%+ (ADR-012)

### Task 7.3: Testes de Integração
- [ ] Testar com Testcontainers (PostgreSQL)
- [ ] Testar transações
- [ ] Testar Flyway migrations
- [ ] Testar processamento assíncrono
- [ ] Cobertura: 85%+ (ADR-012)

### Task 7.4: Testes de REST
- [ ] Testar endpoints com MockMvc
- [ ] Testar segurança
- [ ] Testar validação
- [ ] Cobertura: 85%+ (ADR-012)

## Fase 8: Internacionalização

### Task 8.1: Criar Translator Keys
- [ ] Criar `messaging.*` keys em pt_BR
- [ ] Criar `messaging.*` keys em en_US
- [ ] Usar Translator pattern (ADR-003)

## Fase 9: Documentação

### Task 9.1: Javadoc
- [ ] Documentar todas as classes públicas (ADR-014)
- [ ] Documentar métodos públicos
- [ ] Documentar parâmetros e retorno

### Task 9.2: README
- [ ] Criar README.md para biblia-messaging-model
- [ ] Criar README.md para biblia-messaging-service-model
- [ ] Criar README.md para biblia-messaging-service
- [ ] Criar README.md para biblia-messaging-rest

## Fase 10: Validação

### Task 10.1: Validar ADRs
- [ ] Verificar ADR-005 (Domain Events)
- [ ] Verificar ADR-018 (Business Rule Chain)
- [ ] Verificar ADR-019 (Service Validator)
- [ ] Verificar ADR-015 (TSID)
- [ ] Verificar ADR-020 (SuperBuilder)
- [ ] Verificar ADR-012 (Testing)
- [ ] Verificar ADR-002 (Specification)
- [ ] Verificar ADR-003 (Translator)

### Task 10.2: Validar Cobertura
- [ ] Executar `mvn test jacoco:report`
- [ ] Verificar cobertura ≥ 85%
- [ ] Verificar relatório em `target/site/jacoco/index.html`

### Task 10.3: Validar OpenSpec
- [ ] Validar change com `openspec validate sistema-filas-mensageria`
- [ ] Verificar conformidade com CDUs, RNs e Test-Cases

## Fase 11: Preparação para Evolução

### Task 11.1: Arquitetura para RabbitMQ/Kafka
- [ ] Criar interface `MessageBroker` abstrata
- [ ] Implementar `PostgreSQLMessageBroker` (Fase 1)
- [ ] Preparar para `RabbitMQMessageBroker` (Fase 2)
- [ ] Preparar para `KafkaMessageBroker` (Fase 2)

## Critérios de Conclusão

- [ ] Todos os testes passando
- [ ] Cobertura ≥ 85%
- [ ] Javadoc completo
- [ ] ADRs aplicados corretamente
- [ ] OpenSpec validado
- [ ] READMEs criados
- [ ] Internacionalização implementada
- [ ] Segurança configurada
- [ ] Performance testada
