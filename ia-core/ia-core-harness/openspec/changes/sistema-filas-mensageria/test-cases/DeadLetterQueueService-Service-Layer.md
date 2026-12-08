# DeadLetterQueueService - Service Layer

## Visão Geral

Testes unitários e de integração para o serviço de gerenciamento de Dead Letter Queue.

## Conformidade com ADR-012

- **Classe de Teste Base**: `CoreServiceBase` (unitários) ou `CoreIntegrationBase` (integração) do ia-core-test
- **Referências CDU**: CDU103 (Gerenciar Dead Letter Queue)
- **Tipo de Teste**: Unitário + Integração com Testcontainers
- **Padrões de Teste**: JUnit 5, Mockito, Testcontainers, ADR-012
- **Cobertura Mínima**: 85% (ADR-012)

## Cenários de Teste

### Cenário 1: Mover Mensagem para DLQ

**Dado**: Que uma mensagem falhou após múltiplas tentativas
**Quando**: A mensagem é movida para DLQ
**Então**: A mensagem é copiada para message_dlq
**Então**: O status é atualizado para DLQ
**Então**: Metadados de falha são registrados
**Então**: A mensagem é removida de message_inbox
**Então**: Um alerta é enviado
**Referência RN**: MSG_015, MSG_016

#### Subcenários
- **1.1**: Movimento com stack trace completo
- **1.2**: Movimento com error_type TRANSIENT
- **1.3**: Movimento com error_type PERMANENT

### Cenário 2: Alertar ao Mover para DLQ

**Dado**: Que uma mensagem é movida para DLQ
**Quando**: O movimento é concluído
**Então**: Um alerta crítico é enviado
**Então**: O alerta contém detalhes da mensagem
**Então**: O alerta é enviado imediatamente (threshold zero)
**Referência RN**: MSG_015

#### Subcenários
- **2.1**: Primeira mensagem na DLQ
- **2.2**: Múltiplas mensagens na DLQ
- **2.3**: Alerta contém correlation ID

### Cenário 3: Replay Mensagem da DLQ

**Dado**: Que uma mensagem está na DLQ
**Dado**: Que o operador tem permissão MESSAGE_DLQ_REPLAY
**Quando**: O replay é solicitado
**Então**: A mensagem é movida de volta para message_inbox
**Então**: O status é resetado para RECEIVED
**Então**: retry_count é resetado para 0
**Então**: replay_count é incrementado
**Então**: replayed_at é registrado
**Então**: replayed_by é registrado
**Referência RN**: MSG_017, MSG_019

#### Subcenários
- **3.1**: Replay com sucesso
- **3.2**: Replay sem permissão (erro 403)
- **3.3**: Replay de mensagem não existente

### Cenário 4: Listar Mensagens na DLQ

**Dado**: Que há mensagens na DLQ
**Quando**: A listagem é solicitada
**Então**: Mensagens são retornadas
**Então**: Metadados de falha são incluídos
**Então**: Filtro por messageType funciona
**Então**: Limite de resultados é respeitado
**Referência RN**: MSG_016

#### Subcenários
- **4.1**: Listar todas as mensagens
- **4.2**: Filtrar por messageType
- **4.3**: Aplicar limite de resultados

### Cenário 5: Purge Mensagens Expiradas

**Dado**: Que há mensagens na DLQ expiradas
**Quando**: O job de limpeza é executado
**Então**: Mensagens expiradas são removidas
**Então**: O número de mensagens removidas é logado
**Então**: Mensagens não expiradas são mantidas
**Referência RN**: MSG_018

#### Subcenários
- **5.1**: 10 mensagens expiradas, 5 não expiradas
- **5.2**: Todas as mensagens expiradas
- **5.3**: Nenhuma mensagem expirada

### Cenário 6: Replay Sem Correção

**Dado**: Que uma mensagem é replayada sem correção
**Quando**: A mensagem falha novamente
**Então**: A mensagem volta para DLQ
**Então**: replay_count é incrementado
**Então**: Um aviso é enviado ao operador
**Referência RN**: MSG_017

#### Subcenários
- **6.1**: Primeiro replay falha
- **6.2**: Segundo replay falha
- **6.3**: Múltiplos replays consecutivos

## Fluxo do Teste

```java
@SpringBootTest
@Testcontainers
@WithMockUser(authorities = "MESSAGE_DLQ_REPLAY")
class DeadLetterQueueServiceTest extends AbstractServiceTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired
    private DeadLetterQueueService dlqService;
    
    @Autowired
    private MessageDlqRepository messageDlqRepository;
    
    @Autowired
    private MessageInboxRepository messageInboxRepository;
    
    @MockBean
    private AlertingService alertingService;
    
    @Test
    @DisplayName("Deve mover mensagem para DLQ")
    void shouldMoveMessageToDLQ() {
        // Given
        MessageInboxEntity inboxMessage = createTestMessage();
        inboxMessage = messageInboxRepository.save(inboxMessage);
        
        String errorType = "PERMANENT_FAILURE";
        String errorMessage = "Invalid JSON schema";
        String stackTrace = "com.example.JsonProcessingException: ...";
        
        // When
        Long dlqMessageId = dlqService.moveToDLQ(inboxMessage.getId(), 
            errorType, errorMessage, stackTrace);
        
        // Then
        assertNotNull(dlqMessageId);
        assertTrue(messageDlqRepository.existsById(dlqMessageId));
        assertFalse(messageInboxRepository.existsById(inboxMessage.getId()));
        
        MessageDLQEntity dlqMessage = messageDlqRepository.findById(dlqMessageId).orElseThrow();
        assertEquals(errorType, dlqMessage.getErrorType());
        assertEquals(errorMessage, dlqMessage.getErrorMessage());
        assertEquals(stackTrace, dlqMessage.getStackTrace());
        
        verify(alertingService).sendAlert(eq(AlertLevel.CRITICAL), anyString(), anyMap());
    }
    
    @Test
    @DisplayName("Deve alertar ao mover para DLQ")
    void shouldAlertWhenMovingToDLQ() {
        // Given
        MessageInboxEntity inboxMessage = createTestMessage();
        inboxMessage = messageInboxRepository.save(inboxMessage);
        
        // When
        dlqService.moveToDLQ(inboxMessage.getId(), "TRANSIENT", "Timeout", "stack");
        
        // Then
        verify(alertingService).sendAlert(
            eq(AlertLevel.CRITICAL),
            contains("Mensagem movida para DLQ"),
            argThat(map -> map.containsKey("messageId") && 
                          map.containsKey("correlationId"))
        );
    }
    
    @Test
    @DisplayName("Deve replay mensagem da DLQ")
    void shouldReplayMessageFromDLQ() {
        // Given
        MessageDLQEntity dlqMessage = createDLQMessage();
        dlqMessage = messageDlqRepository.save(dlqMessage);
        
        String replayedBy = "test-user";
        
        // When
        Long inboxMessageId = dlqService.replayMessage(dlqMessage.getId(), replayedBy);
        
        // Then
        assertNotNull(inboxMessageId);
        assertTrue(messageInboxRepository.existsById(inboxMessageId));
        assertFalse(messageDlqRepository.existsById(dlqMessage.getId()));
        
        MessageInboxEntity inboxMessage = messageInboxRepository.findById(inboxMessageId).orElseThrow();
        assertEquals(MessageStatus.RECEIVED, inboxMessage.getStatus());
        assertEquals(0, inboxMessage.getRetryCount());
    }
    
    @Test
    @DisplayName("Deve lançar erro ao replay sem permissão")
    @WithMockUser(authorities = "OTHER_PERMISSION")
    void shouldThrowErrorWhenReplayWithoutPermission() {
        // Given
        MessageDLQEntity dlqMessage = createDLQMessage();
        dlqMessage = messageDlqRepository.save(dlqMessage);
        
        // When/Then
        assertThrows(AccessDeniedException.class, () -> 
            dlqService.replayMessage(dlqMessage.getId(), "test-user"));
    }
    
    @Test
    @DisplayName("Deve listar mensagens na DLQ")
    void shouldListMessagesInDLQ() {
        // Given
        MessageDLQEntity message1 = createDLQMessage();
        MessageDLQEntity message2 = createDLQMessage();
        message2.setMessageType("ORDER_CREATED");
        messageDlqRepository.saveAll(List.of(message1, message2));
        
        // When
        List<MessageDLQDTO> messages = dlqService.listMessages(null, 10);
        
        // Then
        assertEquals(2, messages.size());
        
        // When - filtrar por tipo
        List<MessageDLQDTO> filtered = dlqService.listMessages("EMAIL_SENT", 10);
        
        // Then
        assertEquals(1, filtered.size());
        assertEquals("EMAIL_SENT", filtered.get(0).getMessageType());
    }
    
    @Test
    @DisplayName("Deve purge mensagens expiradas")
    void shouldPurgeExpiredMessages() {
        // Given
        MessageDLQEntity expiredMessage = createDLQMessage();
        expiredMessage.setTtl(LocalDateTime.now().minusDays(1));
        
        MessageDLQEntity validMessage = createDLQMessage();
        validMessage.setTtl(LocalDateTime.now().plusDays(1));
        
        messageDlqRepository.saveAll(List.of(expiredMessage, validMessage));
        
        // When
        int purged = dlqService.purgeExpiredMessages();
        
        // Then
        assertEquals(1, purged);
        assertEquals(1, messageDlqRepository.count());
        assertTrue(messageDlqRepository.existsById(validMessage.getId()));
    }
    
    @Test
    @DisplayName("Deve incrementar replay_count ao falhar novamente")
    void shouldIncrementReplayCountWhenFailingAgain() {
        // Given
        MessageDLQEntity dlqMessage = createDLQMessage();
        dlqMessage.setReplayCount(0);
        dlqMessage = messageDlqRepository.save(dlqMessage);
        
        // When - primeiro replay
        Long inboxId1 = dlqService.replayMessage(dlqMessage.getId(), "user1");
        
        // Simular falha e volta para DLQ
        MessageInboxEntity inboxMessage = messageInboxRepository.findById(inboxId1).orElseThrow();
        dlqService.moveToDLQ(inboxMessage.getId(), "PERMANENT", "Error", "stack");
        
        // When - segundo replay
        MessageDLQEntity dlqMessage2 = messageDlqRepository.findAll().get(0);
        Long inboxId2 = dlqService.replayMessage(dlqMessage2.getId(), "user2");
        
        // Then
        assertEquals(1, dlqMessage2.getReplayCount());
        assertEquals("user1", dlqMessage2.getReplayedBy());
    }
    
    private MessageInboxEntity createTestMessage() {
        return MessageInboxEntity.builder()
            .messageType("EMAIL_SENT")
            .payload("{\"to\":\"test@example.com\"}")
            .status(MessageStatus.FAILED)
            .correlationId(UUID.randomUUID().toString())
            .receivedAt(LocalDateTime.now())
            .retryCount(5)
            .errorMessage("Simulated error")
            .build();
    }
    
    private MessageDLQEntity createDLQMessage() {
        return MessageDLQEntity.builder()
            .messageType("EMAIL_SENT")
            .payload("{\"to\":\"test@example.com\"}")
            .correlationId(UUID.randomUUID().toString())
            .errorType("PERMANENT_FAILURE")
            .errorMessage("Invalid JSON")
            .stackTrace("stack trace")
            .retryCount(5)
            .failedAt(LocalDateTime.now())
            .ttl(LocalDateTime.now().plusDays(90))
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
- **CORE-013**: Logging e Monitoring
- **CDU103**: Gerenciar Dead Letter Queue
