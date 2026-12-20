# RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao

## Visao Geral
Define a regra de negocio para unificar interfaces e enuns de operacao em uma interface comum `OperationType` localizada em `ia-core-model`, permitindo que `AuditHandler`, `AuditContext`, `ContextBuilder` e `LogOperationHandler` dependam da interface em vez de tipos concretos, e que novos enuns/classes implementem a interface para criar outros `AuditHandler` conforme necessidade.

## Referencia
- **CDU**: UC-086 (Unificacao Interfaces e Enuns de Operacao)
- **Service**: `ia-core-security-service`, `ia-core-service`, `ia-core-model`
- **Modulo**: `ia-core-model` (interface), `ia-core-security-service` (handlers), `ia-core-service` (CrudOperationType)
- **Regra**: OPERACAO-001

## Regra

### OPERACAO-001 - Unificacao de interfaces e enuns de operacao
- **Nome**: Unificacao de interfaces e enuns de operacao
- **Descricao**: Garante que exista uma interface comum `OperationType` em `ia-core-model` com metodo `String value()`, e que `OperationEnum` e `CrudOperationType` a implementem. Classes de auditoria (`AuditHandler`, `AuditContext`, `ContextBuilder`, `DefaultContextBuilder`, `LogOperationHandler`) devem depender de `OperationType` em vez de tipos concretos.
- **Severidade**: ALTA
- **Referencia CDU**: UC-086-Unificacao-Interfaces-Enuns-Operacao

## Critérios
- Interface `OperationType` existe em `ia-core-model/src/main/java/com/ia/core/model/operation/OperationType.java`
- Interface declara metodo `String value()`
- Operacoes padronizadas: `READ`, `INSERT`, `DELETE`, `UPDATE`
- `OperationEnum` (ia-core-security-model) implementa `OperationType`
- `CrudOperationType` (ia-core-service) implementa `OperationType`
- `AuditContext.operationType` e do tipo `OperationType`
- `ContextBuilder.newContext` aceita `OperationType` em vez de `CrudOperationType`
- `DefaultContextBuilder` usa `OperationType`
- `LogOperationHandler` usa `OperationType` em vez de `CrudOperationType`
- `SaveSecuredBaseService`, `DeleteSecuredBaseService`, `CrudSecuredBaseService` usam `OperationType` quando relevante
- Testes existentes sao atualizados para usar `OperationType`
- Projeto compila e testes de auditoria passam (minimo 85% cobertura conforme ADR-012)

## Padrao de implementacao
A interface comum e criada em `ia-core-model` para evitar que `ia-core-security-model` dependa de `ia-core-service-model`, respeitando o princípio de que modulos de entidade (JPA) nao devem ter dependencia de modulos de service. Os enuns existentes continuam existindo para retrocompatibilidade, apenas implementando a interface comum.

## Referencias
- Interface: `com.ia.core.model.operation.OperationType`
- Enum: `com.ia.core.security.model.functionality.OperationEnum`
- Enum: `com.ia.core.service.event.CrudOperationType`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Classe: `com.ia.core.security.service.lgpd.ContextBuilder`
- Classe: `com.ia.core.security.service.lgpd.DefaultContextBuilder`
- Classe: `com.ia.core.security.service.lgpd.LogOperationHandler`
- Classe: `com.ia.core.security.service.CrudSecuredBaseService`
- Classe: `com.ia.core.security.service.SaveSecuredBaseService`
- Classe: `com.ia.core.security.service.DeleteSecuredBaseService`
- Nivel de confianca: 🟢 CONFIRMED (baseado em analise de codigo existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-model, ia-core-security-service, ia-core-service |
| Linked OpenSpec change | unificacao-interfaces-enuns-operacao |
