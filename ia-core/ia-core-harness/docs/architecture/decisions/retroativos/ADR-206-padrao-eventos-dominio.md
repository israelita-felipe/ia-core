# ADR-206: Padrão de Eventos de Domínio (BaseServiceEvent)

## Status

✅ Aceito (Retroativo)

## Contexto e Problema

O sistema precisa de uma forma padronizada de publicar eventos de domínio quando operações de negócio significativas ocorrem, permitindo desacoplamento entre serviços e reação assíncrona a mudanças de estado.

## Drivers de Decisão

- Publicação de eventos quando operações de negócio ocorrem
- Desacoplamento entre serviços
- Suporte a eventos de Create, Update, Delete
- Carga de DTO afetado e tipo de operação

## Opções Consideradas

### Opção A: Eventos do Spring Framework (ApplicationEvent)

**Prós:** Nativo do Spring, amplamente suportado
**Contras:** Sem padronização interna de tipos de evento

### Opção B: Eventos de domínio customizados (ESCOLHIDA)

**Prós:** Padronização interna, tipos de evento bem definidos, carga de DTO afetado
**Contras:** Classe adicional para manter

## Resultado da Decisão

Adotar `BaseServiceEvent<D>` estendendo `ApplicationEvent` do Spring, com carga de DTO afetado e tipo de operação (CRUD).

## Consequências

### Positivas

- Integração nativa com Spring ApplicationEventPublisher
- Tipos de evento bem definidos (CRUD: CREATED, UPDATED, DELETED)
- Carga de DTO afetado para rastreabilidade
- Suporte a dados adicionais opcionais
- Desacoplamento entre serviços

### Negativas

- Classe adicional para manter
- Necessidade de configurar event listeners

## Confirmação de Implementação

- Classe `BaseServiceEvent<D>` em `ia-core-service/src/main/java/com/ia/core/service/event/BaseServiceEvent.java`
- Enum `CrudOperationType` em `ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java`
- Interface `EventType` para tipos de evento customizados

## Referências

- CDUs: CDU001-ExtracaoConceitosEngenharia
- RNs: RN-ENG-002 (Nível de Confiança Obrigatório)
- Nível de Confiança: 🟢 CONFIRMED (código existente em `ia-core-service`)