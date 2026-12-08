# Proposal: Sistema de Filas e Mensageria

## Status

Proposed

## Data

2026-11-06

## Deciders

- Arquiteto
- Tech Lead

## Tags

[messaging, queue, event-driven, architecture, resilience]

## Contexto e Problema

O projeto Biblia necessita de um sistema robusto de filas e mensageria para:
- Processamento assíncrono de tarefas (envio de emails, notificações, integrações externas)
- Desacoplamento entre serviços microserviços
- Garantia de entrega e processamento confiável
- Escalabilidade e resiliência em cenários de alta carga

Atualmente, o ia-core possui:
- **Domain Events** (CORE-005): Comunicação desacoplada via Spring ApplicationEventPublisher (in-process)
- **Quartz Scheduler**: Agendamento de tarefas temporais
- **Resilience4j** (CORE-025): Circuit breaker, retry, rate limiter

No entanto, não existe um sistema de filas distribuídas para:
- Processamento assíncrono persistente
- Dead Letter Queues (DLQ)
- Retry com backoff exponencial
- Padrões de mensageria enterprise (Outbox, Inbox, Saga)

## Drivers de Decisão

### Requisitos Funcionais
- Processamento assíncrono de mensagens
- Garantia de entrega at-least-once
- Dead Letter Queue para mensagens falhas
- Retry com backoff exponencial
- Suporte a múltiplos consumidores
- Monitoramento e tracing de mensagens

### Requisitos Não-Funcionais
- Alta disponibilidade (99.9%+)
- Baixa latência (< 100ms p95)
- Alta throughput (> 10K msgs/sec)
- Resiliência a falhas
- Observabilidade completa

### Restrições
- Seguir padrões do ia-core (ADRs)
- Integração com Spring Boot 4.x
- Compatibilidade com Java 25
- Suporte a PostgreSQL como backend de filas (inicialmente)

## Revisão de Literatura - Estado da Arte (2024-2026)

### 1. Evolução dos Sistemas de Mensageria

#### Convergência entre Modelos
A linha divisória tradicional entre "messaging/queueing" (RabbitMQ) e "streaming" (Kafka) está desaparecendo:

- **RabbitMQ 3.9+ (2021)**: Introduziu Streams - log append-only, replicado, disk-based com non-destructive reads
- **RabbitMQ 3.11+ (2022)**: Super streams com particionamento e single active consumer
- **Kafka 4.2+ (2026)**: Introduziu share groups (KIP-932) com semânticas de fila

**Fonte**: RabbitMQ vs Apache Kafka - RabbitMQ Official Documentation (2026)

#### Benchmarking Comparativo (2025)
Estudo abrangente avaliando 12 sistemas de mensageria (Kafka, RabbitMQ, Pulsar, NATS JetStream, serverless event buses):

| Sistema | Throughput | Latência p95 | Observações |
|---------|-----------|--------------|--------------|
| Apache Kafka | 1.2M msgs/sec | 18ms | Maior throughput, exige expertise operacional |
| Apache Pulsar | 950K msgs/sec | 22ms | Balanceado, superior multi-tenancy |
| RabbitMQ | 800K msgs/sec | 15ms | Melhor latência, routing complexo |
| Serverless | 100K msgs/sec | 80-120ms | Elastic scaling, latência maior |

**Fonte**: "Next-Generation Event-Driven Architectures" - arXiv:2510.04404 (2025)

### 2. Padrões de Arquitetura Event-Driven

#### Transactional Outbox Pattern
Resolve o problema de "dual writes" - garantir atomicidade entre atualização de banco e envio de evento:

**Problema**: Não é possível garantir atomicidade entre transação do banco e envio de mensagem para broker externo

**Solução**: 
- Armazenar evento em tabela `outbox` na mesma transação do banco
- Processo separado (outbox relay) lê eventos e envia para broker
- Garante consistência eventual com atomicidade local

**Implementação Moderna**:
- PostgreSQL + Debezium (CDC) para captura de mudanças
- Kafka Connect para transporte
- CloudEvents para padronização de formato

**Fonte**: "Event-driven architecture on the modern stack of Java technologies" - Roman Kudryashov (2024)

#### Inbox Pattern
Processamento seguro de mensagens recebidas:

- Armazenar mensagem em tabela `inbox` antes de processar
- Processar no ritmo apropriado da aplicação
- Permite reprocessamento em caso de erro
- Evita perda de mensagens

#### Saga Pattern
Coordenação de transações distribuídas:

- Sequência de transações locais
- Cada transação publica evento para próxima
- Compensating transactions em caso de falha
- Choreography (sem coordenador central) vs Orchestration (com coordenador)

### 3. Dead Letter Queues (DLQ) - Estado da Arte

#### Trigger Conditions
Mensagens são movidas para DLQ quando:
1. Maximum delivery count exceeded
2. Explicit consumer rejection
3. Message TTL expired
4. Deserialization failure em todas as tentativas

#### Classificação de Falhas
Crítico distinguir entre falhas transitivas e permanentes:

| Tipo | Exemplos | Tratamento |
|------|----------|-------------|
| **Transiente** | Network timeout, 503, rate limit | Retry com backoff |
| **Permanente** | Malformed payload, schema mismatch, auth error | DLQ imediato |

**Erro Comum**: Retry de falhas permanentes desperdiça recursos e atrasa processamento

#### Melhores Práticas (2026)
1. **Alerting threshold zero**: Qualquer profundidade > 0 em DLQ deve alertar
2. **Exponential backoff com jitter**: Antes de DLQ
3. **Idempotência**: Handlers devem ser idempotentes
4. **Validação de schema**: No publish time, não consume time
5. **Circuit breaker**: Durante outage total
6. **Gated replay path**: Replay manual após correção

**Fonte**: "A guide to dead letter queue design" - Vercel (2026)

### 4. Padrões de Retry com Backoff

#### Estratégias Comparadas

| Estratégia | Latência | Load | Complexidade | Melhor Para |
|------------|----------|------|--------------|--------------|
| Immediate nack | Instantâneo | Alto | Baixa | Erros transitórios |
| Fixed delay requeue | Constante | Moderado | Média | APIs rate-limited |
| Exponential backoff | Crescente | Baixo | Média | Chamadas externas |
| Backoff + DLQ | Crescente + stop | Menor | Alta | Workloads produção |

#### Implementação Uber (2024)
- Múltiplas filas de retry com delays crescentes
- Cada fila tem consumidores dedicados
- DLQ como tópico final
- Leaky bucket pattern para controle de fluxo

**Fonte**: "Building Reliable Reprocessing and Dead Letter Queues with Apache Kafka" - Uber Engineering (2024)

### 5. Tecnologias Emergentes

#### AI-Enhanced Event Orchestration (AIEO)
- ML-driven predictive scaling
- Reinforcement learning para alocação dinâmica de recursos
- Multi-objective optimization
- 34% redução de latência média
- 28% melhoria em utilização de recursos
- 42% otimização de custo

**Fonte**: "Next-Generation Event-Driven Architectures" - arXiv:2510.04404 (2025)

#### Shared-Log Storage-Compute Separation
- Separação de storage e compute
- RDMA transmission
- Column-oriented storage
- Suporte a milhões de filas
- Tiered storage para redução de custo

**Fonte**: "Modern Message Queue Services and Cloud Storage" - Alibaba Cloud (2024)

## Opções Consideradas

### Opção 1: RabbitMQ como Broker Externo
| Prós | Contras |
|------|---------|
| Routing complexo (exchanges, bindings) | Infraestrutura adicional |
| DLQ nativo com políticas | Complexidade operacional |
| Prioridades, TTL, delayed delivery | Curva de aprendizado |
| Maduro, bem documentado | Dependência externa |

### Opção 2: Apache Kafka como Broker Externo
| Prós | Contras |
|------|---------|
| Alta throughput (1.2M msgs/sec) | Complexidade operacional |
| Replay de streams | Overkill para workloads simples |
| Ecossistema rico | Latência maior que RabbitMQ |
| Multi-tenancy superior | Requer expertise |

### Opção 3: PostgreSQL como Backend de Filas (Recomendado)
| Prós | Contras |
|------|---------|
| Sem infraestrutura adicional | Throughput limitado pelo DB |
| ACID transactions nativas | Escalabilidade vertical |
| Integração com existente | Menos recursos que brokers dedicados |
| Simples de operar | Não suporta routing complexo |
| Padrão Outbox/Inbox nativo | |

### Opção 4: Implementação Híbrida (Recomendado para Longo Prazo)
| Prós | Contras |
|------|---------|
| PostgreSQL para workloads simples | Complexidade maior |
| RabbitMQ/Kafka para workloads complexos | Múltiplas tecnologias |
| Flexibilidade máxima | Curva de aprendizado |
| Evolução incremental | |

## Decisão

**Implementar Opção 3 inicialmente**, com arquitetura preparada para evolução para Opção 4.

### Justificativa

1. **Alinhamento com ia-core**: Usa PostgreSQL já existente, segue ADR-017 (Flyway)
2. **Simplicidade operacional**: Sem infraestrutura adicional
3. **Padrões modernos**: Outbox/Inbox nativos, DLQ, retry com backoff
4. **Evolução incremental**: Arquitetura preparada para adicionar RabbitMQ/Kafka depois
5. **Estado da arte**: Implementa padrões validados pela indústria (2024-2026)

## Escopo

### Fase 1 (MVP)
- Implementação de filas baseadas em PostgreSQL
- Padrão Transactional Outbox
- Padrão Inbox
- Dead Letter Queue básica
- Retry com backoff exponencial
- Monitoramento básico

### Fase 2 (Enhancement)
- Padrão Saga (choreography)
- Prioridades de mensagens
- Delayed delivery
- Schema registry (CloudEvents)
- Observabilidade avançada (tracing, metrics)

### Fase 3 (Integration)
- Adaptador para RabbitMQ (opcional)
- Adaptador para Kafka (opcional)
- Multi-broker support

## Consequências

### Positivas
- ✅ Processamento assíncrono confiável
- ✅ Desacoplamento entre serviços
- ✅ Resiliência com DLQ e retry
- ✅ Observabilidade completa
- ✅ Padrões estado da arte
- ✅ Evolução incremental

### Negativas
- ❌ Curva de aprendizado para equipe
- ❌ Complexidade adicional no código
- ❌ Throughput limitado por PostgreSQL (Fase 1)
- ❌ Debugging assíncrono mais complexo

### Riscos
- **Risco 1**: Performance insuficiente para alta carga
  - **Mitigação**: Arquitetura preparada para RabbitMQ/Kafka
- **Risco 2**: Complexidade operacional
  - **Mitigação**: Documentação detalhada, exemplos
- **Risco 3**: Adoção pela equipe
  - **Mitigação**: Training, pair programming

## Links

- **Related ADRs**: CORE-005 (Domain Events), CORE-025 (Resilience4j), CORE-017 (Flyway)
- **Linked OpenSpec change**: sistema-filas-mensageria

## Notas

Esta implementação seguirá rigorosamente:
- ADRs do ia-core (CORE-005, CORE-018, CORE-019, CORE-025)
- Governança OpenSpec (CORE-053, CORE-054, CORE-066)
- Padrões de nomenclatura (CORE-010)
- Padrões de teste (CORE-012)

## Referências

1. **Next-Generation Event-Driven Architectures** - arXiv:2510.04404 (2025)
   - https://arxiv.org/abs/2510.04404

2. **Event-driven architecture on the modern stack of Java technologies** - Roman Kudryashov (2024)
   - https://romankudryashov.com/blog/2024/07/event-driven-architecture/

3. **RabbitMQ vs Apache Kafka** - RabbitMQ Official Documentation (2026)
   - https://www.rabbitmq.com/docs/compare/kafka

4. **A guide to dead letter queue design** - Vercel (2026)
   - https://vercel.com/i/dead-letter-queue-guide

5. **Building Reliable Reprocessing and Dead Letter Queues with Apache Kafka** - Uber Engineering (2024)
   - https://www.uber.com/us/en/blog/reliable-reprocessing/

6. **Modern Message Queue Services and Cloud Storage** - Alibaba Cloud (2024)
   - https://www.alibabacloud.com/blog/601410

7. **Messaging and Event Processing 2025 Buyers Guide** - ISG Research (2025)
   - https://research.isg-one.com/buyers-guide/artificial-intelligence/streaming-and-events/messaging-and-event-processing/2025

8. **Event-driven architecture usage patterns for the Kafka era** - IBM Developer (2024)
   - https://developer.ibm.com/articles/awb-event-driven-architecture-usage-patterns-kafka/

9. **Revisiting the Outbox Pattern** - Decodable (2024)
   - https://www.decodable.co/blog/revisiting-the-outbox-pattern

10. **Pattern: Messaging** - microservices.io
    - https://microservices.io/patterns/communication-style/messaging.html

11. **CORE-005: Usar Domain Events** - ia-core ADR
    - /home/israel/git/ia-core-apps/ia-core/.agents/adr/CORE_005-use-domain-events.md

12. **CORE-025: Usar Resilience4j** - ia-core ADR
    - /home/israel/git/ia-core-apps/ia-core/.agents/adr/CORE_025-use-resilience4j-for-resilience-patterns.md

13. **CORE-017: Usar Flyway para Migrações** - ia-core ADR
    - /home/israel/git/ia-core-apps/ia-core/.agents/adr/CORE_017-use-flyway-for-database-migrations.md
