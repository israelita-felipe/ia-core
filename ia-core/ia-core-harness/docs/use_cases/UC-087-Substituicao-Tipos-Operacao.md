# UC-087 - Substituicao Tipos Operacao por OperationType

## Identificador
UC-087

## Titulo
Substituicao de tipos de operacao concreto por interface comum OperationType

## Objetivo
Substituir referencias diretas a `Operation` (ia-core-security-model) e `CrudOperationType` (ia-core-service) pela interface comum `OperationType` (ia-core-model) em todas as classes de producao que os usam como tipo de parametro, retorno ou variavel local, mantendo `OperationEnum` e `CrudOperationType` como implementacoes da interface para retrocompatibilidade.

## Rastreabilidade
- Fonte: Analise de referencias remanescentes a Operation e CrudOperationType apos change unificacao-interfaces-enuns-operacao
- Artefato OpenSpec: change `substituicao-tipos-operacao-operationtype`
- Documento AUP: este arquivo
- RN vinculados: RN-OPERACAO-002
- TC vinculados: TC-CDU087
- ADRs relacionados: ADR-018, ADR-019, ADR-001, ADR-015

## Atores
- Engenheiro de Software (realiza a substituicao de tipos nas classes de producao)
- Arquiteto (valida a decisao de usar OperationType como tipo unificado)

## Pré-condições
- Interface `OperationType` existe em `ia-core-model` (`com.ia.core.model.operation.OperationType`) com metodo `String value()`
- `OperationEnum` implementa `OperationType` (change anterior)
- `CrudOperationType` implementa `OperationType` (change anterior)
- Classes `CrudBaseService`, `SaveBaseService`, `OperationTypeStrategy`, `SaveSecuredBaseService`, `CrudSecuredBaseService`, `DeleteSecuredBaseService` usam `CrudOperationType` como tipo
- Classes `PrivilegeType`, `CoreSecurityAuthorizationManager` usam `Operation` como tipo

## Pós-condições
- `CrudBaseService.afterSave` e `publishEventIfDtoNotNull` aceitam `OperationType` em vez de `CrudOperationType`
- `CrudBaseService.afterDelete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `SaveBaseService.afterSave` aceita `OperationType` em vez de `CrudOperationType`
- `SaveBaseService.determineOperationType` retorna `OperationType` em vez de `CrudOperationType`
- `OperationTypeStrategy.determine` retorna `OperationType` em vez de `CrudOperationType`
- `SaveSecuredBaseService.performSave` usa `OperationType.INSERT`/`OperationType.UPDATE` em vez de `CrudOperationType.CREATED`/`UPDATED`
- `CrudSecuredBaseService.afterSave` aceita `OperationType` em vez de `CrudOperationType`
- `CrudSecuredBaseService.afterDelete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `DeleteSecuredBaseService.delete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `CoreSecurityAuthorizationManager.check` aceita `OperationType` em vez de `Operation`
- `PrivilegeType.getOperations` retorna `Set<OperationType>` em vez de `Set<Operation>`
- `OperationEnum` e `CrudOperationType` continuam existindo e implementando `OperationType`
- Projeto compila e todos os testes passam

## Fluxo principal
1. Engenheiro altera `CrudBaseService` para usar `OperationType` em vez de `CrudOperationType`
2. Engenheiro altera `SaveBaseService` para usar `OperationType` em vez de `CrudOperationType`
3. Engenheiro altera `OperationTypeStrategy` para usar `OperationType` em vez de `CrudOperationType`
4. Engenheiro altera `SaveSecuredBaseService` para usar `OperationType.INSERT`/`UPDATE` em vez de `CrudOperationType.CREATED`/`UPDATED`
5. Engenheiro altera `CrudSecuredBaseService` para usar `OperationType` em vez de `CrudOperationType`
6. Engenheiro altera `DeleteSecuredBaseService` para usar `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
7. Engenheiro altera `CoreSecurityAuthorizationManager` para usar `OperationType` em vez de `Operation`
8. Engenheiro altera `PrivilegeType` para usar `Set<OperationType>` em vez de `Set<Operation>`
9. Projeto compila e todos os testes passam

## Fluxos alternativos
- AF-1: Novos servicos que precisam de tipo de operacao usam `OperationType` diretamente sem depender de `CrudOperationType` ou `Operation`

## Fluxos de excecao
- EX-1: Valores string diferem entre `OperationEnum.CREATE` ("CREATE") e `OperationType.INSERT` ("INSERT") - cada um mantem seu valor atual para retrocompatibilidade
- EX-2: `CrudOperationType` tem metodos `isCreated()`/`isUpdated()`/`isDeleted()` que nao estao em `OperationType` - esses metodos continuam disponíveis no enum

## Regras de negocio
- RN-OPERACAO-002: Substituicao de tipos de operacao concreto por OperationType

## Casos de teste
- TC-CDU087-001: CrudBaseService usa OperationType como tipo de parametro
- TC-CDU087-002: SaveBaseService usa OperationType como tipo de retorno e parametro
- TC-CDU087-003: OperationTypeStrategy retorna OperationType
- TC-CDU087-004: SaveSecuredBaseService usa OperationType.INSERT/UPDATE
- TC-CDU087-005: CrudSecuredBaseService usa OperationType
- TC-CDU087-006: DeleteSecuredBaseService usa OperationType.DELETE
- TC-CDU087-007: CoreSecurityAuthorizationManager.check aceita OperationType
- TC-CDU087-008: PrivilegeType.getOperations retorna Set<OperationType>
- TC-CDU087-009: Projeto compila e testes passam

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente e referencias encontradas)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-service, ia-core-security-service, ia-core-security-service-model, ia-core-security-model |
| Linked OpenSpec change | substituicao-tipos-operacao-operationtype |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
