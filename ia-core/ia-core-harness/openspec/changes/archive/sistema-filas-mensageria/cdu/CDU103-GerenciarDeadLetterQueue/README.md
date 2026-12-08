# CDU103: Gerenciar Dead Letter Queue (DLQ)

## Metadados

| Campo | Valor |
|-------|-------|
| **Nome do CDU** | CDU103-GerenciarDeadLetterQueue |
| **Versão** | 1.0 |
| **Data** | 2026-11-06 |
| **Autor** | Arquiteto |
| **Status** | Proposed |
| **Módulos Alvo** | biblia-messaging-service, biblia-messaging-model |
| **Dependências** | CORE-025 (Resilience4j), CORE-013 (Logging e Monitoring), CORE-018 (Business Rule Chain), CORE-019 (Service Validator) |
| **Referências** | proposal.md, design.md, ADR-053, ADR-012 |

## Descrição do Caso de Uso

### Descrição Breve
Gerenciar Dead Letter Queue para mensagens que não puderam ser processadas após múltiplas tentativas, permitindo inspeção manual, replay e análise de falhas.

### Objetivos
- Armazenar mensagens falhas de forma persistente
- Permitir inspeção manual de mensagens DLQ
- Facilitar replay de mensagens após correção
- Alertar sobre acúmulo de mensagens na DLQ
- Manter rastreabilidade completa de falhas

### Escopo

**Incluído:**
- Movimento de mensagens para tabela `message_dlq`
- Metadados de falha (error type, stack trace, retry count)
- Alerta quando DLQ tem mensagens (threshold zero)
- Replay de mensagens da DLQ
- Purge de mensagens expiradas

**Excluído:**
- Análise automática de falhas (Fase 2)
- Replay automático (Fase 2)
- Dashboard de monitoramento (Fase 2)

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| DLQ Manager | Componente que gerencia a DLQ | Primário |
| Operador | Pessoa que inspeciona e replays mensagens | Secundário |
| Alerting System | Sistema que envia alertas | Secundário |

## Pré-condições

1. Tabela `message_dlq` existe no banco de dados
2. Mensagem atingiu limite de retry ou falha permanente
3. Configuração de alerta está definida

## Pós-condições

### Sucesso (Movimento para DLQ)
- Mensagem movida para `message_dlq`
- Status atualizado para `DLQ`
- Metadados de falha registrados
- Alerta enviado (se threshold > 0)

### Sucesso (Replay)
- Mensagem movida de volta para `message_inbox`
- Status resetado para `RECEIVED`
- `retry_count` resetado para 0
- Timestamp de replay registrado

## Fluxo Principal (Basic Flow)

**Trigger:** Mensagem atinge limite de retry ou falha permanente

| Passo | Descrição (Given-When-Then) |
|-------|---------------------------|
| 1 | **Dado** que uma mensagem falhou após múltiplas tentativas |
| 2 | **Dado** que `retry_count` atingiu o máximo configurado |
| 3 | **Quando** o Retry Processor detecta o limite excedido |
| 4 | **Quando** o DLQ Manager move a mensagem para `message_dlq` |
| 5 | **Então** a mensagem é copiada com todos os metadados |
| 6 | **Então** o status é definido como `DLQ` |
| 7 | **Então** `error_type`, `error_message` e `stack_trace` são registrados |
| 8 | **Então** `failed_at` timestamp é registrado |
| 9 | **Então** a mensagem é removida de `message_inbox` |
| 10 | **Quando** o Alerting System verifica a DLQ |
| 11 | **Então** um alerta é enviado se houver mensagens |

## Fluxos Alternativos

### FA1: Replay Manual de Mensagem
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que um operador seleciona uma mensagem da DLQ |
| 2 | **Quando** o operador solicita o replay |
| 3 | **Quando** o DLQ Manager move a mensagem de volta para `message_inbox` |
| 4 | **Então** o status é resetado para `RECEIVED` |
| 5 | **Então** `retry_count` é resetado para 0 |
| 6 | **Então** `replayed_at` timestamp é registrado |
| 7 | **Então** a mensagem é removida de `message_dlq` |
| 8 | **Então** o operador é notificado do sucesso |

### FA2: Purge de Mensagens Expiradas
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que mensagens na DLQ expiraram (TTL) |
| 2 | **Quando** o DLQ Manager executa job de limpeza |
| 3 | **Então** mensagens expiradas são removidas |
| 4 | **Então** o número de mensagens purgadas é logado |
| 5 | **Então** um relatório de purge é gerado |

## Fluxos de Exceção

### FE1: Falha ao Mover para DLQ
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que ocorre erro ao mover mensagem para DLQ |
| 2 | **Quando** a operação de banco falha |
| 3 | **Então** o erro é logado com stack trace |
| 4 | **Então** a mensagem permanece em `message_inbox` |
| 5 | **Então** um alerta crítico é enviado |

### FE2: Replay Sem Correção
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que um operador tenta replay sem corrigir o problema |
| 2 | **Quando** a mensagem é movida de volta para `message_inbox` |
| 3 | **Quando** o handler falha novamente |
| 4 | **Então** a mensagem volta para DLQ |
| 5 | **Então** `replay_count` é incrementado |
| 6 | **Então** um aviso é enviado ao operador |

## Fluxos de Navegação (Mestre-Detalhe)

Não aplicável (este CDU não envolve UI na Fase 1).

## Regras de Negócio

| ID | Regra | Tipo | Aplicação | Referência RN |
|----|-------|------|-----------|----------------|
| RN1 | DLQ deve alertar se tiver qualquer mensagem (threshold zero) | Alerta | Monitoramento | [MSG_015] |
| RN2 | Mensagem na DLQ deve ter metadados completos de falha | Rastreabilidade | DLQ | [MSG_016] |
| RN3 | Replay deve resetar retry_count | Estado | Replay | [MSG_017] |
| RN4 | Mensagens na DLQ devem ter TTL configurável | Expiração | DLQ | [MSG_018] |
| RN5 | Operador deve ter permissão para replay | Segurança | Replay | [MSG_019] |

## Estrutura de Dados

```mermaid
erDiagram
    MESSAGE_DLQ ||--o{ MESSAGE_DLQ_HEADER : "has"
    MESSAGE_DLQ {
        bigint id PK
        varchar message_type
        text payload
        varchar correlation_id
        timestamp failed_at
        int retry_count
        varchar error_type
        text error_message
        text stack_trace
        varchar original_status
        timestamp ttl
        int replay_count
        timestamp replayed_at
        varchar replayed_by
    }
    MESSAGE_DLQ_HEADER {
        bigint id PK
        bigint message_id FK
        varchar header_key
        text header_value
    }
```

## Contratos de Interface

### Service Method

```java
public interface DeadLetterQueueService {
    /**
     * Move uma mensagem para a DLQ
     * @param messageId ID da mensagem em message_inbox
     * @param errorType Tipo de erro
     * @param errorMessage Mensagem de erro
     * @param stackTrace Stack trace completo
     * @return ID da mensagem na DLQ
     */
    Long moveToDLQ(Long messageId, String errorType, String errorMessage, String stackTrace);
    
    /**
     * Replays uma mensagem da DLQ
     * @param dlqMessageId ID da mensagem na DLQ
     * @param replayedBy Usuário que está fazendo o replay
     * @return ID da mensagem movida de volta para inbox
     */
    Long replayMessage(Long dlqMessageId, String replayedBy);
    
    /**
     * Lista mensagens na DLQ
     * @param messageType Tipo de mensagem (opcional)
     * @param limit Limite de resultados
     * @return Lista de mensagens DLQ
     */
    List<MessageDLQDTO> listMessages(String messageType, int limit);
    
    /**
     * Remove mensagens expiradas da DLQ
     * @return Número de mensagens removidas
     */
    int purgeExpiredMessages();
}
```

### DTO

```java
public class MessageDLQDTO {
    private Long id;
    private String messageType;
    private String payload;
    private String correlationId;
    private LocalDateTime failedAt;
    private Integer retryCount;
    private String errorType;
    private String errorMessage;
    private String stackTrace;
    private LocalDateTime ttl;
    private Integer replayCount;
    private LocalDateTime replayedAt;
    private String replayedBy;
    private List<MessageDLQHeaderDTO> headers;
}
```

## Requisitos Especiais

### Performance
- Movimento para DLQ < 10ms
- Replay < 50ms
- Purge de mensagens expiradas < 1s

### Segurança
- Replay requer permissão específica
- Stack traces não devem conter dados sensíveis
- Audit trail de todos os replays

### Conformidade
- Retenção de mensagens DLQ por 90 dias (configurável)
- Auditoria de todas as operações na DLQ
- Alerta imediato para qualquer mensagem na DLQ

### Monitoramento
- Métrica: `message.dlq.count` (gauge)
- Métrica: `message.dlq.age` (histogram)
- Alerta: `message.dlq.count > 0`

## Pontos de Extensão

- **DLQ Analyzer**: Análise automática de padrões de falha (Fase 2)
- **Auto-Replay**: Replay automático após correção detectada (Fase 2)
- **DLQ Dashboard**: UI para monitoramento e gestão (Fase 2)

## Referências

- **ADRs**: CORE-025 (Resilience4j), CORE-013 (Logging e Monitoring), CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-015 (TSID), CORE-020 (SuperBuilder), CORE-012 (Testing)
- **CDUs Relacionados**: CDU102 (Processar com Retry)
- **Documentação**: proposal.md, design.md, tasks.md

## Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|--------|------|-------|----------|
| 1.0 | 2026-11-06 | Arquiteto | Criação inicial |
