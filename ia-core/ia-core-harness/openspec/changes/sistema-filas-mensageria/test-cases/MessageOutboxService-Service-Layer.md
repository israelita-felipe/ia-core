# MessageOutboxService - Service Layer

## Visão Geral

Testes unitários e de integração para o serviço de publicação de mensagens no outbox (Transactional Outbox Pattern).

## Conformidade com ADR-012

- **Classe de Teste Base**: `CoreServiceBase` (unitários) ou `CoreIntegrationBase` (integração) do ia-core-test
- **Referências CDU**: CDU100 (Publicar Mensagem em Fila)
- **Tipo de Teste**: Unitário + Integração com Testcontainers
- **Padrões de Teste**: JUnit 5, Mockito, Testcontainers, ADR-012
- **Cobertura Mínima**: 85% (ADR-012)

## Cenários de Teste

### Cenário 1: Publicar Mensagem com Sucesso

**Dado**: Que o serviço de outbox está configurado
**Dado**: Que uma transação JPA está ativa
**Quando**: Uma mensagem válida é publicada
**Então**: A mensagem é persistida na tabela message_outbox
**Então**: O status é PENDING
**Então**: O correlation ID é gerado automaticamente
**Então**: Um evento de domínio é publicado
**Referência RN**: MSG_001, MSG_002, MSG_008, MSG_009

#### Subcenários
- **1.1**: Payload JSON válido
- **1.2**: Headers customizados são persistidos
- **1.3**: Priority é atribuída corretamente

### Cenário 2: Validar Mensagem Inválida

**Dado**: Que o serviço de outbox está configurado
**Quando**: Uma mensagem com messageType nulo é publicada
**Então**: Uma ValidationException é lançada
**Então**: A transação é rollbackada
**Então**: Nenhuma mensagem é persistida
**Então**: O erro contém código MSG_001
**Referência RN**: MSG_001

#### Subcenários
- **2.1**: MessageType nulo
- **2.2**: Payload nulo
- **2.3**: Payload JSON inválido
- **2.4**: Payload excede tamanho máximo

### Cenário 3: Garantir Atomicidade de Transação

**Dado**: Que o serviço de outbox está configurado
**Quando**: Uma mensagem é publicada junto com atualização de dados
**Quando**: A atualização de dados falha
**Então**: A transação é rollbackada
**Então**: A mensagem não é persistida
**Então**: Os dados não são atualizados
**Referência RN**: MSG_002

#### Subcenários
- **3.1**: Falha no banco durante transação
- **3.2**: Constraint violation
- **3.3**: Rollback explícito

### Cenário 4: Gerar Correlation ID Único

**Dado**: Que o serviço de outbox está configurado
**Quando**: Uma mensagem é publicada sem correlation ID
**Então**: Um correlation ID UUID v4 é gerado
**Então**: O correlation ID é único
**Então**: O correlation ID é propagado em headers
**Referência RN**: MSG_008

#### Subcenários
- **4.1**: Correlation ID fornecido é preservado
- **4.2**: Correlation ID não fornecido é gerado
- **4.3**: Correlation ID duplicado é detectado

### Cenário 5: Publicar com Payload Grande

**Dado**: Que o serviço de outbox está configurado
**Quando**: Uma mensagem com payload grande é publicada
**Então**: A mensagem é persistida se dentro do limite
**Então**: Uma ValidationException é lançada se exceder limite
**Referência RN**: MSG_001

#### Subcenários
- **5.1**: Payload exatamente no limite (1MB)
- **5.2**: Payload 1 byte acima do limite
- **5.3**: Payload bem abaixo do limite

## Fluxo do Teste

```java
@SpringBootTest
@Testcontainers
class MessageOutboxServiceTest extends AbstractServiceTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
    
    @Autowired
    private MessageOutboxService messageOutboxService;
    
    @Autowired
    private MessageOutboxRepository messageOutboxRepository;
    
    @MockBean
    private ApplicationEventPublisher eventPublisher;
    
    @Test
    @DisplayName("Deve publicar mensagem com sucesso")
    void shouldPublishMessageSuccessfully() {
        // Given
        String messageType = "EMAIL_SENT";
        String payload = "{\"to\":\"test@example.com\",\"subject\":\"Test\"}";
        Map<String, String> headers = Map.of("X-Tenant-ID", "123");
        
        // When
        Long messageId = messageOutboxService.publishMessage(messageType, payload, headers);
        
        // Then
        assertNotNull(messageId);
        MessageOutboxEntity message = messageOutboxRepository.findById(messageId).orElseThrow();
        assertEquals(messageType, message.getMessageType());
        assertEquals(payload, message.getPayload());
        assertEquals(MessageStatus.PENDING, message.getStatus());
        assertNotNull(message.getCorrelationId());
        assertEquals(0, message.getRetryCount());
        
        verify(eventPublisher).publishEvent(any(MessagePublishedEvent.class));
    }
    
    @Test
    @DisplayName("Deve lançar ValidationException quando messageType é nulo")
    void shouldThrowValidationExceptionWhenMessageTypeIsNull() {
        // Given
        String messageType = null;
        String payload = "{\"to\":\"test@example.com\"}";
        
        // When/Then
        ValidationException exception = assertThrows(ValidationException.class, () -> 
            messageOutboxService.publishMessage(messageType, payload, Map.of()));
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(e -> e.getCode().equals("MSG_001")));
        
        assertEquals(0, messageOutboxRepository.count());
    }
    
    @Test
    @DisplayName("Deve garantir atomicidade de transação")
    @Transactional
    void shouldGuaranteeTransactionAtomicity() {
        // Given
        String messageType = "EMAIL_SENT";
        String payload = "{\"to\":\"test@example.com\"}";
        
        // When - simular falha
        assertThrows(RuntimeException.class, () -> {
            messageOutboxService.publishMessage(messageType, payload, Map.of());
            throw new RuntimeException("Simulated failure");
        });
        
        // Then
        assertEquals(0, messageOutboxRepository.count());
    }
    
    @Test
    @DisplayName("Deve gerar correlation ID automaticamente")
    void shouldGenerateCorrelationIdAutomatically() {
        // Given
        String messageType = "EMAIL_SENT";
        String payload = "{\"to\":\"test@example.com\"}";
        
        // When
        Long messageId = messageOutboxService.publishMessage(messageType, payload, Map.of());
        
        // Then
        MessageOutboxEntity message = messageOutboxRepository.findById(messageId).orElseThrow();
        assertNotNull(message.getCorrelationId());
        assertDoesNotThrow(() -> UUID.fromString(message.getCorrelationId()));
    }
    
    @Test
    @DisplayName("Deve lançar erro quando payload excede tamanho máximo")
    void shouldThrowErrorWhenPayloadExceedsMaxSize() {
        // Given
        String messageType = "EMAIL_SENT";
        String payload = "x".repeat(1024 * 1024 + 1); // 1MB + 1 byte
        
        // When/Then
        ValidationException exception = assertThrows(ValidationException.class, () -> 
            messageOutboxService.publishMessage(messageType, payload, Map.of()));
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(e -> e.getCode().equals("MSG_001") && 
                          e.getMessage().contains("tamanho máximo")));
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
- **CORE-019**: Service Validator Pattern
- **CDU100**: Publicar Mensagem em Fila
