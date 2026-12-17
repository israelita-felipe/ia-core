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
