# TC-CDU086-Unificacao-Interfaces-Enuns-Operacao

## Identificador
TC-CDU086

## Titulo
Unificacao de interfaces e enuns de operacao

## CDU vinculado
UC-086 - Unificacao Interfaces e Enuns de Operacao

## RN vinculados
RN-OPERACAO-001 - Unificacao de interfaces e enuns de operacao

## Objetivo
Verificar que a interface comum `OperationType` existe em `ia-core-model`, que `OperationEnum` e `CrudOperationType` a implementam, e que classes de auditoria dependem da interface em vez de tipos concretos.

## Dados de teste
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Enum: `com.ia.core.service.event.CrudOperationType`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Classe: `com.ia.core.security.service.lgpd.ContextBuilder`
- Classe: `com.ia.core.security.service.lgpd.DefaultContextBuilder`
- Classe: `com.ia.core.security.service.lgpd.LogOperationHandler`

## Cenários de Teste

### Cenário TC-CDU086-001: Interface OperationType existe

**Dado** que o módulo `ia-core-model` está compilado  
**Quando** verificamos a existência da interface `com.ia.core.model.operation.OperationType`  
**Então** a interface existe e declara o método `String value()`

### Cenário TC-CDU086-002: OperationEnum implementa OperationType

**Dado** que `OperationEnum` está no classpath de `ia-core-security-model`  
**Quando** compilamos o módulo `ia-core-security-model`  
**Então** `OperationEnum` implementa `OperationType` sem erro de compilação

### Cenário TC-CDU086-003: CrudOperationType implementa OperationType

**Dado** que `CrudOperationType` está no classpath de `ia-core-service`  
**Quando** compilamos o módulo `ia-core-service`  
**Então** `CrudOperationType` implementa `OperationType` sem erro de compilação

### Cenário TC-CDU086-004: Classes de auditoria usam OperationType

**Dado** que `AuditContext`, `ContextBuilder`, `DefaultContextBuilder` e `LogOperationHandler` estão no classpath  
**Quando** verificamos os tipos de parâmetro e campos dessas classes  
**Então** elas dependem de `OperationType` em vez de `CrudOperationType` ou `OperationEnum`

## Fluxo de teste

| Passo | Acao | Resultado esperado |
|-------|------|-------------------|
| 1 | Compilar modulo `ia-core-model` | Sucesso, interface `OperationType` criada |
| 2 | Verificar que `OperationType` tem metodo `String value()` | Metodo existe na interface |
| 3 | Compilar modulo `ia-core-security-model` | `OperationEnum` implementa `OperationType` sem erro |
| 4 | Compilar modulo `ia-core-service` | `CrudOperationType` implementa `OperationType` sem erro |
| 5 | Compilar modulo `ia-core-security-service` | `AuditContext`, `ContextBuilder`, `DefaultContextBuilder`, `LogOperationHandler` usam `OperationType` |
| 6 | Executar `LogOperationHandlerTest` | Todos os 5 testes passam |
| 7 | Executar `AuditChainRollbackIntegrationTest` | Ambos os testes de integracao passam |
| 8 | Executar `DefaultContextBuilderTest` | Todos os testes passam |
| 9 | Executar `LgpdAuditHandlerTest` | Todos os testes passam |
| 10 | Executar `CrudOperationTypeTest` (ia-core-service) | Todos os testes passam |
| 11 | Verificar que `OperationEnum` ainda funciona em testes de seguranca | `SecurityValueObjectContractTest`, `PrivilegeTypeTest` passam |

## Validacoes finais
- `mvn compile -pl ia-core-model,ia-core-security-model,ia-core-service,ia-core-security-service-model,ia-core-security-service,ia-core-rest -am` compila sem erros
- `mvn test -pl ia-core-security-service -am` todos os testes passam
- Cobertura minima 85% (ADR-012) nos modulos alterados

## Nivel de confianca
🟢 CONFIRMED (baseado em design da change e analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-security-service, ia-core-service |
| Linked OpenSpec change | unificacao-interfaces-enuns-operacao |
| Linked CDU | UC-086 |
| Linked RN | RN-OPERACAO-001 |
