# Tasks

## 1. Criar interface OperationType em ia-core-model

- [ ] 1.1 Criar arquivo `ia-core-model/src/main/java/com/ia/core/model/operation/OperationType.java` com interface `OperationType` e método `String value()`; verificar que compila em `ia-core-model`.
- [ ] 1.2 Adicionar Javadoc completo na interface (ADR-014) incluindo @author, @since, @see; verificar geração de Javadoc.

## 2. Adaptar OperationEnum (ia-core-security-model) a implementar OperationType

- [ ] 2.1 Editar `ia-core-security-model/src/main/java/com/ia/core/security/model/functionality/OperationEnum.java` para adicionar `implements OperationType` e importar `com.ia.core.model.operation.OperationType`.
- [ ] 2.2 Verificar que `OperationEnum` já implementa `value()` (método abstrato) e que não há conflito de assinatura com a interface.
- [ ] 2.3 Executar testes de `ia-core-security-model` (ex: `SecurityValueObjectContractTest`, `PrivilegeTypeTest`) e verificar que passam.

## 3. Adaptar CrudOperationType (ia-core-service) a implementar OperationType

- [ ] 3.1 Editar `ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java` para adicionar `implements OperationType` e importar `com.ia.core.model.operation.OperationType`.
- [ ] 3.2 Verificar que `CrudOperationType` já implementa `name()` (herdado de Enum) e que não há conflito com `value()` da interface.
- [ ] 3.3 Executar testes de `ia-core-service` (ex: `CrudOperationTypeTest`, `CrudBaseServiceTest`) e verificar que passam.

## 4. Alterar AuditContext para usar OperationType

- [ ] 4.1 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AuditContext.java`:
  - Substituir import `com.ia.core.service.event.CrudOperationType` por `com.ia.core.model.operation.OperationType`.
  - Alterar campo `private CrudOperationType operationType` para `private OperationType operationType` (linha 28).
  - Alterar getter `getOperationType()` para retornar `OperationType` (linha 117).
  - Alterar setter `setOperationType(CrudOperationType)` para `setOperationType(OperationType)` (linha 121).
- [ ] 4.2 Executar testes que usam `AuditContext` (ex: `DefaultContextBuilderTest`, `LgpdAuditHandlerTest`) e verificar que passam.

## 5. Alterar ContextBuilder para usar OperationType

- [ ] 5.1 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/ContextBuilder.java`:
  - Substituir import `com.ia.core.service.event.CrudOperationType` por `com.ia.core.model.operation.OperationType`.
  - Alterar parâmetro `CrudOperationType operation` para `OperationType operation` no método `newContext` (linha 37).
  - Alterar parâmetro `CrudOperationType crudOperation` para `OperationType crudOperation` no segundo `newContext` (linha 61).
- [ ] 5.2 Verificar que a interface compila sem erros.

## 6. Alterar DefaultContextBuilder para usar OperationType

- [ ] 6.1 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/DefaultContextBuilder.java`:
  - Substituir import `com.ia.core.service.event.CrudOperationType` por `com.ia.core.model.operation.OperationType`.
  - Alterar parâmetro `CrudOperationType operation` para `OperationType operation` no `newContext` (linha 39).
  - Alterar parâmetro `CrudOperationType crudOperation` para `OperationType crudOperation` no segundo `newContext` (linha 63).
  - Atualizar chamada `context.setOperationType(operation)` e `context.setOperationType(crudOperation)` para usar `OperationType`.
- [ ] 6.2 Executar `DefaultContextBuilderTest` e verificar que passa.

## 7. Alterar LogOperationHandler para usar OperationType

- [ ] 7.1 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LogOperationHandler.java`:
  - Substituir import `com.ia.core.service.event.CrudOperationType` por `com.ia.core.model.operation.OperationType`.
  - No método `handle` (linha 68), substituir uso de `CrudOperationType` por `OperationType`.
  - Substituir chamadas `operation.isCreated()`, `operation.isUpdated()`, `operation.isDeleted()` por verificação via `operation.value()` ou métodos default da interface (se existirem).
- [ ] 7.2 Executar `LogOperationHandlerTest` e verificar que passa.

## 8. Alterar serviços de CRUD seguro que passam CrudOperationType

- [ ] 8.1 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/SaveSecuredBaseService.java`:
  - Verificar uso de `CrudOperationType.CREATED` / `CrudOperationType.UPDATED` (linhas 144-145) e atualizar para usar `OperationType` ou constantes da interface.
- [ ] 8.2 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/DeleteSecuredBaseService.java`:
  - Verificar uso de `CrudOperationType.DELETED` (linha 114) e atualizar para usar `OperationType`.
- [ ] 8.3 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/CrudSecuredBaseService.java`:
  - Verificar uso de `CrudOperationType.DELETED` (linha 74) e atualizar para usar `OperationType`.
- [ ] 8.4 Executar testes de integração de CRUD seguro (ex: `AuditChainRollbackIntegrationTest`) e verificar que passam.

## 9. Atualizar testes que usam CrudOperationType ou OperationEnum diretamente

- [ ] 9.1 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LogOperationHandlerTest.java` para usar `OperationType` em vez de `CrudOperationType`.
- [ ] 9.2 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/DefaultContextBuilderTest.java` para usar `OperationType`.
- [ ] 9.3 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LgpdAuditHandlerTest.java` para usar `OperationType`.
- [ ] 9.4 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/AuditChainRollbackIntegrationTest.java` para usar `OperationType`.
- [ ] 9.5 Executar todos os testes de `ia-core-security-service` e verificar que passam.

## 10. Compilar e validar todo o projeto

- [ ] 10.1 Executar `mvn compile -pl ia-core-model,ia-core-security-model,ia-core-service,ia-core-security-service-model,ia-core-security-service,ia-core-rest -am` e verificar que compila sem erros.
- [ ] 10.2 Executar `mvn test -pl ia-core-security-service -am` e verificar que todos os testes passam.
- [ ] 10.3 Verificar cobertura de testes (mínimo 85% conforme ADR-012) nos módulos alterados.

## Workflow follow-up

- Após revisão e aprovação da change, arquivar via `scripts/archive_change.py`.
- Sincronizar artefatos AIUP (CDU, RN, Test-Case) com a change aprovada antes de arquivar.
