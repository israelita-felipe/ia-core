# RN-LOGOP-READ-001

## Visao Geral
Define que o `LogOperationHandler` deve gravar `LogOperation` tambem para operacoes de leitura (find/findAll), permitindo que a view de auditoria do usuario exiba todas as operacoes (incluindo leituras) a partir de `LogOperation`.

## Referencia
- **CDU**: UC-111 (Auditar Operacoes de Leitura no LogOperation)
- **Service**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`
- **Modulo**: `ia-core-security-service`, `ia-core-security-service-model`, `ia-core-security-view`
- **Regra**: LOGOP-READ-001

## Regra

### LOGOP-READ-001 - LogOperation grava operacoes de leitura (READ)

- **Nome**: LogOperation grava operacoes de leitura
- **Descricao**: O `LogOperationHandler` na cadeia de audit handlers deve gravar um registro `LogOperation` para operacoes de leitura (find/findAll) de DTOs, setando `operation=READ` e correlacionando via `logOperationId`. Os services `FindSecuredBaseService.find()` e `ListSecuredBaseService.findAll()` devem montar o `AuditContext` com `operationType=READ` para que o handler o processe.
- **Severidade**: MEDIA
- **Referencia CDU**: UC-111-Auditar-Leituras-LogOperation

## Critérios
- `LogOperationHandler` nao retorna early para `READ`; grava `LogOperation` quando houver DTO no contexto (newValue)
- Para `READ`, `oldValue` e `null` e `newValue` e o DTO lido (quando disponivel)
- `FindSecuredBaseService.find()` monta `AuditContext` com `operationType=READ`
- `ListSecuredBaseService.findAll()` monta `AuditContext` com `operationType=READ`
- `LogOperationService.log()` lida com `operation=READ` sem `oldValue`
- A auditoria de conformidade LGPD (`LgpdAuditHandler`) continua inalterada (grave `LgpdAuditAccess` para READ quando houver dado pessoal)
- Projeto compila com `mvn -DskipTests compile` e testes de auditoria passam

## Padrao de implementacao
Modificar `LogOperationHandler.handle()` para tratar `READ` gravando `LogOperation` minimo (sem oldValue, com newValue quando disponivel). Modificar `FindSecuredBaseService` e `ListSecuredBaseService` para montar `AuditContext` READ e executar a chain.

## Referencias
- Classe: `com.ia.core.security.service.lgpd.LogOperationHandler`
- Classe: `com.ia.core.security.service.log.operation.LogOperationService`
- Classe: `com.ia.core.security.service.FindSecuredBaseService`
- Classe: `com.ia.core.security.service.ListSecuredBaseService`
- Classe: `com.ia.core.security.service.lgpd.AuditContext`
- Nivel de confianca: 🟡 INFERRED (proposta de mudanca de design; implementacao a ser validada)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service, ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-logoperation-read-audit |
