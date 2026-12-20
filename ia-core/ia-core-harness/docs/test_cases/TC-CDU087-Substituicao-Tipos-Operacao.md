# TC-CDU087-Substituicao-Tipos-Operacao

## Identificador
TC-CDU087

## Titulo
Substituicao de tipos de operacao concreto por OperationType

## CDU vinculado
UC-087 - Substituicao Tipos Operacao por OperationType

## RN vinculados
RN-OPERACAO-002 - Substituicao de tipos de operacao concreto por OperationType

## Objetivo
Verificar que referencias a `Operation` e `CrudOperationType` foram substituídas por `OperationType` em todas as classes de producao, e que `OperationEnum` e `CrudOperationType` continuam implementando a interface para retrocompatibilidade.

## Dados de teste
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

## Cenários de Teste

### Cenario TC-CDU087-001: CrudBaseService usa OperationType

**Dado** que `CrudBaseService` foi compilado  
**Quando** verificamos as assinaturas de `afterSave` e `publishEventIfDtoNotNull`  
**Então** elas aceitam `OperationType` em vez de `CrudOperationType`

### Cenario TC-CDU087-002: SaveBaseService usa OperationType

**Dado** que `SaveBaseService` foi compilado  
**Quando** verificamos as assinaturas de `afterSave` e `determineOperationType`  
**Então** `afterSave` aceita `OperationType` e `determineOperationType` retorna `OperationType`

### Cenario TC-CDU087-003: OperationTypeStrategy retorna OperationType

**Dado** que `OperationTypeStrategy` foi compilado  
**Quando** verificamos a assinatura de `determine`  
**Então** `determine` retorna `OperationType` e usa `OperationType.INSERT`/`OperationType.UPDATE`

### Cenario TC-CDU087-004: SaveSecuredBaseService usa OperationType.INSERT/UPDATE

**Dado** que `SaveSecuredBaseService.performSave` foi compilado  
**Quando** verificamos as constantes de operacao usadas  
**Então** usa `OperationType.INSERT` para create e `OperationType.UPDATE` para update

### Cenario TC-CDU087-005: CrudSecuredBaseService usa OperationType

**Dado** que `CrudSecuredBaseService` foi compilado  
**Quando** verificamos as assinaturas de `afterSave` e `afterDelete`  
**Então** `afterSave` aceita `OperationType` e `afterDelete` usa `OperationType.DELETE`

### Cenario TC-CDU087-006: DeleteSecuredBaseService usa OperationType.DELETE

**Dado** que `DeleteSecuredBaseService.delete` foi compilado  
**Quando** verificamos a constante de operacao usada  
**Então** usa `OperationType.DELETE` em vez de `CrudOperationType.DELETED`

### Cenario TC-CDU087-007: CoreSecurityAuthorizationManager.check aceita OperationType

**Dado** que `CoreSecurityAuthorizationManager` foi compilado  
**Quando** verificamos a assinatura de `check`  
**Então** aceita `OperationType` em vez de `Operation`

### Cenario TC-CDU087-008: PrivilegeType.getOperations retorna Set<OperationType>

**Dado** que `PrivilegeType` foi compilado  
**Quando** verificamos a assinatura de `getOperations`  
**Então** retorna `Set<OperationType>` em vez de `Set<Operation>`

### Cenario TC-CDU087-009: OperacaoEnum e CrudOperationType continuam implementando OperationType

**Dado** que `OperationEnum` e `CrudOperationType` foram compilados  
**Quando** verificamos se eles implementam `OperationType`  
**Então** ambos implementam `OperationType` para retrocompatibilidade

### Cenario TC-CDU087-010: Projeto compila e testes passam

**Dado** que todas as alteracoes foram aplicadas  
**Quando** executamos `mvn compile` e `mvn test` nos modulos afetados  
**Então** o projeto compila sem erros e todos os testes passam

## Validacoes finais
- `mvn compile -pl ia-core-model,ia-core-service,ia-core-security-model,ia-core-security-service-model,ia-core-security-service -am` compila sem erros
- `mvn test -pl ia-core-security-service -am` todos os testes passam
- `mvn test -pl ia-core-service -am` todos os testes passam
- Cobertura minima 85% (ADR-012) nos modulos alterados

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-service, ia-core-security-service, ia-core-security-service-model, ia-core-security-model |
| Linked OpenSpec change | substituicao-tipos-operacao-operationtype |
| Linked CDU | UC-087 |
| Linked RN | RN-OPERACAO-002 |
