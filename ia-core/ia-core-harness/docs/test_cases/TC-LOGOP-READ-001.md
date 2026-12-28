# TC-LOGOP-READ-001

## Identificador
TC-LOGOP-READ-001

## Titulo
LogOperation grava operacoes de leitura (READ)

## CDU Relacionado
UC-111 - Auditar Operacoes de Leitura no LogOperation

## RN Relacionada
RN-LOGOP-READ-001 - LogOperation grava operacoes de leitura

## Descricao
Verificar que o `LogOperationHandler` grava `LogOperation` para operacoes de leitura (find/findAll), e que os services montam o `AuditContext` com `operationType=READ`.

## Pre-condicoes
- Modulo `ia-core-security-service` compilado
- `AuditHandlerChain` com `LogOperationHandler` e `LgpdAuditHandler` registrados
- `LogOperationService` funcional
- DTOs de teste anotados com `@LgpdPersonalData` (opcional, para leitura)

## Dados de Teste
- `LogOperationHandler` instanciado com `LogOperationService` mock
- `AuditContext` com `operationType=READ`, `entityType="PessoaDTO"`, `entityId=1L`, `newValue` preenchido
- `AuditContext` com `operationType=READ`, sem `newValue` (find sem resultado)
- `FindSecuredBaseService` mock com repository retornando DTO
- `ListSecuredBaseService` mock com repository retornando pagina

## Cenários de Teste

### Cenario de Sucesso - LogOperationHandler grava READ com DTO
**Dado** um `AuditContext` com `operationType=READ` e `newValue` preenchido
**Quando** `LogOperationHandler.handle(context)` e executado
**Então** `LogOperationService.log(context)` e chamado uma vez
**E** o `LogOperationDTO` retornado tem `operation=READ`
**E** `context.getLogOperationId()` e setado com o id do log gravado

### Cenario de Sucesso - LogOperationHandler grava READ sem DTO
**Dado** um `AuditContext` com `operationType=READ` e sem `newValue`
**Quando** `LogOperationHandler.handle(context)` e executado
**Então** `LogOperationService.log(context)` e chamado (ou log gravado sem payload)

### Cenario de Sucesso - Cadeia continua apos gravar READ
**Dado** `AuditHandlerChain` com `LogOperationHandler` e um handler subsequente
**Quando** `chain.execute(context)` com `operationType=READ`
**Então** `LogOperationHandler` grava `LogOperation`
**E** o handler subsequente tambem e executado

### Cenario de Sucesso - Find monta AuditContext READ
**Dado** `FindSecuredBaseService.find(id)` executado com resultado
**Quando** o service monta o contexto de auditoria
**Então** `AuditContext.operationType` e `READ`
**E** `AuditContext.entityType` e o tipo do DTO
**E** `AuditContext.entityId` e o id do registro

### Cenario de Sucesso - FindAll monta AuditContext READ
**Dado** `ListSecuredBaseService.findAll(request)` executado com pagina
**Quando** o service monta o contexto de auditoria
**Então** `AuditContext.operationType` e `READ`
**E** `AuditContext.entityType` e o tipo do DTO da pagina

## Validacoes Esperadas
- [ ] `LogOperationHandler` grava `LogOperation` para `READ` (RN-LOGOP-READ-001)
- [ ] `LogOperationDTO.operation` e `READ` para operacoes de leitura (RN-LOGOP-READ-001)
- [ ] `logOperationId` correlacionado no contexto apos gravar READ (RN-LOGOP-READ-001)
- [ ] `FindSecuredBaseService.find()` monta `AuditContext` com `operationType=READ` (RN-LOGOP-READ-001)
- [ ] `ListSecuredBaseService.findAll()` monta `AuditContext` com `operationType=READ` (RN-LOGOP-READ-001)
- [ ] `LogOperationService.log()` lida com `READ` sem `oldValue` (RN-LOGOP-READ-001)
- [ ] Auditoria de conformidade LGPD (`LgpdAuditHandler`) continua inalterada (RN-LOGOP-READ-001)
- [ ] Testes de unidade e integracao passam (RN-LOGOP-READ-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-111** e valida a regra de negocio **RN-LOGOP-READ-001**.

## Resultado Esperado
Todos os cenarios passam, com `LogOperationHandler` gravando `LogOperation` para operacoes de leitura e os services montando o `AuditContext` de leitura.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-read-audit |
