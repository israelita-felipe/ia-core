# MessageRetryService - Service Layer

## Visão Geral

Testes unitários e de integração para o serviço de retry com backoff exponencial.

## Conformidade com ADR-012

- **Classe de Teste Base**: `CoreServiceBase` (unitários) ou `CoreIntegrationBase` (integração) do ia-core-test
- **Referências CDU**: CDU102 (Processar Mensagem com Retry e Backoff)
- **Tipo de Teste**: Unitário + Integração com Testcontainers
- **Padrões de Teste**: JUnit 5, Mockito, Testcontainers, ADR-012
- **Cobertura Mínima**: 85% (ADR-012)

## Cenários de Teste

### Cenário 1: Retry com Backoff Exponencial

**Dado**: Que uma mensagem falhou com erro transiente
**Dado**: Que retry_count é menor que o máximo
**Quando**: O retry é executado
**Então**: O delay é calculado com backoff exponencial
**Então**: Jitter é adicionado ao delay
**Então**: A mensagem é processada novamente
**Então**: retry_count é incrementado
**Referência RN**: MSG_010, MSG_012

#### Subcenários
- **1.1**: Primeiro retry (2^1 * baseDelay)
- **1.2**: Segundo retry (2^2 * baseDelay)
- **1.3**: Quinto retry (2^5 * baseDelay)
- **1.4**: Jitter é aplicado corretamente

### Cenário 2: Classificar Falha como Transiente

**Dado**: Que uma exceção ocorreu durante o processamento
**Quando**: A exceção é classificada
**Então**: TimeoutException é classificada como TRANSIENT
**Então**: ConnectException é classificada como TRANSIENT
**Então**: HTTP 503 é classificado como TRANSIENT
**Referência RN**: MSG_010

#### Subcenários
- **2.1**: TimeoutException
- **2.2**: ConnectException
- **2.3**: SocketTimeoutException

### Cenário 3: Classificar Falha como Permanente

**Dado**: Que uma exceção ocorreu durante o processamento
**Quando**: A exceção é classificada
**Então**: JsonProcessingException é classificada como PERMANENT
**Então**: AuthenticationException é classificada como PERMANENT
**Então**: ValidationException é classificada como PERMANENT
**Referência RN**: MSG_011

#### Subcenários
- **3.1**: JsonProcessingException
- **3.2**: AuthenticationException
- **3.3**: ValidationException

### Cenário 4: Mover para DLQ ao Exceder Limite

**Dado**: Que retry_count atingiu o máximo configurado
**Quando**: O retry é tentado
**Então**: A mensagem é movida para DLQ
**Então**: O status é atualizado para DLQ
**Então**: O motivo "MAX_RETRIES_EXCEEDED" é registrado
**Referência RN**: MSG_013

#### Subcenários
- **4.1**: Limite padrão (5 tentativas)
- **4.2**: Limite customizado por tipo de mensagem
- **4.3**: Limite excedido com erro transiente

### Cenário 5: Respeitar TTL da Mensagem

**Dado**: Que a mensagem tem TTL expirado
**Quando**: O retry é tentado
**Então**: A mensagem é movida para DLQ
**Então**: O motivo "TTL_EXPIRED" é registrado
**Então**: Nenhum retry é executado
**Referência RN**: MSG_014

#### Subcenários
- **5.1**: TTL expirado por 1 segundo
- **5.2**: TTL expirado por 1 dia
- **5.3**: TTL não expirado (retry normal)

### Cenário 6: Calcular Delay com Jitter

**Dado**: Que retry_count é N
**Quando**: O delay é calculado
**Então**: Delay base = 2^N * baseDelay
**Então**: Jitter de ±25% é aplicado
**Então**: Delay final não excede maxDelay
**Referência RN**: MSG_012

#### Subcenários
- **6.1**: N=0, baseDelay=1000ms → ~1000ms
- **6.2**: N=1, baseDelay=1000ms → ~2000ms
- **6.3**: N=5, baseDelay=1000ms → maxDelay (60000ms)

## Fluxo do Teste

```java
@SpringBootTest
@Testcontainers
class MessageRetryServiceTest extends AbstractServiceTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired
    private MessageRetryService messageRetryService;
    
    @Autowired
    private MessageInboxRepository messageInboxRepository;
    
    @Autowired
    private DeadLetterQueueService dlqService;
    
    @MockBean
    private ErrorClassifier errorClassifier;
    
    @MockBean
    private MessageHandler<?> messageHandler;
    
    @Test
    @DisplayName("Deve calcular delay com backoff exponencial")
    void shouldCalculateDelayWithExponentialBackoff() {
        // When
        long delay1 = messageRetryService.calculateRetryDelay(0, 1000);
        long delay2 = messageRetryService.calculateRetryDelay(1, 1000);
        long delay3 = messageRetryService.calculateRetryDelay(2, 1000);
        
        // Then
        assertTrue(delay1 >= 750 && delay1 <= 1250); // 1000 ± 25%
        assertTrue(delay2 >= 1500 && delay2 <= 2500); // 2000 ± 25%
        assertTrue(delay3 >= 3000 && delay3 <= 5000); // 4000 ± 25%
    }
    
    @Test
    @DisplayName("Deve classificar TimeoutException como transiente")
    void shouldClassifyTimeoutExceptionAsTransient() {
        // Given
        TimeoutException exception = new TimeoutException("Timeout");
        
        // When
        FailureType type = errorClassifier.classify(exception);
        
        // Then
        assertEquals(FailureType.TRANSIENT, type);
    }
    
    @Test
    @DisplayName("Deve classificar JsonProcessingException como permanente")
    void shouldClassifyJsonProcessingExceptionAsPermanent() {
        // Given
        JsonProcessingException exception = new JsonProcessingException("Invalid JSON");
        
        // When
        FailureType type = errorClassifier.classify(exception);
        
        // Then
        assertEquals(FailureType.PERMANENT, type);
    }
    
    @Test
    @DisplayName("Deve mover para DLQ ao exceder limite de retry")
    void shouldMoveToDLQWhenExceedingRetryLimit() {
        // Given
        MessageInboxEntity message = createFailedMessage();
        message.setRetryCount(5); // Limite padrão
        messageInboxRepository.save(message);
        
        when(errorClassifier.classify(any())).thenReturn(FailureType.TRANSIENT);
        
        // When
        messageRetryService.processFailedMessages(1);
        
        // Then
        MessageInboxEntity updated = messageInboxRepository.findById(message.getId()).orElseThrow();
        assertEquals(MessageStatus.DLQ, updated.getStatus());
    }
    
    @Test
    @DisplayName("Deve mover para DLQ quando TTL expirado")
    void shouldMoveToDLQWhenTTLExpired() {
        // Given
        MessageInboxEntity message = createFailedMessage();
        message.setTtl(LocalDateTime.now().minusDays(1)); // Expirado
        message.setRetryCount(0); // Ainda tem tentativas
        messageInboxRepository.save(message);
        
        // When
        messageRetryService.processFailedMessages(1);
        
        // Then
        MessageInboxEntity updated = messageInboxRepository.findById(message.getId()).orElseThrow();
        assertEquals(MessageStatus.DLQ, updated.getStatus());
    }
    
    @Test
    @DisplayName("Deve respeitar delay máximo configurado")
    void shouldRespectConfiguredMaxDelay() {
        // When
        long delay = messageRetryService.calculateRetryDelay(10, 1000);
        
        // Then
        assertEquals(60000, delay); // maxDelay padrão
    }
    
    private MessageInboxEntity createFailedMessage() {
        return MessageInboxEntity.builder()
            .messageType("EMAIL_SENT")
            .payload("{\"to\":\"test@example.com\"}")
            .status(MessageStatus.FAILED)
            .correlationId(UUID.randomUUID().toString())
            .receivedAt(LocalDateTime.now())
            .retryCount(0)
            .errorMessage("Simulated error")
            .build();
    }
}
```

## Cobertura Esperada

- **Linhas**: 90%+
- **Branches**: 85%+
- **Métodos**: 100%

## Referências

- **ADR-012**: Testing Patterns
- **CORE-025**: Resilience4j
- **CDU102**: Processar Mensagem com Retry e Backoff
