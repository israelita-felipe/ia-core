# UC-086 - Unificacao Interfaces e Enuns de Operacao

## Identificador
UC-086

## Titulo
Unificacao de interfaces e enuns de operacao (READ, INSERT, DELETE, UPDATE)

## Objetivo
Unificar os contratos de operacao CRUD espalhados em `Operation`/`OperationEnum` (ia-core-security-model) e `EventType`/`CrudOperationType` (ia-core-service) em uma interface comum `OperationType` localizada em `ia-core-model`, permitindo que `AuditHandler`, `AuditContext`, `ContextBuilder` e `LogOperationHandler` dependam da interface em vez de tipos concretos, e que novos enuns/classes possam implementar a interface para criar outros `AuditHandler` conforme necessidade.

## Rastreabilidade
- Fonte: Analise de redundancia entre interfaces e enuns de operacao no ecossistema ia-core
- Artefato OpenSpec: change `unificacao-interfaces-enuns-operacao`
- Documento AUP: este arquivo
- RN vinculados: RN-OPERACAO-001
- TC vinculados: TC-CDU086
- ADRs relacionados: ADR-018, ADR-019, ADR-003

## Atores
- Engenheiro de Software (implementa a unificacao e adapta classes de auditoria)
- Arquiteto (valida a decisao de localizacao da interface em ia-core-model)

## Pre-condicoes
- Modulo `ia-core-model` existe e e dependencia de `ia-core-security-model`, `ia-core-service` e `ia-core-security-service`
- Interfaces `Operation`, `OperationEnum`, `EventType`, `CrudOperationType` ja existem no codigo
- Classes `AuditHandler`, `AuditContext`, `ContextBuilder`, `DefaultContextBuilder`, `LogOperationHandler` ja existem e usam tipos concretos

## Pos-condicoes
- Interface `OperationType` existe em `ia-core-model` (`com.ia.core.model.operation.OperationType`) com metodo `String value()`
- Operacoes padronizadas: `READ`, `INSERT`, `DELETE`, `UPDATE`
- `OperationEnum` implementa `OperationType`
- `CrudOperationType` implementa `OperationType`
- `AuditContext.operationType` e do tipo `OperationType`
- `ContextBuilder.newContext` aceita `OperationType` em vez de `CrudOperationType`
- `DefaultContextBuilder` usa `OperationType`
- `LogOperationHandler` depende de `OperationType` em vez de `CrudOperationType`
- Novos enuns/classes podem implementar `OperationType` para criar outros `AuditHandler`

## Fluxo principal
1. Engenheiro cria a interface `OperationType` em `ia-core-model`
2. `OperationEnum` e `CrudOperationType` sao adaptados para implementar `OperationType`
3. `AuditContext`, `ContextBuilder`, `DefaultContextBuilder` e `LogOperationHandler` sao alterados para depender de `OperationType`
4. Servicos de CRUD seguro (`SaveSecuredBaseService`, `DeleteSecuredBaseService`, `CrudSecuredBaseService`) sao atualizados para passar `OperationType`
5. Testes sao atualizados para usar `OperationType`
6. Projeto compila e todos os testes de auditoria passam

## Fluxos alternativos
- AF-1: Novo modulo cria seu proprio enum implementando `OperationType` e usa `AuditHandler` sem depender de `OperationEnum` ou `CrudOperationType`

## Fluxos de excecao
- EX-1: Valor string diferente entre enuns existentes nao e unificado nesta change (cada um mantem seu `value()` atual)
- EX-2: Metodos `isCreated()`/`isUpdated()`/`isDeleted()` do `CrudOperationType` nao sao movidos para a interface nesta change

## Regras de negocio
- RN-OPERACAO-001: Unificacao de interfaces e enuns de operacao

## Casos de teste
- TC-CDU086-001: Interface OperationType existe e tem metodo value()
- TC-CDU086-002: OperationEnum implementa OperationType
- TC-CDU086-003: CrudOperationType implementa OperationType
- TC-CDU086-004: AuditContext usa OperationType em vez de CrudOperationType
- TC-CDU086-005: ContextBuilder usa OperationType em vez de CrudOperationType
- TC-CDU086-006: LogOperationHandler usa OperationType em vez de CrudOperationType

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente e design da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-security-service, ia-core-service |
| Linked OpenSpec change | unificacao-interfaces-enuns-operacao |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
