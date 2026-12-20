# UC-088 - Remocao CrudOperationType e EventType

## Identificador
UC-088

## Titulo
Remocao de CrudOperationType e EventType, mantendo apenas OperationEnum e OperationType

## Objetivo
Remover a enum `CrudOperationType` (ia-core-service) e a interface `EventType` (ia-core-service) do código, consolidando todos os tipos de operacao em `OperationType` (ia-core-model) e `OperationEnum` (ia-core-security-model) como a unica implementacao restante para valores de operacao de auditoria.

## Rastreabilidade
- Fonte: Analise de tipos de operacao redundantes apos change substituicao-tipos-operacao-operationtype
- Artefato OpenSpec: change `remocao-crudoperationtype-evento-type`
- Documento AUP: este arquivo
- RN vinculados: RN-OPERACAO-003
- TC vinculados: TC-CDU088
- ADRs relacionados: ADR-018, ADR-019, ADR-001, ADR-015

## Atores
- Engenheiro de Software (remove tipos redundantes e atualiza referencias)
- Arquiteto (valida a decisao de consolidacao em OperationType + OperationEnum)

## Pré-condições
- Interface `OperationType` existe em `ia-core-model` com metodo `String value()`
- `OperationEnum` implementa `OperationType` (valores: CREATE, DELETE, READ, UPDATE, OTHER)
- `CrudOperationType` implementa `OperationType` e `EventType` (valores: CREATED, UPDATED, DELETED)
- `EventType` interface existe em `ia-core-service.event` com valores CRIADA, ATUALIZADA, EXCLUIDA
- `CrudBaseService.afterDelete` usa `CrudOperationType.DELETED`
- Testes usam `CrudOperationType.CREATED/UPDATED/DELETED`

## Pós-condições
- `CrudOperationType` enum removido do codigo
- `EventType` interface removida do codigo
- `CrudBaseService.afterDelete` usa `OperationEnum.DELETE` em vez de `CrudOperationType.DELETED`
- Todos os testes que usavam `CrudOperationType` foram atualizados para `OperationEnum`
- Testes `CrudOperationTypeTest` e `EventTypeTest` removidos
- Projeto compila e todos os testes passam

## Fluxo principal
1. Engenheiro altera `CrudBaseService.afterDelete` para usar `OperationEnum.DELETE` em vez de `CrudOperationType.DELETED`
2. Engenheiro atualiza todos os testes que usam `CrudOperationType.CREATED/UPDATED/DELETED` para usar `OperationEnum.CREATE/UPDATE/DELETE`
3. Engenheiro remove o arquivo `CrudOperationType.java`
4. Engenheiro remove o arquivo `EventType.java`
5. Engenheiro remove os testes `CrudOperationTypeTest.java` e `EventTypeTest.java`
6. Projeto compila e todos os testes passam

## Fluxos alternativos
- AF-1: Nenhum

## Fluxos de excecao
- EX-1: Valores string diferem entre `CrudOperationType.CREATED` ("CREATED") e `OperationEnum.CREATE` ("CREATE") - cada enum mantem seu valor atual

## Regras de negocio
- RN-OPERACAO-003: Remocao de tipos de operacao redundantes

## Casos de teste
- TC-CDU088-001: CrudBaseService.afterDelete usa OperationEnum.DELETE
- TC-CDU088-002: CrudOperationType enum removido
- TC-CDU088-003: EventType interface removida
- TC-CDU088-004: Testes atualizados para usar OperationEnum
- TC-CDU088-005: Projeto compila e testes passam

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-service, ia-core-security-model |
| Linked OpenSpec change | remocao-crudoperationtype-evento-type |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
