# MSG - Messaging Service Rules

## Visão Geral

Este documento contém as regras de negócio para o sistema de filas e mensageria, cobrindo publicação, consumo, retry e Dead Letter Queue.

## Referência

- **CDU**: CDU100 (Publicar), CDU101 (Consumir), CDU102 (Retry), CDU103 (DLQ)
- **Service**: MessageOutboxService, MessageInboxService, MessageRetryService, DeadLetterQueueService
- **Módulo**: biblia-messaging-service, biblia-messaging-model
- **ADRs**: CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-012 (Testing)

## Regras de Negócio

### MSG_001 - Validação de Mensagem

**Nome**: Mensagem deve ter tipo e payload válidos

**Descrição**: Toda mensagem a ser publicada deve ter um tipo não nulo e um payload JSON válido.

**Critérios**:
- message_type não pode ser nulo ou vazio
- payload não pode ser nulo
- payload deve ser JSON válido
- payload não pode exceder tamanho máximo configurado (padrão: 1MB)

**Severidade**: ERRO

**Referência CDU**: RN1 do CDU100

**Padrão de Implementação**:
```java
public class MessageValidationRule implements BusinessRule<MessageOutboxDTO> {
    private static final int MAX_PAYLOAD_SIZE = 1024 * 1024; // 1MB

    @Override
    public void validate(MessageOutboxDTO message, List<ValidationError> errors) {
        if (message.getMessageType() == null || message.getMessageType().isBlank()) {
            errors.add(ValidationError.of("messageType", "MSG_001", 
                "Tipo de mensagem é obrigatório"));
        }
        
        if (message.getPayload() == null) {
            errors.add(ValidationError.of("payload", "MSG_001", 
                "Payload é obrigatório"));
        } else {
            try {
                new ObjectMapper().readTree(message.getPayload());
            } catch (JsonProcessingException e) {
                errors.add(ValidationError.of("payload", "MSG_001", 
                    "Payload deve ser JSON válido"));
            }
            
            if (message.getPayload().length() > MAX_PAYLOAD_SIZE) {
                errors.add(ValidationError.of("payload", "MSG_001", 
                    "Payload excede tamanho máximo de " + MAX_PAYLOAD_SIZE + " bytes"));
            }
        }
    }
}
```

### MSG_002 - Atomicidade de Transação

**Nome**: Mensagem deve ser inserida na mesma transação dos dados

**Descrição**: A publicação de mensagem no outbox deve ocorrer na mesma transação JPA da atualização dos dados de negócio.

**Critérios**:
- Mensagem deve ser inserida em message_outbox na mesma transação
- Rollback de dados deve rollbackar a mensagem
- Commit de dados deve commitar a mensagem
- Transação deve ser gerenciada pelo Spring @Transactional

**Severidade**: ERRO

**Referência CDU**: RN2 do CDU100

**Padrão de Implementação**:
```java
@Service
@Transactional
public class MessageOutboxServiceImpl implements MessageOutboxService {
    
    @Override
    public Long publishMessage(String messageType, String payload, 
                                Map<String, String> headers) {
        // Este método é @Transactional, garantindo atomicidade
        MessageOutboxEntity message = MessageOutboxEntity.builder()
            .messageType(messageType)
            .payload(payload)
            .status(MessageStatus.PENDING)
            .correlationId(UUID.randomUUID().toString())
            .createdAt(LocalDateTime.now())
            .retryCount(0)
            .build();
        
        message = messageOutboxRepository.save(message);
        
        // Publicar evento de domínio (CORE-005)
        if (eventPublisher != null) {
            eventPublisher.publishEvent(new MessagePublishedEvent(message));
        }
        
        return message.getId();
    }
}
```

### MSG_003 - Persistência Antes do Processamento

**Nome**: Mensagem deve ser persistida antes do processamento

**Descrição**: Mensagens recebidas do broker devem ser persistidas na tabela message_inbox antes de qualquer processamento.

**Critérios**:
- Mensagem deve ser salva em message_inbox com status RECEIVED
- Processamento só deve começar após persistência
- Falha no processamento não deve perder a mensagem
- Transação de persistência deve ser independente do processamento

**Severidade**: ERRO

**Referência CDU**: RN1 do CDU101

**Padrão de Implementação**:
```java
@Service
public class MessageInboxServiceImpl implements MessageInboxService {
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public Long consumeMessage(String messageType, String payload, 
                               Map<String, String> headers) {
        // Transação separada para persistência
        MessageInboxEntity message = MessageInboxEntity.builder()
            .messageType(messageType)
            .payload(payload)
            .status(MessageStatus.RECEIVED)
            .correlationId(extractCorrelationId(headers))
            .receivedAt(LocalDateTime.now())
            .retryCount(0)
            .build();
        
        message = messageInboxRepository.save(message);
        
        // Processamento assíncrono em outra transação
        asyncProcessMessage(message);
        
        return message.getId();
    }
    
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void asyncProcessMessage(MessageInboxEntity message) {
        // Processamento em transação separada
    }
}
```

### MSG_004 - Idempotência de Handler

**Nome**: Handler deve ser idempotente

**Descrição**: Message handlers devem ser idempotentes para processar mensagens duplicadas sem efeitos colaterais.

**Critérios**:
- Handler deve verificar correlation ID antes de processar
- Processamento de mensagem duplicada deve ser skipado
- Handler deve usar operações idempotentes (UPSERT, não INSERT)
- Status de mensagem deve indicar duplicação

**Severidade**: AVISO

**Referência CDU**: RN2 do CDU101

**Padrão de Implementação**:
```java
public interface MessageHandler<T> {
    void handle(T message) throws ServiceException;
    String getSupportedMessageType();
}

public abstract class IdempotentMessageHandler<T> implements MessageHandler<T> {
    
    @Override
    public void handle(T message) throws ServiceException {
        String correlationId = extractCorrelationId(message);
        
        // Verificar se já foi processado
        if (wasAlreadyProcessed(correlationId)) {
            log.info("Mensagem {} já processada, skipando", correlationId);
            return;
        }
        
        // Processar de forma idempotente
        handleIdempotently(message);
        
        // Marcar como processado
        markAsProcessed(correlationId);
    }
    
    protected abstract void handleIdempotently(T message) throws ServiceException;
}
```

### MSG_005 - Detecção de Duplicação

**Nome**: Mensagem com correlation ID duplicado deve ser ignorada

**Descrição**: Mensagens com correlation ID já processado devem ser detectadas e ignoradas.

**Critérios**:
- correlation ID deve ser único por mensagem
- Inbox deve verificar duplicação antes do processamento
- Mensagem duplicada deve ser marcada como DUPLICATE
- Log informativo deve ser registrado

**Severidade**: AVISO

**Referência CDU**: RN3 do CDU101

**Padrão de Implementação**:
```java
@Service
public class MessageInboxServiceImpl implements MessageInboxService {
    
    @Override
    public Long consumeMessage(String messageType, String payload, 
                               Map<String, String> headers) {
        String correlationId = extractCorrelationId(headers);
        
        // Verificar duplicação
        Optional<MessageInboxEntity> existing = 
            messageInboxRepository.findByCorrelationId(correlationId);
        
        if (existing.isPresent()) {
            log.warn("Mensagem com correlation ID {} já existe, marcando como DUPLICATE", 
                correlationId);
            existing.get().setStatus(MessageStatus.DUPLICATE);
            messageInboxRepository.save(existing.get());
            return existing.get().getId();
        }
        
        // Persistir nova mensagem
        // ...
    }
}
```

### MSG_006 - Timeout Configurável

**Nome**: Timeout deve ser configurável por tipo de mensagem

**Descrição**: Timeout de processamento deve ser configurável por tipo de mensagem para evitar bloqueios.

**Critérios**:
- Timeout deve ser configurado em properties por message_type
- Timeout padrão deve ser aplicado se não configurado
- Exceder timeout deve interromper processamento
- Timeout deve ser registrado no erro

**Severidade**: ERRO

**Referência CDU**: RN4 do CDU101

**Padrão de Implementação**:
```java
@Configuration
@ConfigurationProperties(prefix = "messaging.timeout")
public class MessageTimeoutConfig {
    private Map<String, Long> timeouts = new HashMap<>();
    private long defaultTimeout = 30000; // 30 segundos
    
    // getters e setters
}

@Service
public class MessageProcessor {
    
    @Autowired
    private MessageTimeoutConfig timeoutConfig;
    
    public void processWithTimeout(MessageInboxEntity message) {
        long timeout = timeoutConfig.getTimeouts()
            .getOrDefault(message.getMessageType(), timeoutConfig.getDefaultTimeout());
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> future = executor.submit(() -> processMessage(message));
        
        try {
            future.get(timeout, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            handleTimeout(message, timeout);
        } finally {
            executor.shutdown();
        }
    }
}
```

### MSG_007 - Isolamento de Falhas

**Nome**: Falha não deve bloquear outras mensagens

**Descrição**: Falha no processamento de uma mensagem não deve bloquear o processamento de outras mensagens.

**Critérios**:
- Cada mensagem deve ser processada em transação separada
- Falha em uma mensagem não deve afetar outras
- Erro deve ser isolado e logado
- Processamento deve continuar para outras mensagens

**Severidade**: ERRO

**Referência CDU**: RN5 do CDU101

**Padrão de Implementação**:
```java
@Service
public class MessageInboxServiceImpl implements MessageInboxService {
    
    @Override
    public int processPendingMessages(int batchSize) {
        List<MessageInboxEntity> messages = 
            messageInboxRepository.findPendingMessages(batchSize);
        
        int processed = 0;
        for (MessageInboxEntity message : messages) {
            try {
                processSingleMessage(message);
                processed++;
            } catch (Exception e) {
                log.error("Erro ao processar mensagem {}: {}", 
                    message.getId(), e.getMessage(), e);
                // Continuar para próxima mensagem
            }
        }
        
        return processed;
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processSingleMessage(MessageInboxEntity message) {
        // Processamento em transação isolada
    }
}
```

### MSG_008 - Correlation ID Único

**Nome**: Mensagem deve ter correlation ID único

**Descrição**: Toda mensagem deve ter um correlation ID único para rastreabilidade e detecção de duplicação.

**Critérios**:
- correlation ID deve ser gerado automaticamente se não fornecido
- correlation ID deve ser UUID v4
- correlation ID deve ser propagado em headers
- correlation ID deve ser usado em logs de tracing

**Severidade**: ERRO

**Referência CDU**: RN3 do CDU100

**Padrão de Implementação**:
```java
public class MessageOutboxEntity {
    
    @Builder
    public MessageOutboxEntity(String messageType, String payload, 
                               String correlationId) {
        this.messageType = messageType;
        this.payload = payload;
        this.correlationId = correlationId != null ? correlationId : 
            UUID.randomUUID().toString();
    }
}

@Component
public class CorrelationIdInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, Object handler) {
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put("correlationId", correlationId);
        return true;
    }
}
```

### MSG_009 - Status Inicial PENDING

**Nome**: Status inicial deve ser PENDING

**Descrição**: Mensagens publicadas no outbox devem ter status inicial PENDING.

**Critérios**:
- Status inicial de mensagem outbox deve ser PENDING
- Status não pode ser nulo
- Transição de status deve seguir fluxo definido
- Status deve ser auditado

**Severidade**: ERRO

**Referência CDU**: RN5 do CDU100

**Padrão de Implementação**:
```java
public enum MessageStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    DLQ,
    DUPLICATE
}

@Entity
public class MessageOutboxEntity {
    @Enumerated(EnumType.STRING)
    private MessageStatus status = MessageStatus.PENDING; // Default
}
```

### MSG_010 - Retry de Falhas Transitivas

**Nome**: Falhas transitivas devem ser retryadas com backoff

**Descrição**: Falhas classificadas como transitivas devem ser automaticamente retryadas com backoff exponencial.

**Critérios**:
- Falhas transitivas (network, 503, rate limit) devem ser retryadas
- Backoff deve ser exponencial (2^N segundos)
- Jitter deve ser adicionado para evitar thundering herd
- Retry deve respeitar limite máximo de tentativas

**Severidade**: ERRO

**Referência CDU**: RN1 do CDU102

**Padrão de Implementação**:
```java
@Service
public class MessageRetryServiceImpl implements MessageRetryService {
    
    @Override
    public int processFailedMessages(int batchSize) {
        List<MessageInboxEntity> messages = 
            messageInboxRepository.findFailedMessages(batchSize);
        
        for (MessageInboxEntity message : messages) {
            if (message.getRetryCount() >= maxRetryAttempts) {
                moveToDLQ(message, "MAX_RETRIES_EXCEEDED");
                continue;
            }
            
            Exception lastError = extractLastError(message);
            FailureType failureType = errorClassifier.classify(lastError);
            
            if (failureType == FailureType.TRANSIENT) {
                retryWithBackoff(message);
            } else {
                moveToDLQ(message, "PERMANENT_FAILURE");
            }
        }
    }
    
    private void retryWithBackoff(MessageInboxEntity message) {
        long delay = calculateRetryDelay(message.getRetryCount(), baseDelayMs);
        
        // Agendar retry com delay
        scheduler.schedule(() -> {
            message.setRetryCount(message.getRetryCount() + 1);
            message.setStatus(MessageStatus.PROCESSING);
            processMessage(message);
        }, delay, TimeUnit.MILLISECONDS);
    }
}
```

### MSG_011 - DLQ para Falhas Permanentes

**Nome**: Falhas permanentes devem ir para DLQ imediatamente

**Descrição**: Falhas classificadas como permanentes devem ser movidas para DLQ sem retry.

**Critérios**:
- Falhas permanentes (schema mismatch, auth error) não devem ser retryadas
- Mensagem deve ser movida para DLQ imediatamente
- Motivo da falha deve ser registrado
- Alerta deve ser enviado

**Severidade**: ERRO

**Referência CDU**: RN2 do CDU102

**Padrão de Implementação**:
```java
public enum FailureType {
    TRANSIENT,
    PERMANENT,
    UNKNOWN
}

@Component
public class DefaultErrorClassifier implements ErrorClassifier {
    
    @Override
    public FailureType classify(Exception exception) {
        if (exception instanceof JsonProcessingException) {
            return FailureType.PERMANENT;
        }
        if (exception instanceof AuthenticationException) {
            return FailureType.PERMANENT;
        }
        if (exception instanceof ValidationException) {
            return FailureType.PERMANENT;
        }
        if (exception instanceof TimeoutException || 
            exception instanceof ConnectException) {
            return FailureType.TRANSIENT;
        }
        return FailureType.UNKNOWN;
    }
}
```

### MSG_012 - Backoff Exponencial com Jitter

**Nome**: Backoff deve ser exponencial com jitter

**Descrição**: Delay de retry deve seguir backoff exponencial com jitter para evitar sincronização de retries.

**Critérios**:
- Delay base = 2^retry_count segundos
- Jitter de ±25% deve ser adicionado
- Delay máximo deve ser configurável
- Jitter deve ser aleatório

**Severidade**: ERRO

**Referência CDU**: RN3 do CDU102

**Padrão de Implementação**:
```java
@Service
public class MessageRetryServiceImpl implements MessageRetryService {
    
    @Value("${messaging.retry.jitterPercent:25}")
    private int jitterPercent;
    
    @Override
    public long calculateRetryDelay(int retryCount, long baseDelayMs) {
        // Backoff exponencial: 2^retry_count * baseDelay
        long exponentialDelay = (long) (Math.pow(2, retryCount) * baseDelayMs);
        
        // Aplicar jitter: ±jitterPercent%
        double jitter = (Math.random() * 2 - 1) * jitterPercent / 100;
        long jitteredDelay = (long) (exponentialDelay * (1 + jitter));
        
        // Respeitar delay máximo
        return Math.min(jitteredDelay, maxDelayMs);
    }
}
```

### MSG_013 - Limite Máximo de Retry Configurável

**Nome**: Limite máximo de retry deve ser configurável

**Descrição**: Número máximo de tentativas de retry deve ser configurável por tipo de mensagem.

**Critérios**:
- Limite máximo deve ser configurável em properties
- Limite padrão deve ser aplicado se não configurado
- Atingir limite deve mover mensagem para DLQ
- Limite deve ser respeitado em todos os cenários

**Severidade**: ERRO

**Referência CDU**: RN4 do CDU102

**Padrão de Implementação**:
```java
@Configuration
@ConfigurationProperties(prefix = "messaging.retry")
public class MessageRetryConfig {
    private Map<String, Integer> maxAttempts = new HashMap<>();
    private int defaultMaxAttempts = 5;
    
    // getters e setters
}

@Service
public class MessageRetryServiceImpl implements MessageRetryService {
    
    public int getMaxAttempts(String messageType) {
        return retryConfig.getMaxAttempts()
            .getOrDefault(messageType, retryConfig.getDefaultMaxAttempts());
    }
}
```

### MSG_014 - Retry Não Deve Exceder TTL

**Nome**: Retry não deve exceder TTL da mensagem

**Descrição**: Mensagens com TTL expirado não devem ser retryadas, mesmo se retry_count < máximo.

**Critérios**:
- TTL deve ser verificado antes do retry
- Mensagem expirada deve ir para DLQ
- Motivo "TTL_EXPIRED" deve ser registrado
- TTL deve ser configurável

**Severidade**: ERRO

**Referência CDU**: RN5 do CDU102

**Padrão de Implementação**:
```java
@Service
public class MessageRetryServiceImpl implements MessageRetryService {
    
    @Override
    public int processFailedMessages(int batchSize) {
        for (MessageInboxEntity message : messages) {
            // Verificar TTL
            if (message.getTtl() != null && 
                message.getTtl().isBefore(LocalDateTime.now())) {
                moveToDLQ(message, "TTL_EXPIRED");
                continue;
            }
            
            // Verificar retry count
            if (message.getRetryCount() >= getMaxAttempts(message.getMessageType())) {
                moveToDLQ(message, "MAX_RETRIES_EXCEEDED");
                continue;
            }
            
            // Executar retry
            retryWithBackoff(message);
        }
    }
}
```

### MSG_015 - Alerta Threshold Zero para DLQ

**Nome**: DLQ deve alertar se tiver qualquer mensagem (threshold zero)

**Descrição**: Qualquer mensagem na DLQ deve gerar alerta imediato, sem tolerância.

**Critérios**:
- Alerta deve ser disparado se DLQ count > 0
- Não deve haver banda de tolerância
- Alerta deve incluir detalhes da mensagem
- Alerta deve ser enviado para canais configurados

**Severidade**: ERRO

**Referência CDU**: RN1 do CDU103

**Padrão de Implementação**:
```java
@Service
public class DeadLetterQueueServiceImpl implements DeadLetterQueueService {
    
    @Autowired
    private AlertingService alertingService;
    
    @Override
    public Long moveToDLQ(Long messageId, String errorType, 
                         String errorMessage, String stackTrace) {
        // Mover para DLQ
        MessageDLQEntity dlqMessage = createDLQMessage(messageId, errorType, 
            errorMessage, stackTrace);
        dlqMessage = messageDlqRepository.save(dlqMessage);
        
        // Alertar imediatamente (threshold zero)
        alertingService.sendAlert(AlertLevel.CRITICAL, 
            "Mensagem movida para DLQ", 
            Map.of(
                "messageId", messageId,
                "messageType", dlqMessage.getMessageType(),
                "errorType", errorType,
                "correlationId", dlqMessage.getCorrelationId()
            ));
        
        return dlqMessage.getId();
    }
}
```

### MSG_016 - Metadados Completos de Falha

**Nome**: Mensagem na DLQ deve ter metadados completos de falha

**Descrição**: Mensagens movidas para DLQ devem ter todos os metadados de falha registrados.

**Critérios**:
- error_type deve ser classificado (TRANSIENT/PERMANENT)
- error_message deve descrever o erro
- stack_trace deve ser completo
- retry_count deve ser registrado
- failed_at timestamp deve ser registrado

**Severidade**: ERRO

**Referência CDU**: RN2 do CDU103

**Padrão de Implementação**:
```java
@Entity
public class MessageDLQEntity {
    private String errorType;
    private String errorMessage;
    @Lob
    private String stackTrace;
    private Integer retryCount;
    private LocalDateTime failedAt;
    
    @Builder
    public MessageDLQEntity(String messageType, String payload, 
                            String errorType, String errorMessage, 
                            String stackTrace, Integer retryCount) {
        this.messageType = messageType;
        this.payload = payload;
        this.errorType = errorType;
        this.errorMessage = errorMessage;
        this.stackTrace = stackTrace;
        this.retryCount = retryCount;
        this.failedAt = LocalDateTime.now();
    }
}
```

### MSG_017 - Replay Reseta Retry Count

**Nome**: Replay deve resetar retry_count

**Descrição**: Mensagens replayadas da DLQ devem ter retry_count resetado para 0.

**Critérios**:
- replay_count deve ser incrementado
- retry_count deve ser resetado para 0
- replayed_at timestamp deve ser registrado
- replayed_by deve ser registrado

**Severidade**: ERRO

**Referência CDU**: RN3 do CDU103

**Padrão de Implementação**:
```java
@Service
public class DeadLetterQueueServiceImpl implements DeadLetterQueueService {
    
    @Override
    @Transactional
    public Long replayMessage(Long dlqMessageId, String replayedBy) {
        MessageDLQEntity dlqMessage = messageDlqRepository.findById(dlqMessageId)
            .orElseThrow(() -> new NotFoundException("DLQ message not found"));
        
        // Criar nova mensagem em inbox
        MessageInboxEntity inboxMessage = MessageInboxEntity.builder()
            .messageType(dlqMessage.getMessageType())
            .payload(dlqMessage.getPayload())
            .status(MessageStatus.RECEIVED)
            .correlationId(dlqMessage.getCorrelationId())
            .receivedAt(LocalDateTime.now())
            .retryCount(0) // Reset
            .build();
        
        inboxMessage = messageInboxRepository.save(inboxMessage);
        
        // Atualizar DLQ message
        dlqMessage.setReplayCount(dlqMessage.getReplayCount() + 1);
        dlqMessage.setReplayedAt(LocalDateTime.now());
        dlqMessage.setReplayedBy(replayedBy);
        messageDlqRepository.save(dlqMessage);
        
        // Remover da DLQ
        messageDlqRepository.delete(dlqMessage);
        
        return inboxMessage.getId();
    }
}
```

### MSG_018 - TTL Configurável para DLQ

**Nome**: Mensagens na DLQ devem ter TTL configurável

**Descrição**: Mensagens na DLQ devem expirar após TTL configurável e serem removidas automaticamente.

**Critérios**:
- TTL deve ser configurável em properties
- TTL padrão deve ser 90 dias
- Job de limpeza deve remover mensagens expiradas
- Log deve registrar número de mensagens removidas

**Severidade**: AVISO

**Referência CDU**: RN4 do CDU103

**Padrão de Implementação**:
```java
@Configuration
@ConfigurationProperties(prefix = "messaging.dlq")
public class DeadLetterQueueConfig {
    private Duration ttl = Duration.ofDays(90);
    
    // getters e setters
}

@Scheduled(cron = "0 0 2 * * ?") // 2 AM diariamente
public void purgeExpiredDLQMessages() {
    LocalDateTime cutoff = LocalDateTime.now()
        .minus(dlqConfig.getTtl());
    
    int deleted = messageDlqRepository.deleteByTtlBefore(cutoff);
    
    log.info("Purged {} expired messages from DLQ", deleted);
}
```

### MSG_019 - Permissão para Replay

**Nome**: Operador deve ter permissão para replay

**Descrição**: Replay de mensagens da DLQ deve requerer permissão específica.

**Critérios**:
- Permissão MESSAGE_DLQ_REPLAY deve ser verificada
- Usuário sem permissão deve receber erro 403
- Audit trail deve registrar usuário que fez replay
- Permissão deve ser configurável por role

**Severidade**: ERRO

**Referência CDU**: RN5 do CDU103

**Padrão de Implementação**:
```java
@RestController
@RequestMapping("/api/${api.version}/messaging/dlq")
public class DeadLetterQueueController {
    
    @PostMapping("/{id}/replay")
    @PreAuthorize("hasAuthority('MESSAGE_DLQ_REPLAY')")
    public ResponseEntity<Void> replayMessage(@PathVariable Long id) {
        String replayedBy = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        
        dlqService.replayMessage(id, replayedBy);
        
        return ResponseEntity.accepted().build();
    }
}
```

## Padrão de Implementação

As regras de negócio devem ser implementadas usando o padrão Business Rule Chain (CORE-018) e Service Validator (CORE-019):

```java
@Service
public class MessageOutboxServiceImpl implements MessageOutboxService {
    
    @Autowired
    private BusinessRuleChain<MessageOutboxDTO> ruleChain;
    
    @Override
    public Long publishMessage(String messageType, String payload, 
                                Map<String, String> headers) {
        MessageOutboxDTO dto = MessageOutboxDTO.builder()
            .messageType(messageType)
            .payload(payload)
            .headers(headers)
            .build();
        
        // Validar usando Business Rule Chain
        List<ValidationError> errors = ruleChain.validate(dto);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        
        // Processar mensagem
        // ...
    }
}
```

## Referências

- **ADRs**: CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-025 (Resilience4j)
- **CDUs**: CDU100, CDU101, CDU102, CDU103
- **Documentação**: proposal.md
