# Tasks

## 1. OperationEnum - remover implements Operation

- [x] T-001 Editar `ia-core-security-model/src/main/java/com/ia/core/security/model/functionality/OperationEnum.java`: remover `implements Operation` da linha 14, deixando apenas `implements OperationType`. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md
- [x] T-002 Executar testes de `ia-core-security-model` e verificar que passam. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md

## 2. Remover arquivo Operation.java

- [x] T-003 Remover arquivo `ia-core-security-model/src/main/java/com/ia/core/security/model/functionality/Operation.java`. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md

## 3. Atualizar teste SecurityValueObjectContractTest

- [x] T-004 Editar `ia-core-security-service/src/test/java/com/ia/core/security/model/SecurityValueObjectContractTest.java`: alterar `isInstanceOf(Operation.class)` para `isInstanceOf(OperationType.class)` e adicionar import `com.ia.core.model.operation.OperationType`. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md
- [x] T-005 Executar testes de `ia-core-security-service` e verificar que passam. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md

## 4. Compilar e validar todo o projeto

- [x] T-006 Executar `mvn compile -pl ia-core-security-model,ia-core-security-service -am` e verificar que compila sem erros. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md
- [x] T-007 Executar `mvn test -pl ia-core-security-service -am` e verificar que todos os testes passam. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md
- [x] T-008 Verificar cobertura de testes (minimo 85% conforme ADR-012) nos modulos alterados. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md
- [x] T-009 Validar rastreabilidade bidirecional entre artefatos AIUP, tasks OpenSpec, testes e codigo. [UC-089] [RN-OPERACAO-004] [TC-CDU089] docs/use_cases/UC-089-Remocao-Interface-Operation.md docs/business-rules/RN-OPERACAO-004-Remocao-Interface-Operation.md docs/test_cases/TC-CDU089-Remocao-Interface-Operation.md

## Workflow follow-up

- Após revisão e aprovação da change, arquivar via `scripts/archive_change.py`.
- Sincronizar artefatos AIUP (CDU, RN, Test-Case) com a change aprovada antes de arquivar.
