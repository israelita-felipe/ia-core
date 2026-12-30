# Tasks: Gravar operacoes de leitura (READ) no LogOperation

## Fase 1: Modificar LogOperationHandler

- [x] T-001 Modificar `LogOperationHandler.handle()` para gravar `LogOperation` em READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - Remover early-return para READ (linhas 82-85)
  - Para READ: oldValue=null, newValue=DTO lido (quando disponível)
  - Chamar LogOperationService.log(context) e setar logOperationId

- [x] T-002 Unit tests: `LogOperationHandlerReadTest` atualizado [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - READ com DTO grava LogOperation com operation=READ
  - READ sem DTO grava LogOperation sem newValue

## Fase 2: Modificar LogOperationService

- [x] T-010 Verificar que `LogOperationService.log()` lida com READ sem oldValue [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - mapOperationType ja mapeia READ -> OperationEnum.READ
  - toJson lida com newValue null

- [x] T-011 Unit tests: LogOperationService READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - Log gravado com operation=READ e sem oldValue

## Fase 3: Modificar services find/findAll

- [x] T-020 Modificar `FindSecuredBaseService.find()` para montar AuditContext READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - Montar AuditContext com operationType=READ, entityType, entityId, newValue
  - Executar AuditHandlerChain

- [x] T-021 Modificar `ListSecuredBaseService.findAll()` para montar AuditContext READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - Montar AuditContext com operationType=READ, entityType, newValue
  - Executar AuditHandlerChain

- [x] T-022 Unit tests: services find/findAll geram AuditContext READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - find() gera AuditContext com operationType=READ
  - findAll() gera AuditContext com operationType=READ

## Fase 4: Integracao e Validacao

- [x] T-030 Integracao: find/findAll geram LogOperation READ [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md
  - Leitura gravada como LogOperation com operation=READ
  - View de auditoria exibe leituras a partir de LogOperation

- [x] T-031 Build: `mvn clean install` passa [UC-111] [RN-LOGOP-READ-001] [TC-LOGOP-READ-001] docs/use_cases/UC-111-Auditar-Leituras-LogOperation.md docs/business-rules/RN-LOGOP-READ-001.md docs/test_cases/TC-LOGOP-READ-001.md

**Gate 1:** LogOperationHandler grava READ, unit tests passam.
**Gate 2:** LogOperationService lida com READ, unit tests passam.
**Gate 3:** Services find/findAll montam AuditContext READ, unit tests passam.
**Gate 4:** Integracao completa, build passa, view exibe leituras.
