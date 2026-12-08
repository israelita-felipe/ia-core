# MessageInboxService - Service Layer

## Visão Geral

Testes unitários e de integração para o serviço de consumo de mensagens no inbox (Inbox Pattern).

## Conformidade com ADR-012

- **Classe de Teste Base**: `CoreServiceBase` (unitários) ou `CoreIntegrationBase` (integração) do ia-core-test
- **Referências CDU**: CDU101 (Consumir Mensagem de Fila)
- **Tipo de Teste**: Unitário + Integração com Testcontainers
- **Padrões de Teste**: JUnit 5, Mockito, Testcontainers, ADR-012
- **Cobertura Mínima**: 85% (ADR-012)

## Cenários de Teste

### Cenário 1: Consumir Mensagem com Sucesso

**Dado**: Que o serviço de inbox está configurado
**Dado**: Que uma mensagem é recebida do broker
**Quando**: A mensagem é consumida
**Então**: A mensagem é persistida na tabela message_inbox
**Então**: O status é RECEIVED
**Então**: O correlation ID é extraído dos headers
**Então**: O processamento é agendado assincronamente
**Referência RN**: MSG_003, MSG_005, MSG_008

#### Subcenários
- **1.1**: Mensagem com correlation ID nos headers
- **1.2**: Mensagem sem correlation ID (gerado automaticamente)
- **1.3**: Mensagem com headers customizados

### Cenário 2: Detectar Mensagem Duplicada

**Dado**: Que uma mensagem com correlation ID já foi processada
**Quando**: Uma mensagem com o mesmo correlation ID é recebida
**Então**: A mensagem é marcada como DUPLICATE
**Então**: O processamento é skipado
**Então**: Um log informativo é registrado
**Referência RN**: MSG_004, MSG_005

#### Subcenários
- **2.1**: Correlation ID exato duplicado
- **2.2**: Mensagem com payload diferente mas mesmo correlation ID

### Cenário 3: Processar Mensagem com Sucesso

**Dado**: Que uma mensagem está com status RECEIVED
**Quando**: O processamento é executado
**Então**: O status é atualizado para PROCESSING
**Então**: O handler é invocado
**Então**: O status é atualizado para COMPLETED
**Então**: O tempo de processamento é registrado
**Referência RN**: MSG_004, MSG_007

#### Subcenários
- **3.1**: Handler idempotente processa mensagem
- **3.2**: Handler detecta duplicação e skipa
- **3.3**: Processamento em lote (batch)

### Cenário 4: Handler Falha com Erro Transiente

**Dado**: Que uma mensagem está sendo processada
**Quando**: O handler lança uma exceção transiente (timeout, network)
**Então**: O status é atualizado para FAILED
**Então**: O erro é registrado
**Então**: A mensagem fica disponível para retry
**Então**: Outras mensagens não são afetadas
**Referência RN**: MSG_007, MSG_010

#### Subcenários
- **4.1**: TimeoutException
- **4.2**: ConnectException
- **4.3**: HTTP 503

### Cenário 5: Handler Falha com Erro Permanente

**Dado**: Que uma mensagem está sendo processada
**Quando**: O handler lança uma exceção permanente (schema, auth)
**Então**: O status é atualizado para FAILED
**Então**: O erro é classificado como PERMANENT
**Então**: A mensagem é movida para DLQ
**Referência RN**: MSG_011

#### Subcenários
- **5.1**: JsonProcessingException
- **5.2**: AuthenticationException
- **5.3**: ValidationException

### Cenário 6: Timeout de Processamento

**Dado**: Que o timeout configurado é 30 segundos
**Quando**: O processamento excede 30 segundos
**Então**: O processamento é interrompido
**Então**: O status é atualizado para FAILED
**Então**: Um erro de timeout é registrado
**Referência RN**: MSG_006

#### Subcenários
- **6.1**: Timeout padrão (30s)
- **6.2**: Timeout customizado por tipo de mensagem
- **6.3**: Processamento concluído antes do timeout

### Cenário 7: Isolamento de Falhas

**Dado**: Que múltiplas mensagens estão sendo processadas
**Quando**: Uma mensagem falha
**Então**: A falha não afeta outras mensagens
**Então**: O processamento continua para outras mensagens
**Então**: Cada mensagem está em transação separada
**Referência RN**: MSG_007

#### Subcenários
- **7.1**: 10 mensagens, 1 falha, 9 sucesso
- **7.2**: 10 mensagens, 5 falhas, 5 sucesso
- **7.3**: Todas falham

## Fluxo do Teste

```java
@SpringBootTest
@Testcontainers
class MessageInboxServiceTest extends AbstractServiceTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired
    private MessageInboxService messageInboxService;
    
    @Autowired
    private MessageInboxRepository messageInboxRepository;
    
    @MockBean
    private MessageHandler<?> messageHandler;
    
    @Test
    @DisplayName("Deve consumir mensagem com sucesso")
    void shouldConsumeMessageSuccessfully() {
        // Given
        String messageType = "EMAIL_SENT";
        String payload = "{\"to\":\"test@example.com\"}";
        Map<String, String> headers = Map.of("X-Correlation-ID", UUID.randomUUID().toString());
        
        // When
        Long messageId = messageInboxService.consumeMessage(messageType, payload, headers);
        
        // Then
        assertNotNull(messageId);
        MessageInboxEntity message = messageInboxRepository.findById(messageId).orElseThrow();
        assertEquals(messageType, message.getMessageType());
        assertEquals(payload, message.getPayload());
        assertEquals(MessageStatus.RECEIVED, message.getStatus());
        assertNotNull(message.getCorrelationId());
    }
    
    @Test
    @DisplayName("Deve detectar mensagem duplicada")
    void shouldDetectDuplicateMessage() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        String messageType = "EMAIL_SENT";
        String payload = "{\"to\":\"test@example.com\"}";
        Map<String, String> headers = Map.of("X-Correlation-ID", correlationId);
        
        // Consumir primeira vez
        messageInboxService.consumeMessage(messageType, payload, headers);
        
        // When - consumir segunda vez
        Long messageId2 = messageInboxService.consumeMessage(messageType, payload, headers);
        
        // Then
        MessageInboxEntity message = messageInboxRepository.findById(messageId2).orElseThrow();
        assertEquals(MessageStatus.DUPLICATE, message.getStatus());
    }
    
    @Test
    @DisplayName("Deve processar mensagem com sucesso")
    void shouldProcessMessageSuccessfully() {
        // Given
        MessageInboxEntity message = createTestMessage();
        messageInboxRepository.save(message);
        
        when(messageHandler.getSupportedMessageType()).thenReturn("EMAIL_SENT");
        
        // When
        int processed = messageInboxService.processPendingMessages(1);
        
        // Then
        assertEquals(1, processed);
        MessageInboxEntity updated = messageInboxRepository.findById(message.getId()).orElseThrow();
        assertEquals(MessageStatus.COMPLETED, updated.getStatus());
        verify(messageHandler).handle(any());
    }
    
    @Test
    @DisplayName("Deve falhar com erro transiente e permitir retry")
    void shouldFailWithTransientErrorAndAllowRetry() {
        // Given
        MessageInboxEntity message = createTestMessage();
        messageInboxRepository.save(message);
        
        when(messageHandler.getSupportedMessageType()).thenReturn("EMAIL_SENT");
        when(messageHandler.handle(any())).thenThrow(new TimeoutException("Timeout"));
        
        // When
        messageInboxService.processPendingMessages(1);
        
        // Then
        MessageInboxEntity updated = messageInboxRepository.findById(message.getId()).orElseThrow();
        assertEquals(MessageStatus.FAILED, updated.getStatus());
        assertEquals(0, updated.getRetryCount()); // Não incrementado ainda
    }
    
    @Test
    @DisplayName("Deve mover para DLQ em erro permanente")
    void shouldMoveToDLQOnPermanentError() {
        // Given
        MessageInboxEntity message = createTestMessage();
        messageInboxRepository.save(message);
        
        when(messageHandler.getSupportedMessageType()).thenReturn("EMAIL_SENT");
        when(messageHandler.handle(any()))
            .thenThrow(new JsonProcessingException("Invalid JSON"));
        
        // When
        messageInboxService.processPendingMessages(1);
        
        // Then
        MessageInboxEntity updated = messageInboxRepository.findById(message.getId()).orElseThrow();
        assertEquals(MessageStatus.DLQ, updated.getStatus());
    }
    
    @Test
    @DisplayName("Deve isolar falhas entre mensagens")
    void shouldIsolateFailuresBetweenMessages() {
        // Given
        MessageInboxEntity message1 = createTestMessage();
        MessageInboxEntity message2 = createTestMessage();
        MessageInboxEntity message3 = createTestMessage();
        messageInboxRepository.saveAll(List.of(message1, message2, message3));
        
        when(messageHandler.getSupportedMessageType()).thenReturn("EMAIL_SENT");
        when(messageHandler.handle(argThat(m -> m.getId().equals(message2.getId()))))
            .thenThrow(new RuntimeException("Error"));
        
        // When
        int processed = messageInboxService.processPendingMessages(3);
        
        // Then
        assertEquals(3, processed); // Todas foram tentadas
        assertEquals(MessageStatus.COMPLETED, 
            messageInboxRepository.findById(message1.getId()).get().getStatus());
        assertEquals(MessageStatus.FAILED, 
            messageInboxRepository.findById(message2.getId()).get().getStatus());
        assertEquals(MessageStatus.COMPLETED, 
            messageInboxRepository.findById(message3.getId()).get().getStatus());
    }
    
    private MessageInboxEntity createTestMessage() {
        return MessageInboxEntity.builder()
            .messageType("EMAIL_SENT")
            .payload("{\"to\":\"test@example.com\"}")
            .status(MessageStatus.RECEIVED)
            .correlationId(UUID.randomUUID().toString())
            .receivedAt(LocalDateTime.now())
            .retryCount(0)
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
- **CORE-018**: Business Rule Chain Pattern
- **CORE-025**: Resilience4j
- **CDU101**: Consumir Mensagem de Fila
