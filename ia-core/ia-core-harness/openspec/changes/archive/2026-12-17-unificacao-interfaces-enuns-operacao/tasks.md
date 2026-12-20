# Tasks

## 1. Criar interface OperationType em ia-core-model

- [x] T-001 Criar arquivo `ia-core-model/src/main/java/com/ia/core/model/operation/OperationType.java` com interface `OperationType` e método `String value()`; verificar que compila em `ia-core-model`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-002 Adicionar Javadoc completo na interface (ADR-014) incluindo @author, @since, @see; verificar geração de Javadoc. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 2. Adaptar OperationEnum (ia-core-security-model) a implementar OperationType

- [x] T-003 Editar `ia-core-security-model/src/main/java/com/ia/core/security/model/functionality/OperationEnum.java` para adicionar `implements OperationType` e importar `com.ia.core.model.operation.OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-004 Verificar que `OperationEnum` já implementa `value()` (método abstrato) e que não há conflito de assinatura com a interface. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-005 Executar testes de `ia-core-security-model` (ex: `SecurityValueObjectContractTest`, `PrivilegeTypeTest`) e verificar que passam. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 3. Adaptar CrudOperationType (ia-core-service) a implementar OperationType

- [x] T-006 Editar `ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java` para adicionar `implements OperationType` e importar `com.ia.core.model.operation.OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-007 Verificar que `CrudOperationType` já implementa `name()` (herdado de Enum) e que não há conflito com `value()` da interface. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-008 Executar testes de `ia-core-service` (ex: `CrudOperationTypeTest`, `CrudBaseServiceTest`) e verificar que passam. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 4. Alterar AuditContext para usar OperationType

- [x] T-009 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/AuditContext.java`: substituir import `com.ia.core.service.event.CrudOperationType` por `com.ia.core.model.operation.OperationType`; alterar campo `private CrudOperationType operationType` para `private OperationType operationType` (linha 28); alterar getter/setter (linhas 117-123). [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-010 Executar testes que usam `AuditContext` (ex: `DefaultContextBuilderTest`, `LgpdAuditHandlerTest`) e verificar que passam. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 5. Alterar ContextBuilder para usar OperationType

- [x] T-011 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/ContextBuilder.java`: substituir import `CrudOperationType` por `OperationType`; alterar parâmetro `CrudOperationType operation` para `OperationType operation` no `newContext` (linha 37); alterar parâmetro `CrudOperationType crudOperation` para `OperationType crudOperation` no segundo `newContext` (linha 61). [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-012 Verificar que a interface compila sem erros. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 6. Alterar DefaultContextBuilder para usar OperationType

- [x] T-013 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/DefaultContextBuilder.java`: substituir import `CrudOperationType` por `OperationType`; alterar parâmetros `CrudOperationType operation` para `OperationType operation` nos métodos `newContext` (linhas 39, 63); atualizar chamadas `context.setOperationType()`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-014 Executar `DefaultContextBuilderTest` e verificar que passa. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 7. Alterar LogOperationHandler para usar OperationType

- [x] T-015 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/LogOperationHandler.java`: substituir import `CrudOperationType` por `OperationType`; no método `handle` (linha 68), substituir uso de `CrudOperationType` por `OperationType`; substituir chamadas `operation.isCreated()`, `operation.isUpdated()`, `operation.isDeleted()` por verificação via `operation.value()`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-016 Executar `LogOperationHandlerTest` e verificar que passa. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 8. Alterar serviços de CRUD seguro que passam CrudOperationType

- [x] T-017 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/SaveSecuredBaseService.java`: verificar uso de `CrudOperationType.CREATED`/`UPDATED` (linhas 144-145) e atualizar para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-018 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/DeleteSecuredBaseService.java`: verificar uso de `CrudOperationType.DELETED` (linha 114) e atualizar para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-019 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/CrudSecuredBaseService.java`: verificar uso de `CrudOperationType.DELETED` (linha 74) e atualizar para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-020 Executar testes de integração de CRUD seguro (ex: `AuditChainRollbackIntegrationTest`) e verificar que passam. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 9. Atualizar testes que usam CrudOperationType ou OperationEnum diretamente

- [x] T-021 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LogOperationHandlerTest.java` para usar `OperationType` em vez de `CrudOperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-022 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/DefaultContextBuilderTest.java` para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-023 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LgpdAuditHandlerTest.java` para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-024 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/AuditChainRollbackIntegrationTest.java` para usar `OperationType`. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## 10. Compilar e validar todo o projeto

- [x] T-025 Executar `mvn compile -pl ia-core-model,ia-core-security-model,ia-core-service,ia-core-security-service-model,ia-core-security-service,ia-core-rest -am` e verificar que compila sem erros. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-026 Executar `mvn test -pl ia-core-security-service -am` e verificar que todos os testes passam. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-027 Verificar cobertura de testes (mínimo 85% conforme ADR-012) nos módulos alterados. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md
- [x] T-028 Validar rastreabilidade bidirecional entre artefatos AIUP, tasks OpenSpec, testes e código. [UC-086] [RN-OPERACAO-001] [TC-CDU086] docs/use_cases/UC-086-Unificacao-Interfaces-Enuns-Operacao.md docs/business-rules/RN-OPERACAO-001-Unificacao-Interfaces-Enuns-Operacao.md docs/test_cases/TC-CDU086-Unificacao-Interfaces-Enuns-Operacao.md

## Workflow follow-up

- Após revisão e aprovação da change, arquivar via `scripts/archive_change.py`.
- Sincronizar artefatos AIUP (CDU, RN, Test-Case) com a change aprovada antes de arquivar.
