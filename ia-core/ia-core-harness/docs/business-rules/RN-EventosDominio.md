# RN: EventosDominio

## Visão Geral
Define a regra de negócio para publicação de eventos de domínio de forma desacoplada, permitindo comunicação entre módulos através do `DomainEventPublisher` e `BaseServiceEvent`.

## Referência
- **CDU**: CDU-EV-001 (ClasseBaseServiceEvent) / CDU-EV-002 (EnumCrudOperationType)
- **Service**: ia-core-service
- **Módulo**: ia-core-service
- **Regra**: RN-EVENTS

## Regras Implementadas

### RN-EVENTS - Domain Events para comunicacao desacoplada
- **Nome**: Domain Events para comunicação desacoplada
- **Descrição**: Garante que os eventos de domínio sejam publicados de forma desacoplada entre módulos, utilizando o `DomainEventPublisher` e classes base de evento (`BaseServiceEvent`), permitindo reação assíncrona a mudanças de estado sem acoplamento direto.
- **Critérios**:
  - Eventos de domínio devem estender `BaseServiceEvent`
  - A publicação deve ser feita via `DomainEventPublisher`
  - Os ouvintes devem ser registrados de forma desacoplada (pub/sub)
  - Cada evento deve identificar o tipo de operação (ex.: via `CrudOperationType`)
  - Falhas na publicação não devem quebrar a transação principal
- **Severidade**: AVISO
- **Referência CDU**: CDU-EV-001-ClasseBaseServiceEvent

## Padrão de Implementação
Os eventos de domínio são implementados no pacote `event` do ia-core-service, com `DomainEventPublisher` responsável pelo despacho e `BaseServiceEvent` como classe base dos eventos.

## Referências
- ADR-206: Padrão Eventos de Dominio
- ADR-005: Usar Domain Events para Comunicação Desacoplada
- Classe: `com.ia.core.service.event.DomainEventPublisher`
- Classe base: `com.ia.core.service.event.BaseServiceEvent`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
