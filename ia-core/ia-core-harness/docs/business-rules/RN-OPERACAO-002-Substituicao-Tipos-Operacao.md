# RN-OPERACAO-002-Substituicao-Tipos-Operacao

## Visao Geral
Define a regra de negocio para substituir referencias diretas a `Operation` (ia-core-security-model) e `CrudOperationType` (ia-core-service) pela interface comum `OperationType` (ia-core-model) em todas as classes de producao, mantendo `OperationEnum` e `CrudOperationType` como implementacoes da interface para retrocompatibilidade.

## Referencia
- **CDU**: UC-087 (Substituicao Tipos Operacao por OperationType)
- **Service**: `ia-core-service`, `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-model`, `ia-core-model`
- **Modulo**: `ia-core-service` (CrudBaseService, SaveBaseService, OperationTypeStrategy), `ia-core-security-service` (SaveSecuredBaseService, CrudSecuredBaseService, DeleteSecuredBaseService), `ia-core-security-service-model` (CoreSecurityAuthorizationManager), `ia-core-security-model` (PrivilegeType), `ia-core-model` (OperationType)
- **Regra**: OPERACAO-002

## Regra

### OPERACAO-002 - Substituicao de tipos de operacao concreto por OperationType
- **Nome**: Substituicao de tipos de operacao concreto por OperationType
- **Descricao**: Garante que classes de producao dependam da interface comum `OperationType` em vez de tipos concretos `Operation` ou `CrudOperationType` quando usam esses tipos como parametro, retorno ou variavel local. `OperationEnum` e `CrudOperationType` continuam existindo e implementando `OperationType` para retrocompatibilidade.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-087-Substituicao-Tipos-Operacao

## Critérios
- `CrudBaseService.afterSave(D, D, OperationType)` aceita `OperationType` em vez de `CrudOperationType`
- `CrudBaseService.publishEventIfDtoNotNull(D, OperationType)` aceita `OperationType` em vez de `CrudOperationType`
- `CrudBaseService.afterDelete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `SaveBaseService.afterSave(D, D, OperationType)` aceita `OperationType` em vez de `CrudOperationType`
- `SaveBaseService.determineOperationType(D, D)` retorna `OperationType` em vez de `CrudOperationType`
- `OperationTypeStrategy.determine(D, D)` retorna `OperationType` em vez de `CrudOperationType`
- `SaveSecuredBaseService.performSave` usa `OperationType.INSERT`/`OperationType.UPDATE` em vez de `CrudOperationType.CREATED`/`UPDATED`
- `CrudSecuredBaseService.afterSave(D, D, OperationType)` aceita `OperationType` em vez de `CrudOperationType`
- `CrudSecuredBaseService.afterDelete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `DeleteSecuredBaseService.delete` usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`
- `CoreSecurityAuthorizationManager.check(HasFunctionality, OperationType, Object)` aceita `OperationType` em vez de `Operation`
- `PrivilegeType.getOperations()` retorna `Set<OperationType>` em vez de `Set<Operation>`
- `OperationEnum` continua implementando `Operation` e `OperationType`
- `CrudOperationType` continua implementando `EventType` e `OperationType`
- Projeto compila e todos os testes passam (minimo 85% cobertura conforme ADR-012)

## Padrao de implementacao
A substituicao de tipos e feita alterando importacoes, assinaturas de metodos e referencias a constantes. Os enuns `OperationEnum` e `CrudOperationType` nao sao removidos, apenas deixam de ser usados como tipo direto nas assinaturas de metodos de producao.

## Referencias
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Enum: `com.ia.core.service.event.CrudOperationType`
- Classe: `com.ia.core.service.CrudBaseService`
- Classe: `com.ia.core.service.SaveBaseService`
- Classe: `com.ia.core.service.strategy.OperationTypeStrategy`
- Classe: `com.ia.core.security.service.SaveSecuredBaseService`
- Classe: `com.ia.core.security.service.CrudSecuredBaseService`
- Classe: `com.ia.core.security.service.DeleteSecuredBaseService`
- Classe: `com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager`
- Classe: `com.ia.core.security.model.privilege.PrivilegeType`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-service, ia-core-security-service, ia-core-security-service-model, ia-core-security-model |
| Linked OpenSpec change | substituicao-tipos-operacao-operationtype |
