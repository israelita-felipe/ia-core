# CDU102: Processar Mensagem com Retry e Backoff Exponencial

## Metadados

| Campo | Valor |
|-------|-------|
| **Nome do CDU** | CDU102-ProcessarMensagemRetryBackoff |
| **Versão** | 1.0 |
| **Data** | 2026-11-06 |
| **Autor** | Arquiteto |
| **Status** | Proposed |
| **Módulos Alvo** | biblia-messaging-service, biblia-messaging-model |
| **Dependências** | CORE-025 (Resilience4j), CORE-018 (Business Rule Chain), CORE-019 (Service Validator) |
| **Referências** | proposal.md, design.md, ADR-053, ADR-012 |

## Descrição do Caso de Uso

### Descrição Breve
Implementar estratégia de retry com backoff exponencial para mensagens falhas, distinguindo entre falhas transitivas e permanentes para otimizar o uso de recursos.

### Objetivos
- Recuperar automaticamente de falhas transitivas
- Evitar spam de retries em falhas permanentes
- Implementar backoff exponencial com jitter
- Reduzir carga em sistemas downstream

### Escopo

**Incluído:**
- Classificação de falhas (transiente vs permanente)
- Retry com backoff exponencial
- Jitter para evitar thundering herd
- Limite máximo de tentativas
- Atualização de retry_count

**Excluído:**
- Dead Letter Queue (CDU103)
- Circuit breaker (Fase 2)
- Retry com delay programado (Fase 2)

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Retry Processor | Componente que gerencia retries | Primário |
| Message Handler | Lógica de negócio que processa a mensagem | Secundário |
| Error Classifier | Componente que classifica falhas | Secundário |

## Pré-condições

1. Mensagem está com status `FAILED` na tabela `message_inbox`
2. `retry_count` é menor que o máximo configurado
3. Configuração de retry está definida

## Pós-condições

### Sucesso (Retry Bem-sucedido)
- Mensagem processada com sucesso
- Status atualizado para `COMPLETED`
- `retry_count` incrementado
- Tempo de retry registrado

### Falha (Retry Excedido)
- Mensagem movida para Dead Letter Queue (CDU103)
- Status atualizado para `DLQ`
- `retry_count` no máximo
- Motivo da falha registrado

## Fluxo Principal (Basic Flow)

**Trigger:** Mensagem com status `FAILED` e `retry_count` < máximo

| Passo | Descrição (Given-When-Then) |
|-------|---------------------------|
| 1 | **Dado** que uma mensagem falhou no processamento |
| 2 | **Dado** que `retry_count` é menor que o máximo configurado |
| 3 | **Quando** o Retry Processor seleciona a mensagem |
| 4 | **Quando** o Error Classifier classifica a falha |
| 5 | **Então** a falha é identificada como transiente ou permanente |
| 6 | **Quando** a falha é transiente |
| 7 | **Quando** o delay de retry é calculado (exponential backoff + jitter) |
| 8 | **Quando** o Retry Processor aguarda o delay |
| 9 | **Quando** o status é atualizado para `PROCESSING` |
| 10 | **Quando** o Message Handler é invocado novamente |
| 11 | **Então** o handler processa a mensagem |
| 12 | **Então** `retry_count` é incrementado |
| 13 | **Quando** o processamento é bem-sucedido |
| 14 | **Então** o status é atualizado para `COMPLETED` |

## Fluxos Alternativos

### FA1: Falha Permanente
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o Error Classifier classifica a falha como permanente |
| 2 | **Quando** a falha é identificada (ex: schema mismatch, auth error) |
| 3 | **Então** a mensagem é movida imediatamente para DLQ |
| 4 | **Então** nenhum retry é executado |
| 5 | **Então** o motivo é registrado |

### FA2: Backoff com Jitter
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que é o retry número N |
| 2 | **Quando** o delay base é calculado (2^N segundos) |
| 3 | **Quando** o jitter é adicionado (±25% aleatório) |
| 4 | **Então** o delay final é base + jitter |
| 5 | **Então** o Retry Processor aguarda o delay final |

## Fluxos de Exceção

### FE1: Limite de Retry Excedido
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que `retry_count` atingiu o máximo configurado |
| 2 | **Quando** o Retry Processor tenta processar a mensagem |
| 3 | **Então** a mensagem é movida para DLQ |
| 4 | **Então** o status é atualizado para `DLQ` |
| 5 | **Então** o motivo "MAX_RETRIES_EXCEEDED" é registrado |

### FE2: Classificação de Falha Indeterminada
| Passo | Descrição |
|-------|-----------|
| 1 | **Dado** que o Error Classifier não consegue classificar a falha |
| 2 | **Quando** a falha é desconhecida |
| 3 | **Então** a falha é tratada como transiente por padrão |
| 4 | **Então** o retry é executado |
| 5 | **Então** um log de warning é registrado |

## Fluxos de Navegação (Mestre-Detalhe)

Não aplicável (este CDU não envolve UI).

## Regras de Negócio

| ID | Regra | Tipo | Aplicação | Referência RN |
|----|-------|------|-----------|----------------|
| RN1 | Falhas transitivas devem ser retryadas com backoff | Retry | Processamento | [MSG_010] |
| RN2 | Falhas permanentes devem ir para DLQ imediatamente | Classificação | Processamento | [MSG_011] |
| RN3 | Backoff deve ser exponencial com jitter | Retry | Processamento | [MSG_012] |
| RN4 | Limite máximo de retry deve ser configurável | Configuração | Processamento | [MSG_013] |
| RN5 | Retry não deve exceder TTL da mensagem | Expiração | Processamento | [MSG_014] |

## Estrutura de Dados

```mermaid
erDiagram
    MESSAGE_INBOX {
        bigint id PK
        varchar message_type
        text payload
        varchar status
        varchar correlation_id
        timestamp received_at
        timestamp processing_started_at
        timestamp completed_at
        int retry_count
        varchar error_message
        varchar error_type
        timestamp next_retry_at
        bigint priority
    }
```

## Contratos de Interface

### Service Method

```java
public interface MessageRetryService {
    /**
     * Processa mensagens falhas com retry
     * @param batchSize Número de mensagens a processar
     * @return Número de mensagens processadas
     */
    int processFailedMessages(int batchSize);
    
    /**
     * Calcula o delay de retry com backoff exponencial e jitter
     * @param retryCount Número atual de retries
     * @param baseDelayMs Delay base em milissegundos
     * @return Delay em milissegundos
     */
    long calculateRetryDelay(int retryCount, long baseDelayMs);
}
```

### Error Classifier Interface

```java
public interface ErrorClassifier {
    /**
     * Classifica uma exceção como transiente ou permanente
     * @param exception Exceção a classificar
     * @return Tipo de falha
     */
    FailureType classify(Exception exception);
}

public enum FailureType {
    TRANSIENT,   // Network timeout, rate limit, 503
    PERMANENT,  // Schema mismatch, auth error, malformed payload
    UNKNOWN      // Tratado como transiente por padrão
}
```

## Requisitos Especiais

### Performance
- Cálculo de delay < 1ms
- Processamento de retry não deve bloquear outras mensagens

### Configuração
- `retry.maxAttempts`: Máximo de tentativas (padrão: 5)
- `retry.baseDelayMs`: Delay base em ms (padrão: 1000)
- `retry.maxDelayMs`: Delay máximo em ms (padrão: 60000)
- `retry.jitterPercent`: Percentual de jitter (padrão: 25)

### Conformidade
- Auditoria de todos os retries
- Métricas de taxa de sucesso/falha por tipo de mensagem

## Pontos de Extensão

- **Custom Backoff Strategy**: Permite diferentes estratégias de backoff
- **Failure Classifier Custom**: Classificação customizada por tipo de mensagem
- **Retry Scheduler**: Agendamento de retries em filas separadas (Fase 2)

## Referências

- **ADRs**: CORE-025 (Resilience4j), CORE-018 (Business Rule Chain), CORE-019 (Service Validator), CORE-015 (TSID), CORE-020 (SuperBuilder), CORE-012 (Testing)
- **CDUs Relacionados**: CDU101 (Consumir Mensagem), CDU103 (Gerenciar DLQ)
- **Documentação**: proposal.md, design.md, tasks.md

## Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|--------|------|-------|----------|
| 1.0 | 2026-11-06 | Arquiteto | Criação inicial |
