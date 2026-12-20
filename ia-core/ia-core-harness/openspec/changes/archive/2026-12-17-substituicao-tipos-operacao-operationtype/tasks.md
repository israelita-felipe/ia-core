# Tasks

## 1. CrudBaseService (ia-core-service)

- [x] T-001 Editar `ia-core-service/src/main/java/com/ia/core/service/CrudBaseService.java`: substituir import `CrudOperationType` por `OperationType`; alterar parametros `CrudOperationType operationType` para `OperationType operationType` (linhas 62, 74); alterar `CrudOperationType.DELETED` para `OperationType.DELETE` (linha 70); atualizar Javadoc. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-002 Executar testes de `ia-core-service` (ex: `CrudBaseServiceTest`) e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 2. SaveBaseService (ia-core-service)

- [x] T-003 Editar `ia-core-service/src/main/java/com/ia/core/service/SaveBaseService.java`: substituir import `CrudOperationType` por `OperationType`; alterar parametro `CrudOperationType operationType` para `OperationType operationType` (linha 61); alterar retorno `determineOperationType` de `CrudOperationType` para `OperationType` (linha 156); alterar variavel local `CrudOperationType operationType` para `OperationType operationType` (linha 107); atualizar Javadoc. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-004 Executar testes de `ia-core-service` (ex: `SaveBaseServiceTest` se existir) e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 3. OperationTypeStrategy (ia-core-service)

- [x] T-005 Editar `ia-core-service/src/main/java/com/ia/core/service/strategy/OperationTypeStrategy.java`: substituir import `CrudOperationType` por `OperationType`; alterar retorno `determine` de `CrudOperationType` para `OperationType` (linha 40); alterar `CrudOperationType.UPDATED` para `OperationType.UPDATE` (linha 58); alterar `CrudOperationType.CREATED` para `OperationType.INSERT` (linha 60); atualizar Javadoc. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-006 Executar testes de `ia-core-service` (ex: `OperationTypeStrategyTest`) e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 4. SaveSecuredBaseService (ia-core-security-service)

- [x] T-007 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/SaveSecuredBaseService.java`: remover import `CrudOperationType` (ja tem `OperationType` importado); alterar `CrudOperationType.CREATED` para `OperationType.INSERT` e `CrudOperationType.UPDATED` para `OperationType.UPDATE` (linha 141). [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-008 Executar testes de `ia-core-security-service` e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 5. CrudSecuredBaseService (ia-core-security-service)

- [x] T-009 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/CrudSecuredBaseService.java`: substituir import `CrudOperationType` por `OperationType`; alterar parametro `CrudOperationType operationType` para `OperationType operationType` (linha 74); alterar `CrudOperationType.DELETED` para `OperationType.DELETE` (linha 92). [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-010 Executar testes de `ia-core-security-service` e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 6. DeleteSecuredBaseService (ia-core-security-service)

- [x] T-011 Editar `ia-core-security-service/src/main/java/com/ia/core/security/service/DeleteSecuredBaseService.java`: remover import `CrudOperationType` (ja tem `OperationType` importado); alterar `CrudOperationType.DELETED` para `OperationType.DELETE` (linha 116). [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-012 Executar testes de `ia-core-security-service` e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 7. CoreSecurityAuthorizationManager (ia-core-security-service-model)

- [x] T-013 Editar `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/authorization/CoreSecurityAuthorizationManager.java`: substituir import `Operation` por `OperationType`; alterar parametro `Operation operation` para `OperationType operation` (linha 58). [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-014 Executar testes de `ia-core-security-service-model` e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 8. PrivilegeType (ia-core-security-model)

- [x] T-015 Editar `ia-core-security-model/src/main/java/com/ia/core/security/model/privilege/PrivilegeType.java`: substituir import `Operation` por `OperationType`; alterar `Set<Operation>` para `Set<OperationType>` (linhas 41, 58, 150). [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-016 Executar testes de `ia-core-security-model` e verificar que passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## 9. Compilar e validar todo o projeto

- [x] T-017 Executar `mvn compile -pl ia-core-model,ia-core-service,ia-core-security-model,ia-core-security-service-model,ia-core-security-service -am` e verificar que compila sem erros. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-018 Executar `mvn test -pl ia-core-security-service,ia-core-service,ia-core-security-model,ia-core-security-service-model -am` e verificar que todos os testes passam. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-019 Verificar cobertura de testes (minimo 85% conforme ADR-012) nos modulos alterados. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md
- [x] T-020 Validar rastreabilidade bidirecional entre artefatos AIUP, tasks OpenSpec, testes e codigo. [UC-087] [RN-OPERACAO-002] [TC-CDU087] docs/use_cases/UC-087-Substituicao-Tipos-Operacao.md docs/business-rules/RN-OPERACAO-002-Substituicao-Tipos-Operacao.md docs/test_cases/TC-CDU087-Substituicao-Tipos-Operacao.md

## Workflow follow-up

- Após revisão e aprovação da change, arquivar via `scripts/archive_change.py`.
- Sincronizar artefatos AIUP (CDU, RN, Test-Case) com a change aprovada antes de arquivar.
