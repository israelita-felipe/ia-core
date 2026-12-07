# CDU-EV-001 - Classe BaseServiceEvent

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EV-001 |
| Nome | Classe BaseServiceEvent |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EV_001 |

## Descrição do Caso de Uso

Definir um evento de domínio genérico para serviços. Representa um evento que pode ser publicado por qualquer serviço quando operações de negócio significativas ocorrem. O evento carrega o DTO afetado e o tipo da operação realizada.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Publica eventos de domínio | Primário |
| ApplicationEventListener | Ouve eventos de domínio | Secundário |

## Pré-condições

1. Uma fonte (source) do evento está disponível
2. Um DTO afetado está disponível
3. Um tipo de evento (EventType) está disponível

## Pós-condições

### Sucesso

- Um evento de domínio é criado com DTO, tipo e dados opcionais
- O evento pode ser publicado via ApplicationEventPublisher

## Fluxo Principal

**Given**: Uma fonte, DTO afetado e tipo de evento

**When**: Uma BaseServiceEvent é instanciada

**Then**:
- O DTO afetado é armazenado
- O tipo de evento é armazenado
- Dados opcionais são armazenados (se fornecidos)
- O método toString() retorna uma representação formatada do evento

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EV_001 | Classe BaseServiceEvent |

## Estrutura de Dados

| Atributo | Tipo | Descrição |
|----------|------|-----------|
| dto | D | DTO afetado pelo evento |
| eventType | EventType | Tipo do evento |
| data | Object | Dados adicionais do evento |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| BaseServiceEvent | BaseServiceEvent(Object source, D dto, EventType eventType) |
| BaseServiceEvent | BaseServiceEvent(Object source, D dto, EventType eventType, Object data) |
| getDto | D getDto() |
| getEventType | EventType getEventType() |
| getData | Object getData() |
| hasData | boolean hasData() |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EV_001

## Rastreabilidade

- **CDU**: CDU-EV-001
- **RN**: RN-EV_001
- **ADR**: ADR-206-padrao-eventos-dominio.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/event/BaseServiceEvent.java:32`