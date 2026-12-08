# CDU101: Consumir Mensagem de Fila (Inbox Pattern)

## Metadados

| Campo | Valor |
|-------|-------|
| **Nome do CDU** | CDU101-ConsumirMensagemFila |
| **Versão** | 1.0 |
| **Data** | 2026-11-06 |
| **Autor** | Arquiteto |
| **Status** | Proposed |
| **Módulos Alvo** | biblia-messaging-service, biblia-messaging-model |
| **Dependências** | CORE-005 (Domain Events), CORE-025 (Resilience4j), CORE-018 (Business Rule Chain), CORE-019 (Service Validator) |
| **Referências** | proposal.md, design.md, ADR-053, ADR-012 |

## Descrição do Caso de Uso

### Descrição Breve
Consumir mensagens de forma segura utilizando o padrão Inbox, garantindo que mensagens não sejam perdidas e possam ser reprocessadas em caso de falha.

### Objetivos
- Garantir processamento confiável de mensagens
- Permitir reprocessamento em caso de erro
- Evitar duplicação de processamento (idempotência)
- Manter rastreabilidade de mensagens processadas

### Escopo

**Incluído:**
- Consumo de mensagens de filas/brokers
- Persistência em tabela `message_inbox`
- Processamento no ritmo apropriado
- Atualização de status (RECEIVED, PROCESSING, COMPLETED, FAILED)

**Excluído:**
- Retry automático (CDU102)
- Dead Letter Queue (CDU103)
- Routing complexo entre consumidores

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Message Consumer | Componente que consome mensagens do broker | Primário |
| Inbox Processor | Componente que processa mensagens do inbox | Secundário |
| Message Handler | Lógica de negócio que processa a mensagem | Secundário |

## Pré-condições

1. Tabela `message_inbox` existe no banco de dados
2. Message Consumer está configurado e ativo
3. Message Handler está registrado para o tipo de mensagem
4. Configuração de mensageria está definida

## Pós-condições

### Sucesso
- Mensagem persistida na tabela `message_inbox`
- Status atualizado para `COMPLETED`
- Handler executado com sucesso
- Tempo de processamento registrado

### Falha
- Mensagem persistida com status `FAILED`
- Erro registrado na mensagem
- Mensagem disponível para reprocessamento

## Fluxo Principal (Basic Flow)

**Trigger:** Mensagem recebida do broker/fila

| Passo | Descrição (Given-When-Then) |
|-------|---------------------------|
| 1 | **Dado** que uma mensagem é recebida do broker |
| 2 | **Dado** que o tipo de mensagem é conhecido |
| 3 | **Quando** o Message Consumer recebe a mensagem |
| 4 | **Quando** o Consumer persiste a mensagem na tabela `message_inbox` |
| 5 | **Então** a mensagem é salva com status `RECEIVED` |
| 6 | **Então** metadados (correlation ID, received_at) são preenchidos |
| 7 | **Quando** o Inbox Processor seleciona a mensagem para processamento |
| 8 | **Quando** o status é atualizado para `PROCESSING` |
| 9 | **Quando** o Message Handler apropriado é invocado |
| 10 | **Então** o handler processa a mensagem |
| 11 | **Então** o status é atualizado para `COMPLETED` |
| 12 | **Então** o tempo de processamento é registrado |

## Fluxos Alternativos

### FA1: Processamento Idempotente
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que a mensagem já foi processada anteriormente |
| 2 | **Quando** o Inbox Processor verifica o correlation ID |
| 3 | **Então** a mensagem é marcada como `DUPLICATE` |
| 4 | **Então** o processamento é skipado |
| 5 | **Então** um log informativo é registrado |

### FA2: Processamento com Prioridade
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que múltiplas mensagens estão pendentes |
| 2 | **Quando** o Inbox Processor seleciona mensagens |
| 3 | **Então** mensagens com maior prioridade são processadas primeiro |
| 4 | **Então** FIFO é mantido dentro da mesma prioridade |

## Fluxos de Exceção

### FE1: Falha no Handler
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o Message Handler lança uma exceção |
| 2 | **Quando** o erro ocorre durante o processamento |
| 3 | **Então** o status é atualizado para `FAILED` |
| 4 | **Então** a mensagem de erro é registrada |
| 5 | **Então** a mensagem fica disponível para retry (CDU102) |
| 6 | **Então** o erro é logado com stack trace |

### FE2: Timeout de Processamento
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o processamento excede o timeout configurado |
| 2 | **Quando** o timeout é atingido |
| 3 | **Então** o processamento é interrompido |
| 4 | **Então** o status é atualizado para `FAILED` |
| 5 | **Então** um erro de timeout é registrado |

## Fluxos de Navegação (Mestre-Detalhe)

Não aplicável (este CDU não envolve UI).

## Regras de Negócio

| ID | Regra | Tipo | Aplicação | Referência RN |
|----|-------|------|-----------|----------------|
| RN1 | Mensagem deve ser persistida antes do processamento | Atomicidade | Consumo | [MSG_003] |
| RN2 | Handler deve ser idempotente | Idempotência | Processamento | [MSG_004] |
| RN3 | Mensagem com correlation ID duplicado deve ser ignorada | Duplicação | Processamento | [MSG_005] |
| RN4 | Timeout deve ser configurável por tipo de mensagem | Configuração | Processamento | [MSG_006] |
| RN5 | Falha não deve bloquear outras mensagens | Isolamento | Processamento | [MSG_007] |

## Estrutura de Dados

```mermaid
erDiagram
    MESSAGE_INBOX ||--o{ MESSAGE_INBOX_HEADER : "has"
    MESSAGE_INBOX {
        bigint id PK
        varchar message_type UK
        text payload
        varchar status
        varchar correlation_id
        timestamp received_at
        timestamp processing_started_at
        timestamp completed_at
        int retry_count
        varchar error_message
        bigint priority
        varchar handler_class
    }
    MESSAGE_INBOX_HEADER {
        bigint id PK
        bigint message_id FK
        varchar header_key
        text header_value
    }
```

## Contratos de Interface

### Service Method

```java
public interface MessageInboxService {
    /**
     * Consome uma mensagem do broker e persiste no inbox
     * @param messageType Tipo da mensagem
     * @param payload Payload JSON da mensagem
     * @param headers Headers da mensagem
     * @return ID da mensagem criada
     */
    Long consumeMessage(String messageType, String payload, Map<String, String> headers);
    
    /**
     * Processa mensagens pendentes do inbox
     * @param batchSize Número de mensagens a processar
     * @return Número de mensagens processadas
     */
    int processPendingMessages(int batchSize);
}
```

### Handler Interface

```java
public interface MessageHandler<T> {
    /**
     * Processa uma mensagem de forma idempotente
     * @param message Mensagem a processar
     * @throws ServiceException se falhar
     */
    void handle(T message) throws ServiceException;
    
    /**
     * Retorna o tipo de mensagem suportado
     */
    String getSupportedMessageType();
}
```

## Requisitos Especiais

### Performance
- Latência de processamento < 100ms p95
- Suporte a 500+ mensagens/segundo por consumidor

### Segurança
- Payload sensível deve ser descriptografado antes do handler
- Headers de autenticação devem ser validados

### Conformidade
- Auditoria de todas as mensagens processadas
- Retenção de mensagens por 30 dias (configurável)

## Pontos de Extensão

- **Message Deserializer**: Permite diferentes formatos de payload
- **Handler Registry**: Registro dinâmico de handlers
- **Message Filter**: Filtro de mensagens antes do processamento

## Referências

- **ADRs**: CORE-005 (Domain Events), CORE-025 (Resilience4j), CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-015 (TSID), CORE-020 (SuperBuilder), CORE-012 (Testing)
- **CDUs Relacionados**: CDU100 (Publicar Mensagem), CDU102 (Processar com Retry), CDU103 (Gerenciar DLQ)
- **Documentação**: proposal.md, design.md, tasks.md

## Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|--------|------|-------|----------|
| 1.0 | 2026-11-06 | Arquiteto | Criação inicial |
