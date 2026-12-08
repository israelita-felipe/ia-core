# CDU100: Publicar Mensagem em Fila (Transactional Outbox)

## Metadados

| Campo | Valor |
|-------|-------|
| **Nome do CDU** | CDU100-PublicarMensagemFila |
| **Versão** | 1.0 |
| **Data** | 2026-11-06 |
| **Autor** | Arquiteto |
| **Status** | Proposed |
| **Módulos Alvo** | biblia-messaging-service, biblia-messaging-model |
| **Dependências** | CORE-005 (Domain Events), CORE-017 (Flyway), CORE-018 (Business Rule Chain), CORE-019 (Service Validator) |
| **Referências** | proposal.md, design.md, ADR-053, ADR-012 |

## Descrição do Caso de Uso

### Descrição Breve
Publicar mensagens de forma assíncrona e confiável utilizando o padrão Transactional Outbox, garantindo atomicidade entre atualização de dados e envio de mensagem.

### Objetivos
- Garantir que mensagens sejam publicadas de forma confiável
- Manter atomicidade entre transação de banco e publicação de mensagem
- Permitir processamento assíncrono de tarefas
- Evitar perda de mensagens em caso de falhas

### Escopo

**Incluído:**
- Publicação de mensagens em tabela outbox
- Integração com transações JPA
- Metadados de mensagem (tipo, payload, headers)
- Status de processamento (PENDING, PROCESSED, FAILED)

**Excluído:**
- Processamento de mensagens (CDU101)
- Retry automático (CDU102)
- Dead Letter Queue (CDU103)
- Routing complexo entre filas

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Negócio | Serviço que precisa publicar eventos | Primário |
| Outbox Processor | Componente que processa mensagens do outbox | Secundário |
| Message Broker | Sistema de mensageria externo (opcional) | Secundário |

## Pré-condições

1. Serviço de negócio está ativo
2. Tabela `message_outbox` existe no banco de dados
3. Transação JPA está disponível
4. Configuração de mensageria está definida

## Pós-condições

### Sucesso
- Mensagem persistida na tabela `message_outbox`
- Transação de banco commitada
- Status da mensagem definido como `PENDING`
- Metadados de tracing (correlation ID, timestamp) registrados

### Falha
- Transação rollbackada
- Nenhuma mensagem persistida
- Erro logado com contexto adequado

## Fluxo Principal (Basic Flow)

**Trigger:** Serviço de negócio precisa publicar um evento após atualizar dados

| Passo | Descrição (Given-When-Then) |
|-------|---------------------------|
| 1 | **Dado** que um serviço de negócio precisa publicar um evento |
| 2 | **Dado** que existe uma transação JPA ativa |
| 3 | **Quando** o serviço atualiza dados no banco |
| 4 | **Quando** o serviço cria uma mensagem com payload, tipo e headers |
| 5 | **Quando** o serviço insere a mensagem na tabela `message_outbox` na mesma transação |
| 6 | **Então** a transação é commitada com sucesso |
| 7 | **Então** a mensagem é persistida com status `PENDING` |
| 8 | **Então** metadados (correlation ID, created_at, retry_count) são preenchidos |
| 9 | **Então** um evento de domínio é publicado (CORE-005) para notificar o Outbox Processor |

## Fluxos Alternativos

### FA1: Publicação com Payload Grande
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o payload da mensagem excede o tamanho máximo configurado |
| 2 | **Quando** o serviço tenta inserir a mensagem |
| 3 | **Então** uma exceção de validação é lançada |
| 4 | **Então** a transação é rollbackada |
| 5 | **Então** o erro é logado com detalhes do payload |

### FA2: Publicação com Headers Customizados
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o serviço precisa adicionar headers customizados |
| 2 | **Quando** o serviço cria a mensagem com headers específicos |
| 3 | **Então** os headers são serializados e persistidos |
| 4 | **Então** o Outbox Processor pode usar os headers para routing |

## Fluxos de Exceção

### FE1: Falha na Transação do Banco
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que ocorre uma falha no banco durante a transação |
| 2 | **Quando** a transação falha |
| 3 | **Então** a transação é rollbackada |
| 4 | **Então** nenhuma mensagem é persistida |
| 5 | **Então** uma ServiceException é lançada |
| 6 | **Então** o erro é logado com stack trace |

### FE2: Validação de Mensagem Inválida
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o payload ou headers são inválidos |
| 2 | **Quando** o serviço tenta criar a mensagem |
| 3 | **Então** uma ValidationException é lançada |
| 4 | **Então** a transação é rollbackada |
| 5 | **Então** o erro é logado com detalhes da validação |

## Fluxos de Navegação (Mestre-Detalhe)

Não aplicável (este CDU não envolve UI).

## Regras de Negócio

| ID | Regra | Tipo | Aplicação | Referência RN |
|----|-------|------|-----------|----------------|
| RN1 | Mensagem deve ter tipo e payload válidos | Validação | Publicação | [MSG_001] |
| RN2 | Mensagem deve ser inserida na mesma transação dos dados | Atomicidade | Transação | [MSG_002] |
| RN3 | Mensagem deve ter correlation ID único | Rastreabilidade | Tracing | [MSG_008] |
| RN4 | Payload não pode exceder tamanho máximo | Validação | Publicação | [MSG_001] |
| RN5 | Status inicial deve ser PENDING | Estado | Publicação | [MSG_009] |

## Estrutura de Dados

```mermaid
erDiagram
    MESSAGE_OUTBOX ||--o{ MESSAGE_OUTBOX_HEADER : "has"
    MESSAGE_OUTBOX {
        bigint id PK
        varchar message_type UK
        text payload
        varchar status
        varchar correlation_id
        timestamp created_at
        timestamp processed_at
        int retry_count
        varchar error_message
        bigint priority
        timestamp ttl
    }
    MESSAGE_OUTBOX_HEADER {
        bigint id PK
        bigint message_id FK
        varchar header_key
        text header_value
    }
```

## Contratos de Interface

### Service Method

```java
public interface MessageOutboxService {
    /**
     * Publica uma mensagem no outbox dentro da transação atual
     * @param messageType Tipo da mensagem (ex: "EMAIL_SENT", "ORDER_CREATED")
     * @param payload Payload JSON da mensagem
     * @param headers Headers opcionais
     * @return ID da mensagem criada
     * @throws ServiceException se falhar
     */
    Long publishMessage(String messageType, String payload, Map<String, String> headers);
}
```

### DTO

```java
public class MessageOutboxDTO {
    private Long id;
    private String messageType;
    private String payload;
    private MessageStatus status; // PENDING, PROCESSED, FAILED
    private String correlationId;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
    private Integer retryCount;
    private String errorMessage;
    private Integer priority;
    private LocalDateTime ttl;
    private List<MessageOutboxHeaderDTO> headers;
}
```

## Requisitos Especiais

### Performance
- Latência de publicação < 50ms p95
- Suporte a 1000+ mensagens/segundo

### Segurança
- Headers sensíveis devem ser criptografados
- Payload não deve conter dados PII sem criptografia

### Conformidade
- Auditoria de todas as mensagens publicadas
- Retenção de mensagens por 90 dias (configurável)

## Pontos de Extensão

- **Message Serializer**: Permite diferentes formatos de payload (JSON, Avro, Protobuf)
- **Header Enricher**: Adiciona headers automaticamente (tenant ID, user ID)
- **Message Validator**: Validação customizada por tipo de mensagem

## Referências

- **ADRs**: CORE-005 (Domain Events), CORE-017 (Flyway), CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-015 (TSID), CORE-020 (SuperBuilder), CORE-012 (Testing)
- **CDUs Relacionados**: CDU101 (Consumir Mensagem), CDU102 (Processar com Retry), CDU103 (Gerenciar DLQ)
- **Documentação**: proposal.md, design.md, tasks.md
- **Referências Externas**: Roman Kudryashov - Event-driven architecture (2024)

## Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|--------|------|-------|----------|
| 1.0 | 2026-11-06 | Arquiteto | Criação inicial |
