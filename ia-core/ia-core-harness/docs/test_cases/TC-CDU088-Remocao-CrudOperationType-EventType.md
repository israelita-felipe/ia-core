# TC-CDU088-Remocao-CrudOperationType-EventType

## Identificador
TC-CDU088

## Titulo
Remocao de CrudOperationType e EventType

## CDU vinculado
UC-088 - Remocao CrudOperationType e EventType

## RN vinculados
RN-OPERACAO-003 - Remocao de tipos de operacao redundantes

## Objetivo
Verificar que `CrudOperationType` e `EventType` foram removidos e que todas as referencias usam `OperationType` e `OperationEnum`.

## Dados de teste
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Classe: `com.ia.core.service.CrudBaseService`

## Cenários de Teste

### Cenario TC-CDU088-001: CrudBaseService.afterDelete usa OperationEnum.DELETE

**Dado** que `CrudBaseService` foi compilado  
**Quando** verificamos a chamada `publishEventIfDtoNotNull` em `afterDelete`  
**Então** usa `OperationEnum.DELETE` em vez de `CrudOperationType.DELETED`

### Cenario TC-CDU088-002: CrudOperationType removido

**Dado** que o repositorio foi verificado  
**Quando** procuramos por `CrudOperationType.java`  
**Então** o arquivo nao existe mais

### Cenario TC-CDU088-003: EventType removida

**Dado** que o repositorio foi verificado  
**Quando** procuramos por `EventType.java`  
**Então** o arquivo nao existe mais

### Cenario TC-CDU088-004: Testes removidos

**Dado** que o repositorio foi verificado  
**Quando** procuramos por `CrudOperationTypeTest.java` e `EventTypeTest.java`  
**Então** ambos os arquivos nao existem mais

### Cenario TC-CDU088-005: Projeto compila e testes passam

**Dado** que todas as alteracoes foram aplicadas  
**Quando** executamos `mvn compile` e `mvn test` nos modulos afetados  
**Então** o projeto compila sem erros e todos os testes passam

## Validacoes finais
- `mvn compile -pl ia-core-service,ia-core-security-model -am` compila sem erros
- `mvn test -pl ia-core-service,ia-core-security-service -am` todos os testes passam
- Cobertura minima 85% (ADR-012) nos modulos alterados

## Nivel de confianca
🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-service, ia-core-security-model |
| Linked OpenSpec change | remocao-crudoperationtype-evento-type |
| Linked CDU | UC-088 |
| Linked RN | RN-OPERACAO-003 |
