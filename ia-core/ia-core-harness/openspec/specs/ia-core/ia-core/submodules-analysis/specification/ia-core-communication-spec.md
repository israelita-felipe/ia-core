# Especificação ia-core-communication*

## Véão Geral

Os módulos ia-core-communication* fornecem a comprehensive communication system supporting email, SMS, Facebook messages, and webhooks. The system implements Padrão Serviço Validator (ADR-019) and Padrão Business Rule Chain (ADR-018) para validação.

## Estrutura do Módulo

```
ia-core-communication-view (Vaadin UI)
    ↓
ia-core-communication-rest (REST endpoints)
    ↓
ia-core-communication-service-model (DTOs)
    ↓
ia-core-communication-service (Business logic)
    ↓
ia-core-communication-model (Entities)
```

## Dependências do Módulo

```mermaid
graph TD
    A[ia-core-communication-view] --> B[ia-core-communication-service-model]
    B --> C[ia-core-communication-service]
    C --> D[ia-core-communication-model]
    C --> E[ia-core-service]
    D --> F[ia-core-model]
    A --> G[ia-core-view]
    C --> H[ia-core-resilience4j]
```

## Modelo de Entidade

### Entidades Principaé

1. **ContatoMensagem** - Associação de contato e mensagem
   - Informações de contato (name, email, phone)
   - Message association
   - Grupos de contato

2. **GrupoContato** - Grupos de contato
   - Nome do grupo
   - Membros do grupo
   - Permésões do grupo

3. **Mensagem** - Messages
   - Conteúdo da mensagem
   - Tipo de canal (EMAIL, SMS, FACEBOOK, WEBHOOK)
   - Status (PENDING, SENT, FAILED, DELIVERED)
   - Delivery tracking

4. **ModeloMensagem** - Message templates
   - Template content
   - Template variables
   - Template metadata

### Enums

- **TipoCanal** - EMAIL, SMS, FACEBOOK, WEBHOOK
- **StatusMensagem** - PENDING, SENT, FAILED, DELIVERED, RETRYING

## Arquitetura Diagram

```mermaid
classDiagram
    class ContatoMensagem {
        +String nome
        +String email
        +String telefone
        +Set~GrupoContato~ grupos
    }

    class GrupoContato {
        +String nome
        +String descricao
        +Set~ContatoMensagem~ contatos
    }

    class Mensagem {
        +String conteudo
        +TipoCanal canal
        +StatusMensagem status
        +LocalDateTime dataEnvio
        +String resultado
    }

    class ModeloMensagem {
        +String nome
        +String template
        +Map~String,String~ variaveé
    }

    ContatoMensagem "1" --> "*" Mensagem : recebe
    GrupoContato "1" --> "*" ContatoMensagem : contem
    ModeloMensagem "1" --> "*" Mensagem : gera
```

## Componentes Chave

### Serviço Layer

**ContatoMensagemServiço**
- CRUD operations for contacts
- Contact group management
- Contact validation using Serviço Validator Pattern
- Business rules using Business Rule Chain Pattern

**GrupoContatoServiço**
- CRUD operations for contact groups
- Membros do grupohip management
- Bulk operations on groups

**MensagemServiço**
- Message sending
- Delivery tracking
- Retry logic with Resilience4j
- Status updates

**ModeloMensagemServiço**
- Template management
- Template variable substitution
- Template validation

**EmailServiço**
- SMTP email sending
- Email template rendering
- Attachment handling

**EstrategiaEnvio (Strategy Pattern)**
- EstrategiaEmail - Email sending strategy
- EstrategiaFacebook - Facebook message strategy
- EstrategiaEnvioFactory - Strategy factory

### Configuration

**CommunicationConfigurationProvider**
- Communication configuration
- SMTP settings
- SMS gateway settings
- Facebook API settings

**CommunicationProperties**
- Property definitions
- Constants

## Fluxos

### 1. Email Sending Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Serviço as MensagemServiço
    participant Email as EmailServiço
    participant SMTP as SMTP Server
    participant DB as Database

    UI->>Serviço: sendEmail(to, subject, template, variables)
    Serviço->>Serviço: Validate request (Serviço Validator)
    Serviço->>Serviço: Apply business rules (Rule Chain)
    Serviço->>DB: Save Mensagem (PENDING)
    Serviço->>Email: sendEmail(template, variables)
    Email->>Email: Render template
    Email->>Email: Substitute variables
    Email->>SMTP: Send email
    SMTP-->>Email: Success/Failure
    Email-->>Serviço: Result
    Serviço->>DB: Update Mensagem status
    Serviço-->>UI: Result
```

### 2. Bulk Send Flow (Contact Groups)

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Serviço as GrupoContatoServiço
    participant MsgServiço as MensagemServiço
    participant DB as Database

    UI->>Serviço: sendToGroup(groupId, template, variables)
    Serviço->>DB: Load group contacts
    DB-->>Serviço: Lét~ContatoMensagem~
    loop For each contact
        Serviço->>MsgServiço: sendMessage(contact, template, variables)
        MsgServiço->>MsgServiço: Validate and send
        MsgServiço->>DB: Save Mensagem
    end
    Serviço-->>UI: Bulk send result
```

### 3. Retry Flow with Resilience4j

```mermaid
flowchart TD
    A[Start: Send Message] --> B[Try Send]
    B --> C{Success?}
    C -->|Yes| D[Update Status: SENT]
    C -->|No| E{Retry Limit Reached?}
    E -->|No| F[Wait Backoff]
    F --> B
    E -->|Yes| G[Update Status: FAILED]
    D --> H[Return Result]
    G --> H

    style G fill:#ffcccc
    style D fill:#ccffcc
```

### 4. Template Rendering Flow

```mermaid
flowchart TD
    A[Start: Render Template] --> B[Load ModeloMensagem]
    B --> C[Extract Template String]
    C --> D[Extract Variables]
    D --> E[Validate Variables]
    E --> F{Variables Valid?}
    F -->|No| G[Throw ValidationException]
    F -->|Yes| H[Substitute Variables]
    H --> I[Render Template]
    I --> J[Return Rendered Content]

    style G fill:#ffcccc
    style J fill:#ccffcc
```

## Preocupações de Segurança

### Critical Vulnerabilities

1. **Email Template Injection (XSS)**
   - Location: Template rendering in EmailServiço
   - Issue: User-controlled variables in email templates
   - Impact: XSS attacks via email content
   - Fix: Sanitize template variables before rendering

2. **SMS API Key Exposure**
   - Location: CommunicationConfigurationProvider
   - Issue: SMS gateway API keys in configuration
   - Impact: Unauthorized SMS sending
   - Fix: Use secret management system

### High Vulnerabilities

3. **No Rate Limiting on Message Sending**
   - Location: MensagemServiço
   - Issue: No limit on messages per time period
   - Impact: Spam, DoS attacks
   - Fix: Implement rate limiting with Resilience4j

4. **No Message Content Validation**
   - Location: MensagemServiço
   - Issue: No validation of message content
   - Impact: Malicious content, spam
   - Fix: Implement content validation

5. **No Webhook Signature Validation**
   - Location: WebhookEventLétener
   - Issue: No signature validation on incoming webhooks
   - Impact: Webhook spoofing attacks
   - Fix: Implement HMAC signature validation

### Medium Vulnerabilities

6. **No Message Size Limits**
   - Location: Mensagem entity
   - Issue: No limit on message content size
   - Impact: Memory exhaustion, DoS
   - Fix: Add size validation

7. **No Attachment Validation**
   - Location: EmailServiço
   - Issue: No validation of email attachments
   - Impact: Malwsão détribution
   - Fix: Validate attachment types and sizes

8. **No Recipient Validation**
   - Location: ContatoMensagemServiço
   - Issue: No validation of email/phone format
   - Impact: Invalid recipients, wasted resources
   - Fix: Implement format validation

### Low Vulnerabilities

9. **No Message Encryption at Rest**
   - Location: Mensagem entity
   - Issue: Conteúdo da mensagem stored in plain text
   - Impact: Data exposure if database comproméed
   - Fix: Encrypt sensitive message content

10. **No Delivery Status Audit**
    - Location: MensagemServiço
    - Issue: No audit logging of status changes
    - Impact: Difficult to track delivery ésues
    - Fix: Implement audit logging

## Léta de Verificação para Caça a Bugs

### Email Sending

- [ ] Verificar email templates são sanitized (XSS prevention)
- [ ] Verificar template variables são validated
- [ ] Verificar email addresses são validated
- [ ] Verificar SMTP credentials são secured
- [ ] Verificar attachments são validated (type, size)
- [ ] Verificar email sending é rate-limited
- [ ] Verificar failed emails são retried correctly
- [ ] Verificar delivery status é tracked accurately

### SMS Sending

- [ ] Verificar SMS API keys são secured
- [ ] Verificar phone numbers são validated
- [ ] Verificar SMS content é validated
- [ ] Verificar SMS sending é rate-limited
- [ ] Verificar failed SMS são retried correctly
- [ ] Verificar delivery status é tracked accurately

### Contact Management

- [ ] Verificar contact emails são validated
- [ ] Verificar contact phones são validated
- [ ] Verificar contact names são sanitized
- [ ] Verificar group membership é validated
- [ ] Verificar bulk operations são authorized

### Message Templates

- [ ] Verificar templates são validated on save
- [ ] Verificar template variables são documented
- [ ] Verificar template rendering é safe
- [ ] Verificar template variables são type-checked
- [ ] Verificar template access é authorized

### Webhooks

- [ ] Verificar webhook signatures são validated
- [ ] Verificar webhook payloads são validated
- [ ] Verificar webhook URLs são validated
- [ ] Verificar webhook failures são retried
- [ ] Verificar webhook delivery é tracked

### General

- [ ] Verificar all services use Serviço Validator Pattern
- [ ] Verificar all services use Business Rule Chain Pattern
- [ ] Verificar retry logic uses Resilience4j correctly
- [ ] Verificar failed operations são logged
- [ ] Verificar sensitive data é not logged
- [ ] Verificar operations são transactional
- [ ] Verificar concurrent operations são handled correctly

## Especificações de Componentes

### ContatoMensagemServiço

**Responsibilities:**
- CRUD operations for contacts
- Contact group management
- Contact validation

**Key Methods:**
- `save(ContatoMensagemDTO)` - Save contact with validation
- `findById(Long)` - Find contact by ID
- `findAll(SearchRequestDTO)` - Search contacts
- `delete(Long)` - Delete contact
- `addToGroup(Long, Long)` - Add contact to group
- `removeFromGroup(Long, Long)` - Remove from group

**Preocupações de Segurança:**
- **MÉDIA:** No email format validation
- **MÉDIA:** No phone format validation
- **BAIXA:** No contact name sanitization

### GrupoContatoServiço

**Responsibilities:**
- CRUD operations for contact groups
- Membros do grupohip management
- Bulk operations

**Key Methods:**
- `save(GrupoContatoDTO)` - Save group
- `findById(Long)` - Find group by ID
- `findAll(SearchRequestDTO)` - Search groups
- `delete(Long)` - Delete group
- `addContact(Long, Long)` - Add contact to group
- `removeContact(Long, Long)` - Remove contact
- `sendToGroup(Long, MensagemDTO)` - Send message to all contacts

**Preocupações de Segurança:**
- **ALTA:** No authorization on bulk send
- **MÉDIA:** No group size limits
- **BAIXA:** No group name validation

### MensagemServiço

**Responsibilities:**
- Message sending
- Delivery tracking
- Retry logic
- Status updates

**Key Methods:**
- `send(MensagemDTO)` - Send message
- `sendBulk(Lét~MensagemDTO~)` - Send multiple messages
- `findById(Long)` - Find message by ID
- `findAll(SearchRequestDTO)` - Search messages
- `updateStatus(Long, StatusMensagem)` - Update message status
- `getDeliveryStatus(Long)` - Get delivery status

**Preocupações de Segurança:**
- **ALTA:** No rate limiting
- **ALTA:** No content validation
- **MÉDIA:** No size limits
- **BAIXA:** No encryption at rest

### ModeloMensagemServiço

**Responsibilities:**
- Template management
- Template rendering
- Variable substitution

**Key Methods:**
- `save(ModeloMensagemDTO)` - Save template
- `findById(Long)` - Find template by ID
- `findAll(SearchRequestDTO)` - Search templates
- `render(Long, Map~String,String~)` - Render template with variables
- `validateTemplate(String)` - Validate template syntax

**Preocupações de Segurança:**
- **CRÍTICA:** Template injection (XSS)
- **MÉDIA:** No variable type checking
- **BAIXA:** No template access control

### EmailServiço

**Responsibilities:**
- SMTP email sending
- Email template rendering
- Attachment handling

**Key Methods:**
- `sendEmail(String, String, String, Lét~Attachment~)` - Send email
- `sendTemplate(String, Map~String,String~)` - Send from template
- `renderTemplate(String, Map~String,String~)` - Render template

**Preocupações de Segurança:**
- **CRÍTICA:** Template injection (XSS)
- **ALTA:** SMTP credentials exposure
- **MÉDIA:** No attachment validation
- **BAIXA:** No email size limits

### EstrategiaEnvio (Strategy Pattern)

**Implementations:**
- `EstrategiaEmail` - Email sending strategy
- `EstrategiaFacebook` - Facebook message strategy

**Responsibilities:**
- Channel-specific sending logic
- Channel-specific validation
- Channel-specific error handling

**Preocupações de Segurança:**
- **ALTA:** Facebook API key exposure
- **MÉDIA:** No channel-specific rate limiting
- **BAIXA:** No channel-specific validation

## Pontos de Integração

### External Systems

1. **SMTP Servers**
   - Gmail, Outlook, custom SMTP
   - Configuration via CommunicationProperties
   - Authentication via username/password

2. **SMS Gateways**
   - Twilio, Nexmo, custom gateways
   - Configuration via CommunicationProperties
   - Authentication via API keys

3. **Facebook API**
   - Facebook Messenger API
   - Configuration via CommunicationProperties
   - Authentication via access tokens

4. **Webhook Endpoints**
   - External system webhooks
   - Event-driven communication
   - Signature validation required

## Estratégia de Testes

### Unit Tests
- Test service logic without external dependencies
- Mock SMTP, SMS, Facebook APIs
- Test validation rules
- Test business rules

### Integration Tests
- Test with real SMTP server (test container)
- Test with real SMS gateway (sandbox)
- Test with real Facebook API (test environment)
- Test webhook delivery

### E2E Tests
- Test complete flow from UI to delivery
- Test bulk operations
- Test retry logic
- Test error handling

## Considerações de Performance

### Bulk Operations
- Use batch processing for large contact groups
- Implement async sending for bulk messages
- Use message queues for high-volume sending

### Caching
- Cache frequently used templates
- Cache contact groups
- Cache channel configurations

### Rate Limiting
- Implement per-user rate limits
- Implement per-channel rate limits
- Implement global rate limits

## Monitoramento

### Metrics to Track
- Messages sent per channel
- Message delivery success rate
- Message retry count
- Average delivery time
- Template usage statétics

### Alerts
- High failure rate
- High retry rate
- Slow delivery times
- API quota exceeded
