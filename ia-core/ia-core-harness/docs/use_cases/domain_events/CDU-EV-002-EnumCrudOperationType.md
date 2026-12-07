# CDU-EV-002 - Enum CrudOperationType

## Metadados

| Campo | Valor |
|-------|-------|
| ID | CDU-EV-002 |
| Nome | Enum CrudOperationType |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| Status | Aprovado |
| Módulo Alvo | ia-core-service |
| Referência CDU Pai | CDU001-ExtracaoConceitosEngenharia |
| Referência RN | RN-EV_002 |

## Descrição do Caso de Uso

Definir um enum representando os tipos de operação CRUD padrão para eventos de domínio. Usado como EventType para publicação de eventos nas operações de Create, Update e Delete.

## Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Serviço de Domínio | Publica eventos com tipo de operação CRUD | Primário |
| CrudOperationType | Enum de tipos de operação CRUD | Primário |

## Pré-condições

1. Uma operação CRUD está sendo executada

## Pós-condições

### Sucesso

- O tipo de operação CRUD é definido (CREATED, UPDATED ou DELETED)
- O tipo pode ser usado como EventType em eventos de domínio

## Fluxo Principal

**Given**: Uma operação CRUD está sendo executada

**When**: O tipo de operação é determinado

**Then**:
- Se a entidade foi criada → CREATED
- Se a entidade foi atualizada → UPDATED
- Se a entidade foi excluída → DELETED

## Regras de Negócio

| ID | Regra |
|----|-------|
| RN-EV_002 | Enum CrudOperationType |

## Estrutura de Dados

| Constante | Descrição |
|-----------|-----------|
| CREATED | Entidade foi criada |
| UPDATED | Entidade foi atualizada |
| DELETED | Entidade foi excluída |

## Contratos de Interface

| Método | Assinatura |
|--------|------------|
| isCreated | boolean isCreated() → true se CREATED |
| isUpdated | boolean isUpdated() → true se UPDATED |
| isDeleted | boolean isDeleted() → true se DELETED |

## Requisitos Especiais

- **Nível de confiança**: 🟢 CONFIRMED
- **Rastreabilidade**: CDU001-ExtracaoConceitosEngenharia, RN-EV_002

## Rastreabilidade

- **CDU**: CDU-EV-002
- **RN**: RN-EV_002
- **ADR**: ADR-206-padrao-eventos-dominio.md
- **Arquivo código**: `ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java:12`