# RN-LOGOP-READ-001

## Visao Geral
Define que `LogOperationReadHandler`/`LogOperationListHandler` devem gravar `LogOperation` tambem para operacoes de leitura (find/findAll), permitindo que a view de auditoria do usuario exiba todas as operacoes (incluindo leituras) a partir de `LogOperation`.

## Referencia
- **CDU**: UC-111 (Auditar Operacoes de Leitura no LogOperation)
- **Service**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`
- **Modulo**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`
- **Regra**: LOGOP-READ-001

## Regra

### LOGOP-READ-001 - LogOperation grava operacoes de leitura (READ)

- **Nome**: LogOperation grava operacoes de leitura
- **Descricao**: Os handlers de leitura na cadeia de audit handlers devem gravar um registro `LogOperation` para operacoes de leitura (find/findAll) de DTOs, setando `operation=READ` e correlacionando via `logOperationId`. Os services `FindSecuredBaseService.find()` e `ListSecuredBaseService.findAll()` devem montar o `AuditContext` com `operationType=READ` para que o handler o processe.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-111-Auditar-Leituras-LogOperation

## Critérios
- `LogOperationReadHandler`/`LogOperationListHandler` gravam `LogOperation` quando houver DTO/pagina no contexto (`newValue != null`) e o tipo resolvido for compativel (`DTO` para item, `Page` para lista)
- Para `READ`, `oldValue` e `null` e `newValue` e o DTO lido ou a pagina (serializado em JSON pelo handler)
- Quando `newValue == null` (contexto LGPD de leitura), os handlers de `LogOperation` retornam sem gravar e a cadeia continua
- `FindSecuredBaseService.find()` monta `AuditContext` tecnico com `operationType=READ`, `newValue = dto` e `entityType` = canonical name do DTO, usando builder novo (`newContextBuilder()`)
- `ListSecuredBaseService.findAll()` monta `AuditContext` tecnico com `operationType=READ`, `newValue = page`, `entityType` = canonical name do DTO (primeiro item ou tipo generico do servico) e `executionContext = getFunctionalityTypeName()`
- `LogOperationService.logRead()` lida com `operation=READ` sem `oldValue`
- A auditoria de conformidade LGPD (`LgpdAuditReadHandler`) continua correlacionada: executada em contexto separado (`newValue = null`, mesmo `entityType`) com `logOperationId` propagado do contexto tecnico
- `entityType` do contexto tecnico e do contexto LGPD usa o canonical name do DTO, nao o canonical name da pagina
- Projeto compila com `mvn -DskipTests compile` e testes de auditoria passam

## Padrao de implementacao
Usar `LogOperationReadHandler`/`LogOperationListHandler` para tratar `READ` gravando `LogOperation` com payload quando disponivel (sem oldValue, com newValue quando disponivel). `FindSecuredBaseService` e `ListSecuredBaseService` executam a cadeia em dois contextos com builders novos (`newContextBuilder()`): primeiro o tecnico `LogOperation`, depois o LGPD com `newValue = null` e `logOperationId` propagado.

## Referencias
- Classes: `com.ia.core.security.service.lgpd.LogOperationReadHandler`, `LogOperationListHandler`
- Classe: `com.ia.core.security.service.log.operation.LogOperationService`
- Classe: `com.ia.core.security.service.FindSecuredBaseService`
- Classe: `com.ia.core.security.service.ListSecuredBaseService`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Classe: `com.ia.core.security.service.lgpd.ContextBuilder`
- Nivel de confianca: 🟢 CONFIRMED (proposta de mudanca de design; implementacao validada nos testes)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.1 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-logoperation-read-audit; ia-core-auditoria-contexto-fluente |
