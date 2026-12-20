# Tasks

## 1. CrudBaseService - substituir CrudOperationType por OperationEnum

- [x] T-001 Editar `ia-core-service/src/main/java/com/ia/core/service/CrudBaseService.java`: substituir import `CrudOperationType` por `OperationEnum`; alterar `CrudOperationType.DELETED` para `OperationEnum.DELETE` (linha 71). [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-002 Executar testes de `ia-core-service` e verificar que passam. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md

## 2. Remover arquivos CrudOperationType e EventType

- [x] T-003 Remover arquivo `ia-core-service/src/main/java/com/ia/core/service/event/CrudOperationType.java`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-004 Remover arquivo `ia-core-service/src/main/java/com/ia/core/service/event/EventType.java`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-005 Remover arquivo `ia-core-service/src/test/java/com/ia/core/service/event/CrudOperationTypeTest.java`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-006 Remover arquivo `ia-core-service/src/test/java/com/ia/core/service/event/EventTypeTest.java`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md

## 3. Atualizar testes que usam CrudOperationType

- [x] T-007 Editar `ia-core-service/src/test/java/com/ia/core/service/CrudBaseServiceTest.java`: substituir `CrudOperationType.CREATED/UPDATED/DELETED` por `OperationEnum.CREATE/UPDATE/DELETE` e atualizar assinaturas de metodos helper. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-008 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/AuditChainRollbackIntegrationTest.java`: substituir `CrudOperationType.CREATED` por `OperationEnum.CREATE`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-009 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LogOperationHandlerTest.java`: substituir `CrudOperationType.CREATED/UPDATED/DELETED` por `OperationEnum.CREATE/UPDATE/DELETE`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-010 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/LgpdAuditHandlerTest.java`: substituir `CrudOperationType.CREATED/UPDATED` por `OperationEnum.CREATE/UPDATE`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-011 Editar `ia-core-security-service/src/test/java/com/ia/core/security/service/lgpd/DefaultContextBuilderTest.java`: substituir `CrudOperationType.CREATED/UPDATED` por `OperationEnum.CREATE/UPDATE`. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md

## 4. Compilar e validar todo o projeto

- [x] T-012 Executar `mvn compile -pl ia-core-service,ia-core-security-model,ia-core-security-service -am` e verificar que compila sem erros. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-013 Executar `mvn test -pl ia-core-service,ia-core-security-service -am` e verificar que todos os testes passam. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-014 Verificar cobertura de testes (minimo 85% conforme ADR-012) nos modulos alterados. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md
- [x] T-015 Validar rastreabilidade bidirecional entre artefatos AIUP, tasks OpenSpec, testes e codigo. [UC-088] [RN-OPERACAO-003] [TC-CDU088] docs/use_cases/UC-088-Remocao-CrudOperationType-EventType.md docs/business-rules/RN-OPERACAO-003-Remocao-Tipos-Operacao.md docs/test_cases/TC-CDU088-Remocao-CrudOperationType-EventType.md

## Workflow follow-up

- Após revisão e aprovação da change, arquivar via `scripts/archive_change.py`.
- Sincronizar artefatos AIUP (CDU, RN, Test-Case) com a change aprovada antes de arquivar.
