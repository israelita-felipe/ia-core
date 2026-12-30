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
Verificar que os handlers de `LogOperation` gravam `LogOperation` para operacoes de leitura (find/findAll) quando ha payload no contexto, e que os services montam o `AuditContext` tecnico com `operationType=READ` usando builder novo, executando a cadeia tambem no contexto LGPD (`newValue = null`, `logOperationId` propagado).

## Pre-condicoes
- Modulo `ia-core-security-service` compilado
- `AuditHandlerChain` com `LogOperationReadHandler`/`LogOperationListHandler` e `LgpdAuditReadHandler` registrados
- `LogOperationService` funcional
- DTOs de teste anotados com `@LgpdPersonalData` (opcional, para leitura)

## Dados de Teste
- `LogOperationReadHandler` instanciado com `LogOperationService` mock
- `AuditContext` com `operationType=READ`, `entityType` = canonical name do DTO, `entityId=1L`, `newValue` preenchido
- `AuditContext` com `operationType=READ`, sem `newValue` (contexto LGPD de leitura)
- `FindSecuredBaseService` com repository retornando DTO
- `ListSecuredBaseService` com repository retornando pagina
- `ContextBuilder` configurado com `UserDetailsConsumer` para `newContextBuilder()`

## Cenários de Teste

### Cenario de Sucesso - LogOperationReadHandler grava READ com DTO
**Dado** um `AuditContext` com `operationType=READ`, `entityType` canonical do DTO e `newValue` preenchido
**Quando** `LogOperationReadHandler.handle(context)` e executado
**Então** `LogOperationService.logRead(dto)` e chamado uma vez
**E** o `LogOperationDTO` retornado tem `operation=READ`, `type` = canonical name do DTO e `newValue` com o payload
**E** `context.getLogOperationId()` e setado com o id do log gravado

### Cenario de Sucesso - LogOperationReadHandler nao grava READ sem DTO
**Dado** um `AuditContext` com `operationType=READ` e `newValue` nulo
**Quando** `LogOperationReadHandler.handle(context)` e executado
**Então** `LogOperationService.logRead` nao e chamado (sem payload, cadeia continua)

### Cenario de Sucesso - LogOperationListHandler grava READ com pagina
**Dado** um `AuditContext` com `operationType=READ`, `entityType` canonical do DTO e `newValue` = pagina
**Quando** `LogOperationListHandler.handle(context)` e executado
**Então** `LogOperationService.logRead(dto)` e chamado uma vez
**E** `context.getLogOperationId()` e setado

### Cenario de Sucesso - Cadeia continua apos gravar READ
**Dado** `AuditHandlerChain` com `LogOperationReadHandler` e um handler subsequente
**Quando** `chain.execute(context)` com `operationType=READ` e payload
**Então** `LogOperationReadHandler` grava `LogOperation`
**E** o handler subsequente tambem e executado

### Cenario de Sucesso - Find monta AuditContext READ em dois contextos
**Dado** `FindSecuredBaseService.find(id)` executado com resultado
**Quando** o service monta os contextos de auditoria
**Então** o contexto tecnico tem `operationType=READ`, `entityType` canonical do DTO, `entityId=id` e `newValue=dto`
**E** o contexto LGPD tem `operationType=READ`, `newValue=null`, mesmo `entityType` e `logOperationId` propagado do tecnico

### Cenario de Sucesso - FindAll monta AuditContext READ em dois contextos
**Dado** `ListSecuredBaseService.findAll(request)` executado com pagina
**Quando** o service monta os contextos de auditoria
**Então** o contexto tecnico tem `operationType=READ`, `entityType` canonical do DTO (do primeiro item ou tipo generico) e `newValue=page`
**E** o contexto LGPD tem `operationType=READ`, `newValue=null`, mesmo `entityType` e `logOperationId` propagado
**E** ambos usam `executionContext = getFunctionalityTypeName()` e builders novos

### Cenario de Sucesso - Falha na auditoria nao interrompe a leitura
**Dado** que o handler de READ lanca excecao
**Quando** o service executa `find`/`findAll`
**Então** `BaseSecuredService.audit` registra o erro em log
**E** o resultado da leitura e retornado normalmente

## Validacoes Esperadas
- [ ] `LogOperationReadHandler`/`LogOperationListHandler` gravam `LogOperation` para `READ` somente com payload (RN-LOGOP-READ-001)
- [ ] `LogOperationDTO.operation` e `READ` para operacoes de leitura (RN-LOGOP-READ-001)
- [ ] `logOperationId` correlacionado no contexto apos gravar READ (RN-LOGOP-READ-001)
- [ ] `FindSecuredBaseService.find()` monta contexto tecnico `operationType=READ` com `newValue=dto` (RN-LOGOP-READ-001)
- [ ] `ListSecuredBaseService.findAll()` monta contexto tecnico `operationType=READ` com `newValue=page` (RN-LOGOP-READ-001)
- [ ] `entityType` dos contextos e o canonical name do DTO (RN-LOGOP-READ-001)
- [ ] `LogOperationService.logRead()` lida com `READ` sem `oldValue` (RN-LOGOP-READ-001)
- [ ] Auditoria de conformidade LGPD (`LgpdAuditReadHandler`) continua correlacionada via segundo contexto (RN-LOGOP-READ-001)
- [ ] Testes de unidade e integracao passam (RN-LOGOP-READ-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-111** e valida a regra de negocio **RN-LOGOP-READ-001**.

## Resultado Esperado
Todos os cenarios passam, com `LogOperationReadHandler`/`LogOperationListHandler` gravando `LogOperation` para operacoes de leitura com payload e os services montando os contextos tecnicos de leitura com builders novos.

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.1 |
| Modulo | ia-core-security-service |
| Linked OpenSpec change | ia-core-logoperation-read-audit; ia-core-auditoria-contexto-fluente |
